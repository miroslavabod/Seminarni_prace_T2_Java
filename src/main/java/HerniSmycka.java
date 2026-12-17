import java.util.Arrays;
import java.util.Scanner;

public class HerniSmycka {
    // jeden Scanner pro celou hru (pouziva ho i prikaz konec), aby si nekradly vstup
    public static final Scanner scanner = new Scanner(System.in);

    public void spust(HerniPlan plan){
//        boolean bezi = true;

        // uvod hry: nazev, cil a popis startovni lokace
        System.out.println("ÚTĚK Z KOLEJE");
        System.out.println("Probudil ses zamčený v pokoji a za hodinu máš zkoušku. Dostaň se ven!");
        System.out.println();
        plan.vypisLokaci();
        Prikaz.NAPOVEDA.proved(plan, new String[]{});

        // hra bezi, dokud hrac nevyhraje (stav HOTOVO)
        while (plan.getStav() != StavHry.HOTOVO) {
            System.out.print("> ");
            if (!scanner.hasNextLine()) {
                break;
            }

            String radek = scanner.nextLine().trim();
            if (radek.isEmpty()){
                continue;
            }

            // Rozdělí vstup na slova: první je příkaz, ostatní jsou parametry (každé slovo zvlášť)
            String[] casti = radek.split("\\s+");
            String klicoveSlovo = casti[0].toLowerCase();
            String[] parametry = Arrays.copyOfRange(casti, 1, casti.length);

            Prikaz prikaz = Prikaz.zNazvu(klicoveSlovo);
            if(prikaz == null) continue;
            prikaz.proved(plan, parametry);
        }
    }
}
