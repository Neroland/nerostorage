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
 * The shared storage screen's menu, for every crate tier. The client learns the locks through data slots (15 per
 * word, so they survive the 16-bit sync); every action is a vanilla menu button, checked here on the server against
 * the open menu (still valid, rate-limited) before it touches the crate.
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

    private final CrateTier tier;
    private final Container container;
    private final ContainerData data;
    @Nullable
    private final FreightCrateBlockEntity crate;
    private final ClickLimiter limiter = new ClickLimiter();

    public static StorageMenu client(CrateTier tier, int id, Inventory inventory) {
        return new StorageMenu(tier, id, inventory, new SimpleContainer(tier.slots()),
                new SimpleContainerData(SlotLocks.words(tier.slots())), null);
    }

    @SuppressWarnings("this-escape")
    protected StorageMenu(CrateTier tier, int id, Inventory inventory, Container container, ContainerData data,
            @Nullable FreightCrateBlockEntity crate) {
        super(ModMenus.crate(tier), id);
        this.tier = tier;
        this.container = container;
        this.data = data;
        this.crate = crate;
        container.startOpen(inventory.player);
        for (int i = 0; i < tier.slots(); i++) {
            this.addSlot(new StorageSlot(container, i, SLOT_X + (i % CrateTier.COLUMNS) * 18,
                    SLOT_Y + (i / CrateTier.COLUMNS) * 18));
        }
        int invY = inventoryY(tier);
        for (int row = 0; row < 3; row++) {
            for (int col = 0; col < 9; col++) {
                //? if >=26.4 {
                this.addSlot(new Slot(inventory, 9 + row * 9 + col, 8 + col * 18, invY + row * 18, Slot.Section.INVENTORY));
                //?} else {
                /*this.addSlot(new Slot(inventory, 9 + row * 9 + col, 8 + col * 18, invY + row * 18));
                *///?}
            }
        }
        for (int col = 0; col < 9; col++) {
            //? if >=26.4 {
            this.addSlot(new Slot(inventory, col, 8 + col * 18, invY + 58, Slot.Section.HOTBAR));
            //?} else {
            /*this.addSlot(new Slot(inventory, col, 8 + col * 18, invY + 58));
            *///?}
        }
        this.addDataSlots(data);
    }

    /** Where the player inventory starts for a tier. */
    public static int inventoryY(CrateTier tier) {
        return SLOT_Y + tier.rows() * 18 + INVENTORY_GAP;
    }

    public static MenuProvider provider(FreightCrateBlockEntity crate) {
        CrateTier tier = crate.tier();
        return new SimpleMenuProvider((id, inventory, player) -> new StorageMenu(tier, id, inventory, crate,
                new LockData(crate.locks()), crate), Component.translatable("block.nerostorage." + tier.id()));
    }

    public CrateTier tier() {
        return this.tier;
    }

    public int storageSlots() {
        return this.tier.slots();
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
        if (this.crate == null || !(player instanceof ServerPlayer server) || !this.stillValid(player)
                || !this.limiter.tryAcquire(player.level().getGameTime(), 1)) {
            return false;
        }
        StorageSort.Mode mode = StorageSort.Mode.byIndex(id);
        if (mode != null) {
            StorageActions.sort(this.crate, mode);
            this.broadcastChanges();
            return true;
        }
        if (id == BUTTON_QUICK_STACK) {
            StorageActions.quickStack(server, this.crate);
            this.broadcastChanges();
            return true;
        }
        int slot = id - BUTTON_LOCK;
        if (slot >= 0 && slot < this.tier.slots()) {
            this.crate.toggleLock(slot);
            return true;
        }
        return false;
    }

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        Slot slot = this.slots.get(index);
        if (!slot.hasItem()) {
            return ItemStack.EMPTY;
        }
        ItemStack stack = slot.getItem();
        ItemStack copy = stack.copy();
        int size = this.tier.slots();
        if (index < size) {
            if (!this.moveItemStackTo(stack, size, this.slots.size(), true)) {
                return ItemStack.EMPTY;
            }
        } else if (this.crate != null) {
            // Server: into unlocked slots only.
            if (StorageActions.insertUnlocked(this.crate, stack) == 0) {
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
        for (int i = 0; i < this.tier.slots() && !stack.isEmpty(); i++) {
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
        StorageSlot(Container container, int index, int x, int y) {
            //? if >=26.4 {
            super(container, index, x, y, Slot.Section.CONTAINER);
            //?} else {
            /*super(container, index, x, y);
            *///?}
        }

        @Override
        public boolean mayPlace(ItemStack stack) {
            return this.container.canPlaceItem(this.getContainerSlot(), stack);
        }
    }

    /** The lock words, read live from the crate. */
    static final class LockData implements ContainerData {
        private final SlotLocks locks;

        LockData(SlotLocks locks) {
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
