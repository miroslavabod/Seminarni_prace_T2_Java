import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.*;

/** Testy hlavních herních scénářů. Uložené hry vznikají v dočasné složce. */
public class HerniSmyckaTest {

    // pomocná metoda: zadá příkazy za sebou a vrátí odpověď na poslední z nich
    private static String zadej(HerniSmycka hra, String... prikazy) {
        String odpoved = "";
        for (String prikaz : prikazy) {
            odpoved = hra.zpracuj(prikaz);
        }
        return odpoved;
    }

    // cesta, kterou hráč projde až k odemčeným dveřím: klíč z koupelny, odemknout, na chodbu
    private static void dojdiNaChodbuSOdemcenymiDvermi(HerniSmycka hra) {
        zadej(hra, "chod koupelna", "vezmi klic", "chod pokoj", "pouzij klic dvere", "chod chodba");
    }

    // ---------- začátek hry ----------

    @Test
    void uvodObsahujeUvodniTextAPopisStartovniLokace(@TempDir Path dir) {
        String uvod = new HerniSmycka(dir).uvod();
        assertTrue(uvod.contains("ÚTĚK Z KOLEJE"));
        assertTrue(uvod.contains("Dostaň se ven!"));
        assertTrue(uvod.contains("POKOJ 315"));
        assertTrue(uvod.contains("Tvůj pokoj. Neustlaná postel, stůl a dveře na chodbu."));
        // v seznamu jsou jen přenosné předměty, dveře tam nejsou
        assertTrue(uvod.contains("Předměty: energeťák"));
        assertTrue(uvod.contains("Východy: koupelna, chodba"));
    }

    // ---------- odemknutí dveří ----------

    @Test
    void dverePredOdemcenimJsouZamcene(@TempDir Path dir) {
        HerniSmycka hra = new HerniSmycka(dir);
        assertEquals("Dveře jsou zamčené.", zadej(hra, "chod chodba"));
        assertEquals(Lokace.POKOJ_315, hra.getPlan().getLokace());
    }

    @Test
    void klicOdemkneDverePouzeVPokoji315(@TempDir Path dir) {
        HerniSmycka hra = new HerniSmycka(dir);
        // v koupelně klíč na dveře nefunguje (a dveře tam ani nejsou)
        assertEquals("Nic takového tu není.", zadej(hra, "chod koupelna", "vezmi klic", "pouzij klic dvere"));
        assertFalse(hra.getPlan().dvereOdemcene());
        // v pokoji 315 funguje
        assertEquals("Odemkl jsi dveře.", zadej(hra, "chod pokoj", "pouzij klic dvere"));
        assertTrue(hra.getPlan().dvereOdemcene());
        assertTrue(hra.getPlan().getInventar().contains(Predmet.KLIC)); // klíč se nespotřebuje
        assertTrue(zadej(hra, "chod chodba").startsWith("CHODBA"));
    }

    @Test
    void jinyPredmetDvereNeodemkne(@TempDir Path dir) {
        HerniSmycka hra = new HerniSmycka(dir);
        assertEquals("To nejde.", zadej(hra, "vezmi energetak", "pouzij energetak dvere"));
        assertFalse(hra.getPlan().dvereOdemcene());
    }

    @Test
    void pouzitiPredmetuKterySeNenese(@TempDir Path dir) {
        assertEquals("Nic takového u sebe nemáš.", zadej(new HerniSmycka(dir), "pouzij klic dvere"));
    }

    // ---------- výměna s Adamem ----------

    @Test
    void adamPredVymenouAPoNi(@TempDir Path dir) {
        HerniSmycka hra = new HerniSmycka(dir);
        zadej(hra, "vezmi energetak");
        dojdiNaChodbuSOdemcenymiDvermi(hra);
        zadej(hra, "chod 314");

        assertEquals("Adam: „Kartu mám, ale bez energeťáku nevstanu. Přines mi ho.“", zadej(hra, "mluv adam"));
        assertEquals("Adam si vzal energeťák. Dostal jsi kolejní kartu.", zadej(hra, "dej energetak adam"));
        assertEquals("Adam: „Díky, hodně štěstí u zkoušky!“", zadej(hra, "mluv adam"));
        assertFalse(hra.getPlan().getInventar().contains(Predmet.ENERGETAK));
        assertTrue(hra.getPlan().getInventar().contains(Predmet.KOLEJNI_KARTA));
        assertEquals(StavHry.MA_KARTU, hra.getPlan().getStav());
    }

    @Test
    void adamOdmitneJinyPredmet(@TempDir Path dir) {
        HerniSmycka hra = new HerniSmycka(dir);
        dojdiNaChodbuSOdemcenymiDvermi(hra);
        assertEquals("Tohle nechci.", zadej(hra, "chod 314", "dej klic adam"));
        assertTrue(hra.getPlan().getInventar().contains(Predmet.KLIC)); // klíč zůstal u hráče
    }

    @Test
    void mluvitDaSeJenSPostavouVLokaci(@TempDir Path dir) {
        assertEquals("Nikdo takový tu není.", zadej(new HerniSmycka(dir), "mluv adam"));
    }

    // ---------- turniket ----------

    @Test
    void turniketBezKartyNepusti(@TempDir Path dir) {
        HerniSmycka hra = new HerniSmycka(dir);
        dojdiNaChodbuSOdemcenymiDvermi(hra);
        zadej(hra, "chod vratnice");
        assertEquals("Vrátná: „Bez kolejní karty tě ven nepustím.“", zadej(hra, "mluv vratna"));
        assertEquals("Bez kolejní karty tě turniket nepustí.", zadej(hra, "chod ven"));
        assertFalse(hra.getPrubeh().jeKonec());
        assertEquals(Lokace.VRATNICE, hra.getPlan().getLokace());
    }

    @Test
    void zChodbyUvenSeNedostanu(@TempDir Path dir) {
        HerniSmycka hra = new HerniSmycka(dir);
        dojdiNaChodbuSOdemcenymiDvermi(hra);
        assertEquals("Tam se odtud nedostaneš.", zadej(hra, "chod ven"));
    }

    // ---------- celý průchod hrou až do výhry ----------

    @Test
    void celyPruchodHrouAzDoVyhry(@TempDir Path dir) {
        HerniSmycka hra = new HerniSmycka(dir);
        hra.uvod();
        zadej(hra, "vezmi energetak");
        assertEquals("Dveře jsou zamčené.", zadej(hra, "chod chodba"));
        zadej(hra, "chod koupelna", "vezmi klic", "chod pokoj");
        assertEquals("Odemkl jsi dveře.", zadej(hra, "pouzij klic dvere"));
        zadej(hra, "chod chodba", "chod 314");
        assertEquals("Adam si vzal energeťák. Dostal jsi kolejní kartu.", zadej(hra, "dej energetak adam"));
        zadej(hra, "chod chodba", "chod vratnice");
        assertEquals("Tomu nerozumím. Napiš napoveda.", zadej(hra, "skoc"));
        assertFalse(hra.getPrubeh().jeKonec());

        String vyhra = zadej(hra, "chod ven");
        assertTrue(vyhra.contains("Přiložíš kartu k turniketu a projdeš."));
        assertTrue(vyhra.contains("Jsi venku a zkoušku stihneš. VÝHRA!"));
        assertTrue(hra.getPrubeh().jeKonec());
        assertEquals(StavHry.HOTOVO, hra.getPlan().getStav());
        assertEquals(Lokace.VENKU, hra.getPlan().getLokace());
        // po výhře už hra další příkazy nepřijímá
        assertEquals("Hra už skončila.", zadej(hra, "inventar"));
    }

    // ---------- příkaz konec ----------

    @Test
    void konecUkonciHruBezUlozeni(@TempDir Path dir) throws Exception {
        HerniSmycka hra = new HerniSmycka(dir);
        zadej(hra, "vezmi energetak");
        assertEquals("Hra byla ukončena.", zadej(hra, "konec"));
        assertTrue(hra.getPrubeh().jeKonec());
        try (Stream<Path> soubory = Files.list(dir)) {
            assertEquals(0, soubory.count()); // nic se neuložilo
        }
    }

    // ---------- chybné a okrajové vstupy ----------

    @Test
    void neznamyPrikazAPrazdnyVstup(@TempDir Path dir) {
        HerniSmycka hra = new HerniSmycka(dir);
        assertEquals("Tomu nerozumím. Napiš napoveda.", zadej(hra, "skoc"));
        assertTrue(zadej(hra, "   ").startsWith("Napiš příkaz."));
    }

    @Test
    void pevnyObjektSeNedaVzitAChybejiciVecSeNenajde(@TempDir Path dir) {
        HerniSmycka hra = new HerniSmycka(dir);
        assertEquals("To si nevezmeš.", zadej(hra, "vezmi dvere"));
        assertEquals("Nic takového tu není.", zadej(hra, "vezmi klic"));
        assertEquals("Nic takového u sebe nemáš.", zadej(hra, "poloz klic"));
        assertEquals("Nemáš u sebe nic.", zadej(hra, "inventar"));
    }

    @Test
    void polozenyPredmetZustaneLezetVLokaci(@TempDir Path dir) {
        HerniSmycka hra = new HerniSmycka(dir);
        zadej(hra, "vezmi energetak", "chod koupelna", "poloz energetak");
        assertTrue(hra.getPlan().jeVLokaci(Lokace.KOUPELNA, Predmet.ENERGETAK));
        assertTrue(zadej(hra, "prozkoumej").contains("Předměty: klíč, energeťák"));
    }

    @Test
    void hracMuzePsatSDiakritikouIBezNi(@TempDir Path dir) {
        HerniSmycka hra = new HerniSmycka(dir);
        assertEquals("Vzal sis: energeťák.", zadej(hra, "VEZMI Energeťák"));
        assertTrue(zadej(hra, "chod koupelna", "vezmi klíč").startsWith("Vzal sis: klíč"));
    }

    // ---------- název předmětu vs. text od hráče (vypisInventar) ----------

    @Test
    void hledaniVInventariPouzivaNazevProHraceNeNazevKonstanty() {
        HerniPlan plan = new HerniPlan();
        plan.vezmi(Predmet.KLIC);
        plan.vezmi(Predmet.ENERGETAK);
        plan.vezmi(Predmet.KOLEJNI_KARTA);
        assertEquals(List.of(Predmet.KLIC, Predmet.KOLEJNI_KARTA), plan.inventarZacinajiciNa("K"));
        assertEquals(List.of(Predmet.KLIC), plan.inventarZacinajiciNa("kl"));
        // s háčky, bez háčků i velkými písmeny (jako konstanta) se najde totéž
        assertEquals(List.of(Predmet.ENERGETAK), plan.inventarZacinajiciNa("energeťák"));
        assertEquals(List.of(Predmet.ENERGETAK), plan.inventarZacinajiciNa("energetak"));
        assertEquals(List.of(Predmet.ENERGETAK), plan.inventarZacinajiciNa("ENERGETAK"));
        assertTrue(plan.inventarZacinajiciNa("x").isEmpty());
    }

    // ---------- uložení a načtení rozehrané hry ----------

    @Test
    void ulozeniANacteniNaChodbeSKlicemAOdemcenymiDvermi(@TempDir Path dir) {
        HerniSmycka a = new HerniSmycka(dir);
        dojdiNaChodbuSOdemcenymiDvermi(a);
        assertEquals("Hra byla uložena jako „hra1“.", zadej(a, "uloz hra1"));

        HerniSmycka b = new HerniSmycka(dir);
        assertTrue(zadej(b, "nahraj hra1").startsWith("Hra byla načtena."));
        assertEquals(Lokace.CHODBA, b.getPlan().getLokace());
        assertTrue(b.getPlan().getInventar().contains(Predmet.KLIC));
        assertTrue(b.getPlan().dvereOdemcene());
        assertFalse(b.getPlan().jeVLokaci(Lokace.KOUPELNA, Predmet.KLIC)); // v koupelně klíč neleží
        assertTrue(b.getPlan().jeVLokaci(Lokace.POKOJ_315, Predmet.ENERGETAK)); // energeťák zůstal v pokoji
        // dveře jsou po načtení odemčené, takže se dá jít do pokoje a zpátky
        assertTrue(zadej(b, "chod pokoj").startsWith("POKOJ 315"));
        assertTrue(zadej(b, "chod chodba").startsWith("CHODBA"));
    }

    @Test
    void ulozeniAdamovaStavuAPolohyPredmetu(@TempDir Path dir) {
        HerniSmycka a = new HerniSmycka(dir);
        zadej(a, "vezmi energetak");
        dojdiNaChodbuSOdemcenymiDvermi(a);
        zadej(a, "chod 314", "dej energetak adam", "uloz hra2");

        HerniSmycka b = new HerniSmycka(dir);
        zadej(b, "nahraj hra2");
        assertEquals(Lokace.POKOJ_314, b.getPlan().getLokace());
        assertEquals("Adam: „Díky, hodně štěstí u zkoušky!“", zadej(b, "mluv adam"));
        assertTrue(b.getPlan().getInventar().contains(Predmet.KOLEJNI_KARTA));
        // energeťák zmizel Adamovi do kapsy: nesmí se objevit zpátky v pokoji 315
        assertFalse(b.getPlan().jeVLokaci(Lokace.POKOJ_315, Predmet.ENERGETAK));
    }

    @Test
    void polozenyPredmetPrezijeUlozeni(@TempDir Path dir) {
        HerniSmycka a = new HerniSmycka(dir);
        zadej(a, "vezmi energetak", "chod koupelna", "poloz energetak", "uloz hra3");

        HerniSmycka b = new HerniSmycka(dir);
        zadej(b, "nahraj hra3");
        assertTrue(b.getPlan().jeVLokaci(Lokace.KOUPELNA, Predmet.ENERGETAK));
        assertFalse(b.getPlan().jeVLokaci(Lokace.POKOJ_315, Predmet.ENERGETAK));
        assertTrue(b.getPlan().getInventar().isEmpty());
    }

    @Test
    void nacteniNeexistujiciHryNicNezmeni(@TempDir Path dir) {
        HerniSmycka hra = new HerniSmycka(dir);
        zadej(hra, "vezmi energetak");
        assertEquals("Uložená hra neexistuje.", zadej(hra, "nahraj nic"));
        assertFalse(hra.getPrubeh().jeKonec());
        assertEquals(Lokace.POKOJ_315, hra.getPlan().getLokace());
        assertTrue(hra.getPlan().getInventar().contains(Predmet.ENERGETAK));
    }

    @Test
    void neplatnyNazevUlozeniSeOdmitne(@TempDir Path dir) throws Exception {
        HerniSmycka hra = new HerniSmycka(dir);
        assertTrue(zadej(hra, "uloz ../utek").startsWith("Napiš název uložené hry"));
        assertTrue(zadej(hra, "uloz").startsWith("Napiš název uložené hry"));
        try (Stream<Path> soubory = Files.list(dir)) {
            assertEquals(0, soubory.count());
        }
    }

    // ---------- mapa ----------

    @Test
    void sousednostiLokaci() {
        assertTrue(Lokace.POKOJ_315.jeSousedni(Lokace.KOUPELNA));
        assertTrue(Lokace.CHODBA.jeSousedni(Lokace.VRATNICE));
        assertFalse(Lokace.POKOJ_315.jeSousedni(Lokace.VRATNICE));
        assertFalse(Lokace.CHODBA.jeSousedni(Lokace.VENKU));
        assertEquals(Lokace.POKOJ_314, Lokace.najdi("314"));
        assertEquals(Lokace.VRATNICE, Lokace.najdi("Vrátnice"));
        assertNull(Lokace.najdi("neexistuje"));
    }
}
