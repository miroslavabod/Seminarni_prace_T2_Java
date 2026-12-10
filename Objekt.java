public enum Objekt {
    //TODO: Zmenit popis na zaklade odemknuti
    DVERE("Dveře", "Zamčené dveře na chodbu.", Lokace.CHODBA, Lokace.POKOJ_315, Predmet.KLIC),
    TURNIKET("Turniket", "Turniket u východu, potřebuje kolejní kartu.", Lokace.VNEJSEK, Lokace.VRATNICE, Predmet.KOLEJNI_KARTA);

    private final String nazev;
    private final String popis;
    private final Lokace odemyka;
    private final Lokace pristupneZ;
    private final Predmet klic;

    Objekt(String nazev, String popis, Lokace odemyka, Lokace pristupneZ, Predmet klic) {
        this.nazev = nazev;
        this.popis = popis;
        this.odemyka = odemyka;
        this.pristupneZ = pristupneZ;
        this.klic = klic;
    }

    public void pouzijPredmet(HerniPlan plan, Predmet predmet) {
        if (plan.getLokace() != pristupneZ) {
            System.out.println("Takova vec tu neni");
        } else if (!plan.getInventar().contains(predmet)) {
            System.out.println("Tento predmet nemas v inventari");
        } else if (predmet != klic) {
            System.out.println("Tenhle predmet nelze pouzit na tento objekt");
        } else odemyka.setZamceno(false);
    }

    public static Objekt zNazvu(String nazev, boolean vypisChybu) { //kontroluje jestli existuje predmet s timto nazvem
        try {
            return Objekt.valueOf(nazev.toUpperCase());
        } catch (IllegalArgumentException e) {
            if (vypisChybu) System.out.println("Takovy objekt neznam.");
        }
        return null;
    }

    public static Objekt zNazvu(String nazev) {
        return zNazvu(nazev, true);
    }

    public String getPopis() {
        return popis;
    }

    public Lokace getPristupneZ() {
        return pristupneZ;
    }
}
