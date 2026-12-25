package za.co.neroland.nerostorage.data;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import java.util.UUID;

import org.junit.jupiter.api.Test;

import za.co.neroland.nerolandcore.data.ErasureConformance;
import za.co.neroland.nerostorage.lost.PackRecordStore;
import za.co.neroland.nerostorage.lost.PackRecords;
import za.co.neroland.nerostorage.shared.SharedRecords;
import za.co.neroland.nerostorage.shared.SharedStore;
import za.co.neroland.nerostorage.shared.SharedTable;

/** Core's erasure conformance over the pack record store, and the export that goes with it. */
class StorageDataErasureTest {

    private static final UUID OWNER = new UUID(11, 1);
    private static final UUID OTHER = new UUID(11, 2);

    private static PackRecordStore seeded() {
        PackRecordStore store = new PackRecordStore();
        store.table().addMarker(OWNER, "minecraft:overworld", 10, 64, -20, 1_000L);
        store.table().addMarker(OWNER, "minecraft:the_nether", 1, 2, 3, 2_000L);
        store.table().addCamp(OWNER, 3_000L);
        store.table().addMarker(OTHER, "minecraft:overworld", 99, 70, 99, 4_000L);
        store.table().addCamp(OTHER, 5_000L);
        return store;
    }

    @Test
    void coreErasureConformancePasses() {
        PackRecordStore store = seeded();
        StorageData.init();
        PackRecords.useDetachedForTest(store);
        try {
            ErasureConformance.create().probe("nerostorage:pack_records", store.table()::mentions).verify(null, OWNER);
            assertFalse(store.table().mentions(OWNER));
            assertTrue(store.table().mentions(OTHER), "a bystander keeps their marker and camp");
            assertEquals(1, store.table().markersOf(OTHER).size());
            assertEquals(1, store.table().campsOf(OTHER));
        } finally {
            PackRecords.useDetachedForTest(null);
        }
    }

    @Test
    void exportHoldsOnlyTheRequestersRows() {
        PackRecords.useDetachedForTest(seeded());
        try {
            String json = String.valueOf(PackRecords.export(null, OWNER));
            assertNotNull(PackRecords.export(null, OWNER));
            assertTrue(json.contains("the_nether"));
            assertTrue(json.contains("camp_locks"));
            assertFalse(json.contains("99"), "another player's marker is not exported");
            assertFalse(json.contains(OTHER.toString()));
            assertNull(PackRecords.export(null, new UUID(99, 99)));
        } finally {
            PackRecords.useDetachedForTest(null);
        }
    }

    private static SharedStore sharedStore() {
        SharedStore store = new SharedStore();
        SharedTable table = store.table();
        long box = table.newId();
        table.own(box, OWNER, 1_000L);
        table.addHelper(box, OTHER);
        long cache = table.newId();
        table.own(cache, OTHER, 2_000L);
        table.addHelper(cache, OWNER);
        table.claim(cache, OWNER, 9_000L);
        table.claim(box, OTHER, 9_500L);
        long locker = table.newId();
        table.put(new SharedTable.Compartment(locker, OWNER, List.of(), List.of(4), 3_000L));
        table.put(new SharedTable.Compartment(locker, OTHER, List.of(), List.of(5), 4_000L));
        return store;
    }

    @Test
    void erasureReachesTheSharedStorage() {
        SharedStore store = sharedStore();
        StorageData.init();
        SharedRecords.useDetachedForTest(store);
        try {
            ErasureConformance.create().probe("nerostorage:shared_storage", store.table()::mentions)
                    .verify(null, OWNER);
            assertFalse(store.table().mentions(OWNER));
            assertTrue(store.table().access(1L).isEmpty(), "the erased player's Drop Box has no owner");
            assertEquals(OTHER, store.table().access(2L).orElseThrow().owner(), "a bystander keeps their cache");
            assertTrue(store.table().access(2L).orElseThrow().helpers().isEmpty());
            assertEquals(1, store.table().lockersOf(OTHER), "a bystander keeps their compartment");
        } finally {
            SharedRecords.useDetachedForTest(null);
        }
    }

    @Test
    void sharedStorageExportNamesNobodyElse() {
        SharedRecords.useDetachedForTest(sharedStore());
        try {
            String json = String.valueOf(SharedRecords.export(null, OWNER));
            assertTrue(json.contains("\"players_let_in\":1"));
            assertTrue(json.contains("\"blocks_let_into\":1"));
            assertTrue(json.contains("\"next_kit_epoch_millis\":9000"));
            assertTrue(json.contains("\"last_used_epoch_millis\":3000"));
            assertFalse(json.contains("9500"), "another player's kit is not exported");
            assertFalse(json.contains("4000"), "another player's compartment is not exported");
            assertFalse(json.contains(OTHER.toString()));
            assertNull(SharedRecords.export(null, new UUID(99, 99)));
        } finally {
            SharedRecords.useDetachedForTest(null);
        }
    }
}
