import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class HraTest {
    private Hra hra;

    @BeforeEach
    void setUp() {
        hra = new Hra(new HerniPlan());
    }

    private void prikazy(String... p) {
        for (String s : p) hra.zpracuj(s);
    }

    @Test
    void zacatekHryMaUvodAPopisStartu() {
        String t = hra.uvod();
        assertTrue(t.contains(Hra.UVOD));
        assertTrue(t.contains(Lokace.POKOJ_315.getNazev()));
        assertTrue(t.contains(Lokace.POKOJ_315.getPopis()));
        assertEquals(StavHry.ZACATEK, hra.getPlan().getStav());
    }

    @Test
    void dvereJsouZamceneDokudNemamKlic() {
        assertTrue(hra.zpracuj("jdi chodba").contains("zamčené"));
        assertEquals(Lokace.POKOJ_315, hra.getPlan().getLokace());
        assertEquals("Nemáš klíč.", hra.zpracuj("odemkni dveře"));
    }

    @Test
    void odemknutiDveri() {
        prikazy("vezmi klíč");
        assertEquals(StavHry.MA_KLIC, hra.getPlan().getStav());
        prikazy("odemkni dveře");
        assertEquals(StavHry.ODEMKNUTE_DVERE, hra.getPlan().getStav());
        prikazy("jdi chodba");
        assertEquals(Lokace.CHODBA, hra.getPlan().getLokace());
    }

    @Test
    void vymenaSAdamemVyzadujeEnergetak() {
        prikazy("vezmi klíč", "odemkni dveře", "jdi chodba", "jdi pokoj 314");
        assertTrue(hra.zpracuj("mluv s adamem").contains("Bez energeťáku"));
        assertFalse(hra.getPlan().getInventar().contains(Predmet.KOLEJNI_KARTA));
    }

    @Test
    void vymenaSAdamemDaKartu() {
        prikazy("jdi koupelna", "vezmi energeťák", "jdi pokoj 315", "vezmi klíč",
                "odemkni dveře", "jdi chodba", "jdi pokoj 314", "mluv s adamem");
        assertTrue(hra.getPlan().getInventar().contains(Predmet.KOLEJNI_KARTA));
        assertFalse(hra.getPlan().getInventar().contains(Predmet.ENERGETAK));
        assertEquals(StavHry.MA_KARTU, hra.getPlan().getStav());
    }

    @Test
    void turniketBezKartyNepusti() {
        prikazy("vezmi klíč", "odemkni dveře", "jdi chodba", "jdi vrátnice");
        assertTrue(hra.zpracuj("jdi venku").contains("kolejní kartu"));
        assertEquals(Lokace.VRATNICE, hra.getPlan().getLokace());
        assertFalse(hra.isKonec());
    }

    @Test
    void celyPruchodAzDoVyhry() {
        prikazy("jdi koupelna", "vezmi energeťák", "jdi pokoj 315", "vezmi klíč",
                "odemkni dveře", "jdi chodba", "jdi pokoj 314", "mluv s adamem",
                "jdi chodba", "jdi vrátnice");
        String konec = hra.zpracuj("jdi venku");
        assertTrue(konec.contains(Hra.VYHRA));
        assertEquals(Lokace.VNEJSEK, hra.getPlan().getLokace());
        assertEquals(StavHry.HOTOVO, hra.getPlan().getStav());
        assertTrue(hra.isKonec());
    }

    @Test
    void koniecUkonciHruBezUlozeni() {
        assertEquals(Hra.KONEC, hra.zpracuj("koniec"));
        assertTrue(hra.isKonec());
        assertTrue(new Hra(new HerniPlan()).zpracuj("konec").equals(Hra.KONEC));
    }

    @Test
    void ulozeniANahraniRozehraneHry() {
        prikazy("vezmi klíč", "odemkni dveře", "jdi chodba");
        assertEquals("Hra byla uložena.", hra.zpracuj("ulož"));
        Hra nova = new Hra(new HerniPlan());
        assertTrue(nova.zpracuj("nahraj").startsWith("Hra byla načtena."));
        assertEquals(Lokace.CHODBA, nova.getPlan().getLokace());
        assertEquals(StavHry.ODEMKNUTE_DVERE, nova.getPlan().getStav());
        assertTrue(nova.getPlan().getInventar().contains(Predmet.KLIC));
        new java.io.File(Hra.SOUBOR).delete();
    }

    @Test
    void nactenaVyhraUkonciHruAMezeryNevadi() throws Exception {
        java.nio.file.Files.write(java.nio.file.Path.of(Hra.SOUBOR),
                java.util.List.of("VNEJSEK", "HOTOVO", "KLIC, KOLEJNI_KARTA"));
        try {
            hra.zpracuj("nahraj");
            assertTrue(hra.isKonec());
            assertEquals(2, hra.getPlan().getInventar().size());
        } finally {
            new java.io.File(Hra.SOUBOR).delete();
        }
    }
}
