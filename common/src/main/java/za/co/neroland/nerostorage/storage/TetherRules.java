package za.co.neroland.nerostorage.storage;

/**
 * What happens to a worn pack on a death with keepInventory off, with the Pack Tether. Pure: unit-tested on a plain
 * JVM. The server's {@code keepPackOnDeath} wins over the charm (which is then not used up); a tether in the inventory
 * is used before one inside the worn pack (the inventory would drop it anyway).
 */
public final class TetherRules {

    private TetherRules() {
    }

    public enum Outcome {
        /** No pack worn. */
        NOTHING,
        /** The server keeps packs: nothing is used up. */
        KEPT_BY_SERVER,
        /** A tether from the inventory is used up and the pack stays on. */
        KEPT_BY_INVENTORY_TETHER,
        /** A tether from inside the worn pack is used up and the pack stays on. */
        KEPT_BY_PACK_TETHER,
        /** The pack drops. */
        DROPS
    }

    public static Outcome onDeath(boolean wearing, boolean keepPackOnDeath, boolean tetherEnabled,
            boolean tetherInInventory, boolean tetherInPack) {
        if (!wearing) {
            return Outcome.NOTHING;
        }
        if (keepPackOnDeath) {
            return Outcome.KEPT_BY_SERVER;
        }
        if (tetherEnabled && tetherInInventory) {
            return Outcome.KEPT_BY_INVENTORY_TETHER;
        }
        if (tetherEnabled && tetherInPack) {
            return Outcome.KEPT_BY_PACK_TETHER;
        }
        return Outcome.DROPS;
    }

    /** Whether the pack stays on the player. */
    public static boolean keeps(Outcome outcome) {
        return outcome == Outcome.KEPT_BY_SERVER || outcome == Outcome.KEPT_BY_INVENTORY_TETHER
                || outcome == Outcome.KEPT_BY_PACK_TETHER;
    }
}
