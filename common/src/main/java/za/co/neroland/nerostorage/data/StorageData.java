package za.co.neroland.nerostorage.data;

import com.google.gson.JsonObject;

import net.minecraft.server.level.ServerPlayer;

import za.co.neroland.nerolandcore.data.PlayerDataErasure;
import za.co.neroland.nerolandcore.data.PlayerDataExport;
import za.co.neroland.nerostorage.NeroStorageCommon;
import za.co.neroland.nerostorage.item.PackItem;
import za.co.neroland.nerostorage.pack.BackSlots;
import za.co.neroland.nerostorage.pack.PackModuleTicker;

/**
 * NeroStorage's part of Core's player-data erasure and export. The only player data NeroStorage keeps is the back
 * slot: whether a player has unlocked it with a Pack Harness, and the pack worn in it. Both live in the player's own
 * save, like the vanilla inventory; there is no NeroStorage store. Erasure closes the back slot again for an online
 * player (the worn pack is an item, which erasure leaves like any inventory item) and drops the pack modules' session
 * memory. Pack modules and filters are item data on the pack. Nothing here logs a player.
 */
public final class StorageData {

    private StorageData() {
    }

    public static void init() {
        PlayerDataErasure.register((server, player) -> {
            ServerPlayer online = server.getPlayerList().getPlayer(player);
            if (online != null) {
                BackSlots.forgetUnlock(online);
                // The pack modules' session memory (refill and notice state, a kept pack view).
                PackModuleTicker.forget(online);
            }
        });
        PlayerDataExport.register(NeroStorageCommon.MOD_ID, (server, player) -> {
            JsonObject out = new JsonObject();
            ServerPlayer online = server.getPlayerList().getPlayer(player);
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
