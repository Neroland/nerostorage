package za.co.neroland.nerostorage.link;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.TimeUnit;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;

import za.co.neroland.nerolandcore.link.LinkSnapshotProvider;
import za.co.neroland.nerostorage.lost.PackRecordTable;
import za.co.neroland.nerostorage.storage.PackModuleRules;

/**
 * The link module's two sections: {@code pack}, the pack on the requester's own back (online only, as it lives in their
 * save), and {@code lost_packs}, their own lost-pack markers (online or offline). No row ever belongs to anyone else and
 * no player id or name is sent; an unknown section or a request without a player gets an empty object.
 */
public final class StorageLinkSnapshots implements LinkSnapshotProvider {

    private final StorageLinkSource source;

    public StorageLinkSnapshots(StorageLinkSource source) {
        this.source = source;
    }

    @Override
    public String moduleId() {
        return StorageLinkModule.MODULE_ID;
    }

    @Override
    public int schemaVersion() {
        return StorageLinkModule.SCHEMA_VERSION;
    }

    @Override
    public List<String> sections() {
        return StorageLinkModule.SECTIONS;
    }

    @Override
    public JsonObject snapshot(UUID playerId, String section, Map<String, String> params) {
        if (playerId == null || section == null) {
            return new JsonObject();
        }
        return switch (section) {
            case StorageLinkModule.SECTION_PACK -> this.pack(playerId);
            case StorageLinkModule.SECTION_LOST_PACKS -> this.lostPacks(playerId);
            default -> new JsonObject();
        };
    }

    private static JsonObject head(boolean online) {
        JsonObject out = new JsonObject();
        out.addProperty("schema_version", StorageLinkModule.SCHEMA_VERSION);
        out.addProperty("player_online", online);
        return out;
    }

    private JsonObject pack(UUID player) {
        StorageLinkSource.Back back = this.source.back(player);
        JsonObject out = head(back != null);
        if (back == null) {
            return out;
        }
        out.addProperty("back_slot_open", back.open());
        StorageLinkSource.Worn worn = back.worn();
        out.addProperty("worn", worn != null);
        if (worn == null) {
            return out;
        }
        out.addProperty("tier", worn.tier().id());
        out.addProperty("colour", worn.colour());
        out.addProperty("slots", worn.tier().slots());
        out.addProperty("slots_used", worn.slotsUsed());
        long total = 0;
        for (StorageLinkSource.Line line : worn.items()) {
            total += line.count();
        }
        out.addProperty("item_count", total);
        out.add("items", items(worn.items()));
        JsonArray pouches = new JsonArray();
        for (StorageLinkSource.Pouch pouch : worn.pouches()) {
            JsonObject row = new JsonObject();
            row.addProperty("kind", pouch.kind().id());
            row.addProperty("slots", pouch.kind().slots());
            row.addProperty("slots_used", pouch.slotsUsed());
            row.addProperty("auto", pouch.auto());
            row.add("items", items(pouch.items()));
            pouches.add(row);
        }
        out.add("pouches", pouches);
        JsonArray modules = new JsonArray();
        for (StorageLinkSource.Line module : worn.modules()) {
            JsonObject row = new JsonObject();
            row.addProperty("item", module.item());
            row.addProperty("name", module.name());
            modules.add(row);
        }
        out.add("modules", modules);
        out.addProperty("module_slots", PackModuleRules.slots(worn.tier()));
        if (worn.magnet() != null) {
            out.addProperty("magnet", worn.magnet().id());
        }
        return out;
    }

    /** One row per item type, largest count first, then by id so equal counts keep their order between reads. */
    static JsonArray items(List<StorageLinkSource.Line> stacks) {
        Map<String, StorageLinkSource.Line> byItem = new LinkedHashMap<>();
        for (StorageLinkSource.Line stack : stacks) {
            byItem.merge(stack.item(), stack,
                    (a, b) -> new StorageLinkSource.Line(a.item(), a.name(), a.count() + b.count()));
        }
        List<StorageLinkSource.Line> lines = new ArrayList<>(byItem.values());
        lines.sort(Comparator.comparingInt(StorageLinkSource.Line::count).reversed()
                .thenComparing(StorageLinkSource.Line::item));
        JsonArray rows = new JsonArray();
        for (StorageLinkSource.Line line : lines) {
            JsonObject row = new JsonObject();
            row.addProperty("item", line.item());
            row.addProperty("name", line.name());
            row.addProperty("count", line.count());
            rows.add(row);
        }
        return rows;
    }

    private JsonObject lostPacks(UUID player) {
        JsonObject out = head(this.source.online(player));
        List<PackRecordTable.Marker> markers = this.source.lostPacks(player);
        out.addProperty("available", markers != null);
        if (markers == null) {
            return out;
        }
        int days = this.source.retentionDays();
        List<PackRecordTable.Marker> own = new ArrayList<>();
        for (PackRecordTable.Marker marker : markers) {
            if (marker.owner().equals(player)) {
                own.add(marker);
            }
        }
        own.sort(Comparator.comparingLong(PackRecordTable.Marker::created).reversed());
        JsonArray rows = new JsonArray();
        for (PackRecordTable.Marker marker : own) {
            JsonObject row = new JsonObject();
            row.addProperty("id", Long.toString(marker.id()));
            row.addProperty("dimension", marker.dimension());
            row.addProperty("x", marker.x());
            row.addProperty("y", marker.y());
            row.addProperty("z", marker.z());
            row.addProperty("lost_at", marker.created());
            row.addProperty("expires_at", marker.created() + TimeUnit.DAYS.toMillis(days));
            rows.add(row);
        }
        out.addProperty("retention_days", days);
        out.addProperty("count", rows.size());
        out.add("packs", rows);
        return out;
    }
}
