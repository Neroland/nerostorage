package za.co.neroland.nerostorage.menu;

import net.minecraft.network.chat.Component;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

import za.co.neroland.nerostorage.pack.PackContainer;
import za.co.neroland.nerostorage.pack.PackModuleContainer;
import za.co.neroland.nerostorage.pack.PackSource;
import za.co.neroland.nerostorage.storage.PackTier;

/**
 * A field pack in the shared storage screen: search, sort, quick-stack and slot locks, as for a crate, plus the
 * module tab ({@link PackStorageMenu}). The pack being
 * looked into cannot be moved from its slot while the menu is open, and the menu closes if it leaves the hand or back
 * slot it was opened from.
 */
public final class PackMenu {

    private PackMenu() {
    }

    /** The client side of a pack menu (the server sends the contents). */
    public static StorageMenu client(PackTier tier, int id, Inventory inventory) {
        return PackStorageMenu.client(tier, id, inventory);
    }

    public static MenuProvider provider(Player player, PackSource source, ItemStack stack, PackTier tier) {
        return provider(player, source, stack, tier, Component.translatable("item.nerostorage." + tier.id()));
    }

    /** A pack menu under a title of its own (a mount's name). */
    public static MenuProvider provider(Player player, PackSource source, ItemStack stack, PackTier tier,
            Component title) {
        return new SimpleMenuProvider((id, inventory, opener) -> {
            PackContainer pack = PackContainer.open(player, source, stack, tier);
            PackModuleContainer modules = PackModuleContainer.open(player, source, stack, tier);
            return PackStorageMenu.server(tier, id, inventory, pack, modules);
        }, title);
    }
}
