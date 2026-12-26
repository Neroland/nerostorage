package za.co.neroland.nerostorage.shared;

import java.util.function.Consumer;

import net.minecraft.world.Container;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

/** The slots the small shared-storage menus have in common: the player inventory, and slots that only show an item. */
final class InventorySlots {

    private InventorySlots() {
    }

    /** Adds the 36 player slots, main rows first, the inventory starting at {@code y}. */
    static void add(Consumer<Slot> add, Inventory inventory, int y) {
        for (int row = 0; row < 3; row++) {
            for (int col = 0; col < 9; col++) {
                //? if >=26.4 {
                add.accept(new Slot(inventory, 9 + row * 9 + col, 8 + col * 18, y + row * 18, Slot.Section.INVENTORY));
                //?} else {
                /*add.accept(new Slot(inventory, 9 + row * 9 + col, 8 + col * 18, y + row * 18));
                *///?}
            }
        }
        for (int col = 0; col < 9; col++) {
            //? if >=26.4 {
            add.accept(new Slot(inventory, col, 8 + col * 18, y + 58, Slot.Section.HOTBAR));
            //?} else {
            /*add.accept(new Slot(inventory, col, 8 + col * 18, y + 58));
            *///?}
        }
    }

    /** A picture of an item: never taken, never filled by hand. */
    static final class Shown extends Slot {
        Shown(Container container, int index, int x, int y) {
            //? if >=26.4 {
            super(container, index, x, y, Slot.Section.CONTAINER);
            //?} else {
            /*super(container, index, x, y);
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
}
