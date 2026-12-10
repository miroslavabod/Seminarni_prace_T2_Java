import java.util.Collections;
import java.util.List;
import java.util.Set;

public enum Lokace {
   POKOJ_315("Pokoj 315", "Tvůj pokoj. Neustlaná postel, stůl a dveře na chodbu.", Collections.emptySet()),
   KOUPELNA("Koupelna", "Malá koupelna se sprchou a zrcadlem.", Collections.emptySet()),
   CHODBA("Chodba", "Chodba ve 3. patře. Na konci jsou schody dolů k vrátnici.", Collections.emptySet()),
   IZBA_314("Pokoj 314", "Zatmavený pokoj, na stole krabice od pizzy.", Collections.emptySet()),
   VRATNICE("Vrátnice", "Hala v přízemí. Za okénkem sedí vrátná, u východu je turniket.", Collections.emptySet()),
   VNEJSEK("Venku", "Jsi venku a zkoušku stihneš. VÝHRA!", Collections.emptySet());


   private final String nazev;
   private final String popis;
   private final List<Predmet> predmety;
   private final Set<Lokace> sousedi; //TODO
   private boolean zamceno;

   Lokace(String nazev, String popis, List<Predmet> predmety, Set<Lokace> sousedi, boolean zamceno) {
       this.nazev = nazev;
       this.popis = popis;
       this.predmety = predmety;
       this.sousedi = sousedi;
       this.zamceno = zamceno;
   }
    Lokace(String nazev, String popis, Set<Lokace> sousedi) {
       this(nazev, popis, List.of(), sousedi, false);
    }

   public String getNazev() {
       return nazev;
   }


   public String getPopis() {
       return popis;
   }

    public List<Predmet> getPredmety() {
        return predmety;
    }

    public static Lokace zNazvu(String nazev) {
        try {
            return Lokace.valueOf(nazev.toUpperCase());
        } catch (IllegalArgumentException e) {
            System.out.println("Takovou mistnost neznam.");
        }
        return null;
    }

    public boolean isZamceno() {
        return zamceno;
    }

    public void setZamceno(boolean zamceno) {
        this.zamceno = zamceno;
    }

    public Set<Lokace> getSousedi() {
        return sousedi;
    }
}
