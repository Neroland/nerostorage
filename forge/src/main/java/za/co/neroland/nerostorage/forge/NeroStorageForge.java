package za.co.neroland.nerostorage.forge;

import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;

import za.co.neroland.nerolandcore.registry.RegistrationProvider;

import za.co.neroland.nerostorage.NeroStorageCommon;
import za.co.neroland.nerostorage.command.StorageCommands;

/** MinecraftForge entry point for NeroStorage. */
@Mod(NeroStorageCommon.MOD_ID)
public final class NeroStorageForge {

    //? if >=1.20.5 {
    public NeroStorageForge(FMLJavaModLoadingContext context) {
    //?} else {
    /*public NeroStorageForge() {
        FMLJavaModLoadingContext context = FMLJavaModLoadingContext.get();
    *///?}
        NeroStorageCommon.LOGGER.info("[NeroStorage] Forge bootstrap");
        NeroStorageCommon.init();
        // Forge seals the channel at build(), so the payloads are registered straight after common init.
        ForgeStorageNetwork.register();
        // Common init created NeroStorage's deferred registers through Core's registration seam; this attaches
        // them to our mod bus group.
        //? if >=1.21.6 {
        RegistrationProvider.attach(context.getModBusGroup());
        //?} else {
        /*RegistrationProvider.attach(context.getModEventBus());
        *///?}
        ForgeStorageCapabilities.register();
        //? if >=1.21.6 {
        net.minecraftforge.event.RegisterCommandsEvent.BUS.addListener(
                event -> StorageCommands.register(event.getDispatcher()));
        net.minecraftforge.event.server.ServerStartedEvent.BUS.addListener(
                event -> NeroStorageCommon.onServerStarted(event.getServer()));
        net.minecraftforge.event.server.ServerStoppingEvent.BUS.addListener(
                event -> NeroStorageCommon.onServerStopping(event.getServer()));
        //?} else {
        /*net.minecraftforge.common.MinecraftForge.EVENT_BUS.addListener(
                (net.minecraftforge.event.RegisterCommandsEvent event) ->
                        StorageCommands.register(event.getDispatcher()));
        net.minecraftforge.common.MinecraftForge.EVENT_BUS.addListener(
                (net.minecraftforge.event.server.ServerStartedEvent event) ->
                        NeroStorageCommon.onServerStarted(event.getServer()));
        net.minecraftforge.common.MinecraftForge.EVENT_BUS.addListener(
                (net.minecraftforge.event.server.ServerStoppingEvent event) ->
                        NeroStorageCommon.onServerStopping(event.getServer()));
        *///?}
        // Client-only wiring; never loaded on a dedicated server.
        if (net.minecraftforge.fml.loading.FMLEnvironment.dist == net.minecraftforge.api.distmarker.Dist.CLIENT) {
            //? if >=1.21.6 {
            ForgeStorageClient.init(context.getModBusGroup());
            //?} else {
            /*ForgeStorageClient.init(context.getModEventBus());
            *///?}
        }
    }
}
