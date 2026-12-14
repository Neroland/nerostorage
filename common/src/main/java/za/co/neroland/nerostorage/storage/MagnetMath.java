package za.co.neroland.nerostorage.storage;

/**
 * The Magnet Module's numbers: radius from Core Range Modules, scan interval and per-scan budget from Core Speed
 * Modules, and the staggered schedule that spreads players over ticks. Pure Java: unit-tested on a plain JVM.
 */
public final class MagnetMath {

    /** Radius in blocks with no Range Module. */
    public static final int BASE_RADIUS = 4;
    /** Blocks added per Range Module. */
    public static final int RADIUS_PER_RANGE = 2;
    /** Hard ceiling, whatever the config says. */
    public static final int HARD_MAX_RADIUS = 16;
    /** Items pulled per scan with no Speed Module. */
    public static final int BASE_ITEMS = 8;
    /** Items added per Speed Module. */
    public static final int ITEMS_PER_SPEED = 8;
    /** Hard ceiling on items moved by one scan. */
    public static final int MAX_ITEMS = 32;
    /** Ticks taken off the scan interval per Speed Module. */
    public static final int INTERVAL_PER_SPEED = 2;
    /** Shortest scan interval. */
    public static final int MIN_INTERVAL = 2;

    private MagnetMath() {
    }

    /** The pull radius: base plus Range Modules, capped by the server's {@code cap} (and the hard maximum). */
    public static int radius(int rangeModules, int cap) {
        int limit = Math.max(1, Math.min(cap, HARD_MAX_RADIUS));
        long wanted = BASE_RADIUS + (long) RADIUS_PER_RANGE * Math.max(0, rangeModules);
        return (int) Math.min(limit, wanted);
    }

    /** Ticks between scans: the server's {@code base} interval, shortened by Speed Modules, never below the minimum. */
    public static int interval(int base, int speedModules) {
        long wanted = (long) Math.max(MIN_INTERVAL, base) - (long) INTERVAL_PER_SPEED * Math.max(0, speedModules);
        return (int) Math.max(MIN_INTERVAL, wanted);
    }

    /** Item entities moved by one scan. */
    public static int itemsPerScan(int speedModules) {
        long wanted = BASE_ITEMS + (long) ITEMS_PER_SPEED * Math.max(0, speedModules);
        return (int) Math.min(MAX_ITEMS, wanted);
    }

    /** Whether a scan is due on {@code tick} for a player whose stagger offset is {@code phase}. */
    public static boolean due(long tick, int interval, int phase) {
        int every = Math.max(1, interval);
        return Math.floorMod(tick + phase, every) == 0;
    }

    /** Whether an item at squared distance {@code distanceSq} is inside the sphere of {@code radius}. */
    public static boolean inReach(double distanceSq, int radius) {
        return distanceSq <= (double) radius * radius;
    }
}
