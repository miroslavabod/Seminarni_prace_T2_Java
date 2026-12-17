import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class PrikazTest {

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
    void testNeexistujiciPrikaz() {
        assertNull(Prikaz.zNazvu("skoc"));
        assertNull(Prikaz.zNazvu("abrakadabra"));
        assertNull(Prikaz.zNazvu(""));
    }

    @Test
    void testPrikazyBezParametru() {
        // Žádný z těchto příkazů nesmí spadnout ani změnit lokaci či inventář
        assertDoesNotThrow(() -> Prikaz.CHOD.proved(plan, new String[]{}));
        assertDoesNotThrow(() -> Prikaz.VEZMI.proved(plan, new String[]{}));
        assertDoesNotThrow(() -> Prikaz.POLOZ.proved(plan, new String[]{}));
        assertDoesNotThrow(() -> Prikaz.POUZIJ.proved(plan, new String[]{}));
        assertDoesNotThrow(() -> Prikaz.POUZIJ.proved(plan, new String[]{"klic"})); // jen 1 parametr místo 2
        assertDoesNotThrow(() -> Prikaz.DEJ.proved(plan, new String[]{}));
        assertDoesNotThrow(() -> Prikaz.MLUV.proved(plan, new String[]{}));
        assertDoesNotThrow(() -> Prikaz.ODPOVEZ.proved(plan, new String[]{}));

        assertEquals(Lokace.POKOJ_315, plan.getLokace());
        assertTrue(plan.getInventar().isEmpty());
    }

    @Test
    void testPolozNeexistujiciNeboChybnyPredmet() {
        Prikaz.POLOZ.proved(plan, new String[]{"neexistujici_vec"});
        Prikaz.POLOZ.proved(plan, new String[]{"klic"}); // nemám ho v inventáři
        assertTrue(plan.getInventar().isEmpty());
    }

    @Test
    void testVezmiPevnyObjekt() {
        // Dveře nejde sebrat do inventáře
        Prikaz.VEZMI.proved(plan, new String[]{"dvere"});
        assertTrue(plan.getInventar().isEmpty());
    }

    @Test
    void testChodDoNesousedniNeboZamceneLokace() {
        // Vrátnice není sousední z pokoje 315
        Prikaz.CHOD.proved(plan, new String[]{"vratnice"});
        assertEquals(Lokace.POKOJ_315, plan.getLokace());

        // Chodba je sousední, ale zamčená
        Prikaz.CHOD.proved(plan, new String[]{"chodba"});
        assertEquals(Lokace.POKOJ_315, plan.getLokace());
    }

    @Test
    void testPouzijSpatnyPredmetNaDvere() {
        plan.vezmi(Predmet.ENERGETAK);
        // Energeťákem dveře neodemkneme
        Prikaz.POUZIJ.proved(plan, new String[]{"energetak", "dvere"});
        assertTrue(Lokace.CHODBA.isZamceno());
    }

    @Test
    void testDejPredmetKteryHracNemaNeboChybnePostave() {
        plan.setLokace(Lokace.POKOJ_314);
        // Nemám energeťák v inventáři
        Prikaz.DEJ.proved(plan, new String[]{"energetak", "adam"});
        assertFalse(NPC.ADAM.isDostalPredmet());

        // Vezmu klíč a zkusím ho dát Adamovi (Adam chce jen energeťák)
        plan.getInventar().add(Predmet.KLIC);
        Prikaz.DEJ.proved(plan, new String[]{"klic", "adam"});
        assertFalse(NPC.ADAM.isDostalPredmet());
        assertTrue(plan.getInventar().contains(Predmet.KLIC));
    }

    @Test
    void testOdpovezMimoUcebnu() {
        // V pokoji 315 zkouška není, stav se nesmí změnit
        Prikaz.ODPOVEZ.proved(plan, new String[]{"15"});
        assertEquals(0, plan.getZkouska().getIndex());
    }

    @Test
    void testKompletniOdemknutiDveriAPruchod() {
        Prikaz.CHOD.proved(plan, new String[]{"koupelna"});
        Prikaz.VEZMI.proved(plan, new String[]{"klic"});
        assertEquals(StavHry.MA_KLIC, plan.getStav());

        Prikaz.CHOD.proved(plan, new String[]{"pokoj", "315"});
        Prikaz.POUZIJ.proved(plan, new String[]{"klic", "dvere"});
        assertFalse(Lokace.CHODBA.isZamceno());

        Prikaz.CHOD.proved(plan, new String[]{"chodba"});
        assertEquals(Lokace.CHODBA, plan.getLokace());
    }
}