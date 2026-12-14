package za.co.neroland.nerostorage.menu;

import net.minecraft.network.chat.Component;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.SimpleContainerData;
import net.minecraft.world.item.ItemStack;

import za.co.neroland.nerostorage.pack.PackContainer;
import za.co.neroland.nerostorage.pack.PackSource;
import za.co.neroland.nerostorage.registry.ModMenus;
import za.co.neroland.nerostorage.storage.PackTier;
import za.co.neroland.nerostorage.storage.SlotLocks;

/**
 * A field pack in the shared storage screen: search, sort, quick-stack and slot locks, as for a crate. The pack being
 * looked into cannot be moved from its slot while the menu is open, and the menu closes if it leaves the hand or back
 * slot it was opened from.
 */
public final class PackMenu {

    private PackMenu() {
    }

    /** The client side of a pack menu (the server sends the contents). */
    public static StorageMenu client(PackTier tier, int id, Inventory inventory) {
        return new StorageMenu(ModMenus.pack(tier), tier.rows(), id, inventory, new SimpleContainer(tier.slots()),
                new SimpleContainerData(SlotLocks.words(tier.slots())), null, -1);
    }

    public static MenuProvider provider(Player player, PackSource source, ItemStack stack, PackTier tier) {
        return new SimpleMenuProvider((id, inventory, opener) -> {
            PackContainer pack = PackContainer.open(player, source, stack, tier);
            return new StorageMenu(ModMenus.pack(tier), tier.rows(), id, inventory, pack,
                    new StorageMenu.LockData(pack.locks()), pack, pack.inventoryIndex());
        }, Component.translatable("item.nerostorage." + tier.id()));
    }
}
