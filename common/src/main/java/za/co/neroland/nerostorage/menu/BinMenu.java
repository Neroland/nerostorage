package za.co.neroland.nerostorage.menu;

import java.util.List;

import net.minecraft.network.chat.Component;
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

import za.co.neroland.nerolandcore.upgrade.HintedSlot;
import za.co.neroland.nerolandcore.upgrade.UpgradeHints;
import za.co.neroland.nerolandcore.upgrade.UpgradeModules;
import za.co.neroland.nerolandcore.upgrade.UpgradeType;

import za.co.neroland.nerostorage.blockentity.BulkBinBlockEntity;
import za.co.neroland.nerostorage.registry.ModMenus;
import za.co.neroland.nerostorage.storage.BinSize;
import za.co.neroland.nerostorage.storage.CapacityMath;
import za.co.neroland.nerostorage.storage.ClickLimiter;

/**
 * The Bulk Bin screen: four Core Capacity module slots and the lock. Count and capacity reach the client as two
 * 15-bit words each. A module leaves only while what the bin holds still fits without it.
 */
public class BinMenu extends AbstractContainerMenu {

    public static final int BUTTON_LOCK = 0;
    public static final int DATA_COUNT = 5;
    public static final int MODULE_X = 53;
    public static final int MODULE_Y = 54;
    public static final int INVENTORY_Y = 84;
    public static final int SHOW_SLOT = BinSize.MODULE_SLOTS;
    public static final int SHOW_X = 8;
    public static final int SHOW_Y = 22;
    private static final int WORD = 1 << 15;

    private final Container modules;
    private final ContainerData data;
    @Nullable
    private final BulkBinBlockEntity bin;
    private final ClickLimiter limiter = new ClickLimiter();

    public static BinMenu client(int id, Inventory inventory) {
        return new BinMenu(id, inventory, new SimpleContainer(BinSize.MODULE_SLOTS), new SimpleContainer(1),
                new SimpleContainerData(DATA_COUNT), null);
    }

    @SuppressWarnings("this-escape")
    protected BinMenu(int id, Inventory inventory, Container modules, Container shown, ContainerData data,
            @Nullable BulkBinBlockEntity bin) {
        super(ModMenus.BULK_BIN.get(), id);
        this.modules = modules;
        this.data = data;
        this.bin = bin;
        for (int i = 0; i < BinSize.MODULE_SLOTS; i++) {
            this.addSlot(new ModuleSlot(modules, i, MODULE_X + i * 18, MODULE_Y, bin));
        }
        this.addSlot(new ShowSlot(shown));
        for (int row = 0; row < 3; row++) {
            for (int col = 0; col < 9; col++) {
                //? if >=26.4 {
                this.addSlot(new Slot(inventory, 9 + row * 9 + col, 8 + col * 18, INVENTORY_Y + row * 18, Slot.Section.INVENTORY));
                //?} else {
                /*this.addSlot(new Slot(inventory, 9 + row * 9 + col, 8 + col * 18, INVENTORY_Y + row * 18));
                *///?}
            }
        }
        for (int col = 0; col < 9; col++) {
            //? if >=26.4 {
            this.addSlot(new Slot(inventory, col, 8 + col * 18, INVENTORY_Y + 58, Slot.Section.HOTBAR));
            //?} else {
            /*this.addSlot(new Slot(inventory, col, 8 + col * 18, INVENTORY_Y + 58));
            *///?}
        }
        this.addDataSlots(data);
    }

    public static MenuProvider provider(BulkBinBlockEntity bin) {
        return new SimpleMenuProvider((id, inventory, player) -> new BinMenu(id, inventory, new ModuleContainer(bin),
                new TemplateContainer(bin), new LiveData(bin), bin), Component.translatable("block.nerostorage." + bin.size().id()));
    }

    public int total() {
        return this.data.get(0) | (this.data.get(1) << 15);
    }

    public int capacity() {
        return this.data.get(2) | (this.data.get(3) << 15);
    }

    public boolean locked() {
        return this.data.get(4) != 0;
    }

    @Override
    public boolean clickMenuButton(Player player, int id) {
        if (this.bin == null || id != BUTTON_LOCK || !this.stillValid(player)
                || !this.limiter.tryAcquire(player.level().getGameTime(), 1)) {
            return false;
        }
        this.bin.toggleLock();
        return true;
    }

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        Slot slot = this.slots.get(index);
        if (!slot.hasItem() || !slot.mayPickup(player)) {
            return ItemStack.EMPTY;
        }
        ItemStack stack = slot.getItem();
        ItemStack copy = stack.copy();
        int size = BinSize.MODULE_SLOTS;
        if (index == SHOW_SLOT) {
            return ItemStack.EMPTY;
        }
        if (index < size) {
            if (!this.moveItemStackTo(stack, SHOW_SLOT + 1, this.slots.size(), true)) {
                return ItemStack.EMPTY;
            }
        } else if (!this.moveItemStackTo(stack, 0, size, false)) {
            return ItemStack.EMPTY;
        }
        if (stack.isEmpty()) {
            slot.set(ItemStack.EMPTY);
        } else {
            slot.setChanged();
        }
        return copy;
    }

    @Override
    public boolean stillValid(Player player) {
        return this.bin == null ? true : this.bin.stillValid(player);
    }

    /** A module slot: Core Capacity modules only, with Core's empty-slot hint. */
    static final class ModuleSlot extends Slot implements HintedSlot {
        @Nullable
        private final BulkBinBlockEntity bin;

        ModuleSlot(Container container, int index, int x, int y, @Nullable BulkBinBlockEntity bin) {
            //? if >=26.4 {
            super(container, index, x, y, Slot.Section.CONTAINER);
            //?} else {
            /*super(container, index, x, y);
            *///?}
            this.bin = bin;
        }

        @Override
        public boolean mayPlace(ItemStack stack) {
            return UpgradeModules.typeOf(stack) == UpgradeType.CAPACITY;
        }

        @Override
        public boolean mayPickup(Player player) {
            return this.bin == null || CapacityMath.fits(this.bin.total(), this.bin.capacityWithout(this.getContainerSlot()));
        }

        @Override
        public List<Component> slotHint() {
            return UpgradeHints.forTypes(UpgradeType.CAPACITY);
        }
    }

    /** Shows the bin's item (one, read only), so the screen can draw it. */
    static final class ShowSlot extends Slot {
        ShowSlot(Container container) {
            //? if >=26.4 {
            super(container, 0, SHOW_X, SHOW_Y, Slot.Section.CONTAINER);
            //?} else {
            /*super(container, 0, SHOW_X, SHOW_Y);
            *///?}
        }

        @Override
        public boolean mayPlace(ItemStack stack) {
            return false;
        }

        @Override
        public boolean mayPickup(Player player) {
            return false;
        }
    }

    /** The bin's template as a one-slot, read-only container. */
    static final class TemplateContainer implements Container {
        private final BulkBinBlockEntity bin;

        TemplateContainer(BulkBinBlockEntity bin) {
            this.bin = bin;
        }

        @Override
        public int getContainerSize() {
            return 1;
        }

        @Override
        public boolean isEmpty() {
            return this.bin.template().isEmpty();
        }

        @Override
        public ItemStack getItem(int slot) {
            ItemStack template = this.bin.template();
            return template.isEmpty() ? ItemStack.EMPTY : template.copyWithCount(1);
        }

        @Override
        public ItemStack removeItem(int slot, int amount) {
            return ItemStack.EMPTY;
        }

        @Override
        public ItemStack removeItemNoUpdate(int slot) {
            return ItemStack.EMPTY;
        }

        @Override
        public void setItem(int slot, ItemStack stack) {
        }

        @Override
        public void setChanged() {
        }

        @Override
        public boolean stillValid(Player player) {
            return this.bin.stillValid(player);
        }

        @Override
        public void clearContent() {
        }
    }

    /** The bin's upgrade slots as a vanilla container. */
    static final class ModuleContainer implements Container {
        private final BulkBinBlockEntity bin;

        ModuleContainer(BulkBinBlockEntity bin) {
            this.bin = bin;
        }

        @Override
        public int getContainerSize() {
            return BinSize.MODULE_SLOTS;
        }

        @Override
        public boolean isEmpty() {
            for (int i = 0; i < BinSize.MODULE_SLOTS; i++) {
                if (!this.getItem(i).isEmpty()) {
                    return false;
                }
            }
            return true;
        }

        @Override
        public ItemStack getItem(int slot) {
            return this.bin.upgrades().getStack(slot);
        }

        @Override
        public ItemStack removeItem(int slot, int amount) {
            ItemStack current = this.getItem(slot);
            if (current.isEmpty() || amount <= 0) {
                return ItemStack.EMPTY;
            }
            ItemStack rest = current.copy();
            ItemStack out = rest.split(amount);
            this.bin.upgrades().setStack(slot, rest);
            return out;
        }

        @Override
        public ItemStack removeItemNoUpdate(int slot) {
            ItemStack out = this.getItem(slot);
            this.bin.upgrades().setStack(slot, ItemStack.EMPTY);
            return out;
        }

        @Override
        public void setItem(int slot, ItemStack stack) {
            this.bin.upgrades().setStack(slot, stack);
        }

        @Override
        public void setChanged() {
            this.bin.setChanged();
        }

        @Override
        public boolean stillValid(Player player) {
            return this.bin.stillValid(player);
        }

        @Override
        public void clearContent() {
            for (int i = 0; i < BinSize.MODULE_SLOTS; i++) {
                this.bin.upgrades().setStack(i, ItemStack.EMPTY);
            }
        }
    }

    /** Count, capacity and lock, read live from the bin. */
    static final class LiveData implements ContainerData {
        private final BulkBinBlockEntity bin;

        LiveData(BulkBinBlockEntity bin) {
            this.bin = bin;
        }

        @Override
        public int get(int index) {
            return switch (index) {
                case 0 -> this.bin.total() % WORD;
                case 1 -> (this.bin.total() >>> 15) % WORD;
                case 2 -> this.bin.capacity() % WORD;
                case 3 -> (this.bin.capacity() >>> 15) % WORD;
                case 4 -> this.bin.locked() ? 1 : 0;
                default -> 0;
            };
        }

        @Override
        public void set(int index, int value) {
        }

        @Override
        public int getCount() {
            return DATA_COUNT;
        }
    }
}
