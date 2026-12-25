package za.co.neroland.nerostorage.fabric;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.transfer.v1.item.ContainerStorage;
import net.fabricmc.fabric.api.transfer.v1.item.ItemStorage;
import net.fabricmc.fabric.api.transfer.v1.storage.Storage;

import za.co.neroland.nerostorage.NeroStorageCommon;
import za.co.neroland.nerostorage.command.StorageCommands;
import za.co.neroland.nerostorage.registry.ModBlockEntities;

/**
 * Fabric entry point for NeroStorage: common init (Fabric registers eagerly, so nothing needs attaching), the payloads on `nerostorage:main`, the item
 * storage of the crates and bins on the Transfer API (sided by each block's side config) and the command.
 */
public final class NeroStorageFabric implements ModInitializer {

    @Override
    public void onInitialize() {
        NeroStorageCommon.LOGGER.info("[NeroStorage] Fabric bootstrap");
        NeroStorageCommon.init();
        FabricStorageNetwork.registerCommon();
        ItemStorage.SIDED.registerForBlockEntity((be, side) -> ContainerStorage.of(be, side),
                ModBlockEntities.FREIGHT_CRATE.get());
        ItemStorage.SIDED.registerForBlockEntity((be, side) -> ContainerStorage.of(be, side),
                ModBlockEntities.BULK_BIN.get());
        ItemStorage.SIDED.registerForBlockEntity((be, side) -> ContainerStorage.of(be, side),
                ModBlockEntities.PACK_STATION.get());
        // Without a side every slot would be open, so these two answer an empty storage there. (No provider, or null,
        // would fall through to Fabric's own wrapper for any container.)
        ItemStorage.SIDED.registerForBlockEntity((be, side) -> side == null ? Storage.empty()
                : ContainerStorage.of(be, side), ModBlockEntities.DROP_BOX.get());
        ItemStorage.SIDED.registerForBlockEntity((be, side) -> side == null ? Storage.empty()
                : ContainerStorage.of(be, side), ModBlockEntities.SUPPLY_CACHE.get());
        ItemStorage.SIDED.registerForBlockEntity((be, side) -> ContainerStorage.of(be, side),
                ModBlockEntities.BIN_LINKER.get());
        CommandRegistrationCallback.EVENT.register(
                (dispatcher, registryAccess, environment) -> StorageCommands.register(dispatcher));
        ServerLifecycleEvents.SERVER_STARTED.register(NeroStorageCommon::onServerStarted);
        ServerLifecycleEvents.SERVER_STOPPING.register(NeroStorageCommon::onServerStopping);
    }
}
