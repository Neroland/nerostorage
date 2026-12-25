package za.co.neroland.nerostorage.network;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

import za.co.neroland.nerostorage.registry.StorageIds;
import za.co.neroland.nerostorage.storage.SharedRules;

/**
 * The payloads on {@code nerostorage:main}, all clientbound: a notice that the worn pack's modules did something (a
 * kind and a count), a player's back-state byte (an entity id and the byte), and the names on a Drop Box's or Supply
 * Cache's settings screen, for its owner only. No item names, no position.
 */
public final class StoragePayloads {

    private StoragePayloads() {
    }

    /**
     * A pack module notice for the HUD notification stack.
     *
     * @param kind  {@link #MAGNET_ON}, {@link #MAGNET_OFF}, {@link #PACK_FULL}, {@link #VOIDED} or
     *              {@link #DROP_BOX}
     * @param count items, for {@link #VOIDED} and {@link #DROP_BOX}; 0 otherwise
     */
    public record PackNotice(int kind, int count) implements CustomPacketPayload {
        public static final int MAGNET_ON = 0;
        public static final int MAGNET_OFF = 1;
        public static final int PACK_FULL = 2;
        public static final int VOIDED = 3;
        /** Something was put into the player's Drop Box; the count is how many items. */
        public static final int DROP_BOX = 4;
        public static final int KINDS = 5;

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

    /**
     * The people on an open settings screen, sent to the player who has it open and nobody else: whom the block lets
     * in, and who is online and could be added. Names only, in the order the screen's buttons count them; the client
     * keeps them while the screen is open. An empty name is a player whose name the server does not know.
     */
    public record SharedPeople(int containerId, java.util.List<String> helpers, java.util.List<String> candidates)
            implements CustomPacketPayload {
        private static final int MAX_NAME = 32;

        //? if >=1.20.5 {
        public static final Type<SharedPeople> TYPE = new Type<>(StorageIds.id("shared_people"));
        //?} else {
        /*public static final Type<SharedPeople> TYPE = new Type<>(StorageIds.id("shared_people"), SharedPeople.class);
        *///?}
        public static final StreamCodec<FriendlyByteBuf, SharedPeople> STREAM_CODEC = StreamCodec.of(
                (b, p) -> {
                    b.writeVarInt(p.containerId);
                    writeNames(b, p.helpers);
                    writeNames(b, p.candidates);
                },
                b -> new SharedPeople(b.readVarInt(), readNames(b, SharedRules.MAX_HELPERS),
                        readNames(b, SharedRules.MAX_CANDIDATES)));

        private static void writeNames(FriendlyByteBuf b, java.util.List<String> names) {
            b.writeVarInt(names.size());
            for (String name : names) {
                b.writeUtf(name.length() > MAX_NAME ? name.substring(0, MAX_NAME) : name, MAX_NAME);
            }
        }

        private static java.util.List<String> readNames(FriendlyByteBuf b, int max) {
            int n = b.readVarInt();
            if (n < 0 || n > max) {
                throw new IllegalArgumentException("Bad name count");
            }
            java.util.List<String> names = new java.util.ArrayList<>(n);
            for (int i = 0; i < n; i++) {
                names.add(b.readUtf(MAX_NAME));
            }
            return names;
        }

        @Override
        public Type<SharedPeople> type() {
            return TYPE;
        }
    }
}
