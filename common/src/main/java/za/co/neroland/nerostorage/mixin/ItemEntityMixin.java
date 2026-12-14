package za.co.neroland.nerostorage.mixin;

import java.util.UUID;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import net.minecraft.world.item.ItemStack;

import za.co.neroland.nerostorage.content.StorageComponents;
import za.co.neroland.nerostorage.lost.PackRecords;
import za.co.neroland.nerostorage.pack.PackModuleTicker;
import za.co.neroland.nerostorage.pack.PickupTarget;

/**
 * Lets a worn pack's Void and Pickup Filters see an item before vanilla puts it in the inventory
 * ({@code playerTouch(Player)} HEAD, the same signature on every line; server only), and answers whether an item is
 * meant for a player ({@link PickupTarget}) from its vanilla target. A lost pack (one carrying a lost-pack marker id)
 * has the id taken off before anything picks it up; once it is picked up its marker is cleared, and if it stays on
 * the ground the id goes back on ({@code playerTouch} HEAD and TAIL).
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

    @Unique
    private long nerostorage$lostMarker;

    @Inject(method = "playerTouch", at = @At("HEAD"), cancellable = true)
    private void nerostorage$packFilters(Player player, CallbackInfo ci) {
        if (!(player instanceof ServerPlayer server)) {
            return;
        }
        ItemEntity self = (ItemEntity) (Object) this;
        long marker = StorageComponents.lostMarker(self.getItem());
        if (marker != 0L) {
            this.nerostorage$lostMarker = marker;
            StorageComponents.setLostMarker(self.getItem(), 0L);
        }
        if (PackModuleTicker.onPickup(self, server)) {
            this.nerostorage$settleMarker(server);
            ci.cancel();
        }
    }

    @Inject(method = "playerTouch", at = @At("TAIL"))
    private void nerostorage$lostPack(Player player, CallbackInfo ci) {
        if (player instanceof ServerPlayer server) {
            this.nerostorage$settleMarker(server);
        }
    }

    @Unique
    private void nerostorage$settleMarker(ServerPlayer player) {
        long marker = this.nerostorage$lostMarker;
        if (marker == 0L) {
            return;
        }
        this.nerostorage$lostMarker = 0L;
        ItemEntity self = (ItemEntity) (Object) this;
        ItemStack left = self.getItem();
        if (self.isRemoved() || left.isEmpty()) {
            PackRecords.onPickedUp(player.level().getServer(), marker);
        } else {
            StorageComponents.setLostMarker(left, marker);
        }
    }
}
