package za.co.neroland.nerostorage.storage;

/**
 * What can sit in a pack's module slots: NeroStorage's seven pack modules and Core's Speed and Range Modules. Pure Java:
 * the item layer maps a stack to a kind, and the rules here decide what fits.
 */
public enum PackModuleKind {

    MAGNET("magnet_module", true),
    PICKUP_FILTER("pickup_filter_module", true),
    VOID_FILTER("void_filter_module", true),
    REFILL("refill_module", true),
    COMPACTOR("compactor_module", true),
    BATTERY("battery_module", true),
    UPLINK("uplink_module", true),
    /** Core's Speed Module: a faster magnet. May be fitted more than once. */
    SPEED("speed_module", false),
    /** Core's Range Module: a wider magnet. May be fitted more than once. */
    RANGE("range_module", false);

    private final String id;
    private final boolean unique;

    PackModuleKind(String id, boolean unique) {
        this.id = id;
        this.unique = unique;
    }

    /** The item id path ({@code nerostorage:} for the seven pack modules, {@code nerolandcore:} for Speed and Range). */
    public String id() {
        return this.id;
    }

    /** Whether a pack takes at most one of this kind. */
    public boolean unique() {
        return this.unique;
    }

    /** Whether this kind is one of Core's shared modules rather than NeroStorage's own. */
    public boolean core() {
        return this == SPEED || this == RANGE;
    }

    public static PackModuleKind byId(String id) {
        for (PackModuleKind kind : values()) {
            if (kind.id.equals(id)) {
                return kind;
            }
        }
        return null;
    }
}
