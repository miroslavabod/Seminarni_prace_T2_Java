/**
 * Postavy, se kterými hráč mluví: Adam v pokoji 314 a vrátná na vrátnici.
 * Co postava řekne, se řídí stavem hry (nic si o něm neukládá sama).
 */
public enum NPC {
   ADAM("Adam", Lokace.POKOJ_314) {
       @Override
       public String mluv(HerniPlan plan) {
           return plan.adamDostalEnergetak() ? Texty.ADAM_PO_VYMENE : Texty.ADAM_PRED_VYMENOU;
       }

       @Override
       public String dej(HerniPlan plan, Predmet predmet) {
           // jediná výměna ve hře: energeťák za kolejní kartu
           if (predmet == Predmet.ENERGETAK && !plan.adamDostalEnergetak()) {
               plan.poloz(Predmet.ENERGETAK);
               plan.vezmi(Predmet.KOLEJNI_KARTA);
               plan.setStav(StavHry.MA_KARTU);
               return Texty.ADAM_VYMENA;
           }
           return Texty.NECHCI;
       }
   },
   VRATNA("Vrátná", Lokace.VRATNICE) {
       @Override
       public String mluv(HerniPlan plan) {
           return plan.getInventar().contains(Predmet.KOLEJNI_KARTA)
                   ? Texty.VRATNA_S_KARTOU
                   : Texty.VRATNA_BEZ_KARTY;
       }
   };


   private final String jmeno;     // jméno pro hráče
   private final Lokace lokace;    // kde postava stojí


   // konstruktor enumu: volá se jednou pro každou konstantu výše
   NPC(String jmeno, Lokace lokace) {
       this.jmeno = jmeno;
       this.lokace = lokace;
   }


   /** Co postava řekne, když s ní hráč mluví. */
   public abstract String mluv(HerniPlan plan);


   /** Co se stane, když jí hráč něco dá. Ve výchozím stavu postava nic nechce. */
   public String dej(HerniPlan plan, Predmet predmet) {
       return Texty.NECHCI;
   }


   /** Vrátí jméno postavy. */
   public String getJmeno() {
       return jmeno;
   }


   /** Vrátí lokaci, ve které postava stojí. */
   public Lokace getLokace() {
       return lokace;
   }


   /** Najde postavu podle textu od hráče (bez diakritiky a velkých písmen), jinak vrátí null. */
   public static NPC najdi(String text) {
       String hledany = Text.normalizuj(text);
       for (NPC n : values()) {
           if (Text.normalizuj(n.jmeno).equals(hledany)) {
               return n;
           }
       }
       return null;
   }
}
