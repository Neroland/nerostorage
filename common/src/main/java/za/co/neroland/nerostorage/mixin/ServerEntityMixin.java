package za.co.neroland.nerostorage.mixin;

import net.minecraft.server.level.ServerEntity;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import za.co.neroland.nerostorage.pack.BackSlots;

/**
 * When a player starts seeing another player ({@code addPairing(ServerPlayer)} TAIL, after the spawn packets; the same
 * signature on every line), sends the viewer the wearer's back-state byte so the worn pack is drawn.
 */
@Mixin(ServerEntity.class)
abstract class ServerEntityMixin {

    @Shadow
    @Final
    private Entity entity;

    @Inject(method = "addPairing", at = @At("TAIL"))
    private void nerostorage$sendBackState(ServerPlayer viewer, CallbackInfo ci) {
        if (this.entity instanceof Player wearer) {
            BackSlots.onStartSeeing(wearer, viewer);
        }
    }
}
