package za.co.neroland.nerostorage.lost;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import java.util.UUID;

import org.junit.jupiter.api.Test;

import za.co.neroland.nerostorage.storage.LostPackRules;

class PackRecordTableTest {

    private static final UUID A = new UUID(1, 1);
    private static final UUID B = new UUID(2, 2);
    private static final long DAY = LostPackRules.DAY_MILLIS;

    @Test
    void retentionRules() {
        assertEquals(DAY, LostPackRules.retentionMillis(0));
        assertEquals(30 * DAY, LostPackRules.retentionMillis(99));
        assertEquals(7 * DAY, LostPackRules.retentionMillis(7));
        assertTrue(LostPackRules.expired(0, 7 * DAY, 7 * DAY));
        assertFalse(LostPackRules.expired(0, 7 * DAY - 1, 7 * DAY));
        assertFalse(LostPackRules.expired(10 * DAY, 0, 7 * DAY));
        assertTrue(LostPackRules.sweepDue(0, LostPackRules.SWEEP_MILLIS));
        assertFalse(LostPackRules.sweepDue(0, 1));
        assertTrue(LostPackRules.sweepDue(100, 0));
    }

    @Test
    void markersAreOwnerScopedAndCapped() {
        PackRecordTable table = new PackRecordTable();
        long first = table.addMarker(A, "minecraft:overworld", 1, 64, 2, 0);
        table.addMarker(B, "minecraft:overworld", 9, 64, 9, 0);
        table.addMarker(A, "minecraft:the_nether", 3, 40, 3, 5);
        assertEquals(1, table.markersOf(A, "minecraft:overworld").size());
        assertEquals(2, table.markersOf(A).size());
        assertTrue(table.markersOf(B, "minecraft:the_nether").isEmpty());
        for (int i = 0; i < LostPackRules.MAX_MARKERS; i++) {
            table.addMarker(A, "minecraft:overworld", i, 64, i, 10 + i);
        }
        assertEquals(LostPackRules.MAX_MARKERS, table.markersOf(A).size());
        assertTrue(table.marker(first).isEmpty(), "the oldest went first");
        assertEquals(1, table.markersOf(B).size());
    }

    @Test
    void pickupSweepAndErasure() {
        PackRecordTable table = new PackRecordTable();
        long marker = table.addMarker(A, "minecraft:overworld", 1, 2, 3, 0);
        long old = table.addMarker(B, "minecraft:overworld", 1, 2, 3, 0);
        long camp = table.addCamp(A, 0);
        assertTrue(table.removeMarker(marker));
        assertFalse(table.removeMarker(marker));
        assertFalse(table.sweep(6 * DAY, 7, 30));
        assertTrue(table.sweep(7 * DAY, 7, 30));
        assertTrue(table.marker(old).isEmpty());
        assertTrue(table.camp(camp).isPresent());
        assertTrue(table.sweep(30 * DAY, 7, 30));
        assertTrue(table.camp(camp).isEmpty(), "the camp lock lapsed");

        table.addMarker(A, "minecraft:overworld", 1, 2, 3, 0);
        table.addCamp(A, 0);
        table.addMarker(B, "minecraft:overworld", 1, 2, 3, 0);
        assertTrue(table.mentions(A));
        assertTrue(table.erase(A));
        assertFalse(table.mentions(A));
        assertTrue(table.mentions(B));
        assertFalse(table.erase(A));
    }

    @Test
    void idsNeverRepeatAfterReload() {
        PackRecordTable table = new PackRecordTable();
        long a = table.addMarker(A, "d", 0, 0, 0, 0);
        long b = table.addCamp(A, 0);
        PackRecordTable reloaded = new PackRecordTable(table.markers(), table.camps(), 0);
        long c = reloaded.addMarker(A, "d", 0, 0, 0, 0);
        assertTrue(c > a && c > b);
        assertEquals(List.of(a, c), reloaded.markersOf(A).stream().map(PackRecordTable.Marker::id).toList());
    }
}
