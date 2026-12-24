package za.co.neroland.nerostorage.mixin;

import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import za.co.neroland.nerostorage.pack.BackSlots;

/**
 * Drops the worn pack with the rest of the inventory. {@code Inventory.dropAll()} (the same signature on every line)
 * runs only for a death with keepInventory off, so the gamerule is honoured without reading it here. A Pack Tether
 * in the inventory or the worn pack (checked at HEAD, before the inventory drops) keeps the pack and is used up.
 */
@Mixin(Inventory.class)
abstract class InventoryMixin {

    @Shadow
    @Final
    public Player player;

    /** Whether a Pack Tether (or the server setting) keeps the worn pack through this death. */
    @Unique
    private boolean nerostorage$keepBack;

    @Inject(method = "dropAll", at = @At("HEAD"))
    private void nerostorage$tether(CallbackInfo ci) {
        // Before vanilla drops the inventory, so a tether in it is still there to be used up.
        this.nerostorage$keepBack = BackSlots.tetherOnDeath(this.player);
    }

    @Inject(method = "dropAll", at = @At("TAIL"))
    private void nerostorage$dropBack(CallbackInfo ci) {
        boolean keep = this.nerostorage$keepBack;
        this.nerostorage$keepBack = false;
        if (!keep) {
            BackSlots.dropOnDeath(this.player);
        }
    }
}
