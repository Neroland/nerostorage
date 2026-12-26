package za.co.neroland.nerostorage.network;

import java.util.ArrayList;
import java.util.List;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

import org.jetbrains.annotations.Nullable;

import za.co.neroland.nerostorage.registry.StorageIds;
import za.co.neroland.nerostorage.storage.SharedRules;
import za.co.neroland.nerostorage.storage.FinderRules;

/**
 * The payloads on {@code nerostorage:main}. Clientbound: a notice that the worn pack's modules did something (a kind
 * and a count), a player's back-state byte (an entity id and the byte), the names on a Drop Box's or Supply Cache's
 * settings screen (to its owner only), and the containers to outline for the player who asked (block positions and
 * counts). Serverbound: the Item Finder's search.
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
        public static final int UPLINK_RANGE = 5;
        public static final int UPLINK_FULL = 6;
        public static final int UPLINK_LOST = 7;
        public static final int KINDS = 8;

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

    /**
     * Client to server: search the containers around the sender. The server checks the sender holds an Item Finder,
     * its cooldown and every id.
     *
     * @param sample search for the item in the sender's other hand; the rest is then empty
     * @param text   what the player typed, matched against items named on an anvil; never kept, logged or passed on
     * @param items  registry ids of the items whose own name or id matches, at most {@link FinderRules#MAX_ITEMS}
     */
    public record FinderSearch(boolean sample, String text, List<Integer> items) implements CustomPacketPayload {
        //? if >=1.20.5 {
        public static final Type<FinderSearch> TYPE = new Type<>(StorageIds.id("finder_search"));
        //?} else {
        /*public static final Type<FinderSearch> TYPE = new Type<>(StorageIds.id("finder_search"), FinderSearch.class);
        *///?}
        public static final StreamCodec<FriendlyByteBuf, FinderSearch> STREAM_CODEC = StreamCodec.of(
                (b, p) -> {
                    b.writeBoolean(p.sample);
                    b.writeUtf(p.text, FinderRules.MAX_TEXT);
                    b.writeVarInt(p.items.size());
                    p.items.forEach(b::writeVarInt);
                },
                b -> {
                    boolean sample = b.readBoolean();
                    String text = b.readUtf(FinderRules.MAX_TEXT);
                    int count = FinderRules.checkedSize(b.readVarInt(), FinderRules.MAX_ITEMS);
                    List<Integer> items = new ArrayList<>(count);
                    for (int i = 0; i < count; i++) {
                        items.add(b.readVarInt());
                    }
                    return new FinderSearch(sample, text, items);
                });

        @Override
        public Type<FinderSearch> type() {
            return TYPE;
        }
    }

    /**
     * One container to outline.
     *
     * @param pos   the block
     * @param side  the side its other half is on (a double chest), or null
     * @param count how many of the item it holds; 0 for a Bin Linker's group
     */
    public record Spot(BlockPos pos, @Nullable Direction side, int count) {
    }

    /**
     * Server to the one player who asked: the containers to outline for a while, nearest first.
     *
     * @param group      true for a Bin Linker's group, false for an Item Finder's answer
     * @param spots      at most {@link FinderRules#MAX_SPOTS}
     * @param containers how many containers there are in all
     * @param total      how many items they hold in all
     */
    public record Highlight(boolean group, List<Spot> spots, int containers, int total)
            implements CustomPacketPayload {
        //? if >=1.20.5 {
        public static final Type<Highlight> TYPE = new Type<>(StorageIds.id("highlight"));
        //?} else {
        /*public static final Type<Highlight> TYPE = new Type<>(StorageIds.id("highlight"), Highlight.class);
        *///?}
        public static final StreamCodec<FriendlyByteBuf, Highlight> STREAM_CODEC = StreamCodec.of(
                (b, p) -> {
                    b.writeBoolean(p.group);
                    b.writeVarInt(p.containers);
                    b.writeVarInt(p.total);
                    b.writeVarInt(p.spots.size());
                    for (Spot spot : p.spots) {
                        b.writeBlockPos(spot.pos);
                        b.writeByte(spot.side == null ? 0 : spot.side.get3DDataValue() + 1);
                        b.writeVarInt(spot.count);
                    }
                },
                b -> {
                    boolean group = b.readBoolean();
                    int containers = b.readVarInt();
                    int total = b.readVarInt();
                    int count = FinderRules.checkedSize(b.readVarInt(), FinderRules.MAX_SPOTS);
                    List<Spot> spots = new ArrayList<>(count);
                    for (int i = 0; i < count; i++) {
                        BlockPos pos = b.readBlockPos();
                        int side = b.readUnsignedByte();
                        spots.add(new Spot(pos, side == 0 ? null : Direction.from3DDataValue(side - 1),
                                b.readVarInt()));
                    }
                    return new Highlight(group, spots, containers, total);
                });

        /** A Bin Linker's group. */
        public static Highlight group(List<BlockPos> members) {
            return new Highlight(true, members.stream().limit(FinderRules.MAX_SPOTS)
                    .map(pos -> new Spot(pos, null, 0)).toList(), members.size(), 0);
        }

        @Override
        public Type<Highlight> type() {
            return TYPE;
        }
    }
}
