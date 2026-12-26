package za.co.neroland.nerostorage.data;

import com.google.gson.JsonObject;

import net.minecraft.server.level.ServerPlayer;

import za.co.neroland.nerolandcore.data.PlayerDataErasure;
import za.co.neroland.nerolandcore.data.PlayerDataExport;
import za.co.neroland.nerostorage.NeroStorageCommon;
import za.co.neroland.nerostorage.item.PackItem;
import za.co.neroland.nerostorage.lost.PackRecords;
import za.co.neroland.nerostorage.pack.BackSlots;
import za.co.neroland.nerostorage.pack.PackModuleTicker;
import za.co.neroland.nerostorage.shared.SharedRecords;

/**
 * NeroStorage's part of Core's player-data erasure and export. NeroStorage keeps three kinds of player data:
 * <ul>
 *   <li>the back slot (whether a player has unlocked it with a Pack Harness, and the pack worn in it), in the
 *       player's own save like the vanilla inventory;</li>
 *   <li>the pack record store {@code nerostorage:pack_records} ({@code lost.PackRecordStore}): lost-pack markers
 *       (owner id, dimension, block position, time; seen only by the owner on a map) and camp locks (owner id and
 *       time), each kept for a configured number of days.</li>
 *   <li>the shared storage store {@code nerostorage:shared_storage} ({@code shared.SharedStore}): who owns a Drop Box
 *       or Supply Cache and whom they let in, who took a kit and until when they wait, and each player's locker
 *       compartments with the items in them.</li>
 * </ul>
 * Erasure deletes the player's rows in both stores and refreshes Core's backup of each, closes the back slot
 * again for an online player (the worn pack is an item, which erasure leaves like any inventory item) and drops the
 * pack modules' session memory. Export lists all of it. Nothing here logs a player.
 */
public final class StorageData {

    private StorageData() {
    }

    public static void init() {
        PlayerDataErasure.register((server, player) -> {
            // Markers and camp locks first (then Core's backup of the store); works without a server in tests.
            PackRecords.erase(server, player);
            // Drop Boxes and caches lose their owner, helpers and claims go, locker compartments are emptied for good.
            SharedRecords.erase(server, player);
            if (server == null) {
                return;
            }
            ServerPlayer online = server.getPlayerList().getPlayer(player);
            if (online != null) {
                BackSlots.forgetUnlock(online);
                // The pack modules' session memory (refill and notice state, a kept pack view).
                PackModuleTicker.forget(online);
            }
        });
        PlayerDataExport.register(NeroStorageCommon.MOD_ID, (server, player) -> {
            JsonObject out = new JsonObject();
            com.google.gson.JsonElement records = PackRecords.export(server, player);
            if (records != null) {
                out.add("pack_records", records);
            }
            com.google.gson.JsonElement shared = SharedRecords.export(server, player);
            if (shared != null) {
                out.add("shared_storage", shared);
            }
            ServerPlayer online = server == null ? null : server.getPlayerList().getPlayer(player);
            if (online == null) {
                out.addProperty("note", "The back slot is kept in the player's own save; export while online.");
                return out;
            }
            out.addProperty("back_slot_unlocked", BackSlots.holder(online).nerostorage$backUnlocked());
            out.addProperty("worn_pack", BackSlots.worn(online).getItem() instanceof PackItem pack
                    ? pack.tier().id() : "none");
            return out;
        });
    }
}
