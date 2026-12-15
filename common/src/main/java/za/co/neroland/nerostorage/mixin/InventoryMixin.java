package za.co.neroland.nerostorage.mixin;

import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import za.co.neroland.nerostorage.pack.BackSlots;

/**
 * Drops the worn pack with the rest of the inventory. {@code Inventory.dropAll()} (the same signature on every line)
 * runs only for a death with keepInventory off, so the gamerule is honoured without reading it here.
 */
@Mixin(Inventory.class)
abstract class InventoryMixin {

    @Shadow
    @Final
    public Player player;

    @Inject(method = "dropAll", at = @At("TAIL"))
    private void nerostorage$dropBack(CallbackInfo ci) {
        BackSlots.dropOnDeath(this.player);
    }
}
