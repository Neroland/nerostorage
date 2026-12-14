package za.co.neroland.nerostorage.storage;

import java.util.Arrays;

/**
 * Locked slots of a storage block. A locked slot is skipped by sorting, quick-stack, shift-click and automation; the
 * player still puts things in and takes them out by hand. Packed for the menu's data slots as 15-bit words, because a
 * menu data slot travels as a signed 16-bit value. Pure Java.
 */
public final class SlotLocks {

    /** Bits per synced word. */
    public static final int WORD_BITS = 15;

    private final boolean[] locked;

    public SlotLocks(int slots) {
        this.locked = new boolean[Math.max(0, slots)];
    }

    public int size() {
        return this.locked.length;
    }

    public boolean isLocked(int slot) {
        return slot >= 0 && slot < this.locked.length && this.locked[slot];
    }

    public void set(int slot, boolean value) {
        if (slot >= 0 && slot < this.locked.length) {
            this.locked[slot] = value;
        }
    }

    /** Flips one slot; returns the new state (false for an out-of-range slot). */
    public boolean toggle(int slot) {
        if (slot < 0 || slot >= this.locked.length) {
            return false;
        }
        this.locked[slot] = !this.locked[slot];
        return this.locked[slot];
    }

    public int count() {
        int n = 0;
        for (boolean b : this.locked) {
            if (b) {
                n++;
            }
        }
        return n;
    }

    public void clear() {
        Arrays.fill(this.locked, false);
    }

    /** Words needed to sync {@code slots} slots. */
    public static int words(int slots) {
        return (Math.max(0, slots) + WORD_BITS - 1) / WORD_BITS;
    }

    /** The 15-bit word {@code index}. */
    public int word(int index) {
        int value = 0;
        for (int bit = 0; bit < WORD_BITS; bit++) {
            if (this.isLocked(index * WORD_BITS + bit)) {
                value |= 1 << bit;
            }
        }
        return value;
    }

    /** Whether slot {@code slot} is locked in synced {@code words}. */
    public static boolean lockedIn(int[] words, int slot) {
        if (slot < 0) {
            return false;
        }
        int w = slot / WORD_BITS;
        return w < words.length && ((words[w] >> (slot % WORD_BITS)) & 1) != 0;
    }

    /** The locked slot indices, ascending (the saved form). */
    public int[] toArray() {
        int[] out = new int[this.count()];
        int i = 0;
        for (int slot = 0; slot < this.locked.length; slot++) {
            if (this.locked[slot]) {
                out[i++] = slot;
            }
        }
        return out;
    }

    /** Replaces the locks with {@code slots}; indices outside the range are dropped. */
    public void load(int[] slots) {
        this.clear();
        for (int slot : slots) {
            this.set(slot, true);
        }
    }
}
