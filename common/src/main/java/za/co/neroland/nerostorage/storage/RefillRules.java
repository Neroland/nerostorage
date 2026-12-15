package za.co.neroland.nerostorage.storage;

import java.util.List;

/**
 * The Refill Module: when the held hotbar stack runs out by use, which stack in the pack takes its place. Pure Java:
 * unit-tested on a plain JVM.
 */
public final class RefillRules {

    /** A stack that had at most this many items and is now gone ran out by use, not by being moved. */
    public static final int TRIGGER = 2;

    /** One pack slot as the refill sees it. */
    public record Candidate(boolean sameComponents, boolean sameItem, boolean damageable, int count, boolean locked) {
    }

    private RefillRules() {
    }

    /**
     * Whether the selected hotbar slot ran out by use: it held {@code previousCount} (1 to {@link #TRIGGER}) of a stack
     * last tick, is empty now, the player is in no container screen, carries nothing on the cursor and did not change
     * slot.
     */
    public static boolean ranOut(int previousCount, boolean nowEmpty, boolean sameSelectedSlot, boolean menuOpen,
            boolean carrying) {
        return nowEmpty && sameSelectedSlot && !menuOpen && !carrying && previousCount >= 1 && previousCount <= TRIGGER;
    }

    /**
     * The pack slot to refill from, or -1. An exact match (same item and components) with the most items wins; failing
     * that, a damageable item of the same kind (a fresh pickaxe for a broken one). Locked slots are never taken.
     */
    public static int choose(List<Candidate> slots) {
        int best = -1;
        int bestCount = 0;
        for (int i = 0; i < slots.size(); i++) {
            Candidate c = slots.get(i);
            if (c != null && !c.locked() && c.sameComponents() && c.count() > bestCount) {
                best = i;
                bestCount = c.count();
            }
        }
        if (best >= 0) {
            return best;
        }
        for (int i = 0; i < slots.size(); i++) {
            Candidate c = slots.get(i);
            if (c != null && !c.locked() && c.sameItem() && c.damageable() && c.count() > 0) {
                return i;
            }
        }
        return -1;
    }
}
