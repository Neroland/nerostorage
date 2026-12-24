package za.co.neroland.nerostorage.map;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.UUID;

import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.Level;
import org.junit.jupiter.api.Test;

import za.co.neroland.nerolandcore.map.MapBounds;
import za.co.neroland.nerolandcore.map.MapLayerConformance;
import za.co.neroland.nerolandcore.map.MapLayerRegistry;
import za.co.neroland.nerolandcore.map.MapQueryResult;
import za.co.neroland.nerolandcore.map.MapViewer;
import za.co.neroland.nerostorage.lost.PackRecordTable;

/** The lost-pack layer under Core's map conformance: owner only, opaque ids, in bounds, in the asked dimension. */
class LostPackMapLayerTest {

    //? if <1.20.3 {
    /*// Minecraft 1.20.2's registries refuse to load without a game bootstrap.
    static {
        net.minecraft.SharedConstants.tryDetectVersion();
        net.minecraft.server.Bootstrap.bootStrap();
    }
    *///?}

    private static final ResourceKey<Level> OVERWORLD = dim("minecraft", "overworld");
    private static final ResourceKey<Level> MOON = dim("maptest", "moon");
    private static final UUID OWNER = new UUID(21, 1);
    private static final UUID STRANGER = new UUID(21, 2);
    private static final UUID THIRD = new UUID(21, 3);

    private static ResourceKey<Level> dim(String namespace, String path) {
        return ResourceKey.create(Registries.DIMENSION, Identifier.fromNamespaceAndPath(namespace, path));
    }

    private static MapViewer online(UUID id) {
        return MapViewer.forTest(id, null, OVERWORLD, new BlockPos(0, 64, 0));
    }

    private static LostPackMapLayer layer() {
        PackRecordTable table = new PackRecordTable();
        table.addMarker(OWNER, "minecraft:overworld", 40, 64, -30, 1L);
        table.addMarker(OWNER, "minecraft:overworld", 100, 70, 100, 2L);
        table.addMarker(OWNER, "minecraft:overworld", 30_000, 70, 30_000, 3L);
        table.addMarker(THIRD, "minecraft:overworld", 10, 64, 10, 4L);
        // The source returns every row, so the layer's own owner and dimension filters are what is tested.
        return new LostPackMapLayer((server, owner, dimension) -> table.markers());
    }

    @Test
    void passesCoreConformance() {
        MapLayerConformance.create(layer())
                .viewers(online(OWNER), online(STRANGER))
                .dimensions(OVERWORLD, MOON)
                .bounds(MapBounds.around(0, 0, 512))
                .farBounds(MapBounds.around(-20_000, -20_000, 256))
                .forbiddenIds(OWNER, THIRD)
                .expectEntitledSees(LostPackMapLayer.LOST_PACKS, 2)
                .verify();
    }

    @Test
    void showsOnlyTheViewersOwnMarkersInBounds() {
        MapLayerRegistry.register(layer());
        MapQueryResult result = MapLayerRegistry.query("nerostorage", online(OWNER), OVERWORLD,
                MapBounds.around(0, 0, 512));
        assertEquals(2, result.markers().size());
        assertEquals(0, MapLayerRegistry.query("nerostorage", online(STRANGER), OVERWORLD,
                MapBounds.around(0, 0, 512)).markers().size());
        assertEquals(0, MapLayerRegistry.query("nerostorage", online(OWNER), MOON,
                MapBounds.around(0, 0, 512)).markers().size());
    }
}
