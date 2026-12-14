package za.co.neroland.nerostorage.data;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.UUID;

import org.junit.jupiter.api.Test;

import za.co.neroland.nerolandcore.data.ErasureConformance;
import za.co.neroland.nerostorage.lost.PackRecordStore;
import za.co.neroland.nerostorage.lost.PackRecords;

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
}
