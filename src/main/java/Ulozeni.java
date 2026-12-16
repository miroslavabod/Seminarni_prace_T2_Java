import java.io.IOException;
import java.nio.file.*;
import java.util.*;
import java.util.stream.Collectors;


/*
 * Soubor s ulozenou hrou ma 7 radku:
 *   1. lokace hrace                      CHODBA
 *   2. stav hry                          MA_KLIC
 *   3. inventar                          KLIC,ENERGETAK
 *   4. predmety lezici v lokacich        KOUPELNA=KLIC;POKOJ_315=ENERGETAK
 *   5. zamcene lokace                    CHODBA,VNEJSEK
 *   6. dostal Adam energetak?            true / false
 *   7. kolik prikladu ve zkousce je hotovych   0
 */
public class Ulozeni {


   public static void uloz(HerniPlan plan, String soubor) throws UlozeniException {
       String inventar = plan.getInventar().stream()
               .map(Predmet::name)
               .collect(Collectors.joining(","));

       // predmety, ktere lezi v lokacich: LOKACE=PREDMET,PREDMET
       List<String> predmetyVLokacich = new ArrayList<>();
       // lokace, ktere jsou stale zamcene
       List<String> zamcene = new ArrayList<>();
       for (Lokace l : Lokace.values()) {
           if (!l.getPredmety().isEmpty()) {
               String predmety = l.getPredmety().stream()
                       .map(Predmet::name)
                       .collect(Collectors.joining(","));
               predmetyVLokacich.add(l.name() + "=" + predmety);
           }
           if (l.isZamceno()) {
               zamcene.add(l.name());
           }
       }

       List<String> radky = List.of(
               plan.getLokace().name(),
               plan.getStav().name(),
               inventar,
               String.join(";", predmetyVLokacich),
               String.join(",", zamcene),
               String.valueOf(NPC.ADAM.isDostalPredmet()),
               String.valueOf(plan.getZkouska().getIndex()));
       try {
           Files.write(Path.of(soubor), radky);
       } catch (IOException e) {
           throw new UlozeniException("Nepodařilo se uložit hru.");
       }
   }


   public static void nahraj(HerniPlan plan, String soubor) throws UlozeniException {
       Path cesta = Path.of(soubor);
       if (!Files.exists(cesta)) {
           throw new UlozeniException("Uložená hra neexistuje.");
       }
       try {
           // 1. nejdriv se cely soubor precte a zkontroluje (pri chybe se hra nezmeni)
           List<String> radky = Files.readAllLines(cesta);
           Lokace lokace = Lokace.valueOf(radky.get(0));
           StavHry stav = StavHry.valueOf(radky.get(1));
           List<Predmet> inventar = seznamPredmetu(radky.get(2));

           Map<Lokace, List<Predmet>> predmetyVLokacich = new HashMap<>();
           if (!radky.get(3).isBlank()) {
               for (String cast : radky.get(3).split(";")) {
                   String[] dvojice = cast.split("=");
                   predmetyVLokacich.put(Lokace.valueOf(dvojice[0]), seznamPredmetu(dvojice[1]));
               }
           }

           List<Lokace> zamcene = new ArrayList<>();
           for (String nazev : radky.get(4).split(",")) {
               if (!nazev.isBlank()) {
                   zamcene.add(Lokace.valueOf(nazev.trim()));
               }
           }

           boolean adamDostal = radky.get(5).trim().equals("true");
           int postupZkousky = Integer.parseInt(radky.get(6).trim());
           new Zkouska().setIndex(postupZkousky);      // jen kontrola, ze cislo je platne

           // 2. az je vse v poradku, nastavi se hra
           plan.setLokace(lokace);
           plan.setStav(stav);
           plan.getInventar().clear();
           plan.getInventar().addAll(inventar);
           for (Lokace l : Lokace.values()) {
               l.getPredmety().clear();
               if (predmetyVLokacich.containsKey(l)) {
                   l.getPredmety().addAll(predmetyVLokacich.get(l));
               }
               l.setZamceno(zamcene.contains(l));
           }
           NPC.ADAM.setDostalPredmet(adamDostal);
           plan.getZkouska().setIndex(postupZkousky);
       } catch (IOException | IllegalArgumentException | IndexOutOfBoundsException e) {
           throw new UlozeniException("Soubor s uloženou hrou je poškozený.");
       }
   }


   // "KLIC,ENERGETAK" -> seznam predmetu
   private static List<Predmet> seznamPredmetu(String text) {
       return Arrays.stream(text.split(","))
               .filter(s -> !s.isBlank())          // filtrace prázdných hodnot
               .map(s -> Predmet.valueOf(s.trim()))
               .collect(Collectors.toList());
   }
}
