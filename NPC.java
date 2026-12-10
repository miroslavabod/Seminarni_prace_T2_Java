public enum NPC {
    ADAM("Adam", Lokace.POKOJ_315) {
        @Override
        public void mluv(HerniPlan plan) {
            if (dostalPredmet) {
                System.out.println("Dik, hodne stesti na zkousce!");
            } else {
                System.out.println("Kartu mam, ale bez energetaku nevstanu. Prines mi ho.");
            }
        }

        @Override
        public void dej(HerniPlan plan, Predmet predmet) {
            if (predmet == Predmet.ENERGETAK) {
                plan.getInventar().remove(predmet);
                plan.getInventar().add(Predmet.KOLEJNI_KARTA);
                dostalPredmet = true;
            } else {
                System.out.println("Tohle nechci");
            }
        }
    },//Map.of(Predmet.ENERGETAK, true), new String[]{"Kartu mam, ale bez energetaku nevstanem. Prines mi ho.", "Vdaka, vela stastia na skuške!"}),
    VRATNICKA ("Vrátnička", Lokace.VRATNICE) {
        @Override
        public void mluv(HerniPlan plan) {
            if (plan.getInventar().contains(Predmet.KOLEJNI_KARTA)){
                System.out.println("Tak sup, at to stihnes.");
            } else {
                System.out.println("Bez kolejni karty te ven nepustim.");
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
            return NPC.valueOf(nazev.toUpperCase());
        } catch (IllegalArgumentException e) {
            System.out.println("Takovy clovek tu neni.");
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
}

