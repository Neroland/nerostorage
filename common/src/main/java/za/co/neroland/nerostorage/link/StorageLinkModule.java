package za.co.neroland.nerostorage.link;

import java.util.List;

import za.co.neroland.nerolandcore.link.LinkModuleInfo;
import za.co.neroland.nerolandcore.link.NeroLinkRegistry;
import za.co.neroland.nerostorage.NeroStorageCommon;
import za.co.neroland.nerostorage.config.NeroStorageConfig;
import za.co.neroland.nerostorage.platform.Services;
import za.co.neroland.nerostorage.telemetry.NeroStorageTelemetry;

/**
 * NeroStorage's plug into Neroland Core's link API (contract in {@code USING-NEROLINK.md}): the requester's own worn
 * pack and lost-pack markers for a companion client, and one owner-only event. Read only, and nothing is stored. With no
 * bridge mod installed it costs one registry entry.
 *
 * <p>Registered <b>last</b> in {@link NeroStorageCommon#init()}, wholly inside a try/catch. Bump
 * {@link #SCHEMA_VERSION} whenever a section's shape changes.
 */
public final class StorageLinkModule {

    public static final String MODULE_ID = NeroStorageCommon.MOD_ID;
    public static final int SCHEMA_VERSION = 1;

    public static final String SECTION_PACK = "pack";
    public static final String SECTION_LOST_PACKS = "lost_packs";
    public static final List<String> SECTIONS = List.of(SECTION_PACK, SECTION_LOST_PACKS);

    private StorageLinkModule() {
    }

    /** Registers the snapshot provider unless {@code linkModuleEnabled=false}. Never throws. */
    public static void init() {
        try {
            if (!NeroStorageConfig.linkModuleEnabled()) {
                return;
            }
            LinkModuleInfo info = new LinkModuleInfo(MODULE_ID, Services.PLATFORM.getModVersion(), SCHEMA_VERSION,
                    SECTIONS, List.of());
            NeroLinkRegistry.registerSnapshotProvider(new StorageLinkSnapshots(new ServerStorageLinkSource()), info);
        } catch (RuntimeException | LinkageError e) {
            NeroStorageCommon.LOGGER.warn("[NeroStorage] NeroLink module not registered: {}",
                    e.getClass().getSimpleName());
            NeroStorageTelemetry.captureHandledException(e, "link-module", "register");
        }
    }
}
