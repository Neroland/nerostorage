package za.co.neroland.nerostorage.forge;

import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;

import za.co.neroland.nerolandcore.registry.RegistrationProvider;

import za.co.neroland.nerostorage.NeroStorageCommon;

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
        // Common init created NeroStorage's deferred registers through Core's registration seam; this attaches
        // them to our mod bus group.
        //? if >=1.21.6 {
        RegistrationProvider.attach(context.getModBusGroup());
        //?} else {
        /*RegistrationProvider.attach(context.getModEventBus());
        *///?}
    }
}
