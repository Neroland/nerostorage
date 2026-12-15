package za.co.neroland.nerostorage.storage;

import java.util.List;

/**
 * The back slot and field pack rules, as plain decisions so they are unit-tested on a plain JVM: whether the back
 * slot is open, what a Pack Harness does, what a death drops, how the synced back-slot byte is packed and where a
 * pack's stored stacks land when it is opened.
 */
public final class PackRules {

    /** The synced byte: bits 0 to 2 hold the worn tier's code, bit 3 the unlock flag. */
    private static final int TIER_MASK = 0b0111;
    private static final int UNLOCKED_BIT = 0b1000;

    private PackRules() {
    }

    /** What using a Pack Harness does. */
    public enum HarnessUse {
        /** The back slot was locked: it opens and the harness is used up. */
        UNLOCK,
        /** The back slot is already open for this player; the harness stays. */
        ALREADY_OPEN,
        /** The server does not lock the back slot; the harness stays. */
        NOT_NEEDED
    }

    /** Whether the back slot takes a pack: always when the server does not require a harness, else once unlocked. */
    public static boolean backSlotOpen(boolean requiresHarness, boolean unlocked) {
        return !requiresHarness || unlocked;
    }

    /** Whether {@code stack} may go into the back slot: only a pack, and only while the slot is open. */
    public static boolean mayWear(boolean isPack, boolean requiresHarness, boolean unlocked) {
        return isPack && backSlotOpen(requiresHarness, unlocked);
    }

    public static HarnessUse useHarness(boolean requiresHarness, boolean unlocked) {
        if (!requiresHarness) {
            return HarnessUse.NOT_NEEDED;
        }
        return unlocked ? HarnessUse.ALREADY_OPEN : HarnessUse.UNLOCK;
    }

    /**
     * Whether a death drops the worn pack. It drops with the rest of the inventory unless the game keeps the
     * inventory or the server keeps packs ({@code keepPackOnDeath}).
     */
    public static boolean dropsOnDeath(boolean keepInventory, boolean keepPackOnDeath, boolean wearing) {
        return wearing && !keepInventory && !keepPackOnDeath;
    }

    /** Packs the synced back-slot byte. {@code tierCode} is 0 for no pack. */
    public static byte syncByte(int tierCode, boolean unlocked) {
        return (byte) ((tierCode & TIER_MASK) | (unlocked ? UNLOCKED_BIT : 0));
    }

    public static int tierCodeOf(byte sync) {
        return sync & TIER_MASK;
    }

    public static boolean unlockedOf(byte sync) {
        return (sync & UNLOCKED_BIT) != 0;
    }

    /**
     * Where each stored stack lands in a pack of {@code size} slots. A stack keeps its recorded slot when that slot
     * exists and is still free; any other stack (a slot past the end, or a repeated slot, which only edited data can
     * hold) takes the first free slot. A stack that finds no room gets {@code -1}: the caller hands it to the player
     * rather than losing it. Returns one target per input, in order.
     */
    public static int[] place(List<Integer> recorded, int size) {
        int[] out = new int[recorded.size()];
        boolean[] used = new boolean[Math.max(size, 0)];
        for (int i = 0; i < recorded.size(); i++) {
            int slot = recorded.get(i);
            if (slot >= 0 && slot < size && !used[slot]) {
                used[slot] = true;
                out[i] = slot;
            } else {
                out[i] = -2;
            }
        }
        int next = 0;
        for (int i = 0; i < out.length; i++) {
            if (out[i] != -2) {
                continue;
            }
            while (next < size && used[next]) {
                next++;
            }
            if (next < size) {
                used[next] = true;
                out[i] = next;
            } else {
                out[i] = -1;
            }
        }
        return out;
    }

    /** Whether an upgrade from {@code from} to {@code to} keeps every slot (the target is never smaller). */
    public static boolean upgradeKeepsSlots(PackTier from, PackTier to) {
        return to != null && from.next() == to && to.slots() >= from.slots();
    }
}
