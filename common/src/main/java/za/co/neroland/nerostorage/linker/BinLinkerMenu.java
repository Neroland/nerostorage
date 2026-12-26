package za.co.neroland.nerostorage.linker;

import java.util.List;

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

import za.co.neroland.nerolandcore.upgrade.HintedSlot;
import za.co.neroland.nerolandcore.upgrade.UpgradeHints;
import za.co.neroland.nerolandcore.upgrade.UpgradeModules;
import za.co.neroland.nerolandcore.upgrade.UpgradeType;

import za.co.neroland.nerostorage.content.StorageComponents;
import za.co.neroland.nerostorage.network.StorageNetwork;
import za.co.neroland.nerostorage.network.StoragePayloads;
import za.co.neroland.nerostorage.registry.ModMenus;
import za.co.neroland.nerostorage.storage.ClickLimiter;
import za.co.neroland.nerostorage.storage.LinkerRules;

/**
 * The Bin Linker screen: what the group is doing, two Core Range module slots, the switch, the outline button and the
 * nine slots whose items it files.
 */
public class BinLinkerMenu extends AbstractContainerMenu {

    public static final int BUTTON_TOGGLE = 0;
    public static final int BUTTON_OUTLINE = 1;
    public static final int MODULE_X = 134;
    public static final int MODULE_Y = 58;
    public static final int INTAKE_Y = 92;
    public static final int INVENTORY_Y = 126;

    private static final int STATE = 0;
    private static final int MEMBERS = 1;
    private static final int CAP = 2;
    private static final int BINS = 3;
    private static final int CUT = 4;
    private static final int LEFT_OUT = 5;
    private static final int ENABLED = 6;
    private static final int DATA_COUNT = 7;
    private static final int OWN_SLOTS = LinkerRules.MODULE_SLOTS + LinkerRules.INTAKE_SLOTS;

    private final Container intake;
    private final ContainerData data;
    @Nullable
    private final BinLinkerBlockEntity linker;
    private final ClickLimiter limiter = new ClickLimiter();

    public static BinLinkerMenu client(int id, Inventory inventory) {
        return new BinLinkerMenu(id, inventory, new SimpleContainer(LinkerRules.MODULE_SLOTS),
                new SimpleContainer(LinkerRules.INTAKE_SLOTS), new SimpleContainerData(DATA_COUNT), null);
    }

    public static MenuProvider provider(BinLinkerBlockEntity linker) {
        return new SimpleMenuProvider((id, inventory, player) -> new BinLinkerMenu(id, inventory,
                new ModuleContainer(linker), linker, new LiveData(linker), linker),
                Component.translatable("block.nerostorage.bin_linker"));
    }

    @SuppressWarnings("this-escape")
    protected BinLinkerMenu(int id, Inventory inventory, Container modules, Container intake, ContainerData data,
            @Nullable BinLinkerBlockEntity linker) {
        super(ModMenus.BIN_LINKER.get(), id);
        this.intake = intake;
        this.data = data;
        this.linker = linker;
        for (int i = 0; i < LinkerRules.MODULE_SLOTS; i++) {
            this.addSlot(new ModuleSlot(modules, i, MODULE_X + i * 18, MODULE_Y));
        }
        for (int i = 0; i < LinkerRules.INTAKE_SLOTS; i++) {
            this.addSlot(new IntakeSlot(intake, i, 8 + i * 18, INTAKE_Y));
        }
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

    public BinLinkerBlockEntity.State state() {
        BinLinkerBlockEntity.State[] all = BinLinkerBlockEntity.State.values();
        return all[Math.floorMod(this.data.get(STATE), all.length)];
    }

    public int members() {
        return this.data.get(MEMBERS);
    }

    public int cap() {
        return this.data.get(CAP);
    }

    public int bins() {
        return this.data.get(BINS);
    }

    public int crates() {
        return Math.max(0, this.members() - this.bins());
    }

    public boolean cut() {
        return this.data.get(CUT) != 0;
    }

    public int leftOut() {
        return this.data.get(LEFT_OUT);
    }

    public boolean enabled() {
        return this.data.get(ENABLED) != 0;
    }

    @Override
    public boolean clickMenuButton(Player player, int id) {
        if (this.linker == null || (id != BUTTON_TOGGLE && id != BUTTON_OUTLINE) || !this.stillValid(player)
                || !this.limiter.tryAcquire(player.level().getGameTime(), 2)) {
            return false;
        }
        if (id == BUTTON_TOGGLE) {
            this.linker.toggle();
        } else if (player instanceof ServerPlayer server) {
            // Only the player with this screen open is told, and only where the containers in front of them are.
            StorageNetwork.send(server, StoragePayloads.Highlight.group(this.linker.memberPositions()));
        }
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
        if (index < OWN_SLOTS) {
            if (!this.moveItemStackTo(stack, OWN_SLOTS, this.slots.size(), true)) {
                return ItemStack.EMPTY;
            }
        } else if (!this.moveItemStackTo(stack, 0, OWN_SLOTS, false)) {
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
        return this.intake.stillValid(player);
    }

    /** A module slot: Core Range modules only, with Core's empty-slot hint. */
    static final class ModuleSlot extends Slot implements HintedSlot {
        ModuleSlot(Container container, int index, int x, int y) {
            //? if >=26.4 {
            super(container, index, x, y, Slot.Section.CONTAINER);
            //?} else {
            /*super(container, index, x, y);
            *///?}
        }

        @Override
        public boolean mayPlace(ItemStack stack) {
            return UpgradeModules.typeOf(stack) == UpgradeType.RANGE;
        }

        @Override
        public List<Component> slotHint() {
            return UpgradeHints.forTypes(UpgradeType.RANGE);
        }
    }

    /** One of the linker's own slots: takes anything storage takes; what has no place waits here. */
    static final class IntakeSlot extends Slot {
        IntakeSlot(Container container, int index, int x, int y) {
            //? if >=26.4 {
            super(container, index, x, y, Slot.Section.CONTAINER);
            //?} else {
            /*super(container, index, x, y);
            *///?}
        }

        @Override
        public boolean mayPlace(ItemStack stack) {
            return !StorageComponents.refusedInStorage(stack) && UpgradeModules.typeOf(stack) != UpgradeType.RANGE;
        }
    }

    /** The linker's module slots as a vanilla container. */
    static final class ModuleContainer implements Container {
        private final BinLinkerBlockEntity linker;

        ModuleContainer(BinLinkerBlockEntity linker) {
            this.linker = linker;
        }

        @Override
        public int getContainerSize() {
            return LinkerRules.MODULE_SLOTS;
        }

        @Override
        public boolean isEmpty() {
            for (int i = 0; i < LinkerRules.MODULE_SLOTS; i++) {
                if (!this.getItem(i).isEmpty()) {
                    return false;
                }
            }
            return true;
        }

        @Override
        public ItemStack getItem(int slot) {
            return this.linker.upgrades().getStack(slot);
        }

        @Override
        public ItemStack removeItem(int slot, int amount) {
            ItemStack current = this.getItem(slot);
            if (current.isEmpty() || amount <= 0) {
                return ItemStack.EMPTY;
            }
            ItemStack rest = current.copy();
            ItemStack out = rest.split(amount);
            this.linker.upgrades().setStack(slot, rest);
            return out;
        }

        @Override
        public ItemStack removeItemNoUpdate(int slot) {
            ItemStack out = this.getItem(slot);
            this.linker.upgrades().setStack(slot, ItemStack.EMPTY);
            return out;
        }

        @Override
        public void setItem(int slot, ItemStack stack) {
            this.linker.upgrades().setStack(slot, stack);
        }

        @Override
        public void setChanged() {
            this.linker.setChanged();
        }

        @Override
        public boolean stillValid(Player player) {
            return this.linker.stillValid(player);
        }

        @Override
        public void clearContent() {
            for (int i = 0; i < LinkerRules.MODULE_SLOTS; i++) {
                this.linker.upgrades().setStack(i, ItemStack.EMPTY);
            }
        }
    }

    /** The group's figures, read live from the linker. */
    static final class LiveData implements ContainerData {
        private final BinLinkerBlockEntity linker;

        LiveData(BinLinkerBlockEntity linker) {
            this.linker = linker;
        }

        @Override
        public int get(int index) {
            return switch (index) {
                case STATE -> this.linker.state().ordinal();
                case MEMBERS -> this.linker.memberCount();
                case CAP -> this.linker.cap();
                case BINS -> this.linker.binCount();
                case CUT -> this.linker.cut() ? 1 : 0;
                case LEFT_OUT -> this.linker.leftOut();
                case ENABLED -> this.linker.enabled() ? 1 : 0;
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
