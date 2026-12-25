package za.co.neroland.nerostorage.link;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

import com.google.gson.JsonObject;
import org.junit.jupiter.api.Test;

import za.co.neroland.nerostorage.lost.PackRecordTable;
import za.co.neroland.nerostorage.storage.PackTier;
import za.co.neroland.nerostorage.storage.PouchKind;

/** The link module's sections and event: the requester's own data only, in the shape USING-NEROLINK.md describes. */
class StorageLinkTest {

    private static final UUID OWNER = new UUID(31, 1);
    private static final UUID OTHER = new UUID(31, 2);
    private static final long DAY = 86_400_000L;

    /** Returns every marker whoever asks, so the snapshots' own owner filter is what is tested. */
    private static final class Fake implements StorageLinkSource {
        private final PackRecordTable table = new PackRecordTable();
        private boolean running = true;
        private Back back;

        private Fake() {
            this.table.addMarker(OWNER, "minecraft:overworld", 10, 64, -20, 1_000L);
            this.table.addMarker(OWNER, "minecraft:the_nether", 1, 2, 3, 2_000L);
            this.table.addMarker(OTHER, "minecraft:the_end", 7777, 70, 7777, 3_000L);
        }

        @Override
        public Back back(UUID player) {
            return OWNER.equals(player) ? this.back : null;
        }

        @Override
        public boolean online(UUID player) {
            return this.back(player) != null;
        }

        @Override
        public List<PackRecordTable.Marker> lostPacks(UUID player) {
            return this.running ? this.table.markers() : null;
        }

        @Override
        public int retentionDays() {
            return 7;
        }
    }

    private static StorageLinkSource.Line line(String item, int count) {
        return new StorageLinkSource.Line("minecraft:" + item, item, count);
    }

    private static StorageLinkSource.Worn worn(StorageLinkSource.Magnet magnet) {
        return new StorageLinkSource.Worn(PackTier.EXPEDITION_PACK, 0x3FA7A0, 4,
                List.of(line("dirt", 10), line("cobblestone", 64), line("dirt", 60)),
                List.of(new StorageLinkSource.Pouch(PouchKind.SEED_POUCH, 1, true, List.of(line("wheat_seeds", 5)))),
                List.of(new StorageLinkSource.Line("nerostorage:magnet_module", "Magnet Module", 1)), magnet);
    }

    private static JsonObject ask(Fake fake, UUID player, String section) {
        return new StorageLinkSnapshots(fake).snapshot(player, section, Map.of());
    }

    @Test
    void packIsReadOnlyWhileOnline() {
        JsonObject offline = ask(new Fake(), OWNER, "pack");
        assertEquals(Set.of("schema_version", "player_online"), offline.keySet());
        assertFalse(offline.get("player_online").getAsBoolean());
    }

    @Test
    void emptyBackSlotSaysOnlyWhetherItIsOpen() {
        Fake fake = new Fake();
        fake.back = new StorageLinkSource.Back(false, null);
        JsonObject out = ask(fake, OWNER, "pack");
        assertEquals(Set.of("schema_version", "player_online", "back_slot_open", "worn"), out.keySet());
        assertFalse(out.get("back_slot_open").getAsBoolean());
        assertFalse(out.get("worn").getAsBoolean());
    }

    @Test
    void wornPackMergesStacksAndListsPouchesApart() {
        Fake fake = new Fake();
        fake.back = new StorageLinkSource.Back(true, worn(StorageLinkSource.Magnet.ON));
        JsonObject out = ask(fake, OWNER, "pack");
        assertEquals("expedition_pack", out.get("tier").getAsString());
        assertEquals(45, out.get("slots").getAsInt());
        assertEquals(4, out.get("slots_used").getAsInt());
        assertEquals(134, out.get("item_count").getAsInt());
        assertEquals(3, out.get("module_slots").getAsInt());
        assertEquals("on", out.get("magnet").getAsString());
        assertEquals(2, out.getAsJsonArray("items").size());
        JsonObject first = out.getAsJsonArray("items").get(0).getAsJsonObject();
        assertEquals("minecraft:dirt", first.get("item").getAsString());
        assertEquals(70, first.get("count").getAsInt());
        JsonObject pouch = out.getAsJsonArray("pouches").get(0).getAsJsonObject();
        assertEquals("seed_pouch", pouch.get("kind").getAsString());
        assertEquals(18, pouch.get("slots").getAsInt());
        assertTrue(pouch.get("auto").getAsBoolean());
        assertEquals(1, out.getAsJsonArray("modules").size());
        fake.back = new StorageLinkSource.Back(true, worn(null));
        assertFalse(ask(fake, OWNER, "pack").has("magnet"));
    }

    @Test
    void lostPacksAreTheRequestersOwnNewestFirst() {
        JsonObject out = ask(new Fake(), OWNER, "lost_packs");
        assertFalse(out.get("player_online").getAsBoolean());
        assertTrue(out.get("available").getAsBoolean());
        assertEquals(2, out.get("count").getAsInt());
        JsonObject newest = out.getAsJsonArray("packs").get(0).getAsJsonObject();
        assertEquals("minecraft:the_nether", newest.get("dimension").getAsString());
        assertEquals(2_000L, newest.get("lost_at").getAsLong());
        assertEquals(2_000L + 7 * DAY, newest.get("expires_at").getAsLong());
        String json = out.toString();
        assertFalse(json.contains("7777"), "another player's marker is not sent");
        assertFalse(json.contains(OWNER.toString()));
        assertFalse(json.contains(OTHER.toString()));
    }

    @Test
    void strangersUnknownSectionsAndAStoppedServerGetNothing() {
        Fake fake = new Fake();
        fake.back = new StorageLinkSource.Back(true, worn(null));
        UUID stranger = new UUID(31, 9);
        assertFalse(ask(fake, stranger, "pack").has("worn"));
        assertEquals(0, ask(fake, stranger, "lost_packs").get("count").getAsInt());
        assertEquals(0, ask(fake, OWNER, "crates").size());
        assertEquals(0, ask(fake, null, "pack").size());
        fake.running = false;
        JsonObject stopped = ask(fake, OWNER, "lost_packs");
        assertFalse(stopped.get("available").getAsBoolean());
        assertFalse(stopped.has("packs"));
    }

    @Test
    void theEventCarriesAChangeAndACountOnly() {
        JsonObject lost = StorageLinkEvents.payload(StorageLinkEvents.Change.LOST, 2);
        assertEquals(Set.of("change", "count"), lost.keySet());
        assertEquals("lost", lost.get("change").getAsString());
        assertEquals("recovered",
                StorageLinkEvents.payload(StorageLinkEvents.Change.RECOVERED, 0).get("change").getAsString());
    }
}
