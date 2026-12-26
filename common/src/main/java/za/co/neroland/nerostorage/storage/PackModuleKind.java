package za.co.neroland.nerostorage.storage;

/**
 * What can sit in a pack's module slots: NeroStorage's own pack modules and Core's Speed and Range Modules. Pure Java:
 * the item layer maps a stack to a kind, and the rules here decide what fits.
 */
public enum PackModuleKind {

    MAGNET("magnet_module", true, null),
    PICKUP_FILTER("pickup_filter_module", true, null),
    VOID_FILTER("void_filter_module", true, null),
    REFILL("refill_module", true, null),
    COMPACTOR("compactor_module", true, null),
    BATTERY("battery_module", true, null),
    UPLINK("uplink_module", true, null),
    /** Holds air in the pack and tops up a sealed Nerospace suit from it. */
    OXYGEN_RESERVOIR("oxygen_reservoir_module", true, "nerospace"),
    /** Keeps NeroPower's carried radiation inside the pack, worn or not. */
    SHIELDED_LINING("shielded_lining_module", true, "neropower"),
    /** Core's Speed Module: a faster magnet. May be fitted more than once. */
    SPEED("speed_module", false, null),
    /** Core's Range Module: a wider magnet. May be fitted more than once. */
    RANGE("range_module", false, null);

    private final String id;
    private final boolean unique;
    private final String requiredMod;

    PackModuleKind(String id, boolean unique, String requiredMod) {
        this.id = id;
        this.unique = unique;
        this.requiredMod = requiredMod;
    }

    /** The item id path ({@code nerostorage:} for its own pack modules, {@code nerolandcore:} for Speed and Range). */
    public String id() {
        return this.id;
    }

    /** Whether a pack takes at most one of this kind. */
    public boolean unique() {
        return this.unique;
    }

    /** The mod this module works with, or {@code null}: without it the module does nothing and is not offered. */
    public String requiredMod() {
        return this.requiredMod;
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
