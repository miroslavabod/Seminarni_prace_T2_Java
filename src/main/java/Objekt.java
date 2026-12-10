/**
 * Pevné věci ve hře, které se nedají vzít: dveře z pokoje na chodbu a turniket
 * na vrátnici. Každý stojí v jedné lokaci a otevírá se jedním předmětem.
 */
public enum Objekt {
   DVERE("Dveře", "Zamčené dveře na chodbu.", Lokace.POKOJ_315, Predmet.KLIC),
   TURNIKET("Turniket", "Turniket u východu, potřebuje kolejní kartu.", Lokace.VRATNICE, Predmet.KOLEJNI_KARTA);


   private final String nazev;         // název pro hráče
   private final String popis;         // popis, když je objekt zavřený
   private final Lokace pristupneZ;    // kde objekt stojí
   private final Predmet klic;         // čím se otevírá


   // konstruktor enumu: volá se jednou pro každou konstantu výše
   Objekt(String nazev, String popis, Lokace pristupneZ, Predmet klic) {
       this.nazev = nazev;
       this.popis = popis;
       this.pristupneZ = pristupneZ;
       this.klic = klic;
   }


   /** Vrátí název objektu. */
   public String getNazev() {
       return nazev;
   }


   /** Vrátí lokaci, ve které objekt stojí. */
   public Lokace getPristupneZ() {
       return pristupneZ;
   }


   /** Vrátí popis podle stavu hry (odemčené dveře mají jiný popis než zamčené). */
   public String getPopis(HerniPlan plan) {
       if (this == DVERE && plan.dvereOdemcene()) {
           return "Odemčené dveře na chodbu.";
       }
       return popis;
   }


   /**
    * Použije předmět na objekt a vrátí text k vypsání. Klíč odemkne dveře
    * (stav hry přejde na ODEMKNUTE_DVERE, takže se to uloží i načte). Kolejní karta
    * na turniketu provede průchod ven, o výhře rozhoduje PrubehHry.
    */
   public String pouzijPredmet(HerniPlan plan, PrubehHry prubeh, Predmet predmet) {
       if (plan.getLokace() != pristupneZ) {
           return Texty.NIC_TU_NENI;
       }
       if (!plan.getInventar().contains(predmet)) {
           return Texty.NIC_U_SEBE;
       }
       if (predmet != klic) {
           return Texty.NEJDE;
       }
       if (this == DVERE) {
           if (plan.dvereOdemcene()) {
               return "Dveře už jsou odemčené.";
           }
           plan.setStav(StavHry.ODEMKNUTE_DVERE);
           return Texty.DVERE_ODEMCENY;
       }
       return prubeh.vstupVenku();
   }


   /**
    * Najde objekt podle textu od hráče (bez diakritiky a velkých písmen),
    * např. "dvere" nebo "Turniket". Když nic nesedí, vrátí null.
    */
   public static Objekt najdi(String text) {
       String hledany = Text.normalizuj(text);
       for (Objekt o : values()) {
           if (Text.normalizuj(o.nazev).equals(hledany)) {
               return o;
           }
       }
       return null;
   }
}
