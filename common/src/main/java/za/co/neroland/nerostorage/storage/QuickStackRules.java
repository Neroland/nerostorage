package za.co.neroland.nerostorage.storage;

/**
 * Quick-stack: the player's main inventory (not the hotbar, armour or off hand) goes into storage that already holds
 * the same kind of item, the open storage first and then NeroStorage storage within {@link #RADIUS} blocks. Only
 * stacks of a kind the storage already holds move; locked slots never receive. Pure Java.
 */
public final class QuickStackRules {

    /** Search radius (a cube) around the player, in blocks. */
    public static final int RADIUS = 8;

    /** Player inventory indices that quick-stack reads: the 27 main slots. */
    public static final int FIRST_MAIN_SLOT = 9;
    public static final int LAST_MAIN_SLOT = 35;

    private QuickStackRules() {
    }

    /** Whether player inventory slot {@code index} takes part. */
    public static boolean isSourceSlot(int index) {
        return index >= FIRST_MAIN_SLOT && index <= LAST_MAIN_SLOT;
    }

    /**
     * Whether a source stack moves into a storage.
     *
     * @param storageHoldsKind the storage already holds the same item with the same components (unlocked slots)
     * @param sourceIsStorage  the source is a filled NeroStorage item (never nested)
     */
    public static boolean moves(boolean storageHoldsKind, boolean sourceIsStorage) {
        return storageHoldsKind && !sourceIsStorage;
    }

    /** Items that go into a slot holding {@code inSlot} of a kind whose max stack is {@code max}. */
    public static int room(int inSlot, int max, int offered) {
        return Math.max(0, Math.min(offered, max - inSlot));
    }
}
