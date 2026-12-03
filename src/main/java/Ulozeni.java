import java.io.IOException;
import java.nio.file.*;
import java.util.*;
import java.util.stream.Collectors;


public class Ulozeni {


   public static void uloz(HerniPlan plan, String soubor) throws UlozeniException {
       String inventar = plan.getInventar().stream()
               .map(Predmet::name)
               .collect(Collectors.joining(","));
       List<String> radky = List.of(plan.getLokace().name(), plan.getStav().name(), inventar);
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
           List<String> radky = Files.readAllLines(cesta);
           // nejdřív vše načti a ověř, plán měň až nakonec (při chybě zůstane beze změny)
           Lokace lokace = Lokace.valueOf(radky.get(0));
           StavHry stav = StavHry.valueOf(radky.get(1));
           List<Predmet> predmety = radky.size() > 2
                   ? Arrays.stream(radky.get(2).split(","))
                       .filter(s -> !s.isBlank())          // filtrace prázdných hodnot
                       .map(Predmet::valueOf)
                       .collect(Collectors.toList())
                   : List.of();
           plan.setLokace(lokace);
           plan.setStav(stav);
           plan.getInventar().clear();
           predmety.forEach(plan::vezmi);
       } catch (IOException | IllegalArgumentException | IndexOutOfBoundsException e) {
           throw new UlozeniException("Soubor s uloženou hrou je poškozený.");
       }
   }
}
