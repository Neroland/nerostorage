package za.co.neroland.nerostorage.storage;

/**
 * The Compactor Module: which crafting recipes it may run. Only a full 3x3 or 2x2 grid of one item that makes exactly one
 * different item, and only when that item crafts straight back into the same number of the source, so compacting
 * never loses anything (nine iron ingots to a block, a block back to nine ingots). Pure Java: unit-tested on a plain
 * JVM; the item layer asks the server's recipe manager for each side.
 */
public final class CompactRules {

    /** Most recipe runs per item kind in one pass. */
    public static final int MAX_BATCHES = 64;

    /**
     * What the recipe manager said for one grid size.
     *
     * @param grid            9 or 4 source items
     * @param resultCount     items the forward recipe makes
     * @param resultIsSource  the forward result is the source item itself
     * @param resultPlain     the forward result carries no components beyond its defaults
     * @param reverseIsSource crafting one result alone gives the source item back
     * @param reverseCount    how many the reverse recipe gives
     */
    public record Probe(int grid, int resultCount, boolean resultIsSource, boolean resultPlain, boolean reverseIsSource,
            int reverseCount) {
    }

    private CompactRules() {
    }

    /** Whether a probed recipe is a lossless, reversible compaction. */
    public static boolean reversible(Probe probe) {
        return probe != null
                && (probe.grid() == 9 || probe.grid() == 4)
                && probe.resultCount() == 1
                && !probe.resultIsSource()
                && probe.resultPlain()
                && probe.reverseIsSource()
                && probe.reverseCount() == probe.grid();
    }

    /** The grid to use: the 3x3 recipe when it is reversible, else the 2x2 one, else 0 (do not compact). */
    public static int choose(Probe threeByThree, Probe twoByTwo) {
        if (reversible(threeByThree)) {
            return 9;
        }
        return reversible(twoByTwo) ? 4 : 0;
    }

    /** How many times to run a recipe needing {@code grid} items with {@code have} in the pack. */
    public static int batches(int have, int grid) {
        if (grid <= 0 || have < grid) {
            return 0;
        }
        return Math.min(MAX_BATCHES, have / grid);
    }
}
