import java.util.List;


/**
 * Všechna místa ve hře. Každá konstanta nese název, popis, který se hráči vypíše
 * při vstupu, a zkratku, kterou hráč píše za příkaz chod (a která se vypisuje mezi východy).
 */
public enum Lokace {
   POKOJ_315("Pokoj 315", "Tvůj pokoj. Neustlaná postel, stůl a dveře na chodbu.", "pokoj"),
   KOUPELNA("Koupelna", "Malá koupelna se sprchou a zrcadlem.", "koupelna"),
   CHODBA("Chodba", "Chodba ve 3. patře. Na konci jsou schody dolů k vrátnici.", "chodba"),
   POKOJ_314("Pokoj 314", "Zatemněný pokoj, na stole krabice od pizzy.", "314"),
   VRATNICE("Vrátnice", "Hala v přízemí. Za okénkem sedí vrátná, u východu je turniket.", "vrátnice"),
   VENKU("Venku", "Jsi venku a zkoušku stihneš. VÝHRA!", "ven");


   private final String nazev;     // krátký název místa
   private final String popis;     // delší popis místa
   private final String zkratka;   // jak se místo píše v příkazu chod


   // konstruktor enumu: volá se jednou pro každou konstantu výše
   Lokace(String nazev, String popis, String zkratka) {
       this.nazev = nazev;
       this.popis = popis;
       this.zkratka = zkratka;
   }


   /** Vrátí název místa. */
   public String getNazev() {
       return nazev;
   }


   /** Vrátí popis místa. */
   public String getPopis() {
       return popis;
   }


   /** Vrátí zkratku místa (to, co se vypisuje mezi východy). */
   public String getZkratka() {
       return zkratka;
   }


   /** Vrátí lokace, do kterých se z tohoto místa dá jít (zamčené dveře a turniket se řeší ve hře). */
   public List<Lokace> sousedi() {
       return switch (this) {
           case POKOJ_315 -> List.of(KOUPELNA, CHODBA);
           case KOUPELNA -> List.of(POKOJ_315);
           case CHODBA -> List.of(POKOJ_315, POKOJ_314, VRATNICE);
           case POKOJ_314 -> List.of(CHODBA);
           case VRATNICE -> List.of(CHODBA, VENKU);
           case VENKU -> List.of(VRATNICE);
       };
   }


   /** Vrátí true, když z tohoto místa vede cesta do lokace {@code cil}. */
   public boolean jeSousedni(Lokace cil) {
       return sousedi().contains(cil);
   }


   /**
    * Najde lokaci podle textu od hráče (zkratka nebo název, bez diakritiky
    * a velkých písmen), např. "chodba", "314", "ven". Když nic nesedí, vrátí null.
    */
   public static Lokace najdi(String text) {
       String hledany = Text.normalizuj(text);
       for (Lokace l : values()) {
           if (Text.normalizuj(l.zkratka).equals(hledany) || Text.normalizuj(l.nazev).equals(hledany)) {
               return l;
           }
       }
       return null;
   }
}
