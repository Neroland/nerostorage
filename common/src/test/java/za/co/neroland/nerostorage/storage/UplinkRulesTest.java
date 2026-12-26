package za.co.neroland.nerostorage.storage;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

import za.co.neroland.nerostorage.storage.UplinkRules.Notices;
import za.co.neroland.nerostorage.storage.UplinkRules.Problem;
import za.co.neroland.nerostorage.storage.UplinkRules.State;

class UplinkRulesTest {

    @Test
    void range() {
        assertEquals(32, UplinkRules.range(32, 0));
        assertEquals(64, UplinkRules.range(32, 2));
        assertEquals(1, UplinkRules.range(0, -1));
        assertTrue(UplinkRules.inRange(32 * 32, 32));
        assertFalse(UplinkRules.inRange(32 * 32 + 0.1, 32));
    }

    @Test
    void firstReasonWins() {
        assertEquals(State.NO_MOD, UplinkRules.reach(false, false, false, false, false));
        assertEquals(State.DISABLED, UplinkRules.reach(true, false, true, true, true));
        assertEquals(State.UNLINKED, UplinkRules.reach(true, true, false, false, false));
        assertEquals(State.OTHER_DIMENSION, UplinkRules.reach(true, true, true, false, false));
        assertEquals(State.OUT_OF_RANGE, UplinkRules.reach(true, true, true, true, false));
        assertEquals(State.READY, UplinkRules.reach(true, true, true, true, true));
        for (State state : State.values()) {
            assertEquals(state, State.byOrdinal(state.ordinal()));
        }
        assertEquals(State.UNLINKED, State.byOrdinal(99));
    }

    @Test
    void whatIsTold() {
        assertNull(UplinkRules.problem(State.READY));
        assertNull(UplinkRules.problem(State.NO_MOD));
        assertNull(UplinkRules.problem(State.UNLINKED));
        assertEquals(Problem.OUT_OF_RANGE, UplinkRules.problem(State.UNLOADED));
        assertEquals(Problem.LOST, UplinkRules.problem(State.NO_NETWORK));
        assertEquals(Problem.LOST, UplinkRules.problem(State.NO_ACCESS));
    }

    @Test
    void whatIsSent() {
        assertTrue(UplinkRules.maySend(false, false, false));
        assertFalse(UplinkRules.maySend(true, false, false), "packs and pouches stay");
        assertFalse(UplinkRules.maySend(false, true, false), "a lost pack stays");
        assertFalse(UplinkRules.maySend(false, false, true), "named and enchanted items stay");
        assertTrue(UplinkRules.maySendSlot(false, false, true));
        assertFalse(UplinkRules.maySendSlot(false, true, true), "locked slots stay");
        assertFalse(UplinkRules.maySendSlot(true, false, true));
    }

    @Test
    void takesExactlyWhatWasAccepted() {
        assertEquals(12, UplinkRules.accepted(12, 64));
        assertEquals(64, UplinkRules.accepted(9_000_000_000L, 64));
        assertEquals(0, UplinkRules.accepted(-1, 64));
    }

    @Test
    void noticesAreRare() {
        Notices notices = new Notices();
        assertTrue(notices.tell(Problem.OUT_OF_RANGE, 1_000));
        assertFalse(notices.tell(Problem.FULL, 1_100), "one notice in ten seconds");
        assertTrue(notices.tell(Problem.FULL, 1_200));
        assertFalse(notices.tell(Problem.FULL, 7_199));
        assertTrue(notices.tell(Problem.FULL, 7_200));
        assertFalse(notices.tell(Problem.OUT_OF_RANGE, 50_000), "out of range is told once until items went through");
        notices.sent();
        assertTrue(notices.tell(Problem.OUT_OF_RANGE, 50_001));
    }
}
