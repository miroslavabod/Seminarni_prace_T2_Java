import java.util.Arrays;
import java.util.Optional;
import java.util.Scanner;

public class HerniSmycka {
    public void spust(HerniPlan plan){
        Scanner scanner = new Scanner(System.in);
//        boolean bezi = true;

        while (true) {
            System.out.print("> ");
            if (!scanner.hasNextLine()) {
                break;
            }

            String radek = scanner.nextLine().trim();
            if (radek.isEmpty()){
                continue;
            }

            // Rozdělí vstup na první slovo (příkaz) a zbytek řádku (parametry)
            String[] casti = radek.split("\\s+", 2);
            String klicoveSlovo = casti[0].toLowerCase();
            String[] parametry = Arrays.copyOfRange(casti, 1, casti.length); // if(casti.length > 1) {casti[1].trim()} else ""

            Prikaz prikaz = Prikaz.zNazvu(klicoveSlovo);
            if(prikaz == null) continue;
            prikaz.proved(plan, parametry);
        }
    }
}
