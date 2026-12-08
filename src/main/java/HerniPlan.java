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
    * Vrátí předměty z inventáře, jejichž NÁZEV PRO HRÁČE začíná zadaným textem
    * (stream + filtrace). Porovnává se text bez diakritiky a bez ohledu na velikost
    * písmen, takže "k" najde klíč i kolejní kartu a "energeťák" i "energetak" najde
    * energeťáka. Název konstanty (ENERGETAK) se nepoužívá, hráč ho nezná.
    */
   public List<Predmet> inventarZacinajiciNa(String zacatek) {
       String hledany = Text.normalizuj(zacatek);
       return inventar.stream()
               .filter(p -> Text.normalizuj(p.getNazev()).startsWith(hledany))
               .toList();
   }


   /** Vypíše názvy předmětů z {@link #inventarZacinajiciNa(String)}, např. "klíč". */
   public void vypisInventar(String zacatek) {
       inventarZacinajiciNa(zacatek)
               .forEach(p -> System.out.println(p.getNazev().toLowerCase()));
   }


   // jednoduché gettery a settery
   public Lokace getLokace() { return lokace; }
   public void setLokace(Lokace l) { lokace = l; }
   public StavHry getStav() { return stav; }
   public void setStav(StavHry s) { stav = s; }
   public List<Predmet> getInventar() { return inventar; }
}
