/**
 * Přenosné předměty ve hře (klíč, energeťák, kolejní karta). Každý má název a popis;
 * do inventáře a do lokací se ukládá jen jeho konstanta. Pevné věci, které se
 * nedají vzít (dveře, turniket), jsou ve třídě Objekt.
 */
public enum Predmet {
   KLIC("Klíč", "Malý klíč od dveří pokoje."),
   ENERGETAK("Energeťák", "Plechovka energetického nápoje."),
   KOLEJNI_KARTA("Kolejní karta", "Karta, kterou se otevírá turniket.");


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


   /**
    * Najde předmět podle textu od hráče (bez ohledu na velikost písmen a diakritiku),
    * např. "energetak" i "Energeťák". Porovnává se název pro hráče, ne název konstanty.
    * Když nic nesedí, vrátí null.
    */
   public static Predmet najdi(String text) {
       String hledany = Text.normalizuj(text);
       for (Predmet p : values()) {
           if (Text.normalizuj(p.nazev).equals(hledany)) {
               return p;
           }
       }
       return null;
   }
}
