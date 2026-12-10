import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/** Testy části A: mapa a přechody, předměty v prostoru, ukládání jen změn. */
public class MapaAPredmetyTest {

    // ---------- mapa a podmínky průchodu ----------

    @Test
    void sousedniLokaceOdpovidajiMape() {
        assertEquals(List.of(Lokace.KOUPELNA, Lokace.CHODBA), Lokace.POKOJ_315.sousedi());
        assertEquals(List.of(Lokace.POKOJ_315), Lokace.KOUPELNA.sousedi());
        assertEquals(List.of(Lokace.POKOJ_315, Lokace.POKOJ_314, Lokace.VRATNICE), Lokace.CHODBA.sousedi());
        assertEquals(List.of(Lokace.CHODBA), Lokace.POKOJ_314.sousedi());
        assertEquals(List.of(Lokace.CHODBA, Lokace.VENKU), Lokace.VRATNICE.sousedi());
    }

    @Test
    void zamceneDvereNepustiNaChodbuDokudNejsouOdemcene() {
        HerniPlan plan = new HerniPlan();
        assertEquals(Texty.DVERE_ZAMCENE, plan.proverPruchod(Lokace.CHODBA));
        plan.setStav(StavHry.ODEMKNUTE_DVERE);
        assertNull(plan.proverPruchod(Lokace.CHODBA));
    }

    @Test
    void turniketBezKartyNepustiVen() {
        HerniPlan plan = new HerniPlan();
        plan.setLokace(Lokace.VRATNICE);
        assertEquals(Texty.TURNIKET_NEPUSTI, plan.proverPruchod(Lokace.VENKU));
        plan.vezmi(Predmet.KOLEJNI_KARTA);
        assertNull(plan.proverPruchod(Lokace.VENKU));
    }

    @Test
    void nesousedniLokaceSeNedostanes() {
        HerniPlan plan = new HerniPlan();
        assertEquals(Texty.NEDOSTANES_SE, plan.proverPruchod(Lokace.VRATNICE));
        assertEquals(Texty.NEDOSTANES_SE, plan.proverPruchod(null));
    }

    // ---------- předměty v prostoru ----------

    @Test
    void vychoziRozmisteniPredmetu() {
        HerniPlan plan = new HerniPlan();
        assertEquals(List.of(Predmet.ENERGETAK), plan.predmetyV(Lokace.POKOJ_315));
        assertEquals(List.of(Predmet.KLIC), plan.predmetyV(Lokace.KOUPELNA));
        assertTrue(plan.predmetyV(Lokace.CHODBA).isEmpty());
    }

    @Test
    void seberPresunePredmetZLokaceDoInventare() {
        HerniPlan plan = new HerniPlan();
        assertNull(plan.seber(Predmet.ENERGETAK));
        assertTrue(plan.getInventar().contains(Predmet.ENERGETAK));
        assertFalse(plan.jeVLokaci(Lokace.POKOJ_315, Predmet.ENERGETAK));
        // podruhé už tam není
        assertEquals(Texty.NIC_TU_NENI, plan.seber(Predmet.ENERGETAK));
        // klíč leží v koupelně, ne v pokoji
        assertEquals(Texty.NIC_TU_NENI, plan.seber(Predmet.KLIC));
    }

    @Test
    void polozNaZemZanechaPredmetVAktualniLokaci() {
        HerniPlan plan = new HerniPlan();
        plan.seber(Predmet.ENERGETAK);
        plan.setLokace(Lokace.CHODBA);
        assertTrue(plan.polozNaZem(Predmet.ENERGETAK));
        assertTrue(plan.jeVLokaci(Lokace.CHODBA, Predmet.ENERGETAK));
        assertFalse(plan.getInventar().contains(Predmet.ENERGETAK));
        // co hráč nemá, položit nejde
        assertFalse(plan.polozNaZem(Predmet.KLIC));
    }

    @Test
    void pevneObjektySeNedajiVzit() {
        HerniSmycka hra = new HerniSmycka();
        assertEquals("To si nevezmeš.", hra.zpracuj("vezmi dvere"));
        assertTrue(hra.getPlan().getInventar().isEmpty());
        // turniket na vrátnici není vidět v pokoji
        assertEquals("Nic takového tu není.", hra.zpracuj("vezmi turniket"));
    }

    // ---------- ukládání jen změn ----------

    @Test
    void ulozeniZachovaPolozeneAZvednutePredmety(@TempDir Path dir) throws Exception {
        String soubor = dir.resolve("hra.txt").toString();
        HerniPlan a = new HerniPlan();
        a.seber(Predmet.ENERGETAK);                 // vzal energeťák z pokoje
        a.setLokace(Lokace.CHODBA);
        a.polozNaZem(Predmet.ENERGETAK);            // a položil ho na chodbě
        a.setLokace(Lokace.KOUPELNA);
        a.seber(Predmet.KLIC);                      // klíč nese u sebe
        a.setStav(StavHry.MA_KLIC);
        Ulozeni.uloz(a, soubor);

        HerniPlan b = new HerniPlan();
        Ulozeni.nahraj(b, soubor);
        assertEquals(Lokace.KOUPELNA, b.getLokace());
        assertEquals(List.of(Predmet.KLIC), b.getInventar());
        assertTrue(b.jeVLokaci(Lokace.CHODBA, Predmet.ENERGETAK));
        assertTrue(b.predmetyV(Lokace.POKOJ_315).isEmpty());
        assertTrue(b.predmetyV(Lokace.KOUPELNA).isEmpty());
    }

    @Test
    void nacteniStaviNaVychozimSveteAPrepisePredchoziZmeny(@TempDir Path dir) throws Exception {
        String soubor = dir.resolve("hra.txt").toString();
        Ulozeni.uloz(new HerniPlan(), soubor);       // uložená nová hra

        HerniPlan b = new HerniPlan();
        b.seber(Predmet.ENERGETAK);
        b.setStav(StavHry.ODEMKNUTE_DVERE);
        Ulozeni.nahraj(b, soubor);
        // po načtení je svět zase výchozí
        assertTrue(b.jeVLokaci(Lokace.POKOJ_315, Predmet.ENERGETAK));
        assertTrue(b.getInventar().isEmpty());
        assertFalse(b.dvereOdemcene());
    }

    @Test
    void stavAdamaADvereSeUlozi(@TempDir Path dir) throws Exception {
        String soubor = dir.resolve("hra.txt").toString();
        HerniPlan a = new HerniPlan();
        a.setStav(StavHry.MA_KARTU);                // dveře odemčené, Adam dostal energeťák
        Ulozeni.uloz(a, soubor);

        HerniPlan b = new HerniPlan();
        Ulozeni.nahraj(b, soubor);
        assertTrue(b.dvereOdemcene());
        assertTrue(b.adamDostalEnergetak());
    }

    @Test
    void starySouborBezPolozenychPredmetuSeNactePodleInventare(@TempDir Path dir) throws Exception {
        Path f = dir.resolve("stary.txt");
        Files.write(f, List.of("CHODBA", "MA_KLIC", "KLIC"));    // starý formát: jen 3 řádky
        HerniPlan p = new HerniPlan();
        Ulozeni.nahraj(p, f.toString());
        assertEquals(List.of(Predmet.KLIC), p.getInventar());
        assertTrue(p.predmetyV(Lokace.KOUPELNA).isEmpty());          // klíč už v koupelně neleží
        assertTrue(p.jeVLokaci(Lokace.POKOJ_315, Predmet.ENERGETAK));
    }

    @Test
    void polozenyPredmetPrezijeUlozeniPresHerniSmycku(@TempDir Path dir) {
        HerniSmycka a = new HerniSmycka(dir);
        a.zpracuj("vezmi energetak");
        a.zpracuj("poloz energetak");
        a.zpracuj("uloz hra1");
        HerniSmycka b = new HerniSmycka(dir);
        b.zpracuj("nahraj hra1");
        assertTrue(b.getPlan().jeVLokaci(Lokace.POKOJ_315, Predmet.ENERGETAK));
    }

    // ---------- ručně upravené (nesmyslné) uložené hry ----------

    @Test
    void predmetNaDvouMistechJePoskozenySoubor(@TempDir Path dir) throws Exception {
        Path f = dir.resolve("dup.txt");
        Files.write(f, List.of("POKOJ_315", "ZACATEK", "KLIC", "KOUPELNA:KLIC"));
        HerniPlan p = new HerniPlan();
        UlozeniException e = assertThrows(UlozeniException.class, () -> Ulozeni.nahraj(p, f.toString()));
        assertEquals(Texty.ULOZENA_HRA_POSKOZENA, e.getMessage());
        assertTrue(p.getInventar().isEmpty());          // plán zůstal beze změny
    }

    @Test
    void dvaStejnePredmetyVInventariJsouPoskozenySoubor(@TempDir Path dir) throws Exception {
        Path f = dir.resolve("dup2.txt");
        Files.write(f, List.of("CHODBA", "MA_KLIC", "KLIC,KLIC"));
        assertThrows(UlozeniException.class, () -> Ulozeni.nahraj(new HerniPlan(), f.toString()));
    }

    @Test
    void ulozenaHraPoVyhrePoskozenySoubor(@TempDir Path dir) throws Exception {
        Path f = dir.resolve("venku.txt");
        Files.write(f, List.of("VENKU", "HOTOVO", ""));
        HerniPlan p = new HerniPlan();
        assertThrows(UlozeniException.class, () -> Ulozeni.nahraj(p, f.toString()));
        assertEquals(Lokace.POKOJ_315, p.getLokace());
    }

    // ---------- stejné texty v každé jazykové verzi systému ----------

    @Test
    void velkaPismenaNezaviSiNaJazykuSystemu() {
        java.util.Locale puvodni = java.util.Locale.getDefault();
        try {
            java.util.Locale.setDefault(java.util.Locale.forLanguageTag("tr-TR"));
            assertTrue(PrubehHry.popisLokace(Lokace.VRATNICE).startsWith("VRÁTNICE\n"));
            assertEquals("kolejni karta", Text.normalizuj("KOLEJNI Karta"));
        } finally {
            java.util.Locale.setDefault(puvodni);
        }
    }
}
