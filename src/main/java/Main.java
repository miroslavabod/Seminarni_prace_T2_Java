import java.util.Scanner;

/** Spouští hru v konzoli: čte příkazy po řádcích, dokud hra neskončí. */
public class Main {
   public static void main(String[] args) {
       Hra hra = new Hra(new HerniPlan());
       System.out.println(hra.uvod());
       System.out.println(Hra.NAPOVEDA);
       Scanner sc = new Scanner(System.in);
       while (!hra.isKonec() && sc.hasNextLine()) {
           System.out.println(hra.zpracuj(sc.nextLine()));
       }
   }
}
