package za.co.neroland.nerostorage.fabric;

import net.fabricmc.api.ModInitializer;

import za.co.neroland.nerostorage.NeroStorageCommon;

/** Fabric entry point for NeroStorage: common init (Fabric registers eagerly, so nothing needs attaching). */
public final class NeroStorageFabric implements ModInitializer {

    @Override
    public void onInitialize() {
        NeroStorageCommon.LOGGER.info("[NeroStorage] Fabric bootstrap");
        NeroStorageCommon.init();
    }
}
