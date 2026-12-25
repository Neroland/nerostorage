package za.co.neroland.nerostorage.storage;

import java.util.Collection;
import java.util.UUID;

import org.jetbrains.annotations.Nullable;

/**
 * The rules of the shared storage blocks: who may do what with a Drop Box or Supply Cache, how long a player waits
 * between two kits, and the caps and retention of the player-keyed rows behind them. Pure Java.
 */
public final class SharedRules {

    /** Slots of a locker compartment, a Drop Box and a Supply Cache's stock. */
    public static final int SLOTS = 27;
    public static final int ROWS = 3;
    /** Slots of a Supply Cache's kit. */
    public static final int KIT_SLOTS = 9;
    /** Players an owner may let in, per block. */
    public static final int MAX_HELPERS = 16;
    /** Online players offered on the settings screen. */
    public static final int MAX_CANDIDATES = 24;
    /** Lockers one player may keep things in at a time. */
    public static final int MAX_COMPARTMENTS = 16;
    /** The most ticks between two sweeps of old rows (in milliseconds). */
    private static final long SWEEP_EVERY = 60L * 60L * 1000L;
    /** How stale a "last used" time gets before it is written again. */
    private static final long TOUCH_EVERY = 24L * 60L * 60L * 1000L;
    private static final long DAY = 24L * 60L * 60L * 1000L;
    private static final long MINUTE = 60_000L;

    /** Minutes a player waits between two kits, in the order the owner's button steps through. */
    private static final int[] WAITS = {60, 6 * 60, 24 * 60, 7 * 24 * 60, 30 * 24 * 60};
    /** One day. */
    public static final int DEFAULT_WAIT = 2;

    /** What a player is to a Drop Box or Supply Cache. */
    public enum Role {
        /** Placed it (or claimed it once it had no owner), or is an operator: everything. */
        OWNER,
        /** On the owner's list: may put in and take out, not change the settings. */
        HELPER,
        /** Everyone else: may drop items in, or take a kit. */
        VISITOR,
        /** The block has no owner: the next player who may use it becomes the owner. */
        CLAIMS;

        /** Whether the full storage opens for this player. */
        public boolean opensStorage() {
            return this == OWNER || this == HELPER;
        }
    }

    private SharedRules() {
    }

    public static Role role(@Nullable UUID owner, Collection<UUID> helpers, UUID player, boolean operator) {
        if (owner == null) {
            return Role.CLAIMS;
        }
        if (owner.equals(player) || operator) {
            return Role.OWNER;
        }
        return helpers.contains(player) ? Role.HELPER : Role.VISITOR;
    }

    /** Whether a player may break the block: nobody carries off somebody else's Drop Box or cache. */
    public static boolean mayBreak(Role role) {
        return role != Role.VISITOR;
    }

    /** Whether {@code player} may be added to the list of a block owned by {@code owner}. */
    public static boolean mayAddHelper(@Nullable UUID owner, Collection<UUID> helpers, UUID player) {
        return owner != null && !owner.equals(player) && !helpers.contains(player) && helpers.size() < MAX_HELPERS;
    }

    // --- Supply Cache ------------------------------------------------------------------------------

    public static int waitChoices() {
        return WAITS.length;
    }

    /** A valid wait index; anything else falls back to one day. */
    public static int waitIndex(int index) {
        return index >= 0 && index < WAITS.length ? index : DEFAULT_WAIT;
    }

    public static int nextWait(int index) {
        return (waitIndex(index) + 1) % WAITS.length;
    }

    /** When a player who takes a kit now may take the next one. */
    public static long nextKitAt(long now, int waitIndex) {
        return now + WAITS[waitIndex(waitIndex)] * MINUTE;
    }

    /** Whole minutes left until {@code until}, rounded up; 0 when the time has come. */
    public static int minutesLeft(long until, long now) {
        if (until <= now) {
            return 0;
        }
        return (int) Math.min(Integer.MAX_VALUE, (until - now + MINUTE - 1) / MINUTE);
    }

    /**
     * How many whole kits a stock holds. {@code need[i]} is how many of item {@code i} one kit takes, {@code have[i]}
     * how many are stocked; an empty kit is never available.
     */
    public static int kits(int[] need, int[] have) {
        int kits = Integer.MAX_VALUE;
        for (int i = 0; i < need.length; i++) {
            if (need[i] > 0) {
                kits = Math.min(kits, have[i] / need[i]);
            }
        }
        return kits == Integer.MAX_VALUE ? 0 : kits;
    }

    // --- Rows --------------------------------------------------------------------------------------

    public static boolean sweepDue(long last, long now) {
        return now - last >= SWEEP_EVERY || now < last;
    }

    /** Whether a row last used at {@code used} has outlived {@code days}; 0 days keeps rows for ever. */
    public static boolean expired(long used, long now, int days) {
        return days > 0 && now - used > days * DAY;
    }

    /** Whether a "last used" time is worth writing again. */
    public static boolean worthTouching(long used, long now) {
        return now - used >= TOUCH_EVERY || now < used;
    }

    /** Whether a player may start keeping things in one more locker. */
    public static boolean mayUseAnotherLocker(int inUse) {
        return inUse < MAX_COMPARTMENTS;
    }
}
