package za.co.neroland.nerostorage.storage;

/**
 * The three Freight Crate tiers. A tier is only a slot count (nine columns, three to nine rows) and the tier an
 * upgrade kit raises it to. Pure Java: no Minecraft types, so the rules are unit-tested on a plain JVM.
 */
public enum CrateTier {

    BASIC("freight_crate", 3),
    REINFORCED("reinforced_freight_crate", 6),
    HEAVY("heavy_freight_crate", 9);

    public static final int COLUMNS = 9;

    private final String id;
    private final int rows;

    CrateTier(String id, int rows) {
        this.id = id;
        this.rows = rows;
    }

    /** The block, item and block-entity id path. */
    public String id() {
        return this.id;
    }

    public int rows() {
        return this.rows;
    }

    public int slots() {
        return this.rows * COLUMNS;
    }

    /** The tier an upgrade kit turns this one into, or {@code null} for the top tier. */
    public CrateTier next() {
        return switch (this) {
            case BASIC -> REINFORCED;
            case REINFORCED -> HEAVY;
            case HEAVY -> null;
        };
    }

    public static CrateTier byId(String id) {
        for (CrateTier tier : values()) {
            if (tier.id.equals(id)) {
                return tier;
            }
        }
        return null;
    }
}
