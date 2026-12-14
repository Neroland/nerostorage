package za.co.neroland.nerostorage.storage;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class CampRulesTest {

    @Test
    void pitchDecision() {
        assertEquals(CampRules.Pitch.OK, CampRules.pitch(true, true, true, true, 0));
        assertEquals(CampRules.Pitch.DISABLED, CampRules.pitch(false, true, true, true, 0));
        assertEquals(CampRules.Pitch.PROTECTED, CampRules.pitch(true, false, false, false, 0));
        assertEquals(CampRules.Pitch.NO_ROOM, CampRules.pitch(true, false, true, true, 0));
        assertEquals(CampRules.Pitch.NO_GROUND, CampRules.pitch(true, true, false, true, 0));
        assertEquals(CampRules.Pitch.TOO_MANY, CampRules.pitch(true, true, true, true, CampRules.MAX_CAMPS));
        assertEquals("nerostorage.camp.no_room", CampRules.message(CampRules.Pitch.NO_ROOM));
    }

    @Test
    void access() {
        assertTrue(CampRules.mayAccess(true, true, false));
        assertTrue(CampRules.mayAccess(true, false, true));
        assertFalse(CampRules.mayAccess(true, false, false));
        assertTrue(CampRules.mayAccess(false, false, false));
    }

    @Test
    void layout() {
        assertArrayEquals(new int[][] {{0, -1}, {0, -2}, {0, -3}}, CampRules.cells(0, -1));
        assertArrayEquals(new int[][] {{1, 0}, {2, 0}, {3, 0}}, CampRules.cells(1, 0));
    }

    @Test
    void lockClamped() {
        assertEquals(LostPackRules.DAY_MILLIS, CampRules.lockMillis(0));
        assertEquals(90 * LostPackRules.DAY_MILLIS, CampRules.lockMillis(1000));
    }
}
