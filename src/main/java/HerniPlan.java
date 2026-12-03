import java.util.*;


/** Aktuální stav světa: kde hráč je, jak daleko je ve hře a co nese. */
public class HerniPlan {
   // kde hráč právě je
   private Lokace lokace = Lokace.POKOJ_315;
   // jak daleko je ve hře
   private StavHry stav = StavHry.ZACATEK;
   // co hráč nese
   private final List<Predmet> inventar = new ArrayList<>();


   /** Přidá předmět do inventáře. */
   public void vezmi(Predmet p) { inventar.add(p); }


   /**
    * Odebere předmět z inventáře. Používá iterátor, protože ten umí bezpečně
    * mazat při procházení seznamu. Vrací true, když se předmět odebral,
    * a false, když ho hráč vůbec neměl.
    */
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


   /**
    * Vypíše jen předměty, jejichž název konstanty začíná zadaným textem
    * (stream + filtrace), např. "K" vypíše KLIC a KOLEJNI_KARTA.
    */
   public void vypisInventar(String zacatek) {
       inventar.stream()
               .filter(p -> p.name().startsWith(zacatek))
               .forEach(System.out::println);
   }


   // jednoduché gettery a settery
   public Lokace getLokace() { return lokace; }
   public void setLokace(Lokace l) { lokace = l; }
   public StavHry getStav() { return stav; }
   public void setStav(StavHry s) { stav = s; }
   public List<Predmet> getInventar() { return inventar; }
}
