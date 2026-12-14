package za.co.neroland.nerostorage.storage;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * Sorting a storage block: merges equal stacks and lays them out again in the unlocked slots, in one of three
 * orders. Locked slots keep exactly what they hold. The caller groups stacks into "variants" (same item, same
 * components) and hands over only numbers and names; the plan says, for each slot, which variant and how many.
 * Merging never needs more slots than the stacks already used, so a plan always fits. Pure Java.
 */
public final class StorageSort {

    /** The three sort orders, by button. */
    public enum Mode {
        /** By display name, A to Z. */
        NAME,
        /** By total count, most first. */
        COUNT,
        /** By mod (registry namespace), then name. */
        MOD;

        public static Mode byIndex(int index) {
            Mode[] all = values();
            return index >= 0 && index < all.length ? all[index] : null;
        }
    }

    /** One occupied slot. {@code variant} is the caller's id for "same item, same components". */
    public record Entry(int slot, int variant, int count, int maxStack, String name, String namespace) {
    }

    /** What a slot holds after sorting; {@code variant == -1} means empty. */
    public record Placement(int slot, int variant, int count) {
    }

    private record Group(int variant, long total, int maxStack, String name, String namespace) {
    }

    private StorageSort() {
    }

    /**
     * The plan for every unlocked slot (locked slots are left out: they do not change).
     *
     * @param slots    the storage's slot count
     * @param entries  every occupied slot (locked ones are ignored)
     * @param locks    which slots are locked
     * @param mode     the order
     */
    public static List<Placement> plan(int slots, List<Entry> entries, SlotLocks locks, Mode mode) {
        Map<Integer, long[]> totals = new LinkedHashMap<>();
        Map<Integer, Entry> firstOf = new LinkedHashMap<>();
        for (Entry e : entries) {
            if (e.count() <= 0 || e.slot() < 0 || e.slot() >= slots || locks.isLocked(e.slot())) {
                continue;
            }
            totals.computeIfAbsent(e.variant(), v -> new long[1])[0] += e.count();
            firstOf.putIfAbsent(e.variant(), e);
        }
        List<Group> groups = new ArrayList<>();
        for (Map.Entry<Integer, long[]> t : totals.entrySet()) {
            Entry e = firstOf.get(t.getKey());
            groups.add(new Group(t.getKey(), t.getValue()[0], Math.max(1, e.maxStack()),
                    e.name() == null ? "" : e.name(), e.namespace() == null ? "" : e.namespace()));
        }
        groups.sort(comparator(mode));
        List<Placement> out = new ArrayList<>();
        int cursor = 0;
        for (Group g : groups) {
            long left = g.total();
            while (left > 0) {
                cursor = nextUnlocked(cursor, slots, locks);
                if (cursor >= slots) {
                    // Cannot happen (merging never grows), but never lose items: the caller keeps the old layout.
                    return null;
                }
                int n = (int) Math.min(left, g.maxStack());
                out.add(new Placement(cursor, g.variant(), n));
                left -= n;
                cursor++;
            }
        }
        while ((cursor = nextUnlocked(cursor, slots, locks)) < slots) {
            out.add(new Placement(cursor, -1, 0));
            cursor++;
        }
        return out;
    }

    private static int nextUnlocked(int from, int slots, SlotLocks locks) {
        int i = from;
        while (i < slots && locks.isLocked(i)) {
            i++;
        }
        return i;
    }

    private static Comparator<Group> comparator(Mode mode) {
        Comparator<Group> byName = Comparator.comparing(g -> g.name().toLowerCase(Locale.ROOT));
        Comparator<Group> tail = byName.thenComparing(Group::namespace).thenComparingInt(Group::variant);
        return switch (mode) {
            case NAME -> tail;
            case COUNT -> Comparator.comparingLong(Group::total).reversed().thenComparing(tail);
            case MOD -> Comparator.comparing(Group::namespace).thenComparing(tail);
        };
    }
}
