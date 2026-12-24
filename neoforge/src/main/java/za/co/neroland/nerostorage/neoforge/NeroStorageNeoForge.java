package za.co.neroland.nerostorage.neoforge;

import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;

import za.co.neroland.nerolandcore.registry.RegistrationProvider;

import za.co.neroland.nerostorage.NeroStorageCommon;
import za.co.neroland.nerostorage.command.StorageCommands;

/** NeoForge entry point for NeroStorage. */
@Mod(NeroStorageCommon.MOD_ID)
public final class NeroStorageNeoForge {

    public NeroStorageNeoForge(IEventBus modEventBus, ModContainer modContainer) {
        NeroStorageCommon.LOGGER.info("[NeroStorage] NeoForge bootstrap");
        NeroStorageCommon.init();
        // Common init created NeroStorage's deferred registers through Core's registration seam; this attaches
        // them to our mod event bus.
        RegistrationProvider.attach(modEventBus);
        NeoForgeStorageCapabilities.register(modEventBus);
        NeoForgeStorageNetwork.register(modEventBus);
        net.neoforged.neoforge.common.NeoForge.EVENT_BUS.addListener(
                (net.neoforged.neoforge.event.RegisterCommandsEvent event) ->
                        StorageCommands.register(event.getDispatcher()));
        net.neoforged.neoforge.common.NeoForge.EVENT_BUS.addListener(
                (net.neoforged.neoforge.event.server.ServerStartedEvent event) ->
                        NeroStorageCommon.onServerStarted(event.getServer()));
        net.neoforged.neoforge.common.NeoForge.EVENT_BUS.addListener(
                (net.neoforged.neoforge.event.server.ServerStoppingEvent event) ->
                        NeroStorageCommon.onServerStopping(event.getServer()));
        // Client-only wiring; never loaded on a dedicated server.
        //? if >=1.21.9 {
        if (net.neoforged.fml.loading.FMLEnvironment.getDist() == net.neoforged.api.distmarker.Dist.CLIENT) {
        //?} else {
        /*if (net.neoforged.fml.loading.FMLEnvironment.dist == net.neoforged.api.distmarker.Dist.CLIENT) {
        *///?}
            NeoForgeStorageClient.init(modEventBus);
        }
    }
}
