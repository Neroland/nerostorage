package za.co.neroland.nerostorage.mixin;

import net.minecraft.network.protocol.game.ServerboundSetCreativeModeSlotPacket;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.network.ServerGamePacketListenerImpl;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import za.co.neroland.nerostorage.pack.BackSlots;

/**
 * Lets the creative inventory tab set the back slot: vanilla's {@code handleSetCreativeModeSlot} accepts only menu
 * indexes 1 to 45, and the back slot comes after them. On the server thread (the first, network-thread call falls
 * through to vanilla, which reschedules it), a packet for the back slot is handled by
 * {@link BackSlots#setFromCreative} and vanilla is skipped. The packet accessors are {@code slotNum()} /
 * {@code itemStack()} from 1.20.5 and {@code getSlotNum()} / {@code getItem()} below.
 */
@Mixin(ServerGamePacketListenerImpl.class)
abstract class ServerGamePacketListenerImplMixin {

    @Shadow
    public ServerPlayer player;

    @Inject(method = "handleSetCreativeModeSlot", at = @At("HEAD"), cancellable = true)
    private void nerostorage$creativeBackSlot(ServerboundSetCreativeModeSlotPacket packet, CallbackInfo ci) {
        //? if >=1.20.5 {
        int slot = packet.slotNum();
        //?} else {
        /*int slot = packet.getSlotNum();
        *///?}
        MinecraftServer server = this.player.level().getServer();
        if (server == null || !server.isSameThread() || !BackSlots.isBackSlot(this.player, slot)) {
            return;
        }
        //? if >=1.20.5 {
        BackSlots.setFromCreative(this.player, slot, packet.itemStack());
        //?} else {
        /*BackSlots.setFromCreative(this.player, slot, packet.getItem());
        *///?}
        ci.cancel();
    }
}
