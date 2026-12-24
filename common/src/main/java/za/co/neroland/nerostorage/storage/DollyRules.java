package za.co.neroland.nerostorage.storage;

/**
 * The Crate Dolly's pure rules: whether a block may be lifted, and whether a carried block may be set down. Unit-tested
 * on a plain JVM. The checks run in a fixed order so the player hears the most useful refusal.
 */
public final class DollyRules {

    /** Amplifier of the Slowness a player gets while carrying a loaded dolly (0 = Slowness I). */
    public static final int SLOWNESS_AMPLIFIER = 1;
    /** Ticks between two refreshes of that Slowness (it lasts a little longer than this). */
    public static final int SLOWNESS_EVERY = 20;

    private DollyRules() {
    }

    /** The outcome of a lift; every value but {@link #OK} names a refusal ({@link #message}). */
    public enum Lift {
        OK, DISABLED, ALREADY_LOADED, NO_BLOCK_ENTITY, NEVER_LIFT, TWO_PART, UNBREAKABLE, NOT_ALLOWED, PROTECTED, LOCKED
    }

    /** The outcome of setting a carried block down. */
    public enum Place {
        OK, DISABLED, NOT_LOADED, NO_ROOM, CANNOT_SURVIVE, PROTECTED
    }

    /**
     * Whether a block may be lifted.
     *
     * @param enabled       the server allows the dolly ({@code dollyEnabled})
     * @param loaded        the dolly already carries a block (one at a time)
     * @param blockEntity   the block has a block entity (the dolly moves block entities only)
     * @param blacklisted   the block is in {@code nerostorage:dolly_blacklist}
     * @param twoPart       the block is one half of a two-block block (a door, a bed)
     * @param unbreakable   the block cannot be broken (negative hardness)
     * @param allowListed   the block is in {@code nerostorage:dolly_allowed}
     * @param anyContainer  the server lets the dolly lift any container ({@code dollyAllowAnyContainer})
     * @param container     the block entity is a container
     * @param mayInteract   Core's claim checks (with NeroSecurity's verdict, when it is installed) let the player act there
     * @param locked        a vanilla container lock refuses the player
     */
    public static Lift lift(boolean enabled, boolean loaded, boolean blockEntity, boolean blacklisted, boolean twoPart,
            boolean unbreakable, boolean allowListed, boolean anyContainer, boolean container, boolean mayInteract,
            boolean locked) {
        if (!enabled) {
            return Lift.DISABLED;
        }
        if (loaded) {
            return Lift.ALREADY_LOADED;
        }
        if (!blockEntity) {
            return Lift.NO_BLOCK_ENTITY;
        }
        if (blacklisted) {
            return Lift.NEVER_LIFT;
        }
        if (twoPart) {
            return Lift.TWO_PART;
        }
        if (unbreakable) {
            return Lift.UNBREAKABLE;
        }
        if (!allowListed && !(anyContainer && container)) {
            return Lift.NOT_ALLOWED;
        }
        if (!mayInteract) {
            return Lift.PROTECTED;
        }
        if (locked) {
            return Lift.LOCKED;
        }
        return Lift.OK;
    }

    /** Whether a carried block may be set down at a place. */
    public static Place place(boolean enabled, boolean loaded, boolean replaceable, boolean unobstructed,
            boolean survives, boolean mayInteract) {
        if (!enabled) {
            return Place.DISABLED;
        }
        if (!loaded) {
            return Place.NOT_LOADED;
        }
        if (!replaceable || !unobstructed) {
            return Place.NO_ROOM;
        }
        if (!survives) {
            return Place.CANNOT_SURVIVE;
        }
        if (!mayInteract) {
            return Place.PROTECTED;
        }
        return Place.OK;
    }

    /** The lang key of a lift refusal. */
    public static String message(Lift lift) {
        return "nerostorage.dolly.lift." + lift.name().toLowerCase(java.util.Locale.ROOT);
    }

    /** The lang key of a placement refusal. */
    public static String message(Place place) {
        return "nerostorage.dolly.place." + place.name().toLowerCase(java.util.Locale.ROOT);
    }
}
