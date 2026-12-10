
import java.util.ArrayList;
import java.util.List;

public enum Lokace {

    // predmety jsou v ArrayList, aby se daly sbirat a pokladat
    // CHODBA je zamcena, dokud se klicem neodemknou dvere
    POKOJ_315("Pokoj 315", "Tvůj pokoj. Neustlaná postel, stůl a dveře na chodbu.", new ArrayList<>(List.of(Predmet.ENERGETAK)), false),
    KOUPELNA("Koupelna", "Malá koupelna se sprchou a zrcadlem.", new ArrayList<>(List.of(Predmet.KLIC)), false),
    CHODBA("Chodba", "Chodba ve 3. patře. Na konci jsou schody dolů k vrátnici.", new ArrayList<>(), true),
    IZBA_314("Pokoj 314", "Zatmavený pokoj, na stole krabice od pizzy."),
    VRATNICE("Vrátnice", "Hala v přízemí. Za okénkem sedí vrátná, u východu je turniket."),
    // VNEJSEK je zamcen, dokud hrac nema kolejni kartu (turniket)
    VNEJSEK("Venku", "Jdeš do školy.", new ArrayList<>(), true),
    SKOLA ("Škola", "Vešel jsi do školy, jdi do třídy."),
    UCEBNA ("Učebna", "Přišel jsi do učebny, teď tě čeká zkouška.");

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
        this(nazev, popis, new ArrayList<>(), false);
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
        String hledany = Text.normalizuj(nazev);
        for (Lokace l : values()) {
            // funguje nazev, jak ho vidi hrac (Pokoj 315, Venku), i nazev konstanty (pokoj_315)
            if (hledany.equals(Text.normalizuj(l.getNazev())) || hledany.equals(Text.normalizuj(l.name()))) {
                return l;
            }
        }
        System.out.println("Takovou místnost neznám.");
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
            return cil == CHODBA || cil == VNEJSEK;
        }

        if (this == VNEJSEK) {
            return cil == VRATNICE || cil == SKOLA;
        }

        if (this == SKOLA) {
            return cil == VNEJSEK || cil == UCEBNA;
        }

        if (this == UCEBNA) {
            return cil == SKOLA;
        }

        return false;
    }
}
