package za.co.neroland.nerostorage.platform;

import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerPlayer;

/** Loader seam for NeroStorage's own payloads ({@code nerostorage:main}). One implementation per loader. */
public interface NetworkPlatform {

    /** Sends to one player; false when that client has no NeroStorage channel (nothing is sent). */
    boolean sendToPlayer(ServerPlayer player, CustomPacketPayload payload);

    /** Client only: sends to the server; nothing is sent when the server has no NeroStorage channel. */
    void sendToServer(CustomPacketPayload payload);
}
