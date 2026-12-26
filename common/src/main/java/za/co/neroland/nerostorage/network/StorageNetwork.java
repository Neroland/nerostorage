package za.co.neroland.nerostorage.network;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.function.BiConsumer;
import java.util.function.Consumer;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerPlayer;

import za.co.neroland.nerostorage.NeroStorageCommon;
import za.co.neroland.nerostorage.platform.Services;

/**
 * NeroStorage's own payload channel, {@code nerostorage:main} (the Forge channel name; NeoForge and Fabric register
 * each payload type as {@code nerostorage:<name>}). Every payload is declared in {@link #init()} (common init step 6),
 * before any loader builds its channel; Core's network is never used. The storage screens use vanilla menu
 * buttons; the one serverbound payload is the Item Finder's search, checked in {@code finder.Finder}.
 */
public final class StorageNetwork {

    public record Clientbound<T extends CustomPacketPayload>(CustomPacketPayload.Type<T> type,
            StreamCodec<? super FriendlyByteBuf, T> codec, Consumer<T> handler) { }

    public record Serverbound<T extends CustomPacketPayload>(CustomPacketPayload.Type<T> type,
            StreamCodec<? super FriendlyByteBuf, T> codec, BiConsumer<T, ServerPlayer> handler) { }

    public static final String CHANNEL = "main";
    public static final String PROTOCOL_VERSION = "4";
    private static final List<Clientbound<?>> CLIENTBOUND = new ArrayList<>();
    private static final List<Serverbound<?>> SERVERBOUND = new ArrayList<>();
    private static final AtomicBoolean DECLARED = new AtomicBoolean();

    private StorageNetwork() {
    }

    private static <T extends CustomPacketPayload> void clientbound(CustomPacketPayload.Type<T> type,
            StreamCodec<? super FriendlyByteBuf, T> codec, Consumer<T> handler) {
        CLIENTBOUND.add(new Clientbound<>(type, codec, handler));
    }

    private static <T extends CustomPacketPayload> void serverbound(CustomPacketPayload.Type<T> type,
            StreamCodec<? super FriendlyByteBuf, T> codec, BiConsumer<T, ServerPlayer> handler) {
        SERVERBOUND.add(new Serverbound<>(type, codec, handler));
    }

    public static List<Clientbound<?>> clientbound() {
        return Collections.unmodifiableList(CLIENTBOUND);
    }

    public static List<Serverbound<?>> serverbound() {
        return Collections.unmodifiableList(SERVERBOUND);
    }

    public static boolean hasPayloads() {
        return !CLIENTBOUND.isEmpty() || !SERVERBOUND.isEmpty();
    }

    /** Declares every payload once. Common init step 6. */
    public static void init() {
        if (!DECLARED.compareAndSet(false, true)) {
            return;
        }
        clientbound(StoragePayloads.PackNotice.TYPE, StoragePayloads.PackNotice.STREAM_CODEC,
                p -> ClientSink.Holder.get().notice(p));
        clientbound(StoragePayloads.BackState.TYPE, StoragePayloads.BackState.STREAM_CODEC,
                p -> ClientSink.Holder.get().backState(p));
        clientbound(StoragePayloads.SharedPeople.TYPE, StoragePayloads.SharedPeople.STREAM_CODEC,
                p -> ClientSink.Holder.get().sharedPeople(p));
        clientbound(StoragePayloads.Highlight.TYPE, StoragePayloads.Highlight.STREAM_CODEC,
                p -> ClientSink.Holder.get().highlight(p));
        serverbound(StoragePayloads.FinderSearch.TYPE, StoragePayloads.FinderSearch.STREAM_CODEC,
                za.co.neroland.nerostorage.finder.Finder::search);
    }

    /** Client only: sends to the server. Nothing is sent when the server has no matching channel. Never throws. */
    public static void sendToServer(CustomPacketPayload payload) {
        try {
            Services.NETWORK.sendToServer(payload);
        } catch (RuntimeException e) {
            NeroStorageCommon.LOGGER.debug("[NeroStorage] payload not sent");
        }
    }

    /** Sends to one player; false when the client has no NeroStorage channel. Never throws. */
    public static boolean send(ServerPlayer player, CustomPacketPayload payload) {
        try {
            return Services.NETWORK.sendToPlayer(player, payload);
        } catch (RuntimeException e) {
            return false;
        }
    }
}
