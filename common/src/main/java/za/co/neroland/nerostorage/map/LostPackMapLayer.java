package za.co.neroland.nerostorage.map;

import java.util.List;
import java.util.Objects;
import java.util.UUID;

import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.level.Level;

import za.co.neroland.nerolandcore.map.MapBounds;
import za.co.neroland.nerolandcore.map.MapLabel;
import za.co.neroland.nerolandcore.map.MapLayerInfo;
import za.co.neroland.nerolandcore.map.MapLayerProvider;
import za.co.neroland.nerolandcore.map.MapLayerRegistry;
import za.co.neroland.nerolandcore.map.MapLayerSink;
import za.co.neroland.nerolandcore.map.MapMarker;
import za.co.neroland.nerolandcore.map.MapScope;
import za.co.neroland.nerolandcore.map.MapViewer;

import za.co.neroland.nerostorage.NeroStorageCommon;
import za.co.neroland.nerostorage.lost.PackRecordTable;
import za.co.neroland.nerostorage.lost.PackRecords;

/**
 * NeroStorage's answer to Core's map layer API (any map mod may draw it; NeroStorage depends on none):
 * {@code nerostorage:lost_packs} ({@link MapScope#OWNER}), a marker where each of the viewer's own worn packs dropped
 * when they died, in the dimension asked about. Only the owner ever sees their markers; the marker carries an opaque
 * row id, never a player. Read from the pack record store at query time; nothing else is stored.
 */
public final class LostPackMapLayer implements MapLayerProvider {

    public static final Identifier LOST_PACKS = id("lost_packs");
    private static final int ARGB = 0xFFFFA940;

    private static final List<MapLayerInfo> LAYERS =
            List.of(MapLayerInfo.of(LOST_PACKS, "map.layer.nerostorage.lost_packs", id("lost_pack"), MapScope.OWNER));

    /** Where the markers come from: the server's pack record store, or a seeded table in tests. */
    @FunctionalInterface
    public interface Source {
        List<PackRecordTable.Marker> markers(MinecraftServer server, UUID owner, String dimension);
    }

    private final Source source;

    public LostPackMapLayer() {
        this((server, owner, dimension) -> server == null ? List.of()
                : PackRecords.live(server).table().markersOf(owner, dimension));
    }

    public LostPackMapLayer(Source source) {
        this.source = Objects.requireNonNull(source);
    }

    /** Registers the layer with Core (common init step 5). A failure is logged and never takes the mod down. */
    public static void init() {
        try {
            MapLayerRegistry.register(new LostPackMapLayer());
        } catch (RuntimeException | LinkageError e) {
            NeroStorageCommon.LOGGER.warn("[NeroStorage] map layer not registered: {}", e.getClass().getSimpleName());
        }
    }

    private static Identifier id(String path) {
        return Identifier.fromNamespaceAndPath(NeroStorageCommon.MOD_ID, path);
    }

    @Override
    public String modId() {
        return NeroStorageCommon.MOD_ID;
    }

    @Override
    public List<MapLayerInfo> layers() {
        return LAYERS;
    }

    @Override
    public void query(MapViewer viewer, ResourceKey<Level> dimension, MapBounds bounds, MapLayerSink sink) {
        String dim = dimension.identifier().toString();
        for (PackRecordTable.Marker marker : this.source.markers(viewer.server(), viewer.id(), dim)) {
            if (sink.isFull(LOST_PACKS)) {
                return;
            }
            if (!marker.owner().equals(viewer.id()) || !dim.equals(marker.dimension())
                    || !bounds.contains(marker.x(), marker.z())) {
                continue;
            }
            sink.marker(MapMarker.builder("lost_pack/" + marker.id(), LOST_PACKS, dimension, marker.x(), marker.y(),
                            marker.z())
                    .icon(id("lost_pack"))
                    .label(MapLabel.translatable("map.nerostorage.lost_pack"))
                    .detail(MapLabel.translatable("map.nerostorage.lost_pack.detail"))
                    .argb(ARGB)
                    .build());
        }
    }
}
