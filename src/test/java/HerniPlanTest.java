import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class HerniPlanTest {

    @Test
    void vezmiAPolozMeniInventar() {
        HerniPlan plan = new HerniPlan();
        plan.vezmi(Predmet.KLIC);
        assertTrue(plan.getInventar().contains(Predmet.KLIC));
        assertTrue(plan.poloz(Predmet.KLIC));
        assertFalse(plan.poloz(Predmet.KLIC));
        assertTrue(plan.getInventar().isEmpty());
    }

    @Test
    void ulozeniANahraniZachovaStav(@TempDir Path dir) throws Exception {
        String soubor = dir.resolve("hra.txt").toString();
        HerniPlan a = new HerniPlan();
        a.vezmi(Predmet.KLIC);
        a.setLokace(Lokace.CHODBA);
        a.setStav(StavHry.MA_KLIC);
        Ulozeni.uloz(a, soubor);

        HerniPlan b = new HerniPlan();
        Ulozeni.nahraj(b, soubor);
        assertEquals(Lokace.CHODBA, b.getLokace());
        assertEquals(StavHry.MA_KLIC, b.getStav());
        assertEquals(a.getInventar(), b.getInventar());
    }

    @Test
    void prazdnyInventarSeNacte(@TempDir Path dir) throws Exception {
        String soubor = dir.resolve("hra.txt").toString();
        Ulozeni.uloz(new HerniPlan(), soubor);
        HerniPlan b = new HerniPlan();
        b.vezmi(Predmet.KLIC);
        Ulozeni.nahraj(b, soubor);
        assertTrue(b.getInventar().isEmpty());
    }

    @Test
    void chybejiciSouborVyhodiVyjimku() {
        assertThrows(UlozeniException.class,
                () -> Ulozeni.nahraj(new HerniPlan(), "neexistuje.txt"));
    }

    @Test
    void poskozenySouborNezmeniPlan(@TempDir Path dir) throws Exception {
        Path f = dir.resolve("hra.txt");
        Files.write(f, List.of("CHODBA", "MA_KLIC", "NEEXISTUJE"));
        HerniPlan p = new HerniPlan();
        assertThrows(UlozeniException.class, () -> Ulozeni.nahraj(p, f.toString()));
        assertEquals(Lokace.POKOJ_315, p.getLokace());
        assertEquals(StavHry.ZACATEK, p.getStav());
    }
}
