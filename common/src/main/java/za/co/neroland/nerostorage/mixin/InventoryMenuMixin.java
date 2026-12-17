package za.co.neroland.nerostorage.mixin;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.InventoryMenu;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import za.co.neroland.nerostorage.pack.BackSlot;
import za.co.neroland.nerostorage.pack.BackSlots;
import za.co.neroland.nerostorage.pack.PackModuleTicker;
import za.co.neroland.nerostorage.storage.ClickLimiter;

/**
 * Adds the back slot to the player's inventory menu (after every vanilla slot, so vanilla slot numbers are
 * unchanged) and answers the open-pack key, which arrives as a vanilla menu button on this menu: no packet of our
 * own. The constructor {@code (Inventory, boolean, Player)} is the same on every line, and no vanilla class between
 * {@code InventoryMenu} and {@code AbstractContainerMenu} declares {@code clickMenuButton}.
 */
@Mixin(InventoryMenu.class)
abstract class InventoryMenuMixin extends AbstractContainerMenu {

    @Unique
    private final ClickLimiter nerostorage$limiter = new ClickLimiter();

    protected InventoryMenuMixin() {
        super(null, 0);
    }

    @Inject(method = "<init>", at = @At("TAIL"))
    private void nerostorage$addBackSlot(Inventory inventory, boolean active, Player owner, CallbackInfo ci) {
        this.addSlot(new BackSlot(owner, BackSlots.SLOT_X, BackSlots.SLOT_Y));
    }

    @Override
    public boolean clickMenuButton(Player player, int id) {
        if (id == BackSlots.BUTTON_OPEN && player instanceof ServerPlayer server
                && this.nerostorage$limiter.tryAcquire(player.level().getGameTime(), 1)) {
            BackSlots.openWorn(server);
            return true;
        }
        if (id == BackSlots.BUTTON_MAGNET && player instanceof ServerPlayer server
                && this.nerostorage$limiter.tryAcquire(player.level().getGameTime(), 1)) {
            return PackModuleTicker.toggleMagnet(server);
        }
        if ((id == BackSlots.BUTTON_TOOL_SWAP_OFF || id == BackSlots.BUTTON_TOOL_SWAP_ON)
                && player instanceof ServerPlayer server
                && this.nerostorage$limiter.tryAcquire(player.level().getGameTime(), 1)) {
            BackSlots.holder(server).nerostorage$runtime().setToolSwapOff(id == BackSlots.BUTTON_TOOL_SWAP_OFF);
            return true;
        }
        return false;
    }
}
