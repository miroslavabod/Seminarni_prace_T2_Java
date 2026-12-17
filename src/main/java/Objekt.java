public enum Objekt {
    DVERE("Dveře", "Zamčené dveře na chodbu.", Lokace.CHODBA, Lokace.POKOJ_315, Predmet.KLIC),
    TURNIKET("Turniket", "Turniket u východu, potřebuje kolejní kartu.", Lokace.VENKU, Lokace.VRATNICE, Predmet.KOLEJNI_KARTA);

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
            System.out.println("Taková věc tu není.");
        } else if (!plan.getInventar().contains(predmet)) {
            System.out.println("Tento předmět nemáš v inventáři.");
        } else if (predmet != klic) {
            System.out.println("Tenhle předmět nelze použít na tento objekt.");
        } else {
            odemyka.setZamceno(false);
            if (this == DVERE) {
                plan.setStav(StavHry.ODEMKNUTE_DVERE);
            }
            System.out.println("Odemkl jsi: " + nazev.toLowerCase());
        }
    }

    public static Objekt zNazvu(String nazev, boolean vypisChybu) { //kontroluje jestli existuje predmet s timto nazvem
            try {
                // String hledany = Text.normalizuj(nazev);
//            hledany.replace(' ', '_').trim().replaceAll("\\s+", " ");
                return Objekt.valueOf(Text.normalizuj(nazev).toUpperCase());
            } catch (IllegalArgumentException e) {
//            System.out.println("Tomu nerozumim. Napis pomoc");
                if(vypisChybu) System.out.println("Takový objekt neznám.");
            }
            return null;

    }

    public static Objekt zNazvu(String nazev) {
        return zNazvu(nazev, true);
    }

    public String getPopis() {
        // popis dveri se meni podle toho, jestli uz jsou odemcene
        if (this == DVERE && !odemyka.isZamceno()) {
            return "Odemčené dveře na chodbu.";
        }
        return popis;
    }

    public Lokace getPristupneZ() {
        return pristupneZ;
    }
}
