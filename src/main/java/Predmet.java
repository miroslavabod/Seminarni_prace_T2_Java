/**
 * Předměty a věci ve hře (klíč, energeťák, karta, dveře, turniket).
 * Každý má název a popis; do inventáře se ukládá jen jeho konstanta.
 */
public enum Predmet {
   KLIC("Klíč", "Malý klíč od dveří pokoje."),
   ENERGETAK("Energeťák", "Plechovka energetického nápoje."),
   KOLEJNI_KARTA("Kolejní karta", "Karta, kterou se otevírá turniket."),
   DVERE("Dveře", "Zamčené dveře na chodbu."),
   TURNIKET("Turniket", "Turniket u východu, potřebuje kolejní kartu.");


   private final String nazev;   // název pro hráče
   private final String popis;   // k čemu věc slouží


   // konstruktor enumu: volá se jednou pro každou konstantu výše
   Predmet(String nazev, String popis) {
       this.nazev = nazev;
       this.popis = popis;
   }


   /** Vrátí název předmětu. */
   public String getNazev() {
       return nazev;
   }


   /** Vrátí popis předmětu. */
   public String getPopis() {
       return popis;
   }
}
