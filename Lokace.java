
import java.util.List;

public enum Lokace {

    POKOJ_315("Pokoj 315", "Tvůj pokoj. Neustlaná postel, stůl a dveře na chodbu."),
    KOUPELNA("Koupelna", "Malá koupelna se sprchou a zrcadlem."),
    CHODBA("Chodba", "Chodba ve 3. patře. Na konci jsou schody dolů k vrátnici."),
    IZBA_314("Pokoj 314", "Zatmavený pokoj, na stole krabice od pizzy."),
    VRATNICE("Vrátnice", "Hala v přízemí. Za okénkem sedí vrátná, u východu je turniket."),
    SKOLA("Škola", "Jsi ve škole. Čeká tě zkouška.");

    private final String nazev;
    private final String popis;
    private final List<Predmet> predmety;
    private boolean zamceno;

    Lokace(String nazev, String popis, List<Predmet> predmety, boolean zamceno) {
        this.nazev = nazev;
        this.popis = popis;
        this.predmety = predmety;
        this.zamceno = zamceno;
    }

    Lokace(String nazev, String popis) {
        this(nazev, popis, List.of(), false);
    }

    public String getNazev() {
        return nazev;
    }

    public String getPopis() {
        return popis;
    }

    public List<Predmet> getPredmety() {
        return predmety;
    }

    public static Lokace zNazvu(String nazev) {
        try {
            return Lokace.valueOf(nazev.toUpperCase());
        } catch (IllegalArgumentException e) {
            System.out.println("Takovou mistnost neznam.");
        }

        return null;
    }

    public boolean isZamceno() {
        return zamceno;
    }

    public void setZamceno(boolean zamceno) {
        this.zamceno = zamceno;
    }

    // Kontrola sousednich mistnosti
    public boolean jeSousedni(Lokace cil) {

        if (this == POKOJ_315) {
            return cil == KOUPELNA || cil == CHODBA;
        }

        if (this == KOUPELNA) {
            return cil == POKOJ_315;
        }

        if (this == CHODBA) {
            return cil == POKOJ_315
                    || cil == IZBA_314
                    || cil == VRATNICE;
        }

        if (this == IZBA_314) {
            return cil == CHODBA;
        }

        if (this == VRATNICE) {
            return cil == CHODBA || cil == SKOLA;
        }

        if (this == SKOLA) {
            return cil == VRATNICE;
        }

        return false;
    }
}
