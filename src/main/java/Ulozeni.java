import java.io.IOException;
import java.nio.file.*;
import java.util.*;
import java.util.stream.Collectors;


/**
 * Ukládání a načítání rozehrané hry do textového souboru.
 * Formát (3 řádky): lokace, stav hry, předměty oddělené čárkou, např.
 *   CHODBA
 *   ODEMKNUTE_DVERE
 *   KLIC,ENERGETAK
 */
public class Ulozeni {


   /** Zapíše lokaci, stav a inventář (názvy konstant enumů) do souboru. */
   public static void uloz(HerniPlan plan, String soubor) throws UlozeniException {
       // inventář zapíšeme jako jeden řádek: KLIC,ENERGETAK
       String inventar = plan.getInventar().stream()
               .map(Predmet::name)
               .collect(Collectors.joining(","));
       // řádek 1 = lokace, řádek 2 = stav, řádek 3 = předměty
       List<String> radky = List.of(plan.getLokace().name(), plan.getStav().name(), inventar);
       try {
           Files.write(Path.of(soubor), radky);
       } catch (IOException e) {
           throw new UlozeniException("Nepodařilo se uložit hru.");
       }
   }


   /**
    * Načte hru ze souboru do plánu. Neexistující soubor i poškozený obsah
    * končí výjimkou UlozeniException a plán se v tom případě nezmění.
    */
   public static void nahraj(HerniPlan plan, String soubor) throws UlozeniException {
       Path cesta = Path.of(soubor);
       // bez souboru není co načítat
       if (!Files.exists(cesta)) {
           throw new UlozeniException("Uložená hra neexistuje.");
       }
       try {
           List<String> radky = Files.readAllLines(cesta);
           // nejdřív vše načti a ověř, plán měň až nakonec (při chybě zůstane beze změny)
           Lokace lokace = Lokace.valueOf(radky.get(0));
           StavHry stav = StavHry.valueOf(radky.get(1));
           List<Predmet> predmety = radky.size() > 2
                   ? Arrays.stream(radky.get(2).split(","))
                       .map(String::trim)                 // povol mezery kolem čárek
                       .filter(s -> !s.isBlank())          // filtrace prázdných hodnot
                       .map(Predmet::valueOf)
                       .collect(Collectors.toList())
                   : List.of();
           plan.setLokace(lokace);
           plan.setStav(stav);
           plan.getInventar().clear();
           predmety.forEach(plan::vezmi);
       // valueOf hodí IllegalArgumentException u neznámého názvu, get() zase
       // IndexOutOfBounds u chybějícího řádku -> oboje je poškozený soubor
       } catch (IOException | IllegalArgumentException | IndexOutOfBoundsException e) {
           throw new UlozeniException("Soubor s uloženou hrou je poškozený.");
       }
   }
}
