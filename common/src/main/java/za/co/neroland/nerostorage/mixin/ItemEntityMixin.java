package za.co.neroland.nerostorage.mixin;

import java.util.UUID;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import za.co.neroland.nerostorage.pack.PackModuleTicker;
import za.co.neroland.nerostorage.pack.PickupTarget;

/**
 * Lets a worn pack's Void and Pickup Filters see an item before vanilla puts it in the inventory
 * ({@code playerTouch(Player)} HEAD, the same signature on every line; server only), and answers whether an item is
 * meant for a player ({@link PickupTarget}) from its vanilla target.
 */
@Mixin(ItemEntity.class)
abstract class ItemEntityMixin implements PickupTarget {

    @Shadow
    @Nullable
    private UUID target;

    @Override
    public boolean nerostorage$meantFor(UUID player) {
        return this.target == null || this.target.equals(player);
    }

    @Inject(method = "playerTouch", at = @At("HEAD"), cancellable = true)
    private void nerostorage$packFilters(Player player, CallbackInfo ci) {
        if (player instanceof ServerPlayer server && PackModuleTicker.onPickup((ItemEntity) (Object) this, server)) {
            ci.cancel();
        }
    }
}
