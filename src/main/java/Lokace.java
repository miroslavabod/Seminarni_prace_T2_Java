/**
 * Všechna místa ve hře. Každá konstanta nese název a popis,
 * který se hráči vypíše, když do místa vstoupí.
 */
public enum Lokace {
   POKOJ_315("Pokoj 315", "Tvůj pokoj. Neustlaná postel, stůl a dveře na chodbu."),
   KOUPELNA("Koupelna", "Malá koupelna se sprchou a zrcadlem."),
   CHODBA("Chodba", "Chodba ve 3. patře. Na konci jsou schody dolů k vrátnici."),
   IZBA_314("Pokoj 314", "Zatmavený pokoj, na stole krabice od pizzy."),
   VRATNICE("Vrátnice", "Hala v přízemí. Za okénkem sedí vrátná, u východu je turniket."),
   VNEJSEK("Venku", "Jsi venku a zkoušku stihneš. VÝHRA!");


   private final String nazev;   // krátký název místa

   private final String popis;   // delší popis místa


   // konstruktor enumu: volá se jednou pro každou konstantu výše
   Lokace(String nazev, String popis) {
       this.nazev = nazev;
       this.popis = popis;
   }


   /** Vrátí název místa. */
   public String getNazev() {
       return nazev;
   }


   /** Vrátí popis místa. */
   public String getPopis() {
       return popis;
   }
}
