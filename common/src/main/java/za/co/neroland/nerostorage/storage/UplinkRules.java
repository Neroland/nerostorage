package za.co.neroland.nerostorage.storage;

/**
 * The Uplink Module's rules. Picked-up items go to the linked NeroLogistics network; anything it cannot take goes into
 * the inventory as usual. The link works in the linked dimension only, within range, in loaded chunks, and only where
 * the player may use the linked block. Pure Java.
 */
public final class UplinkRules {

    /** Blocks added by each Core Range Module in the pack. */
    public static final int RANGE_PER_MODULE = 16;
    /** Ticks an item the network refused goes straight to the inventory before it is offered again. */
    public static final int RETRY_TICKS = 20;
    /** Ticks between two notices of any kind, and between two of the same kind. */
    public static final int NOTICE_GAP = 200;
    public static final int NOTICE_REPEAT = 6000;

    /** What a link is doing, in the order it is checked. The ordinal is synced to the pack screen. */
    public enum State {
        NO_MOD, DISABLED, UNLINKED, OTHER_DIMENSION, OUT_OF_RANGE, UNLOADED, NO_ACCESS, NO_NETWORK, READY;

        private static final State[] VALUES = values();

        public static State byOrdinal(int ordinal) {
            return ordinal >= 0 && ordinal < VALUES.length ? VALUES[ordinal] : UNLINKED;
        }

        public String key() {
            return this.name().toLowerCase(java.util.Locale.ROOT);
        }
    }

    /** What the player is told when a picked-up item could not be sent. */
    public enum Problem {
        OUT_OF_RANGE, FULL, LOST
    }

    private UplinkRules() {
    }

    /** The reach in blocks from the player to the linked block. */
    public static int range(int base, int rangeModules) {
        return Math.max(1, base) + RANGE_PER_MODULE * Math.max(0, rangeModules);
    }

    public static boolean inRange(double distanceSquared, int range) {
        return distanceSquared <= (double) range * range;
    }

    /**
     * The part of the state that needs no look at the linked place; {@code READY} means the caller goes on to look at
     * the chunk, the player's access and the network, in that order.
     */
    public static State reach(boolean mod, boolean enabled, boolean linked, boolean sameDimension, boolean inRange) {
        if (!mod) {
            return State.NO_MOD;
        }
        if (!enabled) {
            return State.DISABLED;
        }
        if (!linked) {
            return State.UNLINKED;
        }
        if (!sameDimension) {
            return State.OTHER_DIMENSION;
        }
        return inRange ? State.READY : State.OUT_OF_RANGE;
    }

    /** What is wrong with a picked-up item's journey, or {@code null} when there is nothing to tell. */
    public static Problem problem(State state) {
        return switch (state) {
            case OTHER_DIMENSION, OUT_OF_RANGE, UNLOADED -> Problem.OUT_OF_RANGE;
            case NO_ACCESS, NO_NETWORK -> Problem.LOST;
            case NO_MOD, DISABLED, UNLINKED, READY -> null;
        };
    }

    /**
     * Whether an item may be sent at all: never a pack, a pouch or another item that carries storage, never a pack with
     * a lost-pack marker, never a named or enchanted item.
     */
    public static boolean maySend(boolean carriesStorage, boolean lostPack, boolean personal) {
        return !carriesStorage && !lostPack && !personal;
    }

    /** Whether a pack slot may be sent by "send contents": an unlocked slot with an item that may be sent. */
    public static boolean maySendSlot(boolean empty, boolean locked, boolean maySend) {
        return !empty && !locked && maySend;
    }

    /** What leaves the stack: exactly what the network says it took, never more than was offered. */
    public static int accepted(long answer, int offered) {
        return (int) Math.max(0L, Math.min(Math.max(0, offered), answer));
    }

    /**
     * Notice throttle: one notice in {@link #NOTICE_GAP} ticks, the same problem again only after
     * {@link #NOTICE_REPEAT}, and "out of range" only once until items went through again.
     */
    public static final class Notices {
        private final long[] last = new long[Problem.values().length];
        private long lastAny = Long.MIN_VALUE;
        private boolean rangeTold;

        public Notices() {
            java.util.Arrays.fill(this.last, Long.MIN_VALUE);
        }

        /** Whether to tell the player about {@code problem} now; remembers that it was told. */
        public boolean tell(Problem problem, long now) {
            if (!past(this.lastAny, now, NOTICE_GAP) || !past(this.last[problem.ordinal()], now, NOTICE_REPEAT)
                    || (problem == Problem.OUT_OF_RANGE && this.rangeTold)) {
                return false;
            }
            this.last[problem.ordinal()] = now;
            this.lastAny = now;
            this.rangeTold |= problem == Problem.OUT_OF_RANGE;
            return true;
        }

        /** Items went through. */
        public void sent() {
            this.rangeTold = false;
        }

        private static boolean past(long since, long now, int gap) {
            return since == Long.MIN_VALUE || now < since || now - since >= gap;
        }
    }
}
