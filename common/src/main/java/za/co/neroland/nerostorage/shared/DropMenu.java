package za.co.neroland.nerostorage.shared;

import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Container;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

import org.jetbrains.annotations.Nullable;

import za.co.neroland.nerostorage.content.StorageComponents;
import za.co.neroland.nerostorage.network.StoragePayloads;
import za.co.neroland.nerostorage.pack.PackModuleTicker;
import za.co.neroland.nerostorage.registry.ModMenus;

/**
 * A Drop Box for everyone but its owner: one slot that empties into the box at once. It shows nothing of what is
 * inside. When it closes, the owner is told how many items arrived (if they are online), not from whom.
 */
public final class DropMenu extends AbstractContainerMenu {

    public static final int SLOT_X = 80;
    public static final int SLOT_Y = 24;
    public static final int INVENTORY_Y = 76;

    private final Container in = new SimpleContainer(1);
    @Nullable
    private final DropBoxBlockEntity box;
    private int dropped;

    public static DropMenu client(int id, Inventory inventory) {
        return new DropMenu(id, inventory, null);
    }

    private DropMenu(int id, Inventory inventory, @Nullable DropBoxBlockEntity box) {
        super(ModMenus.DROP.get(), id);
        this.box = box;
        this.addSlot(new DropSlot(this.in));
        InventorySlots.add(this::addSlot, inventory, INVENTORY_Y);
    }

    static MenuProvider provider(DropBoxBlockEntity box) {
        return new SimpleMenuProvider((id, inventory, player) -> new DropMenu(id, inventory, box),
                Component.translatable("block.nerostorage.drop_box"));
    }

    private void flush() {
        ItemStack stack = this.in.getItem(0);
        if (this.box != null && !this.box.isRemoved() && !stack.isEmpty()) {
            this.dropped += this.box.deposit(stack);
            this.in.setItem(0, stack);
        }
    }

    @Override
    public void broadcastChanges() {
        this.flush();
        super.broadcastChanges();
    }

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        Slot slot = this.slots.get(index);
        ItemStack stack = slot.getItem();
        if (stack.isEmpty()) {
            return ItemStack.EMPTY;
        }
        ItemStack copy = stack.copy();
        if (index == 0) {
            if (!this.moveItemStackTo(stack, 1, this.slots.size(), true)) {
                return ItemStack.EMPTY;
            }
        } else {
            int moved = this.box == null ? 0 : this.box.deposit(stack);
            if (moved == 0) {
                return ItemStack.EMPTY;
            }
            this.dropped += moved;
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
        return this.box == null || this.box.stillValid(player);
    }

    @Override
    public void removed(Player player) {
        super.removed(player);
        if (this.box == null || !(player instanceof ServerPlayer server)) {
            return;
        }
        this.flush();
        this.clearContainer(player, this.in);
        if (this.dropped > 0) {
            SharedTable.Access row = SharedRecords.access(server.level().getServer(), this.box.sharedId());
            ServerPlayer owner = row == null ? null
                    : server.level().getServer().getPlayerList().getPlayer(row.owner());
            if (owner != null && owner != player) {
                PackModuleTicker.notice(owner, StoragePayloads.PackNotice.DROP_BOX, this.dropped);
            }
            this.dropped = 0;
        }
    }

    private static final class DropSlot extends Slot {
        DropSlot(Container container) {
            //? if >=26.4 {
            super(container, 0, SLOT_X, SLOT_Y, Slot.Section.CONTAINER);
            //?} else {
            /*super(container, 0, SLOT_X, SLOT_Y);
            *///?}
        }

        @Override
        public boolean mayPlace(ItemStack stack) {
            return !StorageComponents.refusedInStorage(stack);
        }
    }
}
