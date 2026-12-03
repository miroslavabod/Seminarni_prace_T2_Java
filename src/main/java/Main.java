/** Ukázka: vezme a položí předmět, uloží a načte hru a ošetří chybu u neexistujícího souboru. */
public class Main {
   public static void main(String[] args) {
       HerniPlan plan = new HerniPlan();
       plan.vezmi(Predmet.KLIC);
       plan.vezmi(Predmet.ENERGETAK);
       plan.poloz(Predmet.ENERGETAK);
       plan.vypisInventar("K");


       try {
           Ulozeni.uloz(plan, "hra.txt");
           Ulozeni.nahraj(plan, "hra.txt");
           Ulozeni.nahraj(plan, "neexistuje.txt");
       } catch (UlozeniException e) {
           System.out.println(e.getMessage());   // Uložená hra neexistuje.
       }
   }
}
