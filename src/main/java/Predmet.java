/** Předměty (a věci ve světě) s názvem a popisem. */
public enum Predmet {
   KLIC("Klíč", "Malý klíč od dveří pokoje."),
   ENERGETAK("Energeťák", "Plechovka energetického nápoje."),
   KOLEJNI_KARTA("Kolejní karta", "Karta, kterou se otevírá turniket."),
   DVERE("Dveře", "Zamčené dveře na chodbu."),
   TURNIKET("Turniket", "Turniket u východu, potřebuje kolejní kartu.");


   private final String nazev;
   private final String popis;


   Predmet(String nazev, String popis) {
       this.nazev = nazev;
       this.popis = popis;
   }


   public String getNazev() {
       return nazev;
   }


   public String getPopis() {
       return popis;
   }
}
