package za.co.neroland.nerostorage.network;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

import za.co.neroland.nerostorage.registry.StorageIds;

/**
 * The payloads on {@code nerostorage:main}, both clientbound: a notice that the worn pack's modules did something (a
 * kind and a count), and a player's back-state byte (an entity id and the byte). No item names, no position.
 */
public final class StoragePayloads {

    private StoragePayloads() {
    }

    /**
     * A pack module notice for the HUD notification stack.
     *
     * @param kind  {@link #MAGNET_ON}, {@link #MAGNET_OFF}, {@link #PACK_FULL} or {@link #VOIDED}
     * @param count items voided, for {@link #VOIDED}; 0 otherwise
     */
    public record PackNotice(int kind, int count) implements CustomPacketPayload {
        public static final int MAGNET_ON = 0;
        public static final int MAGNET_OFF = 1;
        public static final int PACK_FULL = 2;
        public static final int VOIDED = 3;
        public static final int UPLINK_RANGE = 4;
        public static final int UPLINK_FULL = 5;
        public static final int UPLINK_LOST = 6;
        public static final int KINDS = 7;

        //? if >=1.20.5 {
        public static final Type<PackNotice> TYPE = new Type<>(StorageIds.id("pack_notice"));
        //?} else {
        /*public static final Type<PackNotice> TYPE = new Type<>(StorageIds.id("pack_notice"), PackNotice.class);
        *///?}
        public static final StreamCodec<FriendlyByteBuf, PackNotice> STREAM_CODEC = StreamCodec.of(
                (b, p) -> {
                    b.writeByte(p.kind);
                    b.writeVarInt(p.count);
                },
                b -> new PackNotice(b.readUnsignedByte(), Math.max(0, b.readVarInt())));

        @Override
        public Type<PackNotice> type() {
            return TYPE;
        }
    }

    /**
     * A player's back state ({@code PackRules.syncByte}: worn tier and unlock flag), for the client that draws them.
     *
     * @param entityId the player's entity id on the receiving client
     * @param state    the back-state byte
     * @param colour   the worn pack's dye colour as {@code 0xFFRRGGBB}, or 0 when it is not dyed
     */
    public record BackState(int entityId, byte state, int colour) implements CustomPacketPayload {
        //? if >=1.20.5 {
        public static final Type<BackState> TYPE = new Type<>(StorageIds.id("back_state"));
        //?} else {
        /*public static final Type<BackState> TYPE = new Type<>(StorageIds.id("back_state"), BackState.class);
        *///?}
        public static final StreamCodec<FriendlyByteBuf, BackState> STREAM_CODEC = StreamCodec.of(
                (b, p) -> {
                    b.writeVarInt(p.entityId);
                    b.writeByte(p.state);
                    b.writeInt(p.colour);
                },
                b -> new BackState(b.readVarInt(), b.readByte(), b.readInt()));

        @Override
        public Type<BackState> type() {
            return TYPE;
        }
    }
}
