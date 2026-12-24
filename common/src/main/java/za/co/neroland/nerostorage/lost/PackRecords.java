package za.co.neroland.nerostorage.lost;

import java.util.UUID;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;

import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;

import za.co.neroland.nerostorage.config.NeroStorageConfig;
import za.co.neroland.nerostorage.content.StorageComponents;
import za.co.neroland.nerostorage.link.StorageLinkEvents;

/**
 * The server side of the pack record store: lost-pack markers (recorded when a worn pack drops on death, cleared when
 * a player picks the pack up, after {@code lostPackRetentionDays} and on erasure) and camp locks. Nothing here logs a
 * player, a place or a time. Server thread only.
 */
public final class PackRecords {

    @Nullable
    private static volatile PackRecordStore detached;

    private PackRecords() {
    }

    /** Test hook: erasure and export without a server use {@code store}; {@code null} detaches. */
    public static void useDetachedForTest(@Nullable PackRecordStore store) {
        detached = store;
    }

    @Nullable
    static PackRecordStore store(@Nullable MinecraftServer server) {
        return server == null ? detached : PackRecordStore.get(server);
    }

    /** The store with expired rows swept (at most once a minute). */
    public static PackRecordStore live(MinecraftServer server) {
        PackRecordStore store = PackRecordStore.get(server);
        long now = System.currentTimeMillis();
        if (store.claimSweep(now) && store.table().sweep(now, NeroStorageConfig.lostPackRetentionDays(),
                NeroStorageConfig.campLockDays())) {
            store.changed();
        }
        return store;
    }

    /** A worn pack dropped on its owner's death: records the owner-only marker and tags the dropped stack with it. */
    public static void onDeathDrop(ServerPlayer owner, ItemEntity drop) {
        PackRecordStore store = live(owner.level().getServer());
        long id = store.table().addMarker(owner.getUUID(), drop.level().dimension().identifier().toString(),
                drop.getBlockX(), drop.getBlockY(), drop.getBlockZ(), System.currentTimeMillis());
        store.changed();
        ItemStack stamped = drop.getItem().copy();
        StorageComponents.setLostMarker(stamped, id);
        drop.setItem(stamped);
        // The pack waits for its owner instead of despawning after five minutes; the marker says where.
        drop.setUnlimitedLifetime();
        StorageLinkEvents.publish(owner.getUUID(), StorageLinkEvents.Change.LOST,
                store.table().markersOf(owner.getUUID()).size());
    }

    /** A player picked up a lost pack: its marker goes, whoever picked it up. */
    public static void onPickedUp(MinecraftServer server, long id) {
        PackRecordStore store = PackRecordStore.get(server);
        PackRecordTable.Marker marker = store.table().marker(id).orElse(null);
        if (marker != null && store.table().removeMarker(id)) {
            store.changed();
            StorageLinkEvents.publish(marker.owner(), StorageLinkEvents.Change.RECOVERED,
                    store.table().markersOf(marker.owner()).size());
        }
    }

    /** Erasure: every marker and camp lock of {@code player}, then Core's backup is refreshed. */
    public static void erase(@Nullable MinecraftServer server, UUID player) {
        PackRecordStore store = store(server);
        if (store == null || player == null) {
            return;
        }
        if (store.table().erase(player)) {
            store.changed();
            if (server != null) {
                store.backupNow(server);
            }
        }
    }

    /** {@code player}'s own rows for Core's export, or {@code null} when there are none. */
    @Nullable
    public static JsonElement export(@Nullable MinecraftServer server, UUID player) {
        PackRecordStore store = store(server);
        if (store == null || player == null || !store.table().mentions(player)) {
            return null;
        }
        JsonObject out = new JsonObject();
        JsonArray markers = new JsonArray();
        for (PackRecordTable.Marker marker : store.table().markersOf(player)) {
            JsonObject row = new JsonObject();
            row.addProperty("dimension", marker.dimension());
            row.addProperty("x", marker.x());
            row.addProperty("y", marker.y());
            row.addProperty("z", marker.z());
            row.addProperty("recorded_epoch_millis", marker.created());
            markers.add(row);
        }
        out.add("lost_pack_markers", markers);
        JsonArray camps = new JsonArray();
        for (PackRecordTable.Camp camp : store.table().camps()) {
            if (camp.owner().equals(player)) {
                JsonObject row = new JsonObject();
                row.addProperty("camp", camp.id());
                row.addProperty("pitched_epoch_millis", camp.created());
                camps.add(row);
            }
        }
        out.add("camp_locks", camps);
        return out;
    }
}
