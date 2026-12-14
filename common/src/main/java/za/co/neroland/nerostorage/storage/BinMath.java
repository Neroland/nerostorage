package za.co.neroland.nerostorage.storage;

import java.util.Locale;

/**
 * The arithmetic of a Bulk Bin: how much of an offer it takes, how much a request gets, and how its count reads on
 * the face. A bin holds one kind of item (its template) and a count; a locked bin keeps its template when empty.
 * Pure Java.
 */
public final class BinMath {

    private BinMath() {
    }

    /** Items of {@code offered} the bin takes now (0 when full or {@code offered} is not positive). */
    public static int accept(int count, int capacity, int offered) {
        if (offered <= 0 || count >= capacity) {
            return 0;
        }
        return (int) Math.min(offered, (long) capacity - count);
    }

    /** Items a request for {@code wanted} gets out of a bin holding {@code count}. */
    public static int take(int count, int wanted) {
        if (wanted <= 0 || count <= 0) {
            return 0;
        }
        return Math.min(count, wanted);
    }

    /**
     * Whether a bin with this state may take an item of kind {@code offeredMatches} (true when the offer is the same
     * item and components as the template).
     *
     * @param hasTemplate     the bin remembers a kind (it holds items, or it is locked)
     * @param offeredMatches  the offer is that kind
     */
    public static boolean accepts(boolean hasTemplate, boolean offeredMatches) {
        return !hasTemplate || offeredMatches;
    }

    /** Whether the bin keeps its template after its count reaches {@code count}. */
    public static boolean keepsTemplate(int count, boolean locked) {
        return count > 0 || locked;
    }

    /** Full stacks and the remainder, for the face and tooltips: {@code {stacks, rest}}. */
    public static int[] stacks(int count, int maxStackSize) {
        int stack = Math.max(1, maxStackSize);
        int c = Math.max(0, count);
        return new int[] {c / stack, c % stack};
    }

    /** Fill fraction 0..1. */
    public static double fill(int count, int capacity) {
        if (capacity <= 0) {
            return 0.0D;
        }
        return Math.max(0.0D, Math.min(1.0D, (double) count / capacity));
    }

    /** A short count for the bin face: 999, 1.2k, 45k, 1.5M. */
    public static String shortCount(int count) {
        int c = Math.max(0, count);
        if (c < 1000) {
            return Integer.toString(c);
        }
        if (c < 10_000) {
            return trim(String.format(Locale.ROOT, "%.1f", Math.floor(c / 100.0D) / 10.0D)) + "k";
        }
        if (c < 1_000_000) {
            return (c / 1000) + "k";
        }
        return trim(String.format(Locale.ROOT, "%.1f", Math.floor(c / 100_000.0D) / 10.0D)) + "M";
    }

    private static String trim(String value) {
        return value.endsWith(".0") ? value.substring(0, value.length() - 2) : value;
    }
}
