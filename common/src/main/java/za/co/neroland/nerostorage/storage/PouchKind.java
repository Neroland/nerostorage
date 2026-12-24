package za.co.neroland.nerostorage.storage;

/**
 * The four pouches: small single-purpose bags that take only the items in their own item tag
 * ({@code nerostorage:pouch/<tag>}, datapack-editable). A pouch is a slot count (nine columns) and a tag path. Pure
 * Java: unit-tested on a plain JVM.
 */
public enum PouchKind {

    ORE_POUCH("ore_pouch", "ores", 2),
    SEED_POUCH("seed_pouch", "seeds", 2),
    TOOL_ROLL("tool_roll", "tools", 1),
    CHARGE_POUCH("charge_pouch", "charges", 2);

    public static final int COLUMNS = 9;

    private final String id;
    private final String tag;
    private final int rows;

    PouchKind(String id, String tag, int rows) {
        this.id = id;
        this.tag = tag;
        this.rows = rows;
    }

    /** The item and menu id path. */
    public String id() {
        return this.id;
    }

    /** The item tag path under {@code nerostorage:pouch/}. */
    public String tagPath() {
        return "pouch/" + this.tag;
    }

    public int rows() {
        return this.rows;
    }

    public int slots() {
        return this.rows * COLUMNS;
    }

    /** Whether this pouch swaps its tools into the hand (the Tool Roll) rather than collecting pick-ups. */
    public boolean swapsTools() {
        return this == TOOL_ROLL;
    }

    public static PouchKind byId(String id) {
        for (PouchKind kind : values()) {
            if (kind.id.equals(id)) {
                return kind;
            }
        }
        return null;
    }
}
