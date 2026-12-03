/** Místa ve hře: textový název a popis. */
public enum Lokace {
   POKOJ_315("Pokoj 315", "Tvůj pokoj. Neustlaná postel, stůl a dveře na chodbu."),
   KOUPELNA("Koupelna", "Malá koupelna se sprchou a zrcadlem."),
   CHODBA("Chodba", "Chodba ve 3. patře. Na konci jsou schody dolů k vrátnici."),
   IZBA_314("Pokoj 314", "Zatmavený pokoj, na stole krabice od pizzy."),
   VRATNICE("Vrátnice", "Hala v přízemí. Za okénkem sedí vrátná, u východu je turniket."),
   VNEJSEK("Venku", "Jsi venku a zkoušku stihneš. VÝHRA!");


   private final String nazev;
   private final String popis;


   Lokace(String nazev, String popis) {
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
