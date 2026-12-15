package za.co.neroland.nerostorage.storage;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;

import org.junit.jupiter.api.Test;

class PackRulesTest {

    @Test
    void tierTable() {
        assertEquals(18, PackTier.SATCHEL.slots());
        assertEquals(27, PackTier.FIELD_PACK.slots());
        assertEquals(45, PackTier.EXPEDITION_PACK.slots());
        assertEquals(63, PackTier.VOID_PACK.slots());
        assertEquals(PackTier.FIELD_PACK, PackTier.SATCHEL.next());
        assertEquals(PackTier.VOID_PACK, PackTier.EXPEDITION_PACK.next());
        assertNull(PackTier.VOID_PACK.next());
        assertEquals(PackTier.VOID_PACK, PackTier.byId("void_pack"));
        assertNull(PackTier.byId("chest"));
        // Every lock toggle button id (16 + slot) fits a signed byte on the old menu-button packet.
        assertTrue(16 + PackTier.VOID_PACK.slots() - 1 <= 127);
        for (PackTier tier : PackTier.values()) {
            assertEquals(tier, PackTier.byCode(tier.code()));
            assertTrue(tier.code() >= 1 && tier.code() <= 7, "fits the three tier bits");
        }
        assertNull(PackTier.byCode(0));
        assertNull(PackTier.byCode(5));
    }

    @Test
    void upgradesNeverShrink() {
        for (PackTier tier : PackTier.values()) {
            if (tier.next() != null) {
                assertTrue(PackRules.upgradeKeepsSlots(tier, tier.next()));
                assertTrue(tier.next().slots() > tier.slots());
            }
        }
        assertFalse(PackRules.upgradeKeepsSlots(PackTier.SATCHEL, PackTier.VOID_PACK));
        assertFalse(PackRules.upgradeKeepsSlots(PackTier.VOID_PACK, null));
    }

    @Test
    void backSlotUnlock() {
        assertTrue(PackRules.backSlotOpen(false, false));
        assertFalse(PackRules.backSlotOpen(true, false));
        assertTrue(PackRules.backSlotOpen(true, true));
        assertTrue(PackRules.mayWear(true, true, true));
        assertFalse(PackRules.mayWear(true, true, false));
        assertFalse(PackRules.mayWear(false, false, true));
        assertEquals(PackRules.HarnessUse.UNLOCK, PackRules.useHarness(true, false));
        assertEquals(PackRules.HarnessUse.ALREADY_OPEN, PackRules.useHarness(true, true));
        assertEquals(PackRules.HarnessUse.NOT_NEEDED, PackRules.useHarness(false, false));
    }

    @Test
    void deathDrop() {
        assertTrue(PackRules.dropsOnDeath(false, false, true));
        assertFalse(PackRules.dropsOnDeath(true, false, true));
        assertFalse(PackRules.dropsOnDeath(false, true, true));
        assertFalse(PackRules.dropsOnDeath(false, false, false));
    }

    @Test
    void syncByteRoundTrips() {
        for (int code = 0; code <= 4; code++) {
            for (boolean unlocked : new boolean[] {false, true}) {
                byte b = PackRules.syncByte(code, unlocked);
                assertEquals(code, PackRules.tierCodeOf(b));
                assertEquals(unlocked, PackRules.unlockedOf(b));
            }
        }
    }

    @Test
    void placementKeepsSlotsAndNeverLosesAStack() {
        assertArrayEquals(new int[] {0, 5, 17}, PackRules.place(List.of(0, 5, 17), 18));
        // A repeated slot and one past the end move to the first free slots.
        assertArrayEquals(new int[] {0, 1, 2}, PackRules.place(List.of(0, 0, 40), 18));
        // No room left: -1, so the caller hands the stack to the player.
        assertArrayEquals(new int[] {0, 1, -1}, PackRules.place(List.of(0, 1, 1), 2));
        assertArrayEquals(new int[0], PackRules.place(List.of(), 18));
    }
}
