import java.util.*;


/** Aktuální stav světa: kde hráč je, jak daleko je ve hře, co nese a kde leží předměty. */
public class HerniPlan {
   // kde hráč právě je
   private Lokace lokace = Lokace.POKOJ_315;
   // jak daleko je ve hře
   private StavHry stav = StavHry.ZACATEK;
   // co hráč nese
   private final List<Predmet> inventar = new ArrayList<>();
   // co leží v které lokaci (jen přenosné předměty; dveře a turniket jsou pevné objekty ve třídě Objekt)
   private final Map<Lokace, List<Predmet>> predmetyVLokacich = new EnumMap<>(Lokace.class);


   public HerniPlan() {
       sestavVychoziSvet();
   }


   /** Rozmístí předměty a objekty tak, jak leží na začátku hry. */
   private void sestavVychoziSvet() {
       predmetyVLokacich.clear();
       for (Lokace l : Lokace.values()) {
           predmetyVLokacich.put(l, new ArrayList<>());
       }
       predmetyVLokacich.get(Lokace.POKOJ_315).add(Predmet.ENERGETAK);
       predmetyVLokacich.get(Lokace.KOUPELNA).add(Predmet.KLIC);
   }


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
    * (stream + filtrace). Porovnává se normalizovaný text, takže "k" i "K" najde
    * klíč a kolejní kartu a "energeťák" i "energetak" najde energeťáka.
    * Název konstanty (ENERGETAK) se nepoužívá, hráč ho nezná.
    */
   public List<Predmet> inventarZacinajiciNa(String zacatek) {
       String hledany = Text.normalizuj(zacatek);
       return inventar.stream()
               .filter(p -> Text.normalizuj(p.getNazev()).startsWith(hledany))
               .toList();
   }


   /** Vypíše názvy předmětů z {@link #inventarZacinajiciNa(String)}. */
   public void vypisInventar(String zacatek) {
       inventarZacinajiciNa(zacatek)
               .forEach(p -> System.out.println(p.getNazev().toLowerCase(Locale.ROOT)));
   }


   /** Vrátí kopii seznamu předmětů a objektů, které leží v dané lokaci. */
   public List<Predmet> predmetyV(Lokace l) {
       return List.copyOf(predmetyVLokacich.get(l));
   }


   /** Vrátí true, když daný předmět nebo objekt leží v dané lokaci. */
   public boolean jeVLokaci(Lokace l, Predmet p) {
       return predmetyVLokacich.get(l).contains(p);
   }


   /** Odebere předmět z lokace (hráč ho vzal). Vrátí false, když tam nebyl. */
   public boolean odeberZLokace(Lokace l, Predmet p) {
       return predmetyVLokacich.get(l).remove(p);
   }


   /** Položí předmět do lokace (hráč ho položil). */
   public void polozDoLokace(Lokace l, Predmet p) {
       predmetyVLokacich.get(l).add(p);
   }


   /**
    * Zkontroluje, jestli se hráč může z aktuální lokace dostat do lokace {@code cil}.
    * Vrátí null, když může. Jinak vrátí hlášku z Texty, proč ne: cíl nesousedí,
    * dveře z pokoje na chodbu jsou zamčené, nebo turniket na vrátnici nepustí bez karty.
    */
   public String proverPruchod(Lokace cil) {
       if (cil == null || !lokace.jeSousedni(cil)) {
           return Texty.NEDOSTANES_SE;
       }
       if (lokace == Lokace.POKOJ_315 && cil == Lokace.CHODBA && !dvereOdemcene()) {
           return Texty.DVERE_ZAMCENE;
       }
       if (lokace == Lokace.VRATNICE && cil == Lokace.VENKU && !inventar.contains(Predmet.KOLEJNI_KARTA)) {
           return Texty.TURNIKET_NEPUSTI;
       }
       return null;
   }


   /**
    * Sebere předmět z aktuální lokace do inventáře. Vrátí null, když se to povedlo,
    * jinak hlášku "Nic takového tu není.".
    */
   public String seber(Predmet p) {
       if (p == null || !jeVLokaci(lokace, p)) {
           return Texty.NIC_TU_NENI;
       }
       odeberZLokace(lokace, p);
       inventar.add(p);
       return null;
   }


   /**
    * Položí předmět z inventáře do aktuální lokace, kde pak zůstane ležet.
    * Vrátí true, když ho hráč měl; jinak false a nic se nezmění.
    */
   public boolean polozNaZem(Predmet p) {
       if (!poloz(p)) {
           return false;
       }
       polozDoLokace(lokace, p);
       return true;
   }


   /** Dveře pokoje jsou odemčené od stavu ODEMKNUTE_DVERE výš. */
   public boolean dvereOdemcene() {
       return stav.jeAspon(StavHry.ODEMKNUTE_DVERE);
   }


   /** Adam dostal energeťák (a hráč kartu) od stavu MA_KARTU výš. */
   public boolean adamDostalEnergetak() {
       return stav.jeAspon(StavHry.MA_KARTU);
   }


   /**
    * Nastaví hru podle uloženého stavu. Nejdřív se sestaví výchozí svět a pak se
    * přepíše uloženým stavem. Když {@code polozene} je null (starý formát souboru),
    * zůstanou předměty ve výchozích lokacích a jen se odeberou ty, které hráč nese.
    * Jinak se přenosné předměty rozmístí přesně podle {@code polozene}.
    */
   public void nactiStav(Lokace novaLokace, StavHry novyStav, List<Predmet> predmetyVInventari,
                         Map<Lokace, List<Predmet>> polozene) {
       sestavVychoziSvet();
       if (polozene == null) {
           predmetyVLokacich.values().forEach(seznam -> seznam.removeAll(predmetyVInventari));
       } else {
           predmetyVLokacich.values().forEach(List::clear);
           polozene.forEach((l, seznam) -> predmetyVLokacich.get(l).addAll(seznam));
       }
       lokace = novaLokace;
       stav = novyStav;
       inventar.clear();
       inventar.addAll(predmetyVInventari);
   }


   // jednoduché gettery a settery
   public Lokace getLokace() { return lokace; }
   public void setLokace(Lokace l) { lokace = l; }
   public StavHry getStav() { return stav; }
   public void setStav(StavHry s) { stav = s; }
   public List<Predmet> getInventar() { return inventar; }
}
