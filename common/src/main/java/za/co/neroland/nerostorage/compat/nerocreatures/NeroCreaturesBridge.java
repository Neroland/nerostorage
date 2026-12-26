package za.co.neroland.nerostorage.compat.nerocreatures;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

import za.co.neroland.nerocreatures.api.SaddlebagType;
import za.co.neroland.nerocreatures.api.Saddlebags;
import za.co.neroland.nerocreatures.api.WornSaddlebag;

import za.co.neroland.nerostorage.item.PackItem;
import za.co.neroland.nerostorage.menu.MenuOpener;
import za.co.neroland.nerostorage.menu.PackMenu;
import za.co.neroland.nerostorage.pack.PackSource;

/**
 * The only class that names a NeroCreatures type. Loaded only from {@link NeroCreaturesCompat} once NeroCreatures is
 * known to be there; compiled against its public API alone.
 */
final class NeroCreaturesBridge {

    private NeroCreaturesBridge() {
    }

    static void register() {
        Saddlebags.register(new PackSaddlebag());
    }

    /** A field pack on a mount. */
    private static final class PackSaddlebag implements SaddlebagType {

        @Override
        public boolean fits(ItemStack stack) {
            return stack.getItem() instanceof PackItem;
        }

        @Override
        public void open(ServerPlayer owner, WornSaddlebag bag) {
            ItemStack stack = bag.stack();
            if (stack.getItem() instanceof PackItem pack) {
                MenuOpener.open(owner, PackMenu.provider(owner, new OnMount(bag), stack, pack.tier(), bag.title()));
            }
        }
    }

    /** The pack while it hangs on the mount: gone for the menu as soon as the mount says so. */
    private record OnMount(WornSaddlebag bag) implements PackSource {

        @Override
        public ItemStack current(Player player) {
            return this.bag.stillValid(player) ? this.bag.stack() : ItemStack.EMPTY;
        }

        @Override
        public void changed() {
            this.bag.changed();
        }
    }
}
