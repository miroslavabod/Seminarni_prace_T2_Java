import org.junit.jupiter.api.Test;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/** Testy hledání v inventáři: název předmětu pro hráče vs. název enum konstanty. */
public class InventarHledaniTest {

    private static HerniPlan planSVecmi() {
        HerniPlan plan = new HerniPlan();
        plan.vezmi(Predmet.KLIC);
        plan.vezmi(Predmet.ENERGETAK);
        plan.vezmi(Predmet.KOLEJNI_KARTA);
        return plan;
    }

    @Test
    void zacatekNazvuNajdeVsechnyPasujiciPredmety() {
        HerniPlan plan = planSVecmi();
        assertEquals(List.of(Predmet.KLIC, Predmet.KOLEJNI_KARTA), plan.inventarZacinajiciNa("K"));
        assertEquals(List.of(Predmet.KLIC), plan.inventarZacinajiciNa("kl"));
        assertTrue(plan.inventarZacinajiciNa("x").isEmpty());
    }

    @Test
    void textHraceSDiakritikouIBezNiNajdeTotez() {
        HerniPlan plan = planSVecmi();
        // hráč napíše název s háčky, bez háčků, velkými písmeny nebo jako konstantu
        assertEquals(List.of(Predmet.ENERGETAK), plan.inventarZacinajiciNa("energeťák"));
        assertEquals(List.of(Predmet.ENERGETAK), plan.inventarZacinajiciNa("energetak"));
        assertEquals(List.of(Predmet.ENERGETAK), plan.inventarZacinajiciNa("ENERGETAK"));
        assertEquals(List.of(Predmet.KOLEJNI_KARTA), plan.inventarZacinajiciNa("Kolejní k"));
    }

    @Test
    void vypisInventarVypisujeNazvyProHraceNeNazvyKonstant() {
        PrintStream puvodni = System.out;
        ByteArrayOutputStream zachyceno = new ByteArrayOutputStream();
        System.setOut(new PrintStream(zachyceno, true, StandardCharsets.UTF_8));
        try {
            planSVecmi().vypisInventar("K");
        } finally {
            System.setOut(puvodni);
        }
        String vystup = zachyceno.toString(StandardCharsets.UTF_8);
        assertEquals("klíč" + System.lineSeparator() + "kolejní karta" + System.lineSeparator(), vystup);
        assertFalse(vystup.contains("KLIC"));
    }

    @Test
    void normalizaceTextu() {
        assertEquals("energetak", Text.normalizuj(" Energeťák "));
        assertEquals("kolejni karta", Text.normalizuj("KOLEJNÍ   karta"));
        assertEquals("", Text.normalizuj(null));
    }
}
