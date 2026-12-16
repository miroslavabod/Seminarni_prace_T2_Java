import java.util.*;


public class HerniPlan {
   private Lokace lokace = Lokace.POKOJ_315;
   private StavHry stav = StavHry.ZACATEK;
   private final List<Predmet> inventar = new ArrayList<>();
   private final Zkouska zkouska = new Zkouska();
//   private final List<Objekt> objekt = new ArrayList<>();


   // predmet se presune z lokace do inventare
   public void vezmi(Predmet p) {
       if (!lokace.getPredmety().contains(p)) {
           System.out.println("Nic takového tu není.");
       } else {
           lokace.getPredmety().remove(p);
           inventar.add(p);
           if (p == Predmet.KLIC && stav == StavHry.ZACATEK) {
               stav = StavHry.MA_KLIC;
           }
           System.out.println("Vzal jsi " + p.getNazev());
       }
   }


   // vypise nazev, popis, predmety, postavy a vychody aktualni lokace
   public void vypisLokaci() {
       System.out.println(lokace.getNazev());
       System.out.println(lokace.getPopis());

       if (!lokace.getPredmety().isEmpty()) {
           System.out.print("Předměty:");
           for (Predmet p : lokace.getPredmety()) {
               System.out.print(" " + p.getNazev());
           }
           System.out.println();
       }

       String postavy = "";
       for (NPC n : NPC.values()) {
           if (n.getLokace() == lokace) {
               postavy += " " + n.getJmeno();
           }
       }
       if (!postavy.isEmpty()) {
           System.out.println("Postavy:" + postavy);
       }

       String vychody = "";
       for (Lokace l : Lokace.values()) {
           if (lokace.jeSousedni(l)) {
               vychody += " " + l.getNazev();
           }
       }
       System.out.println("Východy:" + vychody);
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
   public Zkouska getZkouska() { return zkouska; }
}
