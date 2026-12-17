import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.*;

class UlozeniTest {

    @Test
    void testUlozANahraj(@TempDir Path tempDir) throws UlozeniException {
        Path soubor = tempDir.resolve("hra.txt");

        HerniPlan plan = new HerniPlan();
        plan.setLokace(Lokace.CHODBA);
        plan.getInventar().add(Predmet.ENERGETAK);
        Lokace.CHODBA.setZamceno(false);

        Ulozeni.uloz(plan, soubor.toString());

        HerniPlan novyPlan = new HerniPlan();
        Lokace.CHODBA.setZamceno(true);

        Ulozeni.nahraj(novyPlan, soubor.toString());

        assertEquals(Lokace.CHODBA, novyPlan.getLokace());
        assertTrue(novyPlan.getInventar().contains(Predmet.ENERGETAK));
        assertFalse(Lokace.CHODBA.isZamceno());
    }

    @Test
    void testNahrajNeexistujiciSoubor() {
        HerniPlan plan = new HerniPlan();
        assertThrows(UlozeniException.class, () -> Ulozeni.nahraj(plan, "tento_soubor_neexistuje.txt"));
    }

    @Test
    void testNahrajPoskozenySoubor(@TempDir Path tempDir) throws IOException {
        Path soubor = tempDir.resolve("poskozena_hra.txt");
        Files.writeString(soubor, "NESMYSLNA_DATA\n123");

        HerniPlan plan = new HerniPlan();
        assertThrows(UlozeniException.class, () -> Ulozeni.nahraj(plan, soubor.toString()));
    }
}