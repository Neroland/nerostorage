package za.co.neroland.nerostorage;

import net.minecraft.server.MinecraftServer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import za.co.neroland.nerostorage.config.NeroStorageConfig;
import za.co.neroland.nerostorage.data.StorageData;
import za.co.neroland.nerostorage.link.ServerStorageLinkSource;
import za.co.neroland.nerostorage.link.StorageLinkModule;
import za.co.neroland.nerostorage.network.StorageNetwork;
import za.co.neroland.nerostorage.platform.Services;
import za.co.neroland.nerostorage.registry.ModBlockEntities;
import za.co.neroland.nerostorage.registry.ModBlocks;
import za.co.neroland.nerostorage.registry.ModCreativeTab;
import za.co.neroland.nerostorage.registry.ModDataComponents;
import za.co.neroland.nerostorage.registry.ModItems;
import za.co.neroland.nerostorage.registry.ModMenus;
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

        // 0. Platform seams (PlatformInfo, NetworkPlatform), resolved here during construction and never lazily on a tick path.
        Services.init();

        // 1. Config first: everything below reads it, including telemetry's opt-out flag.
        NeroStorageConfig.init();

        // 2. Anonymous, NeroStorage-only crash reporting (opt-out via telemetryEnabled=false). A build whose DSN is
        //    the placeholder stays inert (see NeroStorageTelemetry's PLACEHOLDER_DSN guard).
        NeroStorageTelemetry.init();

        // 3. Content registries, in dependency order: data components (items carry them), blocks, block entities
        //    (name the blocks), items (name the blocks and queue themselves in the tab), menus; the creative tab last.
        ModDataComponents.init();
        ModBlocks.init();
        ModBlockEntities.init();
        ModItems.init();
        ModMenus.init();
        ModCreativeTab.init();

        // 4. Player-data erasure and export: the back slot's unlock flag and worn pack, kept in the player's own
        //    save, the pack record store (lost-pack markers, camp locks) and the shared storage store (owners of Drop
        //    Boxes and Supply Caches, kits taken, locker compartments) (StorageData). Crates, bins and the Pack Station
        //    hold items only, with no owner and no record of who used them.
        StorageData.init();
        // 5. Integrations through Core's APIs: the owner-only lost-pack map layer (Core's map layer API; read by any
        //    map mod, no map mod needed).
        za.co.neroland.nerostorage.map.LostPackMapLayer.init();
        //    Then the pack modules' sources: NeroTech's wireless chargers and NeroLogistics' item networks when those
        //    mods are installed, and the Battery Module in Core's item energy lookup.
        za.co.neroland.nerostorage.compat.nerotech.NeroTechCompat.init();
        za.co.neroland.nerostorage.compat.nerologistics.NeroLogisticsCompat.init();
        za.co.neroland.nerostorage.item.BatteryModuleItem.registerEnergy();
        // 5a. Optional siblings, each through its own public API and only when installed: Nerospace (suit air), NeroPower
        //     (carried radiation) and NeroCreatures (packs as saddlebags).
        za.co.neroland.nerostorage.compat.nerospace.NerospaceCompat.init();
        za.co.neroland.nerostorage.compat.neropower.NeroPowerCompat.init();
        za.co.neroland.nerostorage.compat.nerocreatures.NeroCreaturesCompat.init();
        // 5b. The exhibit in Core's Nero Mods Demo world (26.3 and newer); built only when a player creates that world.
        //? if >=26.3
        za.co.neroland.nerostorage.demo.NeroStorageDemoModule.register();
        // 6. Network payloads on NeroStorage's own channel, nerostorage:main: pack notices, back states,
        //    the Item Finder's search and the block highlights. Each loader registers
        //    the declared payloads right after this init returns.
        StorageNetwork.init();
        // 7. The NeroLink module goes last and swallows its own failures.
        StorageLinkModule.init();
    }

    /** Each loader calls this once the server has started. */
    public static void onServerStarted(MinecraftServer server) {
        ServerStorageLinkSource.started(server);
    }

    /** Each loader calls this when the server is stopping. */
    public static void onServerStopping(MinecraftServer server) {
        ServerStorageLinkSource.stopping(server);
        za.co.neroland.nerostorage.shared.SharedRecords.onServerStopping();
        za.co.neroland.nerostorage.linker.LinkerGroups.clear();
    }
}
