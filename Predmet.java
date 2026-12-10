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
        try {
            return Predmet.valueOf(nazev.toUpperCase());
        } catch (IllegalArgumentException e) {
            if(vypisChybu) System.out.println("Takovy predmet neznam.");
        }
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
