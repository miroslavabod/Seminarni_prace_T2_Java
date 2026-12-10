public enum Predmet {
   KLIC("Klíč", "Malý klíč od dveří pokoje."),
   ENERGETAK("Energeťák", "Plechovka energetického nápoje."),
   KOLEJNI_KARTA("Kolejní karta", "Karta, kterou se otevírá turniket.");



   private final String nazev;
   private final String popis;


   Predmet(String nazev, String popis) {
       this.nazev = nazev;
       this.popis = popis;
   }

    public static Predmet zNazvu(String nazev, boolean vypisChybu) { //kontroluje jestli existuje predmet s timto nazvem
        String hledany = Text.normalizuj(nazev);
        for (Predmet p : values()) {
            // funguje nazev, jak ho vidi hrac (Energeťák), i nazev bez diakritiky (energetak)
            if (hledany.equals(Text.normalizuj(p.getNazev())) || hledany.equals(Text.normalizuj(p.name()))) {
                return p;
            }
        }
        if(vypisChybu) System.out.println("Takový předmět neznám.");
        return null;
    }

    public static Predmet zNazvu(String nazev) {
       return zNazvu(nazev, true);
    }


   public String getNazev() {
       return nazev;
   }


   public String getPopis() {
       return popis;
   }
}
