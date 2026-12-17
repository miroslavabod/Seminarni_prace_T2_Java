public enum NPC {
    ADAM("Adam", Lokace.POKOJ_314) {
        @Override
        public void mluv(HerniPlan plan) {
            if (dostalPredmet) {
                System.out.println("Díky, hodně štěstí u zkoušky!");
            } else {
                System.out.println("Kartu mám, ale bez energeťáku nevstanu. Přines mi ho.");
            }
        }

        @Override
        public void dej(HerniPlan plan, Predmet predmet) {
            if (predmet == Predmet.ENERGETAK) {
                plan.getInventar().remove(predmet);
                plan.getInventar().add(Predmet.KOLEJNI_KARTA);
                dostalPredmet = true;
                plan.setStav(StavHry.MA_KARTU);
                System.out.println("Adam si vzal energeťák. Dostal jsi kolejní kartu.");
            } else {
                System.out.println("Tohle nechci.");
            }
        }
    },//Map.of(Predmet.ENERGETAK, true), new String[]{"Kartu mam, ale bez energetaku nevstanem. Prines mi ho.", "Vdaka, vela stastia na skuške!"}),
    VRATNICKA ("Vrátnička", Lokace.VRATNICE) {
        @Override
        public void mluv(HerniPlan plan) {
            if (plan.getInventar().contains(Predmet.KOLEJNI_KARTA)){
                System.out.println("Tak šup, ať to stihneš.");
            } else {
                System.out.println("Bez kolejní karty tě ven nepustím.");
            }
        }
    }; //Map.of(Predmet.KOLEJNI_KARTA, false), new String[]{"Bez kolejni karty ta von nepustim.", "Tak sup, nech to stihnes."});

    private final String jmeno;
    private final Lokace lokace;
    protected boolean dostalPredmet; //protected - pristupne objektum z tridy a vsem dedicim tridam
//    private Map<Predmet, Boolean> chtenyPredmet;
//    private String[] hlasky;

    NPC(String jmeno, Lokace lokace) {//, Map<Predmet, Boolean> chtenyPredmet, String[] hlasky) {
        this.jmeno = jmeno;
        this.lokace = lokace;
        this.dostalPredmet = false;
//        this.chtenyPredmet = chtenyPredmet;
//        this.hlasky = hlasky;
    }

    public static NPC zNazvu(String nazev) { //kontroluje jestli existuje predmet s timto nazvem
        try {
            // String hledany = Text.normalizuj(nazev);
//            hledany.replace(' ', '_').trim().replaceAll("\\s+", " ");
            return NPC.valueOf(Text.normalizuj(nazev).toUpperCase());
        } catch (IllegalArgumentException e) {
//            System.out.println("Tomu nerozumim. Napis pomoc");
            System.out.println("Takovou osobu neznám.");
        }
        return null;
    }

    public void dej(HerniPlan plan, Predmet predmet) {
        System.out.println("Tohle nechci.");
    }

    public abstract void mluv(HerniPlan plan);

    public Lokace getLokace() {
        return lokace;
    }

    public String getJmeno() {
        return jmeno;
    }

    // pro ukladani a nacitani hry: jestli postava uz dostala predmet
    public boolean isDostalPredmet() {
        return dostalPredmet;
    }

    public void setDostalPredmet(boolean dostalPredmet) {
        this.dostalPredmet = dostalPredmet;
    }
}

