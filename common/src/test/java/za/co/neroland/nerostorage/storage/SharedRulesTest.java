package za.co.neroland.nerostorage.storage;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import org.junit.jupiter.api.Test;

import za.co.neroland.nerostorage.storage.SharedRules.Role;

class SharedRulesTest {

    private static final UUID OWNER = new UUID(1, 1);
    private static final UUID HELPER = new UUID(1, 2);
    private static final UUID STRANGER = new UUID(1, 3);
    private static final long MINUTE = 60_000L;
    private static final long DAY = 24 * 60 * MINUTE;

    @Test
    void rolesFollowTheOwnersList() {
        List<UUID> helpers = List.of(HELPER);
        assertEquals(Role.OWNER, SharedRules.role(OWNER, helpers, OWNER, false));
        assertEquals(Role.HELPER, SharedRules.role(OWNER, helpers, HELPER, false));
        assertEquals(Role.VISITOR, SharedRules.role(OWNER, helpers, STRANGER, false));
        assertEquals(Role.OWNER, SharedRules.role(OWNER, helpers, STRANGER, true), "operators act as the owner");
        assertEquals(Role.CLAIMS, SharedRules.role(null, List.of(), STRANGER, false));
    }

    @Test
    void visitorsNeitherOpenNorBreak() {
        assertTrue(Role.OWNER.opensStorage());
        assertTrue(Role.HELPER.opensStorage());
        assertFalse(Role.VISITOR.opensStorage());
        assertFalse(Role.CLAIMS.opensStorage());
        assertFalse(SharedRules.mayBreak(Role.VISITOR));
        assertTrue(SharedRules.mayBreak(Role.OWNER));
        assertTrue(SharedRules.mayBreak(Role.CLAIMS));
    }

    @Test
    void theListIsCappedAndHoldsNobodyTwice() {
        assertTrue(SharedRules.mayAddHelper(OWNER, List.of(), HELPER));
        assertFalse(SharedRules.mayAddHelper(OWNER, List.of(HELPER), HELPER));
        assertFalse(SharedRules.mayAddHelper(OWNER, List.of(), OWNER));
        assertFalse(SharedRules.mayAddHelper(null, List.of(), HELPER));
        List<UUID> full = new ArrayList<>();
        for (int i = 0; i < SharedRules.MAX_HELPERS; i++) {
            full.add(new UUID(2, i));
        }
        assertFalse(SharedRules.mayAddHelper(OWNER, full, HELPER));
    }

    @Test
    void theWaitStepsRoundAndCountsDown() {
        int wait = SharedRules.DEFAULT_WAIT;
        assertEquals(DAY, SharedRules.nextKitAt(0L, wait));
        for (int i = 0; i < SharedRules.waitChoices(); i++) {
            wait = SharedRules.nextWait(wait);
        }
        assertEquals(SharedRules.DEFAULT_WAIT, wait);
        assertEquals(SharedRules.DEFAULT_WAIT, SharedRules.waitIndex(-1));
        assertEquals(SharedRules.DEFAULT_WAIT, SharedRules.waitIndex(99));
        assertEquals(0, SharedRules.minutesLeft(MINUTE, MINUTE));
        assertEquals(1, SharedRules.minutesLeft(MINUTE + 1, MINUTE));
        assertEquals(60, SharedRules.minutesLeft(60 * MINUTE, 0L));
    }

    @Test
    void kitsAreCountedWhole() {
        assertEquals(3, SharedRules.kits(new int[] {8, 4}, new int[] {64, 15}));
        assertEquals(0, SharedRules.kits(new int[] {8, 4}, new int[] {64, 3}));
        assertEquals(0, SharedRules.kits(new int[0], new int[0]), "an empty kit is never available");
    }

    @Test
    void rowsOutliveOnlyTheirDays() {
        assertFalse(SharedRules.expired(0L, 30 * DAY, 30));
        assertTrue(SharedRules.expired(0L, 30 * DAY + 1, 30));
        assertFalse(SharedRules.expired(0L, 9_999 * DAY, 0), "0 keeps rows");
        assertTrue(SharedRules.worthTouching(0L, DAY));
        assertFalse(SharedRules.worthTouching(0L, DAY - 1));
        assertTrue(SharedRules.mayUseAnotherLocker(SharedRules.MAX_COMPARTMENTS - 1));
        assertFalse(SharedRules.mayUseAnotherLocker(SharedRules.MAX_COMPARTMENTS));
    }
}
