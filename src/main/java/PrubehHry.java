import java.util.Locale;

/**
 * Průběh hry: začátek (úvod a popis startovní lokality), výhra při vstupu ven
 * s kolejní kartou a okamžité ukončení příkazem konec. Herní smyčka a příkazy
 * volají tyto metody, samotné rozhodování o výhře a konci je tady na jednom místě.
 */
public class PrubehHry {

   private final HerniPlan plan;
   private boolean konec = false;


   public PrubehHry(HerniPlan plan) {
       this.plan = plan;
   }


   /** Úvodní text hry a popis startovní lokality (název velkými písmeny a popis). */
   public String uvod() {
       return Texty.NAZEV_HRY + "\n" + Texty.UVOD + "\n\n" + popisLokace(plan.getLokace());
   }


   /** Název lokace velkými písmeny a její popis, např. "POKOJ 315" a řádek s popisem. */
   public static String popisLokace(Lokace lokace) {
       return lokace.getNazev().toUpperCase(Locale.ROOT) + "\n" + lokace.getPopis();
   }


   /**
    * Pokus o vstup do lokality Venku (přes turniket na vrátnici). Bez kolejní karty
    * v inventáři turniket nepustí a hráč zůstane, kde je. S kartou se hráč přesune ven,
    * hra přejde do stavu HOTOVO, skončí a vypíše se výherní text. Vrací text k vypsání.
    */
   public String vstupVenku() {
       if (!plan.getInventar().contains(Predmet.KOLEJNI_KARTA)) {
           return Texty.TURNIKET_NEPUSTI;
       }
       plan.setLokace(Lokace.VENKU);
       plan.setStav(StavHry.HOTOVO);
       konec = true;
       return Texty.VSTUP_TURNIKETEM + "\n" + Lokace.VENKU.getPopis();
   }


   /** Příkaz konec: hra skončí okamžitě a nic se neukládá. Vrací text k vypsání. */
   public String ukonci() {
       konec = true;
       return Texty.KONEC;
   }


   /** Vrátí true, když hra skončila (výhra nebo příkaz konec) a nemá se číst další vstup. */
   public boolean jeKonec() {
       return konec;
   }


   /** Vrátí true, když hráč vyhrál (stav HOTOVO), nejen když hru ukončil příkazem konec. */
   public boolean jeVyhra() {
       return plan.getStav() == StavHry.HOTOVO;
   }
}
