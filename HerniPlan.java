import java.util.*;


public class HerniPlan {
   private Lokace lokace = Lokace.POKOJ_315;
   private StavHry stav = StavHry.ZACATEK;
   private final List<Predmet> inventar = new ArrayList<>();
//   private final List<Objekt> objekt = new ArrayList<>();


   public void vezmi(Predmet p) {
       if (!lokace.getPredmety().contains(p))
           System.out.println("Nic takoveho tu neni.");
       else if (inventar.contains(p))
           System.out.println("Predmet mas jiz v inventari!");
       else
           inventar.add(p);
           System.out.println("Vzal jsi " + p.getNazev());
   }


   public boolean poloz(Predmet p) {
       if (inventar.contains(p)) {
           inventar.remove(p);
           lokace.getPredmety().add(p);
           return true;
       }
       return false;
   }



   public Lokace getLokace() { return lokace; }
   public void setLokace(Lokace l) { lokace = l; }
   public StavHry getStav() { return stav; }
   public void setStav(StavHry s) { stav = s; }
   public List<Predmet> getInventar() { return inventar; }
}
