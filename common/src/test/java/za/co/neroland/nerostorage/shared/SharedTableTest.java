package za.co.neroland.nerostorage.shared;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import java.util.UUID;

import org.junit.jupiter.api.Test;

class SharedTableTest {

    private static final UUID A = new UUID(5, 1);
    private static final UUID B = new UUID(5, 2);
    private static final long DAY = 24L * 60L * 60L * 1000L;

    /** Slot locks stand in for items: they keep a row alive without the game's registries. */
    private static SharedTable.Compartment locks(long locker, UUID player, long used) {
        return new SharedTable.Compartment(locker, player, List.of(), List.of(1), used);
    }

    @Test
    void idsAreNeverReused() {
        SharedTable table = new SharedTable();
        long first = table.newId();
        table.own(first, A, 0L);
        table.removeBlock(first);
        assertTrue(table.newId() > first);
        SharedTable loaded = new SharedTable(1L, List.of(new SharedTable.Access(7L, A, List.of(), 0L)), List.of(),
                List.of(locks(12L, A, 0L)));
        assertEquals(13L, loaded.newId(), "a lost counter still clears every id in use");
    }

    @Test
    void aRemovedBlockTakesItsRowsAlong() {
        SharedTable table = new SharedTable();
        long id = table.newId();
        table.own(id, A, 0L);
        table.claim(id, B, 100L);
        assertEquals(100L, table.claimedUntil(id, B));
        assertTrue(table.removeBlock(id));
        assertFalse(table.mentions(A));
        assertFalse(table.mentions(B));
        assertFalse(table.removeBlock(id));
    }

    @Test
    void anEmptyCompartmentLeavesNoRow() {
        SharedTable table = new SharedTable();
        table.put(locks(3L, A, 0L));
        assertEquals(1, table.lockersOf(A));
        table.put(new SharedTable.Compartment(3L, A, List.of(), List.of(), 0L));
        assertFalse(table.mentions(A));
    }

    @Test
    void aLockerNobodyFilledLeavesNothingLoose() {
        SharedTable table = new SharedTable();
        table.put(locks(3L, A, 0L));
        table.put(locks(4L, A, 0L));
        assertTrue(table.loosen(3L));
        assertEquals(1, table.lockersOf(A), "the other locker stays");
        assertTrue(table.compartment(SharedTable.LOOSE, A).isEmpty(), "locks alone are not kept");
        assertFalse(table.loosen(SharedTable.LOOSE));
    }

    @Test
    void theSweepDropsFinishedWaitsAndOldRows() {
        SharedTable table = new SharedTable();
        long old = table.newId();
        long fresh = table.newId();
        table.own(old, A, 0L);
        table.own(fresh, B, 40 * DAY);
        table.claim(fresh, A, 40 * DAY);
        table.put(locks(9L, A, 0L));
        assertTrue(table.sweep(41 * DAY, 30));
        assertFalse(table.mentions(A));
        assertTrue(table.mentions(B));
        assertFalse(table.sweep(9_999 * DAY, 0), "0 days keeps rows for ever");
    }

    @Test
    void useRenewsARow() {
        SharedTable table = new SharedTable();
        long id = table.newId();
        table.own(id, A, 0L);
        assertFalse(table.touch(id, DAY - 1));
        assertTrue(table.touch(id, 20 * DAY));
        assertFalse(table.sweep(45 * DAY, 30));
        assertTrue(table.mentions(A));
    }
}
