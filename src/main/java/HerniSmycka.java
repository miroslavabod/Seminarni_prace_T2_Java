import java.nio.file.Path;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.Scanner;

/**
 * Jedna rozehraná hra: drží herní plán a průběh hry, čte příkazy a předává je
 * třídě Prikaz. Metoda zpracuj vrací text místo vypisování, takže se celá hra
 * dá testovat bez konzole; vypisuje až metoda spust.
 */
public class HerniSmycka {

    private final HerniPlan plan = new HerniPlan();
    private final PrubehHry prubeh = new PrubehHry(plan);
    private final Path slozkaUlozeni;


    /** Hra, která ukládá do složky, odkud se program spouští. */
    public HerniSmycka() {
        this(Path.of("."));
    }


    /** Hra, která ukládá a načítá uložené hry ze zadané složky. */
    public HerniSmycka(Path slozkaUlozeni) {
        this.slozkaUlozeni = slozkaUlozeni;
    }


    public HerniPlan getPlan() {
        return plan;
    }


    public PrubehHry getPrubeh() {
        return prubeh;
    }


    /** Cesta k souboru s uloženou hrou daného názvu. */
    public String soubor(String nazev) {
        return slozkaUlozeni.resolve(nazev + ".txt").toString();
    }


    /** Úvodní text hry a popis startovní lokality (s předměty, postavami a východy). */
    public String uvod() {
        return Texty.NAZEV_HRY + "\n" + Texty.UVOD + "\n\n" + popisLokace();
    }


    /** Název lokace, popis, předměty, postavy a východy. */
    public String popisLokace() {
        Lokace lokace = plan.getLokace();
        StringBuilder sb = new StringBuilder(PrubehHry.popisLokace(lokace));

        List<String> predmety = plan.predmetyV(lokace).stream()
                .map(p -> p.getNazev().toLowerCase(Locale.ROOT))
                .toList();
        if (!predmety.isEmpty()) {
            sb.append("\nPředměty: ").append(String.join(", ", predmety));
        }
        List<String> postavy = Arrays.stream(NPC.values())
                .filter(n -> n.getLokace() == lokace)
                .map(NPC::getJmeno)
                .toList();
        if (!postavy.isEmpty()) {
            sb.append("\nPostavy: ").append(String.join(", ", postavy));
        }
        List<String> vychody = lokace.sousedi().stream().map(Lokace::getZkratka).toList();
        if (!vychody.isEmpty()) {
            sb.append("\nVýchody: ").append(String.join(", ", vychody));
        }
        return sb.toString();
    }


    /** Zpracuje jeden řádek od hráče a vrátí text, který se vypíše. */
    public String zpracuj(String vstup) {
        if (prubeh.jeKonec()) {
            return Texty.HRA_SKONCILA;
        }
        String text = Text.normalizuj(vstup);
        if (text.isEmpty()) {
            return "Napiš příkaz. Seznam příkazů vypíše napoveda.";
        }
        // první slovo je příkaz, zbytek jsou jeho parametry
        String[] slova = text.split(" ");
        Prikaz prikaz = Prikaz.najdi(slova[0]);
        if (prikaz == null) {
            return Texty.NEROZUMIM;
        }
        return prikaz.proved(this, Arrays.copyOfRange(slova, 1, slova.length));
    }


    /** Čte příkazy ze vstupu a vypisuje odpovědi, dokud hra neskončí nebo nedojde vstup. */
    public void spust(Scanner scanner) {
        System.out.println(uvod());
        while (!prubeh.jeKonec()) {
            System.out.print("> ");
            if (!scanner.hasNextLine()) {
                break;
            }
            System.out.println(zpracuj(scanner.nextLine()));
        }
    }
}
