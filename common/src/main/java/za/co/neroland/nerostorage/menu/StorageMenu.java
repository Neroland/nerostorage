package za.co.neroland.nerostorage.menu;

import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Container;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.inventory.SimpleContainerData;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

import org.jetbrains.annotations.Nullable;

import za.co.neroland.nerostorage.blockentity.FreightCrateBlockEntity;
import za.co.neroland.nerostorage.registry.ModMenus;
import za.co.neroland.nerostorage.storage.ClickLimiter;
import za.co.neroland.nerostorage.storage.CrateTier;
import za.co.neroland.nerostorage.storage.SlotLocks;
import za.co.neroland.nerostorage.storage.StorageSort;

/**
 * The shared storage screen's menu, for every crate tier and every field pack. The client learns the locks through
 * data slots (15 per word, so they survive the 16-bit sync); every action is a vanilla menu button, checked here on
 * the server against the open menu (still valid, rate-limited) before it touches the crate or pack.
 */
public class StorageMenu extends AbstractContainerMenu {

    public static final int BUTTON_SORT_NAME = 0;
    public static final int BUTTON_SORT_COUNT = 1;
    public static final int BUTTON_SORT_MOD = 2;
    public static final int BUTTON_QUICK_STACK = 3;
    /** Lock toggles are {@code BUTTON_LOCK + slot}; the highest (96) still fits the old byte-sized button id. */
    public static final int BUTTON_LOCK = 16;

    public static final int SLOT_X = 8;
    public static final int SLOT_Y = 18;
    public static final int INVENTORY_GAP = 14;

    private final int rows;
    private final int size;
    private final Container container;
    private final ContainerData data;
    @Nullable
    private final SlotStore store;
    private final ClickLimiter limiter = new ClickLimiter();

    public static StorageMenu client(CrateTier tier, int id, Inventory inventory) {
        return new StorageMenu(ModMenus.crate(tier), tier.rows(), id, inventory, new SimpleContainer(tier.slots()),
                new SimpleContainerData(SlotLocks.words(tier.slots())), null, -1);
    }

    /**
     * @param fixedInventorySlot a player inventory index (0 to 35) whose slot can be neither taken nor filled while
     *                           this menu is open (the pack being looked into), or -1
     */
    @SuppressWarnings("this-escape")
    protected StorageMenu(MenuType<?> type, int rows, int id, Inventory inventory, Container container,
            ContainerData data, @Nullable SlotStore store, int fixedInventorySlot) {
        super(type, id);
        this.rows = rows;
        this.size = rows * CrateTier.COLUMNS;
        this.container = container;
        this.data = data;
        this.store = store;
        container.startOpen(inventory.player);
        for (int i = 0; i < this.size; i++) {
            this.addSlot(new StorageSlot(container, i, SLOT_X + (i % CrateTier.COLUMNS) * 18,
                    SLOT_Y + (i / CrateTier.COLUMNS) * 18, this::storageVisible));
        }
        int invY = inventoryY(rows);
        for (int row = 0; row < 3; row++) {
            for (int col = 0; col < 9; col++) {
                int index = 9 + row * 9 + col;
                if (index == fixedInventorySlot) {
                    this.addSlot(new FixedSlot(inventory, index, 8 + col * 18, invY + row * 18, false));
                    continue;
                }
                //? if >=26.4 {
                this.addSlot(new Slot(inventory, index, 8 + col * 18, invY + row * 18, Slot.Section.INVENTORY));
                //?} else {
                /*this.addSlot(new Slot(inventory, index, 8 + col * 18, invY + row * 18));
                *///?}
            }
        }
        for (int col = 0; col < 9; col++) {
            if (col == fixedInventorySlot) {
                this.addSlot(new FixedSlot(inventory, col, 8 + col * 18, invY + 58, true));
                continue;
            }
            //? if >=26.4 {
            this.addSlot(new Slot(inventory, col, 8 + col * 18, invY + 58, Slot.Section.HOTBAR));
            //?} else {
            /*this.addSlot(new Slot(inventory, col, 8 + col * 18, invY + 58));
            *///?}
        }
        this.addDataSlots(data);
    }

    /** Where the player inventory starts for a storage of {@code rows} rows. */
    public static int inventoryY(int rows) {
        return SLOT_Y + rows * 18 + INVENTORY_GAP;
    }

    public static MenuProvider provider(FreightCrateBlockEntity crate) {
        CrateTier tier = crate.tier();
        return new SimpleMenuProvider((id, inventory, player) -> new StorageMenu(ModMenus.crate(tier), tier.rows(), id,
                inventory, crate, new LockData(crate.locks()), crate, -1),
                Component.translatable("block.nerostorage." + tier.id()));
    }

    public int rows() {
        return this.rows;
    }

    public int storageSlots() {
        return this.size;
    }

    /** The crate or pack container behind the storage slots. */
    public Container storage() {
        return this.container;
    }

    /** Index one past the last player inventory slot (subclasses add their own slots after it). */
    protected int inventoryEnd() {
        return this.size + 36;
    }

    /** Whether the storage slots are shown (a pack's module tab hides them, client side only). */
    protected boolean storageVisible() {
        return true;
    }

    /** A button this menu does not know, already checked (server, still valid, rate-limited). */
    protected boolean extraButton(ServerPlayer player, int id) {
        return false;
    }

    /** Whether storage slot {@code slot} is locked (client: from the synced words). */
    public boolean isLocked(int slot) {
        int words = this.data.getCount();
        int[] values = new int[words];
        for (int i = 0; i < words; i++) {
            values[i] = this.data.get(i);
        }
        return SlotLocks.lockedIn(values, slot);
    }

    @Override
    public boolean clickMenuButton(Player player, int id) {
        if (this.store == null || !(player instanceof ServerPlayer server) || !this.stillValid(player)
                || !this.limiter.tryAcquire(player.level().getGameTime(), 1)) {
            return false;
        }
        StorageSort.Mode mode = StorageSort.Mode.byIndex(id);
        if (mode != null) {
            StorageActions.sort(this.store, mode);
            this.broadcastChanges();
            return true;
        }
        if (id == BUTTON_QUICK_STACK) {
            StorageActions.quickStack(server, this.store);
            this.broadcastChanges();
            return true;
        }
        int slot = id - BUTTON_LOCK;
        if (slot >= 0 && slot < this.size) {
            this.store.toggleLock(slot);
            return true;
        }
        return this.extraButton(server, id);
    }

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        Slot slot = this.slots.get(index);
        if (!slot.hasItem()) {
            return ItemStack.EMPTY;
        }
        ItemStack stack = slot.getItem();
        ItemStack copy = stack.copy();
        int size = this.size;
        if (index < size) {
            if (!this.moveItemStackTo(stack, size, this.inventoryEnd(), true)) {
                return ItemStack.EMPTY;
            }
        } else if (this.store != null) {
            // Server: into unlocked slots only.
            if (StorageActions.insertUnlocked(this.store, stack) == 0) {
                return ItemStack.EMPTY;
            }
        } else if (!this.moveUnlocked(stack)) {
            return ItemStack.EMPTY;
        }
        if (stack.isEmpty()) {
            slot.set(ItemStack.EMPTY);
        } else {
            slot.setChanged();
        }
        return copy;
    }

    /** Client-side prediction of a shift-click into the crate, skipping locked slots. */
    private boolean moveUnlocked(ItemStack stack) {
        boolean moved = false;
        for (int i = 0; i < this.size && !stack.isEmpty(); i++) {
            if (!this.isLocked(i) && this.moveItemStackTo(stack, i, i + 1, false)) {
                moved = true;
            }
        }
        return moved;
    }

    @Override
    public boolean stillValid(Player player) {
        return this.container.stillValid(player);
    }

    @Override
    public void removed(Player player) {
        super.removed(player);
        this.container.stopOpen(player);
    }

    /** A crate slot: refuses storage that would nest. */
    static final class StorageSlot extends Slot {
        private final java.util.function.BooleanSupplier visible;

        StorageSlot(Container container, int index, int x, int y, java.util.function.BooleanSupplier visible) {
            //? if >=26.4 {
            super(container, index, x, y, Slot.Section.CONTAINER);
            //?} else {
            /*super(container, index, x, y);
            *///?}
            this.visible = visible;
        }

        @Override
        public boolean isActive() {
            return this.visible.getAsBoolean();
        }

        @Override
        public boolean mayPlace(ItemStack stack) {
            return this.container.canPlaceItem(this.getContainerSlot(), stack);
        }
    }

    /** A player inventory slot that stays put while the menu is open: the pack being looked into. */
    static final class FixedSlot extends Slot {
        FixedSlot(Inventory inventory, int index, int x, int y, boolean hotbar) {
            //? if >=26.4 {
            super(inventory, index, x, y, hotbar ? Slot.Section.HOTBAR : Slot.Section.INVENTORY);
            //?} else {
            /*super(inventory, index, x, y);
            *///?}
        }

        @Override
        public boolean mayPickup(Player player) {
            return false;
        }

        @Override
        public boolean mayPlace(ItemStack stack) {
            return false;
        }
    }

    /** The lock words, read live from the crate or pack. */
    public static final class LockData implements ContainerData {
        private final SlotLocks locks;

        public LockData(SlotLocks locks) {
            this.locks = locks;
        }

        @Override
        public int get(int index) {
            return this.locks.word(index);
        }

        @Override
        public void set(int index, int value) {
        }

        @Override
        public int getCount() {
            return SlotLocks.words(this.locks.size());
        }
    }
}
