import java.util.*;


/** Aktuální stav světa: kde hráč je, jak daleko je ve hře a co nese. */
public class HerniPlan {
   private Lokace lokace = Lokace.POKOJ_315;
   private StavHry stav = StavHry.ZACATEK;
   private final List<Predmet> inventar = new ArrayList<>();


   /** Přidá předmět do inventáře. */
   public void vezmi(Predmet p) { inventar.add(p); }


   // iterátor: bezpečné odebrání předmětu při procházení; vrací false, když ho hráč nemá
   public boolean poloz(Predmet p) {
       Iterator<Predmet> it = inventar.iterator();
       while (it.hasNext()) {
           if (it.next() == p) {
               it.remove();
               return true;
           }
       }
       return false;
   }


   // stream + filtrace: vypíše jen předměty, které začínají na dané písmeno
   public void vypisInventar(String zacatek) {
       inventar.stream()
               .filter(p -> p.name().startsWith(zacatek))
               .forEach(System.out::println);
   }


   public Lokace getLokace() { return lokace; }
   public void setLokace(Lokace l) { lokace = l; }
   public StavHry getStav() { return stav; }
   public void setStav(StavHry s) { stav = s; }
   public List<Predmet> getInventar() { return inventar; }
}
