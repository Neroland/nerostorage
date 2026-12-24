package za.co.neroland.nerostorage.mixin;

import net.minecraft.server.level.ServerPlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import za.co.neroland.nerostorage.pack.BackSlots;
import za.co.neroland.nerostorage.pack.PackModuleTicker;

/**
 * Carries the back slot to the new player on respawn and on the End exit ({@code restoreFrom(ServerPlayer, boolean)},
 * the same signature on every line): the unlock flag always, the worn pack whenever it is still there (it is gone
 * when it dropped on death). Also runs the worn pack's modules once per tick after the player's own tick
 * ({@code tick()} TAIL, every line), and sends the player's own client its back-state byte whenever the byte or the
 * player's level changed since the last send (joining, respawning and changing dimension all give the client a new
 * player entity at the default). The same tick slows a player carrying a loaded Crate Dolly.
 */
@Mixin(ServerPlayer.class)
abstract class ServerPlayerMixin {

    @Unique
    private long nerostorage$sentBackState = Long.MIN_VALUE;

    @Unique
    private Object nerostorage$sentBackLevel;

    @Inject(method = "restoreFrom", at = @At("TAIL"))
    private void nerostorage$restoreBack(ServerPlayer oldPlayer, boolean restoreAll, CallbackInfo ci) {
        BackSlots.restore(oldPlayer, (ServerPlayer) (Object) this);
    }

    @Inject(method = "tick", at = @At("TAIL"))
    private void nerostorage$packModules(CallbackInfo ci) {
        ServerPlayer self = (ServerPlayer) (Object) this;
        long state = ((long) BackSlots.holder(self).nerostorage$backSync() << 32)
                | (BackSlots.holder(self).nerostorage$backColour() & 0xFFFFFFFFL);
        if (state != this.nerostorage$sentBackState || self.level() != this.nerostorage$sentBackLevel) {
            BackSlots.sendState(self, self);
            this.nerostorage$sentBackState = state;
            this.nerostorage$sentBackLevel = self.level();
        }
        PackModuleTicker.tick(self);
        za.co.neroland.nerostorage.dolly.Dollies.tick(self);
    }
}
