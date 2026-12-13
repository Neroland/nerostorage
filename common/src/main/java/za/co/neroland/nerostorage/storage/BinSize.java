package za.co.neroland.nerostorage.storage;

/**
 * The three Bulk Bin sizes. A bin holds one kind of item; its base capacity is a number of full stacks of that item,
 * which Core's Capacity modules multiply (see {@link CapacityMath}). Pure Java.
 */
public enum BinSize {

    SMALL("small_bulk_bin", 32),
    MEDIUM("bulk_bin", 128),
    LARGE("large_bulk_bin", 512);

    /** Module slots in every bin (Core caps the real count with {@code upgradeModuleSlotCap}). */
    public static final int MODULE_SLOTS = 4;

    private final String id;
    private final int baseStacks;

    BinSize(String id, int baseStacks) {
        this.id = id;
        this.baseStacks = baseStacks;
    }

    public String id() {
        return this.id;
    }

    /** Full stacks of the stored item the bin holds without modules. */
    public int baseStacks() {
        return this.baseStacks;
    }

    public static BinSize byId(String id) {
        for (BinSize size : values()) {
            if (size.id.equals(id)) {
                return size;
            }
        }
        return null;
    }
}
