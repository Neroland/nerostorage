package za.co.neroland.nerostorage.storage;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class QuickStackRulesTest {

    @Test
    void onlyMainInventory() {
        assertFalse(QuickStackRules.isSourceSlot(0));
        assertFalse(QuickStackRules.isSourceSlot(8));
        assertTrue(QuickStackRules.isSourceSlot(9));
        assertTrue(QuickStackRules.isSourceSlot(35));
        assertFalse(QuickStackRules.isSourceSlot(36));
        assertFalse(QuickStackRules.isSourceSlot(40));
    }

    @Test
    void movesOnlyKnownKindsAndNeverNests() {
        assertTrue(QuickStackRules.moves(true, false));
        assertFalse(QuickStackRules.moves(false, false));
        assertFalse(QuickStackRules.moves(true, true));
    }

    @Test
    void room() {
        assertEquals(14, QuickStackRules.room(50, 64, 20));
        assertEquals(0, QuickStackRules.room(64, 64, 20));
        assertEquals(20, QuickStackRules.room(0, 64, 20));
    }
}
