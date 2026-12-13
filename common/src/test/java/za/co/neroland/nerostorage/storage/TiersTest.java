package za.co.neroland.nerostorage.storage;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class TiersTest {

    @Test
    void crateTiers() {
        assertEquals(27, CrateTier.BASIC.slots());
        assertEquals(54, CrateTier.REINFORCED.slots());
        assertEquals(81, CrateTier.HEAVY.slots());
        assertEquals(CrateTier.REINFORCED, CrateTier.BASIC.next());
        assertNull(CrateTier.HEAVY.next());
        assertEquals(CrateTier.HEAVY, CrateTier.byId("heavy_freight_crate"));
        // Every lock toggle button id (16 + slot) fits a signed byte on the old menu-button packet.
        assertTrue(16 + CrateTier.HEAVY.slots() - 1 <= 127);
    }

    @Test
    void binSizes() {
        assertEquals(32, BinSize.SMALL.baseStacks());
        assertEquals(512, BinSize.LARGE.baseStacks());
        assertEquals(BinSize.MEDIUM, BinSize.byId("bulk_bin"));
        assertNull(BinSize.byId("nope"));
    }
}
