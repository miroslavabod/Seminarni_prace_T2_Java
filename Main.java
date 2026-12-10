import java.util.Collection;
import java.util.Collections;

public class Main {
   public static void main(String[] args) {
       HerniPlan plan = new HerniPlan();
       HerniSmycka smycka = new HerniSmycka();
       smycka.spust(plan);

//       plan.vezmi(Predmet.KLIC);
//       plan.vezmi(Predmet.ENERGETAK);
//       plan.poloz(Predmet.ENERGETAK);
//       plan.vypisInventar("K");
//       Prikaz.INVENTAR.proved(plan, new String[]{});
//
//       try {
//           Ulozeni.uloz(plan, "hra.txt");
//           Ulozeni.nahraj(plan, "hra.txt");
//           Ulozeni.nahraj(plan, "neexistuje.txt");
//       } catch (UlozeniException e) {
//           System.out.println(e.getMessage());   // Uložená hra neexistuje.
//       }
   }
}
