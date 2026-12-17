//import org.junit.jupiter.api.Test;
//import org.junit.jupiter.api.io.TempDir;
//
//import java.lang.reflect.Field;
//import java.lang.reflect.Modifier;
//import java.nio.file.Files;
//import java.nio.file.Path;
//import java.util.Arrays;
//import java.util.List;
//import java.util.stream.Stream;
//
//import static org.junit.jupiter.api.Assertions.*;
//
///**
// * Testy části C: začátek hry, výhra, příkaz konec, jednotné texty a hlavní scénáře.
// * Kroky, které budou později dělat příkazy (vezmi, pouzij, dej, chod), jsou tady
// * zapsané přímo jako změna stavu v HerniPlan.
// */
//public class PrubehHryTest {
//
//    // ---------- začátek hry ----------
//
//    @Test
//    void uvodObsahujeNazevHryUvodniTextAPopisStartovniLokace() {
//        String uvod = new PrubehHry(new HerniPlan()).uvod();
//        assertTrue(uvod.contains("ÚTĚK Z KOLEJE"));
//        assertTrue(uvod.contains("Probudil ses zamčený v pokoji a za hodinu máš zkoušku. Dostaň se ven!"));
//        assertTrue(uvod.contains("POKOJ 315"));
//        assertTrue(uvod.contains("Tvůj pokoj. Neustlaná postel, stůl a dveře na chodbu."));
//    }
//
//    @Test
//    void hraZacinaVPokoji315SPrazdnymInventarem() {
//        HerniPlan plan = new HerniPlan();
//        assertEquals(Lokace.POKOJ_315, plan.getLokace());
//        assertEquals(StavHry.ZACATEK, plan.getStav());
//        assertTrue(plan.getInventar().isEmpty());
//        assertFalse(new PrubehHry(plan).jeKonec());
//    }
//
//    // ---------- turniket a výhra ----------
//
//    @Test
//    void turniketBezKartyNepusti() {
//        HerniPlan plan = new HerniPlan();
//        plan.setLokace(Lokace.VRATNICE);
//        PrubehHry hra = new PrubehHry(plan);
//
//        assertEquals("Bez kolejní karty tě turniket nepustí.", hra.vstupVenku());
//        assertEquals(Lokace.VRATNICE, plan.getLokace());   // hráč zůstal na vrátnici
//        assertFalse(hra.jeKonec());
//        assertFalse(hra.jeVyhra());
//    }
//
//    @Test
//    void vstupVenkuSKartouJeVyhra() {
//        HerniPlan plan = new HerniPlan();
//        plan.setLokace(Lokace.VRATNICE);
//        plan.vezmi(Predmet.KOLEJNI_KARTA);
//        PrubehHry hra = new PrubehHry(plan);
//
//        String text = hra.vstupVenku();
//        assertTrue(text.contains("Přiložíš kartu k turniketu a projdeš."));
//        assertTrue(text.contains("Jsi venku a zkoušku stihneš. VÝHRA!"));
//        assertEquals(Lokace.VENKU, plan.getLokace());
//        assertEquals(StavHry.HOTOVO, plan.getStav());
//        assertTrue(hra.jeKonec());
//        assertTrue(hra.jeVyhra());
//        assertTrue(plan.getInventar().contains(Predmet.KOLEJNI_KARTA)); // karta se nespotřebuje
//    }
//
//    @Test
//    void jinyPredmetTurniketNeotevre() {
//        HerniPlan plan = new HerniPlan();
//        plan.setLokace(Lokace.VRATNICE);
//        plan.vezmi(Predmet.KLIC);
//        plan.vezmi(Predmet.ENERGETAK);
//        PrubehHry hra = new PrubehHry(plan);
//
//        assertEquals(Texty.TURNIKET_NEPUSTI, hra.vstupVenku());
//        assertFalse(hra.jeKonec());
//    }
//
//    // ---------- příkaz konec ----------
//
//    @Test
//    void konecUkonciHruOkamzitePoBezUlozeni(@TempDir Path dir) throws Exception {
//        HerniPlan plan = new HerniPlan();
//        plan.vezmi(Predmet.ENERGETAK);
//        PrubehHry hra = new PrubehHry(plan);
//
//        assertEquals("Hra byla ukončena.", hra.ukonci());
//        assertTrue(hra.jeKonec());
//        assertFalse(hra.jeVyhra());                          // konec není výhra
//        assertEquals(StavHry.ZACATEK, plan.getStav());
//        try (Stream<Path> soubory = Files.list(dir)) {
//            assertEquals(0, soubory.count());                // nic se neuložilo
//        }
//    }
//
//    // ---------- jednotné texty ----------
//
//    @Test
//    void vsechnyHlaskyJsouVyplneneAPoCesku() throws Exception {
//        for (Field pole : Texty.class.getDeclaredFields()) {
//            if (Modifier.isStatic(pole.getModifiers()) && pole.getType() == String.class) {
//                String text = (String) pole.get(null);
//                assertFalse(text.isBlank(), "Prázdná hláška: " + pole.getName());
//                assertNoSlovak(text, pole.getName());
//            }
//        }
//        for (Lokace l : Lokace.values()) {
//            assertFalse(l.getNazev().isBlank() || l.getPopis().isBlank(), "Lokace bez textu: " + l);
//            assertNoSlovak(l.getNazev() + " " + l.getPopis(), l.name());
//        }
//        for (Predmet p : Predmet.values()) {
//            assertFalse(p.getNazev().isBlank() || p.getPopis().isBlank(), "Předmět bez textu: " + p);
//            assertNoSlovak(p.getNazev() + " " + p.getPopis(), p.name());
//        }
//    }
//
//    // písmena ľ ĺ ŕ ô ä se v češtině nepoužívají, jsou jen ve slovenštině
//    private static void assertNoSlovak(String text, String kde) {
//        assertFalse(text.matches("(?s).*[ľĺŕôäĽĹŔÔÄ].*"), "Slovenský text v: " + kde);
//    }
//
//    @Test
//    void nazvyLokaciJsouJednotneCesky() {
//        assertEquals(List.of("POKOJ_315", "KOUPELNA", "CHODBA", "POKOJ_314", "VRATNICE", "VENKU"),
//                Arrays.stream(Lokace.values()).map(Enum::name).toList());
//    }
//
//    @Test
//    void hlaskyUkladaniOdpovidajiCentralnimTextum(@TempDir Path dir) throws Exception {
//        UlozeniException chybi = assertThrows(UlozeniException.class,
//                () -> Ulozeni.nahraj(new HerniPlan(), dir.resolve("neexistuje.txt").toString()));
//        assertEquals(Texty.ULOZENA_HRA_NEEXISTUJE, chybi.getMessage());
//
//        Path poskozeny = dir.resolve("poskozeny.txt");
//        Files.write(poskozeny, List.of("CHODBA", "MA_KLIC", "NEEXISTUJE"));
//        UlozeniException spatny = assertThrows(UlozeniException.class,
//                () -> Ulozeni.nahraj(new HerniPlan(), poskozeny.toString()));
//        assertEquals(Texty.ULOZENA_HRA_POSKOZENA, spatny.getMessage());
//    }
//
//    // ---------- scénáře: uložení a načtení rozehrané hry ----------
//
//    @Test
//    void scenarUlozeniANacteniNaChodbeSKlicemAOdemcenymiDvermi(@TempDir Path dir) throws Exception {
//        String soubor = dir.resolve("hra1.txt").toString();
//        HerniPlan a = new HerniPlan();
//        a.setLokace(Lokace.KOUPELNA);
//        a.vezmi(Predmet.KLIC);
//        a.setStav(StavHry.MA_KLIC);
//        a.setLokace(Lokace.POKOJ_315);
//        a.setStav(StavHry.ODEMKNUTE_DVERE);   // pouzij klic dvere
//        a.setLokace(Lokace.CHODBA);
//        Ulozeni.uloz(a, soubor);
//
//        HerniPlan b = new HerniPlan();
//        Ulozeni.nahraj(b, soubor);
//        assertEquals(Lokace.CHODBA, b.getLokace());
//        assertEquals(StavHry.ODEMKNUTE_DVERE, b.getStav());
//        assertEquals(List.of(Predmet.KLIC), b.getInventar());
//    }
//
//    @Test
//    void scenarUlozeniPoVymeneSAdamem(@TempDir Path dir) throws Exception {
//        String soubor = dir.resolve("hra2.txt").toString();
//        HerniPlan a = new HerniPlan();
//        a.vezmi(Predmet.KLIC);
//        a.vezmi(Predmet.ENERGETAK);
//        a.setLokace(Lokace.POKOJ_314);
//        a.poloz(Predmet.ENERGETAK);           // dej energetak adam
//        a.vezmi(Predmet.KOLEJNI_KARTA);
//        a.setStav(StavHry.MA_KARTU);
//        Ulozeni.uloz(a, soubor);
//
//        HerniPlan b = new HerniPlan();
//        Ulozeni.nahraj(b, soubor);
//        assertEquals(Lokace.POKOJ_314, b.getLokace());
//        assertEquals(StavHry.MA_KARTU, b.getStav());
//        assertTrue(b.getInventar().contains(Predmet.KOLEJNI_KARTA));
//        assertFalse(b.getInventar().contains(Predmet.ENERGETAK));
//    }
//
//    // ---------- scénář: celý průchod hrou od začátku do výhry ----------
//
//    @Test
//    void scenarCelyPruchodHrouOdZacatkuDoVyhry() {
//        HerniPlan plan = new HerniPlan();
//        PrubehHry hra = new PrubehHry(plan);
//        assertTrue(hra.uvod().contains("POKOJ 315"));
//
//        // vezmi energetak, chod koupelna, vezmi klic
//        plan.vezmi(Predmet.ENERGETAK);
//        plan.setLokace(Lokace.KOUPELNA);
//        plan.vezmi(Predmet.KLIC);
//        plan.setStav(StavHry.MA_KLIC);
//
//        // chod pokoj, pouzij klic dvere
//        plan.setLokace(Lokace.POKOJ_315);
//        plan.setStav(StavHry.ODEMKNUTE_DVERE);
//
//        // chod chodba, chod 314, dej energetak adam
//        plan.setLokace(Lokace.CHODBA);
//        plan.setLokace(Lokace.POKOJ_314);
//        assertTrue(plan.poloz(Predmet.ENERGETAK));
//        plan.vezmi(Predmet.KOLEJNI_KARTA);
//        plan.setStav(StavHry.MA_KARTU);
//
//        // chod chodba, chod vratnice
//        plan.setLokace(Lokace.CHODBA);
//        plan.setLokace(Lokace.VRATNICE);
//        assertFalse(hra.jeKonec());
//
//        // stavy hry následují v pořadí, jak je hráč získává
//        assertTrue(StavHry.ZACATEK.ordinal() < StavHry.MA_KLIC.ordinal());
//        assertTrue(StavHry.MA_KLIC.ordinal() < StavHry.ODEMKNUTE_DVERE.ordinal());
//        assertTrue(StavHry.ODEMKNUTE_DVERE.ordinal() < StavHry.MA_KARTU.ordinal());
//        assertTrue(StavHry.MA_KARTU.ordinal() < StavHry.HOTOVO.ordinal());
//
//        // chod ven: karta v inventáři, výhra
//        String vyhra = hra.vstupVenku();
//        assertTrue(vyhra.contains("VÝHRA!"));
//        assertTrue(hra.jeKonec());
//        assertTrue(hra.jeVyhra());
//        assertEquals(Lokace.VENKU, plan.getLokace());
//    }
//}
