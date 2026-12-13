package za.co.neroland.nerostorage.storage;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class SlotLocksTest {

    @Test
    void toggleAndCount() {
        SlotLocks locks = new SlotLocks(27);
        assertFalse(locks.isLocked(3));
        locks.toggle(3);
        locks.set(26, true);
        assertTrue(locks.isLocked(3));
        assertEquals(2, locks.count());
        locks.toggle(3);
        assertEquals(1, locks.count());
        assertFalse(locks.isLocked(-1));
        assertFalse(locks.isLocked(99));
    }

    @Test
    void wordsRoundTripThroughShortSafeValues() {
        SlotLocks locks = new SlotLocks(81);
        int[] locked = {0, 14, 15, 29, 30, 80};
        for (int i : locked) {
            locks.set(i, true);
        }
        int words = SlotLocks.words(81);
        assertEquals(6, words);
        int[] synced = new int[words];
        for (int w = 0; w < words; w++) {
            synced[w] = locks.word(w);
            assertTrue(synced[w] >= 0 && synced[w] < (1 << 15), "word fits a signed short");
        }
        for (int i = 0; i < 81; i++) {
            final int slot = i;
            boolean expected = java.util.Arrays.stream(locked).anyMatch(x -> x == slot);
            assertEquals(expected, SlotLocks.lockedIn(synced, slot), "slot " + slot);
        }
    }

    @Test
    void saveAndLoad() {
        SlotLocks locks = new SlotLocks(54);
        locks.set(7, true);
        locks.set(53, true);
        SlotLocks copy = new SlotLocks(54);
        copy.load(locks.toArray());
        assertTrue(copy.isLocked(7));
        assertTrue(copy.isLocked(53));
        assertEquals(2, copy.count());
        copy.load(new int[] {-4, 7, 999});
        assertEquals(1, copy.count());
    }
}
