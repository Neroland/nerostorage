package za.co.neroland.nerostorage.storage;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.function.ToLongFunction;

/** The Item Finder's limits and small decisions. Pure Java. */
public final class FinderRules {

    /** The longest search text. */
    public static final int MAX_TEXT = 64;
    /** The most items one search may name; a search that matches more is too broad and is not sent. */
    public static final int MAX_ITEMS = 1024;
    /** The most containers one answer outlines, nearest first. A Bin Linker's group always fits. */
    public static final int MAX_SPOTS = 96;
    /** The most containers one search reads. */
    public static final int MAX_READ = 4096;
    /** The most slots read in one container, so a modded container of any size stays cheap. */
    public static final int MAX_SLOTS = 4096;
    /** Ticks between two searches. */
    public static final int COOLDOWN = 20;
    /** How long containers stay outlined, in ticks. */
    public static final int SHOW_TICKS = 300;
    /** The last ticks of that, over which the outline fades. */
    public static final int FADE_TICKS = 40;

    /** What sneak-using the finder does. */
    public enum SneakUse { SAMPLE, REPEAT, OPEN }

    private FinderRules() {
    }

    /** A list size read from the network; refuses one that is out of bounds. */
    public static int checkedSize(int size, int max) {
        if (size < 0 || size > max) {
            throw new IllegalArgumentException("size out of bounds");
        }
        return size;
    }

    /** Another item in the other hand is searched for; else the last search runs again; else the screen opens. */
    public static SneakUse sneakUse(boolean otherHandHolds, boolean searchedBefore) {
        return otherHandHolds ? SneakUse.SAMPLE : searchedBefore ? SneakUse.REPEAT : SneakUse.OPEN;
    }

    /** Whether a point {@code dx, dy, dz} blocks away is inside the radius. */
    public static boolean inside(long dx, long dy, long dz, int radius) {
        return dx * dx + dy * dy + dz * dz <= (long) radius * radius;
    }

    /** The {@code max} nearest of {@code found}, nearest first. */
    public static <T> List<T> nearest(List<T> found, ToLongFunction<T> distance, int max) {
        List<T> sorted = new ArrayList<>(found);
        sorted.sort(Comparator.comparingLong(distance));
        return sorted.size() > max ? new ArrayList<>(sorted.subList(0, max)) : sorted;
    }

    /** Adds two counts without overflow. */
    public static int add(int a, int b) {
        return (int) Math.min(Integer.MAX_VALUE, (long) a + b);
    }

    /** The outline's strength, 0..1, with {@code left} ticks to go: a slow pulse that fades out at the end. */
    public static float strength(float left) {
        if (left <= 0) {
            return 0;
        }
        float pulse = 0.8F + 0.2F * (float) Math.sin(left * 0.25F);
        return pulse * Math.min(1.0F, left / FADE_TICKS);
    }
}
