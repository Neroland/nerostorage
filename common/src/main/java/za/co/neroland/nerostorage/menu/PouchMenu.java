package za.co.neroland.nerostorage.menu;

import net.minecraft.network.chat.Component;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.SimpleContainerData;
import net.minecraft.world.item.ItemStack;

import za.co.neroland.nerostorage.item.PouchItem;
import za.co.neroland.nerostorage.pack.PackSource;
import za.co.neroland.nerostorage.pouch.PouchContainer;
import za.co.neroland.nerostorage.registry.ModMenus;
import za.co.neroland.nerostorage.storage.PouchKind;
import za.co.neroland.nerostorage.storage.SlotLocks;

/**
 * A pouch in the shared storage screen (search, sort, quick-stack, locks). The pouch being looked into cannot be moved
 * while the menu is open, and the slots take only what the pouch's tag lists (checked on both sides).
 */
public final class PouchMenu extends StorageMenu {

    private PouchMenu(PouchKind kind, int id, Inventory inventory, net.minecraft.world.Container container,
            net.minecraft.world.inventory.ContainerData data, SlotStore store, int fixed) {
        super(ModMenus.pouch(kind), kind.rows(), id, inventory, container, data, store, fixed);
    }

    /** The client side (the server sends the contents); its slots predict the tag check. */
    public static StorageMenu client(PouchKind kind, int id, Inventory inventory) {
        SimpleContainer predicted = new SimpleContainer(kind.slots()) {
            @Override
            public boolean canPlaceItem(int slot, ItemStack stack) {
                return PouchItem.accepts(kind, stack);
            }
        };
        return new PouchMenu(kind, id, inventory, predicted, new SimpleContainerData(SlotLocks.words(kind.slots())),
                null, -1);
    }

    public static MenuProvider provider(Player player, PackSource source, ItemStack stack, PouchKind kind) {
        return new SimpleMenuProvider((id, inventory, opener) -> {
            PouchContainer pouch = PouchContainer.open(player, source, stack, kind);
            return new PouchMenu(kind, id, inventory, pouch, new LockData(pouch.locks()), pouch,
                    pouch.inventoryIndex());
        }, Component.translatable("item.nerostorage." + kind.id()));
    }
}
