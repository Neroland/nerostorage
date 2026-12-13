package za.co.neroland.nerostorage.storage;

/**
 * Bin capacity: base stacks x the item's max stack size x Core's capacity multiplier (1 + 0.5 per effective Capacity
 * module, at most 8, from {@code UpgradeModifiers#capacityMultiplier}). Rounded down, clamped to
 * {@link #MAX_CAPACITY}. Pure Java.
 */
public final class CapacityMath {

    /** Hard ceiling on what one bin may hold, so a count always fits an {@code int} with room to spare. */
    public static final int MAX_CAPACITY = 1 << 30;

    /** The capacity multiplier Core never exceeds. */
    public static final double MAX_MULTIPLIER = 8.0D;

    private CapacityMath() {
    }

    /**
     * Items of one kind a bin holds.
     *
     * @param baseStacks    the bin size's base stacks (at least 1)
     * @param maxStackSize  the stored item's max stack size (1..99; an empty bin uses 64)
     * @param multiplier    Core's capacity multiplier (clamped to 1..8)
     */
    public static int capacity(int baseStacks, int maxStackSize, double multiplier) {
        int stacks = Math.max(1, baseStacks);
        int stack = Math.max(1, Math.min(99, maxStackSize));
        double m = Double.isNaN(multiplier) ? 1.0D : Math.max(1.0D, Math.min(MAX_MULTIPLIER, multiplier));
        double total = Math.floor((double) stacks * stack * m);
        return (int) Math.min(MAX_CAPACITY, total);
    }

    /** Whether a module change that leaves {@code newCapacity} may go ahead while the bin holds {@code count}. */
    public static boolean fits(int count, int newCapacity) {
        return count <= newCapacity;
    }
}
