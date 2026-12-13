package za.co.neroland.nerostorage.neoforge;

import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;

import za.co.neroland.nerolandcore.registry.RegistrationProvider;

import za.co.neroland.nerostorage.NeroStorageCommon;

/** NeoForge entry point for NeroStorage. */
@Mod(NeroStorageCommon.MOD_ID)
public final class NeroStorageNeoForge {

    public NeroStorageNeoForge(IEventBus modEventBus, ModContainer modContainer) {
        NeroStorageCommon.LOGGER.info("[NeroStorage] NeoForge bootstrap");
        NeroStorageCommon.init();
        // Common init created NeroStorage's deferred registers through Core's registration seam; this attaches
        // them to our mod event bus.
        RegistrationProvider.attach(modEventBus);
    }
}
