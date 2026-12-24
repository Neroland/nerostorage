package za.co.neroland.nerostorage.storage;

/**
 * Pitching a camp: a pack set down on the ground with a bedroll beside it. Pure rules, unit-tested.
 *
 * <p>Layout, facing the way the player looks: the pack stands in the cell in front of the player, the bedroll's foot
 * one cell further and its head one beyond that. Every cell must be free (air or replaceable) with sturdy ground below,
 * and the player must be allowed to build in each (Core's claim checks).
 */
public final class CampRules {

    /** At most this many camps per player. */
    public static final int MAX_CAMPS = 4;
    /** The pack cell is this many cells ahead of the player, the bedroll's foot and head the next two. */
    public static final int PACK_AHEAD = 1;

    public static final int MIN_LOCK_DAYS = 1;
    public static final int MAX_LOCK_DAYS = 90;

    private CampRules() {
    }

    /** How long a camp stays locked to the player who pitched it ({@code campLockDays}, 1 to 90). */
    public static long lockMillis(int days) {
        return Math.max(MIN_LOCK_DAYS, Math.min(MAX_LOCK_DAYS, days)) * LostPackRules.DAY_MILLIS;
    }

    public enum Pitch {
        OK,
        DISABLED,
        NO_ROOM,
        NO_GROUND,
        PROTECTED,
        TOO_MANY
    }

    public static Pitch pitch(boolean enabled, boolean room, boolean ground, boolean claimsAllow, int camps) {
        if (!enabled) {
            return Pitch.DISABLED;
        }
        if (!claimsAllow) {
            return Pitch.PROTECTED;
        }
        if (!room) {
            return Pitch.NO_ROOM;
        }
        if (!ground) {
            return Pitch.NO_GROUND;
        }
        return camps >= MAX_CAMPS ? Pitch.TOO_MANY : Pitch.OK;
    }

    /** The lang key for a refusal. */
    public static String message(Pitch pitch) {
        return "nerostorage.camp." + pitch.name().toLowerCase(java.util.Locale.ROOT);
    }

    /**
     * Who may open or pick up a camp: the player who pitched it and operators. A camp whose owner is no longer known
     * (their data was erased, or the lock ran out) is open to everyone.
     */
    public static boolean mayAccess(boolean ownerKnown, boolean isOwner, boolean operator) {
        return !ownerKnown || isOwner || operator;
    }

    /** Cell offsets ({@code dx, dz}) along a horizontal facing ({@code stepX, stepZ}): pack, bedroll foot, head. */
    public static int[][] cells(int stepX, int stepZ) {
        int[][] out = new int[3][2];
        for (int i = 0; i < 3; i++) {
            out[i][0] = stepX * (PACK_AHEAD + i);
            out[i][1] = stepZ * (PACK_AHEAD + i);
        }
        return out;
    }
}
