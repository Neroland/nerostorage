package za.co.neroland.nerostorage.storage;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;
import za.co.neroland.nerostorage.storage.StorageSort.Entry;
import za.co.neroland.nerostorage.storage.StorageSort.Mode;
import za.co.neroland.nerostorage.storage.StorageSort.Placement;

class StorageSortTest {

    private static final Entry STONE_A = new Entry(4, 1, 30, 64, "Stone", "minecraft");
    private static final Entry STONE_B = new Entry(9, 1, 50, 64, "Stone", "minecraft");
    private static final Entry APPLE = new Entry(2, 2, 5, 64, "Apple", "minecraft");
    private static final Entry ALLOY = new Entry(7, 3, 3, 64, "Nero Alloy", "nerolandcore");
    private static final Entry SWORD = new Entry(0, 4, 1, 1, "Sword", "minecraft");

    private static Map<Integer, Placement> bySlot(List<Placement> plan) {
        Map<Integer, Placement> map = new HashMap<>();
        plan.forEach(p -> map.put(p.slot(), p));
        return map;
    }

    @Test
    void mergesAndSortsByName() {
        List<Placement> plan = StorageSort.plan(27, List.of(STONE_A, STONE_B, APPLE, ALLOY, SWORD),
                new SlotLocks(27), Mode.NAME);
        Map<Integer, Placement> s = bySlot(plan);
        assertEquals(27, plan.size());
        assertEquals(2, s.get(0).variant());
        assertEquals(3, s.get(1).variant());
        assertEquals(1, s.get(2).variant());
        assertEquals(64, s.get(2).count());
        assertEquals(1, s.get(3).variant());
        assertEquals(16, s.get(3).count());
        assertEquals(4, s.get(4).variant());
        assertEquals(-1, s.get(5).variant());
    }

    @Test
    void countAndModOrders() {
        Map<Integer, Placement> count = bySlot(StorageSort.plan(27, List.of(APPLE, STONE_A, ALLOY),
                new SlotLocks(27), Mode.COUNT));
        assertEquals(1, count.get(0).variant());
        assertEquals(2, count.get(1).variant());
        assertEquals(3, count.get(2).variant());

        Map<Integer, Placement> mod = bySlot(StorageSort.plan(27, List.of(ALLOY, STONE_A, APPLE),
                new SlotLocks(27), Mode.MOD));
        assertEquals(2, mod.get(0).variant());
        assertEquals(1, mod.get(1).variant());
        assertEquals(3, mod.get(2).variant());
    }

    @Test
    void lockedSlotsAreKeptAndSkipped() {
        SlotLocks locks = new SlotLocks(27);
        locks.set(0, true);
        locks.set(2, true);
        List<Placement> plan = StorageSort.plan(27, List.of(SWORD, APPLE, STONE_A), locks, Mode.NAME);
        Map<Integer, Placement> s = bySlot(plan);
        assertEquals(25, plan.size());
        assertTrue(!s.containsKey(0) && !s.containsKey(2));
        // The sword (slot 0) and the apple (slot 2) are locked in place; only the stone moves, to slot 1.
        assertEquals(1, s.get(1).variant());
        assertEquals(30, s.get(1).count());
        assertEquals(-1, s.get(3).variant());
    }

    @Test
    void totalCountsArePreserved() {
        List<Entry> entries = List.of(STONE_A, STONE_B, APPLE, ALLOY, SWORD,
                new Entry(10, 1, 64, 64, "Stone", "minecraft"));
        List<Placement> plan = StorageSort.plan(27, entries, new SlotLocks(27), Mode.COUNT);
        long before = entries.stream().mapToLong(Entry::count).sum();
        long after = plan.stream().filter(p -> p.variant() >= 0).mapToLong(Placement::count).sum();
        assertEquals(before, after);
    }

    @Test
    void modeByIndex() {
        assertEquals(Mode.NAME, Mode.byIndex(0));
        assertEquals(Mode.MOD, Mode.byIndex(2));
        assertEquals(null, Mode.byIndex(3));
    }
}
