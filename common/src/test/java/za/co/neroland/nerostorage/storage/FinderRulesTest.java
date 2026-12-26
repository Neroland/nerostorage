package za.co.neroland.nerostorage.storage;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;

import org.junit.jupiter.api.Test;

import za.co.neroland.nerostorage.storage.FinderRules.SneakUse;

class FinderRulesTest {

    @Test
    void sizesFromTheNetworkAreBounded() {
        assertEquals(0, FinderRules.checkedSize(0, 4));
        assertEquals(4, FinderRules.checkedSize(4, 4));
        assertThrows(IllegalArgumentException.class, () -> FinderRules.checkedSize(5, 4));
        assertThrows(IllegalArgumentException.class, () -> FinderRules.checkedSize(-1, 4));
    }

    @Test
    void sneakUse() {
        assertEquals(SneakUse.SAMPLE, FinderRules.sneakUse(true, true));
        assertEquals(SneakUse.SAMPLE, FinderRules.sneakUse(true, false));
        assertEquals(SneakUse.REPEAT, FinderRules.sneakUse(false, true));
        assertEquals(SneakUse.OPEN, FinderRules.sneakUse(false, false));
    }

    @Test
    void theRadiusIsASphere() {
        assertTrue(FinderRules.inside(32, 0, 0, 32));
        assertFalse(FinderRules.inside(32, 1, 0, 32));
        assertFalse(FinderRules.inside(60_000_000, 0, 60_000_000, 64));
    }

    @Test
    void nearestFirstAndCapped() {
        assertEquals(List.of(1, 2), FinderRules.nearest(List.of(9, 2, 5, 1), i -> i, 2));
        assertEquals(List.of(1, 2, 5, 9), FinderRules.nearest(List.of(9, 2, 5, 1), i -> i, 10));
    }

    @Test
    void countsNeverOverflow() {
        assertEquals(5, FinderRules.add(2, 3));
        assertEquals(Integer.MAX_VALUE, FinderRules.add(Integer.MAX_VALUE, 1));
    }

    @Test
    void theOutlineFadesOut() {
        assertEquals(0, FinderRules.strength(0));
        assertEquals(0, FinderRules.strength(-3));
        for (int left = 1; left <= FinderRules.SHOW_TICKS; left++) {
            float s = FinderRules.strength(left);
            assertTrue(s > 0 && s <= 1.0001F);
        }
        assertTrue(FinderRules.strength(5) < FinderRules.strength(FinderRules.FADE_TICKS + 5));
    }
}
