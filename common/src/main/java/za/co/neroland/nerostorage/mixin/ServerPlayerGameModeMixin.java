package za.co.neroland.nerostorage.mixin;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.protocol.game.ServerboundPlayerActionPacket;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.level.ServerPlayerGameMode;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import za.co.neroland.nerostorage.pouch.ToolRolls;

/**
 * Lets a Tool Roll swap a better tool into the main hand before vanilla starts breaking a block
 * ({@code handleBlockBreakAction(BlockPos, Action, Direction, int, int)} HEAD, the same signature on every line), so
 * the server measures the break with the new tool. Server only; every check is in {@link ToolRolls}.
 */
@Mixin(ServerPlayerGameMode.class)
abstract class ServerPlayerGameModeMixin {

    @Shadow
    @Final
    protected ServerPlayer player;

    @Inject(method = "handleBlockBreakAction", at = @At("HEAD"))
    private void nerostorage$toolRoll(BlockPos pos, ServerboundPlayerActionPacket.Action action, Direction face,
            int maxBuildHeight, int sequence, CallbackInfo ci) {
        if (action == ServerboundPlayerActionPacket.Action.START_DESTROY_BLOCK) {
            ToolRolls.onStartBreaking(this.player, pos);
        }
    }
}
