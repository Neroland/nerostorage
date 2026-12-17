package za.co.neroland.nerostorage.storage;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

import za.co.neroland.nerostorage.storage.TetherRules.Outcome;

class TetherRulesTest {

    @Test
    void precedence() {
        assertEquals(Outcome.NOTHING, TetherRules.onDeath(false, true, true, true, true));
        // The server setting keeps the pack and spends no charm.
        assertEquals(Outcome.KEPT_BY_SERVER, TetherRules.onDeath(true, true, true, true, true));
        // An inventory charm is spent before one in the pack.
        assertEquals(Outcome.KEPT_BY_INVENTORY_TETHER, TetherRules.onDeath(true, false, true, true, true));
        assertEquals(Outcome.KEPT_BY_PACK_TETHER, TetherRules.onDeath(true, false, true, false, true));
        assertEquals(Outcome.DROPS, TetherRules.onDeath(true, false, true, false, false));
        // The config switch turns the charm off.
        assertEquals(Outcome.DROPS, TetherRules.onDeath(true, false, false, true, true));
    }

    @Test
    void keeps() {
        assertTrue(TetherRules.keeps(Outcome.KEPT_BY_SERVER));
        assertTrue(TetherRules.keeps(Outcome.KEPT_BY_INVENTORY_TETHER));
        assertTrue(TetherRules.keeps(Outcome.KEPT_BY_PACK_TETHER));
        assertFalse(TetherRules.keeps(Outcome.DROPS));
        assertFalse(TetherRules.keeps(Outcome.NOTHING));
    }
}
