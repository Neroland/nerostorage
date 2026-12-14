package za.co.neroland.nerostorage.mixin;

import net.minecraft.server.level.ServerPlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import za.co.neroland.nerostorage.pack.BackSlots;
import za.co.neroland.nerostorage.pack.PackModuleTicker;

/**
 * Carries the back slot to the new player on respawn and on the End exit ({@code restoreFrom(ServerPlayer, boolean)},
 * the same signature on every line): the unlock flag always, the worn pack whenever it is still there (it is gone
 * when it dropped on death). Also runs the worn pack's modules once per tick after the player's own tick
 * ({@code tick()} TAIL, every line).
 */
@Mixin(ServerPlayer.class)
abstract class ServerPlayerMixin {

    @Inject(method = "restoreFrom", at = @At("TAIL"))
    private void nerostorage$restoreBack(ServerPlayer oldPlayer, boolean restoreAll, CallbackInfo ci) {
        BackSlots.restore(oldPlayer, (ServerPlayer) (Object) this);
    }

    @Inject(method = "tick", at = @At("TAIL"))
    private void nerostorage$packModules(CallbackInfo ci) {
        PackModuleTicker.tick((ServerPlayer) (Object) this);
    }
}
