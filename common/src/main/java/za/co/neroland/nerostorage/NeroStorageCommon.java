package za.co.neroland.nerostorage;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import za.co.neroland.nerostorage.config.NeroStorageConfig;
import za.co.neroland.nerostorage.platform.Services;
import za.co.neroland.nerostorage.registry.ModCreativeTab;
import za.co.neroland.nerostorage.telemetry.NeroStorageTelemetry;

/**
 * Loader-agnostic entry point for NeroStorage. Each loader entry point (Fabric / Forge / NeoForge) calls
 * {@link #init()} once during mod construction.
 *
 * <p>The ordering below is not cosmetic. Fabric registers <em>eagerly</em> (the moment a registry class is
 * touched), so anything that must exist before something else has to be listed before it, on every loader. Later
 * phases fill the reserved steps; nobody inserts work wherever is convenient.
 */
public final class NeroStorageCommon {

    public static final String MOD_ID = "nerostorage";
    public static final Logger LOGGER = LoggerFactory.getLogger("NeroStorage");

    private NeroStorageCommon() {
    }

    /** Called once per loader during mod construction. */
    public static void init() {
        LOGGER.info("[NeroStorage] common init");

        // 0. Platform seam (PlatformInfo), resolved here during construction and never lazily on a tick path.
        Services.init();

        // 1. Config first: everything below reads it, including telemetry's opt-out flag.
        NeroStorageConfig.init();

        // 2. Anonymous, NeroStorage-only crash reporting (opt-out via telemetryEnabled=false). A build whose DSN is
        //    the placeholder stays inert (see NeroStorageTelemetry's PLACEHOLDER_DSN guard).
        NeroStorageTelemetry.init();

        // 3. Content registries (blocks, block entities, items, menus arrive with phase 1); the creative tab last.
        ModCreativeTab.init();

        // 4. Player-data erasure (reserved: no player data is stored yet).
        // 5. Compat detection (reserved).
        // 6. Network payloads on NeroStorage's own channel, nerostorage:main (reserved: no payloads yet).
        // 7. The NeroLink module goes last and swallows its own failures (reserved).
    }
}
