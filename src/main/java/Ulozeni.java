import java.io.IOException;
import java.nio.file.*;
import java.util.*;
import java.util.stream.Collectors;


/**
 * Ukládání a načítání rozehrané hry do textového souboru.
 * Formát (4 řádky):
 *   1. lokace hráče                         CHODBA
 *   2. stav hry                             ODEMKNUTE_DVERE
 *   3. inventář, předměty oddělené čárkou   KLIC,ENERGETAK
 *   4. kde leží přenosné předměty           POKOJ_315:ENERGETAK;KOUPELNA:KLIC
 * Dveře a stav Adama se z uloženého stavu hry (řádek 2) odvodí, zvlášť se neukládají.
 */
public class Ulozeni {


   /** Zapíše lokaci, stav, inventář a rozmístění předmětů (názvy konstant enumů) do souboru. */
   public static void uloz(HerniPlan plan, String soubor) throws UlozeniException {
       // inventář zapíšeme jako jeden řádek: KLIC,ENERGETAK
       String inventar = plan.getInventar().stream()
               .map(Predmet::name)
               .collect(Collectors.joining(","));
       // přenosné předměty ležící v lokacích: POKOJ_315:ENERGETAK;KOUPELNA:KLIC
       String polozene = Arrays.stream(Lokace.values())
               .map(l -> l.name() + ":" + plan.predmetyV(l).stream()
                       .map(Predmet::name)
                       .collect(Collectors.joining(",")))
               .filter(radek -> !radek.endsWith(":"))     // lokace bez předmětů přeskoč
               .collect(Collectors.joining(";"));
       // řádek 1 = lokace, 2 = stav, 3 = předměty u hráče, 4 = předměty v lokacích
       List<String> radky = List.of(plan.getLokace().name(), plan.getStav().name(), inventar, polozene);
       try {
           Files.write(Path.of(soubor), radky);
       } catch (IOException e) {
           throw new UlozeniException(Texty.ULOZENI_SELHALO);
       }
   }


   /**
    * Načte hru ze souboru do plánu: sestaví výchozí svět a přepíše ho uloženým stavem.
    * Neexistující soubor i poškozený obsah končí výjimkou UlozeniException
    * a plán se v tom případě nezmění.
    */
   public static void nahraj(HerniPlan plan, String soubor) throws UlozeniException {
       Path cesta = Path.of(soubor);
       // bez souboru není co načítat
       if (!Files.exists(cesta)) {
           throw new UlozeniException(Texty.ULOZENA_HRA_NEEXISTUJE);
       }
       try {
           List<String> radky = Files.readAllLines(cesta);
           // nejdřív vše načti a ověř, plán měň až nakonec (při chybě zůstane beze změny)
           Lokace lokace = Lokace.valueOf(radky.get(0).trim());
           StavHry stav = StavHry.valueOf(radky.get(1).trim());
           List<Predmet> predmety = radky.size() > 2 ? parsujPredmety(radky.get(2)) : List.of();
           // starý soubor bez 4. řádku: předměty zůstanou na výchozích místech
           Map<Lokace, List<Predmet>> polozene = radky.size() > 3 ? parsujPolozene(radky.get(3)) : null;
           overKonzistenci(lokace, stav, predmety, polozene);
           plan.nactiStav(lokace, stav, predmety, polozene);
       // valueOf hodí IllegalArgumentException u neznámého názvu, get() zase
       // IndexOutOfBounds u chybějícího řádku -> oboje je poškozený soubor
       } catch (IOException | IllegalArgumentException | IndexOutOfBoundsException e) {
           throw new UlozeniException(Texty.ULOZENA_HRA_POSKOZENA);
       }
   }


   /**
    * Ověří, že uložený stav dává smysl: hra se uložit nedá po výhře (lokace Venku, stav HOTOVO)
    * a každý předmět je jen na jednom místě (u hráče, nebo v jedné lokaci). Jinak je soubor poškozený.
    */
   private static void overKonzistenci(Lokace lokace, StavHry stav, List<Predmet> predmety,
                                       Map<Lokace, List<Predmet>> polozene) {
       if (lokace == Lokace.VENKU || stav == StavHry.HOTOVO) {
           throw new IllegalArgumentException("Uložená hra po výhře");
       }
       List<Predmet> vsechny = new ArrayList<>(predmety);
       if (polozene != null) {
           polozene.values().forEach(vsechny::addAll);
       }
       if (new HashSet<>(vsechny).size() != vsechny.size()) {
           throw new IllegalArgumentException("Předmět je na více místech");
       }
   }


   /** Převede řádek "KLIC,ENERGETAK" na seznam předmětů; prázdný řádek dá prázdný seznam. */
   private static List<Predmet> parsujPredmety(String radek) {
       return Arrays.stream(radek.split(","))
               .map(String::trim)                 // povol mezery kolem čárek
               .filter(s -> !s.isBlank())          // filtrace prázdných hodnot
               .map(Predmet::valueOf)
               .collect(Collectors.toList());
   }


   /** Převede řádek "POKOJ_315:ENERGETAK;KOUPELNA:KLIC" na mapu lokace -> předměty. */
   private static Map<Lokace, List<Predmet>> parsujPolozene(String radek) {
       Map<Lokace, List<Predmet>> vysledek = new EnumMap<>(Lokace.class);
       Arrays.stream(radek.split(";"))
               .filter(s -> !s.isBlank())
               .forEach(zaznam -> {
                   String[] casti = zaznam.split(":", -1);
                   if (casti.length != 2) {
                       throw new IllegalArgumentException("Špatný záznam: " + zaznam);
                   }
                   List<Predmet> predmety = parsujPredmety(casti[1]);
                   vysledek.computeIfAbsent(Lokace.valueOf(casti[0].trim()), k -> new ArrayList<>())
                           .addAll(predmety);
               });
       return vysledek;
   }
}
