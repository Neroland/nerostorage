package za.co.neroland.nerostorage.storage;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import java.util.function.Function;
import java.util.function.Predicate;

/**
 * The Bin Linker's rules: how many containers one linker joins, how it finds them, where an item goes, and which of
 * two linkers on one group works. Pure Java.
 *
 * <p>The filing order is fixed. An item goes to a bin that already holds it, then to an empty bin locked to it, then
 * to a crate that already holds it. Only what arrives through the linker itself may also open a new slot in a crate
 * with room. Anything else stays where it was put.
 */
public final class LinkerRules {

    /** Range Module slots in the linker. */
    public static final int MODULE_SLOTS = 2;
    /** Extra containers per Range Module. */
    public static final int PER_RANGE_MODULE = 16;
    /** Slots of the linker's own intake. */
    public static final int INTAKE_SLOTS = 9;
    /** The largest base cap the config allows. */
    public static final int MAX_BASE = 64;
    /** The most containers any linker joins: the largest base and two Range Modules. */
    public static final int HARD_CAP = MAX_BASE + MODULE_SLOTS * PER_RANGE_MODULE;
    /** Ticks between two filing passes. */
    public static final int PASS_INTERVAL = 4;
    /** Ticks between two group scans when nothing near the group changed. */
    public static final int SLOW_RESCAN = 100;
    /** Fewest ticks between two group scans after a change. */
    public static final int FAST_RESCAN = 10;
    /** Items one linker files in one pass; the rest waits for the next pass. */
    public static final int ITEMS_PER_PASS = 512;

    /** What a container is to one kind of item, best first. */
    public enum Rank {
        /** A bin holding the item. */
        BIN_HOLDING,
        /** An empty bin locked to the item. */
        BIN_RESERVED,
        /** A crate holding the item in a slot that is not locked. */
        CRATE_HOLDING,
        /** A crate that does not hold the item. */
        CRATE_ROOM,
        /** Not a place for the item. */
        NONE
    }

    /** Where the item to file is now. */
    public enum Source {
        /** The linker's own slots, or a player's hand on the linker. */
        LINKER(Rank.CRATE_ROOM),
        /** A player's hand on a joined bin that does not take the item. */
        HAND(Rank.CRATE_HOLDING),
        /** A crate that did not hold the item before. */
        CRATE_NEW(Rank.CRATE_HOLDING),
        /** A crate that already held the item: only a bin is a better place. */
        CRATE_HELD(Rank.BIN_RESERVED),
        /** An empty bin the item was just put into: only a bin already set to it is a better place. */
        BIN_NEW(Rank.BIN_RESERVED);

        private final Rank last;

        Source(Rank last) {
            this.last = last;
        }

        /** The lowest rank an item from here may go to. */
        public Rank last() {
            return this.last;
        }

        public boolean mayGoTo(Rank rank) {
            return rank != Rank.NONE && rank.compareTo(this.last) <= 0;
        }
    }

    private LinkerRules() {
    }

    /** How many containers a linker joins with {@code rangeModules} Range Modules. */
    public static int cap(int base, int rangeModules) {
        int b = Math.max(1, Math.min(MAX_BASE, base));
        int modules = Math.max(0, Math.min(MODULE_SLOTS, rangeModules));
        return b + modules * PER_RANGE_MODULE;
    }

    /** A bin's rank for an item: {@code matches} when its kind is that item, {@code holds} when it holds any. */
    public static Rank bin(boolean matches, boolean holds) {
        if (!matches) {
            return Rank.NONE;
        }
        return holds ? Rank.BIN_HOLDING : Rank.BIN_RESERVED;
    }

    /** A crate's rank for an item. */
    public static Rank crate(boolean holds) {
        return holds ? Rank.CRATE_HOLDING : Rank.CRATE_ROOM;
    }

    /**
     * What a group scan found.
     *
     * @param members the joined containers, nearest to the linker first
     * @param cut     whether the cap left at least one more container out
     */
    public record Group<T>(List<T> members, boolean cut) { }

    /**
     * Walks from {@code start} through touching containers, breadth first, up to {@code cap} of them. {@code start}
     * itself is not a member and is walked once.
     *
     * @param neighbours the places touching a place, always in the same order
     * @param member     whether a place holds a container this linker may join
     */
    public static <T> Group<T> flood(T start, int cap, Function<T, List<T>> neighbours, Predicate<T> member) {
        Set<T> seen = new LinkedHashSet<>();
        List<T> found = new java.util.ArrayList<>();
        Deque<T> open = new ArrayDeque<>();
        seen.add(start);
        open.add(start);
        boolean cut = false;
        while (!open.isEmpty() && !cut) {
            for (T next : neighbours.apply(open.poll())) {
                if (!seen.add(next) || !member.test(next)) {
                    continue;
                }
                if (found.size() >= cap) {
                    cut = true;
                    break;
                }
                found.add(next);
                open.add(next);
            }
        }
        return new Group<>(found, cut);
    }

    /**
     * Whether a linker works: it does not when another working linker with a lower position already joins one of its
     * containers. Positions are compared, so the answer never depends on load order.
     */
    public static <T extends Comparable<? super T>> boolean works(T self, Iterable<? extends T> workingOverlaps) {
        for (T other : workingOverlaps) {
            if (other.compareTo(self) < 0) {
                return false;
            }
        }
        return true;
    }
}
