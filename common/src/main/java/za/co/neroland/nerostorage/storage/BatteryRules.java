package za.co.neroland.nerostorage.storage;

import za.co.neroland.nerolandcore.energy.NeroEnergyStorage;

/**
 * The Battery Module's arithmetic, in Nero energy (NE). The battery works in passes of {@link #PASS_TICKS} ticks, so
 * the charge on the item is written at most once a second. Energy only ever moves: every method rounds so that nothing
 * is created, and a stored charge above a lowered capacity stays (it is only never added to). Pure Java.
 */
public final class BatteryRules {

    /** Ticks between two passes. */
    public static final int PASS_TICKS = 20;
    /** How often one item is asked in a pass: many items accept only their own rate per call. */
    public static final int MAX_CALLS = 20;
    /** The item bar's full width in pixels. */
    public static final int BAR_WIDTH = 13;

    private BatteryRules() {
    }

    /** Whether this tick runs a pass; {@code phase} spreads players and stations over the interval. */
    public static boolean due(long now, int phase) {
        return Math.floorMod(now + phase, (long) PASS_TICKS) == 0;
    }

    /** What one pass may move in each direction. */
    public static long budget(long transferPerTick) {
        return Math.max(0L, transferPerTick) * PASS_TICKS;
    }

    /** A stored value read from an item: never negative. */
    public static long stored(Long value) {
        return value == null ? 0L : Math.max(0L, value);
    }

    /** How much more fits: 0 when full or over a lowered capacity. */
    public static long room(long stored, long capacity) {
        return Math.max(0L, capacity - Math.max(0L, stored));
    }

    /** The most Forge Energy that may be asked for {@code room} NE ({@code ratio} = FE per NE), rounded down. */
    public static long wantedFe(long room, double ratio) {
        return room <= 0 || !(ratio > 0) ? 0L : (long) Math.floor(room * ratio);
    }

    /** The NE that {@code fe} Forge Energy is worth, rounded down. */
    public static long gained(long fe, double ratio) {
        return fe <= 0 || !(ratio > 0) ? 0L : (long) Math.floor(fe / ratio + 1.0e-9D);
    }

    /** The least FE that is worth {@code nero} NE and no more than {@code offered}, so no part of a unit is wasted. */
    public static long costFe(long nero, double ratio, long offered) {
        return nero <= 0 || !(ratio > 0) ? 0L : Math.min(offered, (long) Math.ceil(nero * ratio - 1.0e-9D));
    }

    /**
     * Whether an item may be topped up now. Writing to the item in use would restart the block being broken, so a busy
     * item waits until it is below a quarter.
     */
    public static boolean mayTopUp(long amount, long capacity, boolean busy) {
        return amount < capacity && (!busy || amount < capacity / 4);
    }

    /** The filled width of the item bar: at least one pixel for any charge. */
    public static int bar(long stored, long capacity, int width) {
        if (stored <= 0 || capacity <= 0) {
            return 0;
        }
        if (stored >= capacity) {
            return width;
        }
        return Math.max(1, (int) (stored * (double) width / capacity));
    }

    /** Takes up to {@code max} out of {@code source}; returns what came out. */
    public static long drain(NeroEnergyStorage source, long max) {
        long moved = 0;
        for (int i = 0; i < MAX_CALLS && moved < max; i++) {
            long step = clamp(source.extract(max - moved, false), max - moved);
            if (step == 0) {
                break;
            }
            moved += step;
        }
        return moved;
    }

    /** Puts up to {@code max} into {@code target}; returns what it took. */
    public static long fill(NeroEnergyStorage target, long max) {
        long moved = 0;
        for (int i = 0; i < MAX_CALLS && moved < max; i++) {
            long step = clamp(target.insert(max - moved, false), max - moved);
            if (step == 0) {
                break;
            }
            moved += step;
        }
        return moved;
    }

    private static long clamp(long answer, long asked) {
        return Math.max(0L, Math.min(asked, answer));
    }
}
