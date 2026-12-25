package za.co.neroland.nerostorage.storage;

/**
 * The Oxygen Reservoir Module's arithmetic, in Nerospace's air units (a plain suit holds 900). Pure Java: unit-tested
 * on a plain JVM. Every change is written to the pack item, so it moves air in steps and not every tick.
 */
public final class OxygenRules {

    /** Ticks between two passes for one player. */
    public static final int PASS_TICKS = 40;
    /** Units taken from breathable air in a pass: an empty reservoir of 900 fills in a minute. */
    public static final int FILL_PER_PASS = 30;
    /** The most a suit is given in a pass. */
    public static final int TOP_UP_PER_PASS = 90;
    /** A suit is left alone until it lacks this share (one part in ...) of what it holds. */
    private static final int TOP_UP_SHARE = 20;

    private OxygenRules() {
    }

    /** Whether this tick is a pass for the player with this entity id (players are spread over the interval). */
    public static boolean due(long gameTime, int playerId) {
        return Math.floorMod(gameTime + playerId, PASS_TICKS) == 0;
    }

    /** What the reservoir holds after a pass in breathable air. Never takes away what it already has. */
    public static int fill(int held, int capacity) {
        return held >= capacity ? held : Math.min(capacity, held + FILL_PER_PASS);
    }

    /** How much to offer a suit holding {@code suit} of {@code suitCapacity}: 0 until it lacks a worthwhile amount. */
    public static int topUp(int held, int suit, int suitCapacity) {
        int lacks = suitCapacity - suit;
        if (held <= 0 || lacks <= 0 || lacks < suitCapacity / TOP_UP_SHARE) {
            return 0;
        }
        return Math.min(held, Math.min(lacks, TOP_UP_PER_PASS));
    }
}
