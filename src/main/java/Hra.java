import java.text.Normalizer;
import java.util.Locale;

/**
 * Řídí průběh hry. Dostane text příkazu od hráče, upraví herní plán
 * (poloha, stav, inventář) a vrátí text k vypsání. Neví nic o konzoli,
 * takže se dá snadno testovat.
 *
 * Hra jde po krocích (stav hry):
 *   ZACATEK -> MA_KLIC -> ODEMKNUTE_DVERE -> MA_KARTU -> HOTOVO
 * a každý další krok se odemkne až splněním předchozího.
 */
public class Hra {

    /** Soubor, do kterého se hra ukládá (v aktuální složce). */
    public static final String SOUBOR = "hra.txt";

    // Všechny hlášky hry na jednom místě, ať jsou jednotné.
    public static final String UVOD =
            "Je ráno, za chvíli ti začíná zkouška a ty jsi pořád na koleji. Musíš utéct ven!";
    public static final String NAPOVEDA =
            "Příkazy: jdi <místo>, vezmi <předmět>, odemkni dveře, mluv s adamem, inventář, "
                    + "ulož, nahraj, konec";
    public static final String VYHRA =
            "Prošel jsi turniketem a vyběhl ven. Zkoušku stihneš. Vyhrál jsi!";
    public static final String KONEC = "Hra byla ukončena bez uložení.";
    public static final String NEZNAMY_PRIKAZ = "Tomu nerozumím. " + NAPOVEDA;

    private final HerniPlan plan;      // aktuální stav světa (kde jsem, co mám)
    private boolean konec = false;     // true po výhře nebo příkazu konec

    public Hra(HerniPlan plan) {
        this.plan = plan;
    }

    public HerniPlan getPlan() { return plan; }

    public boolean isKonec() { return konec; }

    /** Úvodní text a popis startovní lokace. */
    public String uvod() {
        return UVOD + "\n" + popisLokace();
    }

    /** Název a popis lokace, ve které hráč právě stojí. */
    public String popisLokace() {
        Lokace l = plan.getLokace();
        return l.getNazev() + ": " + l.getPopis();
    }

    /**
     * Zpracuje jeden příkaz. Text se nejdřív normalizuje (malá písmena, bez diakritiky),
     * první slovo je příkaz a zbytek jeho argument ("jdi chodba" -> jdi + chodba).
     */
    public String zpracuj(String vstup) {
        if (konec) return KONEC;
        String radek = normalizuj(vstup);
        if (radek.isEmpty()) return NEZNAMY_PRIKAZ;
        String[] c = radek.split("\\s+", 2);
        String arg = c.length > 1 ? c[1] : "";
        switch (c[0]) {
            case "konec":
            case "koniec":
                konec = true;
                return KONEC;
            case "jdi":
                return jdi(arg);
            case "vezmi":
                return vezmi(arg);
            case "odemkni":
                return odemkni();
            case "mluv":
            case "vymen":
                return mluvSAdamem();
            case "inventar":
                return inventar();
            case "uloz":
                return uloz();
            case "nahraj":
                return nahraj();
            default:
                return NEZNAMY_PRIKAZ;
        }
    }

    /**
     * Přesun do sousední lokace. Hlídá dvě podmínky: zamčené dveře z pokoje 315
     * a turniket před východem (vyžaduje kolejní kartu). Vstup ven = výhra.
     */
    private String jdi(String cil) {
        Lokace kam = najdiLokaci(cil);
        if (kam == null) return "Kam? Takové místo neznám.";
        Lokace tady = plan.getLokace();
        if (!jeSousedni(tady, kam)) return "Odsud se tam nedostaneš.";

        if (tady == Lokace.POKOJ_315 && kam == Lokace.CHODBA
                && plan.getStav().ordinal() < StavHry.ODEMKNUTE_DVERE.ordinal()) {
            return "Dveře jsou zamčené. Potřebuješ klíč.";
        }
        if (kam == Lokace.VNEJSEK && !plan.getInventar().contains(Predmet.KOLEJNI_KARTA)) {
            return "Turniket se nechce otevřít. Potřebuješ kolejní kartu.";
        }
        plan.setLokace(kam);
        if (kam == Lokace.VNEJSEK) {
            plan.setStav(StavHry.HOTOVO);
            konec = true;
            return popisLokace() + "\n" + VYHRA;
        }
        return popisLokace();
    }

    /** Sebrání předmětu: klíč leží v pokoji 315, energetak v koupelně. */
    private String vezmi(String nazev) {
        Predmet p = najdiPredmet(nazev);
        Lokace tady = plan.getLokace();
        if (p == Predmet.KLIC && tady == Lokace.POKOJ_315 && !mam(p)) {
            plan.vezmi(p);
            if (plan.getStav() == StavHry.ZACATEK) plan.setStav(StavHry.MA_KLIC);
            return "Vzal jsi předmět: " + p.getNazev() + ".";
        }
        if (p == Predmet.ENERGETAK && tady == Lokace.KOUPELNA && !mam(p)
                && plan.getStav().ordinal() < StavHry.MA_KARTU.ordinal()) {
            plan.vezmi(p);
            return "Vzal jsi předmět: " + p.getNazev() + ".";
        }
        return "Tady nic takového není.";
    }

    /** Odemknutí dveří z pokoje 315 na chodbu; potřebuje klíč v inventáři. */
    private String odemkni() {
        if (plan.getLokace() != Lokace.POKOJ_315) return "Tady není co odemykat.";
        if (plan.getStav().ordinal() >= StavHry.ODEMKNUTE_DVERE.ordinal()) {
            return "Dveře už jsou odemčené.";
        }
        if (!mam(Predmet.KLIC)) return "Nemáš klíč.";
        plan.setStav(StavHry.ODEMKNUTE_DVERE);
        return "Odemkl jsi dveře na chodbu.";
    }

    /** Výměna s Adamem v pokoji 314: odevzdá energetak, dostane kolejní kartu. */
    private String mluvSAdamem() {
        if (plan.getLokace() != Lokace.POKOJ_314) return "Tady není s kým mluvit.";
        if (plan.getStav().ordinal() >= StavHry.MA_KARTU.ordinal()) {
            return "Adam už má energetak a spokojeně spí.";
        }
        if (!mam(Predmet.ENERGETAK)) {
            return "Adam zavrčí: \"Bez energeťáku mě nezajímáš.\"";
        }
        plan.poloz(Predmet.ENERGETAK);
        plan.vezmi(Predmet.KOLEJNI_KARTA);
        plan.setStav(StavHry.MA_KARTU);
        return "Vyměnil jsi energetak s Adamem za kolejní kartu.";
    }

    /** Vypíše názvy předmětů, které hráč nese. */
    private String inventar() {
        if (plan.getInventar().isEmpty()) return "Inventář je prázdný.";
        StringBuilder sb = new StringBuilder("Inventář:");
        for (Predmet p : plan.getInventar()) sb.append("\n- ").append(p.getNazev());
        return sb.toString();
    }

    /** Uloží hru do souboru; chybu převede na hlášku pro hráče. */
    private String uloz() {
        try {
            Ulozeni.uloz(plan, SOUBOR);
            return "Hra byla uložena.";
        } catch (UlozeniException e) {
            return e.getMessage();
        }
    }

    /** Načte hru ze souboru; při chybě zůstane rozehraná hra beze změny. */
    private String nahraj() {
        try {
            Ulozeni.nahraj(plan, SOUBOR);
            konec = plan.getStav() == StavHry.HOTOVO;   // uložená výhra = hra skončila
            return "Hra byla načtena.\n" + popisLokace();
        } catch (UlozeniException e) {
            return e.getMessage();
        }
    }

    /** Je předmět v inventáři? */
    private boolean mam(Predmet p) { return plan.getInventar().contains(p); }

    /** Dá se z lokace a jít přímo do lokace b? */
    private static boolean jeSousedni(Lokace a, Lokace b) {
        return vychody(a).contains(b);
    }

    /** Mapa světa: do kterých lokací vedou východy z dané lokace. */
    private static java.util.List<Lokace> vychody(Lokace l) {
        switch (l) {
            case POKOJ_315: return java.util.List.of(Lokace.KOUPELNA, Lokace.CHODBA);
            case KOUPELNA:  return java.util.List.of(Lokace.POKOJ_315);
            case CHODBA:    return java.util.List.of(Lokace.POKOJ_315, Lokace.POKOJ_314, Lokace.VRATNICE);
            case POKOJ_314: return java.util.List.of(Lokace.CHODBA);
            case VRATNICE:  return java.util.List.of(Lokace.CHODBA, Lokace.VNEJSEK);
            default:        return java.util.List.of();
        }
    }

    /** Hledá lokaci podle zadaného názvu (už normalizovaného); povoluje i "vonku", "315", "314". */
    private static Lokace najdiLokaci(String text) {
        for (Lokace l : Lokace.values()) {
            if (normalizuj(l.getNazev()).equals(text)) return l;
        }
        if (text.equals("vonku")) return Lokace.VNEJSEK;
        if (text.equals("315")) return Lokace.POKOJ_315;
        if (text.equals("314")) return Lokace.POKOJ_314;
        return null;
    }

    /** Hledá předmět podle názvu; vrací null, když takový neexistuje. */
    private static Predmet najdiPredmet(String text) {
        for (Predmet p : Predmet.values()) {
            if (normalizuj(p.getNazev()).equals(text)) return p;
        }
        return null;
    }

    /** Malá písmena, bez diakritiky a okrajových mezer. */
    static String normalizuj(String s) {
        if (s == null) return "";
        String n = Normalizer.normalize(s.trim().toLowerCase(Locale.ROOT), Normalizer.Form.NFD);
        return n.replaceAll("\\p{M}", "");
    }
}
