/**
 * Spustitelná ukázka. Zkouší práci s inventářem, uložení a načtení hry
 * a ošetření chyby, když uložená hra neexistuje.
 */
public class Main {
   public static void main(String[] args) {
       HerniPlan plan = new HerniPlan();          // nová hra
       plan.vezmi(Predmet.KLIC);
       plan.vezmi(Predmet.ENERGETAK);
       plan.poloz(Predmet.ENERGETAK);             // energeťák zase odebereme
       plan.vypisInventar("K");                   // vypíše jen předměty na "K" -> KLIC


       try {
           Ulozeni.uloz(plan, "hra.txt");             // zápis do souboru
           Ulozeni.nahraj(plan, "hra.txt");           // zpětné načtení
           Ulozeni.nahraj(plan, "neexistuje.txt");    // soubor není -> výjimka
       } catch (UlozeniException e) {
           System.out.println(e.getMessage());   // Uložená hra neexistuje.
       }
   }
}
