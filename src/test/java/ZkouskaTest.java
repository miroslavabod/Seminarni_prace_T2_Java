import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ZkouskaTest {

    @Test
    void testPrubehZkouskyASpatneOdpovedi() {
        Zkouska zkouska = new Zkouska();
        assertFalse(zkouska.jeHotova());

        // Špatná odpověď neposune index
        assertEquals("Špatně, zkus to znovu.", zkouska.odpovez("999"));
        assertEquals(0, zkouska.getIndex());

        assertEquals("Špatně, zkus to znovu.", zkouska.odpovez("abc"));
        assertEquals(0, zkouska.getIndex());

        // Správné odpovědi
        zkouska.odpovez("50");
        assertEquals(1, zkouska.getIndex());
        zkouska.odpovez("27");
        assertEquals(2, zkouska.getIndex());
        zkouska.odpovez("27");

        assertTrue(zkouska.jeHotova());
        // Odpověď po dokončení zkoušky
        assertEquals("Zkoušku už máš hotovou.", zkouska.odpovez("123"));
    }

    @Test
    void testNeplatnyIndex() {
        Zkouska zkouska = new Zkouska();
        assertThrows(IllegalArgumentException.class, () -> zkouska.setIndex(-1));
        assertThrows(IllegalArgumentException.class, () -> zkouska.setIndex(4));
    }
}