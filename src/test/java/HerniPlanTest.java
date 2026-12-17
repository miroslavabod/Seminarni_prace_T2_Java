import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class HerniPlanTest {

    private HerniPlan plan;

    @BeforeEach
    void setUp() {
        Lokace.POKOJ_315.getPredmety().clear();
        Lokace.POKOJ_315.getPredmety().add(Predmet.ENERGETAK);

        Lokace.KOUPELNA.getPredmety().clear();
        Lokace.KOUPELNA.getPredmety().add(Predmet.KLIC);

        Lokace.CHODBA.setZamceno(true);
        Lokace.VENKU.setZamceno(true);
        NPC.ADAM.setDostalPredmet(false);

        plan = new HerniPlan();
    }

    @Test
    void testVezmiAPolozSpravnyPredmet() {
        plan.vezmi(Predmet.ENERGETAK);
        assertTrue(plan.getInventar().contains(Predmet.ENERGETAK));
        assertFalse(Lokace.POKOJ_315.getPredmety().contains(Predmet.ENERGETAK));

        assertTrue(plan.poloz(Predmet.ENERGETAK));
        assertFalse(plan.getInventar().contains(Predmet.ENERGETAK));
        assertTrue(Lokace.POKOJ_315.getPredmety().contains(Predmet.ENERGETAK));
    }

    @Test
    void testVezmiPredmetKteryTuNeni() {
        // V pokoji 315 není klíč (je v koupelně)
        plan.vezmi(Predmet.KLIC);
        assertFalse(plan.getInventar().contains(Predmet.KLIC));
        assertEquals(StavHry.ZACATEK, plan.getStav());
    }

    @Test
    void testPolozPredmetKteryNeniVInventari() {
        // Energeťák je na zemi, ne v inventáři
        boolean vysledek = plan.poloz(Predmet.ENERGETAK);
        assertFalse(vysledek);
        assertTrue(plan.getInventar().isEmpty());
    }

    @Test
    void testNeexistujiciNazvy() {
        assertNull(Lokace.zNazvu("neexistujici_mistnost"));
        assertNull(Predmet.zNazvu("mec", false));
        assertNull(Objekt.zNazvu("okno", false));
        assertNull(NPC.zNazvu("babicka"));
    }
}