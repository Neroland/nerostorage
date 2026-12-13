package za.co.neroland.nerostorage.forge;

//? if <26.4 {
/*import net.minecraft.client.gui.screens.MenuScreens;
import net.minecraftforge.client.event.EntityRenderersEvent;
*///?}
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;

import za.co.neroland.nerostorage.client.render.BinRenderer;
import za.co.neroland.nerostorage.client.screen.BinScreen;
import za.co.neroland.nerostorage.client.screen.StorageScreen;
import za.co.neroland.nerostorage.registry.ModBlockEntities;
import za.co.neroland.nerostorage.registry.ModMenus;

/**
 * Forge client wiring: the Bulk Bin face renderer and the two screens. From 1.21.9 each event has its own static
 * bus; 1.21.6-1.21.8 take mod-bus events from the bus group; before that from the mod bus. Client dist only.
 */
public final class ForgeStorageClient {

    private ForgeStorageClient() {
    }

    private static void setup() {
        //? if >=26.4 {
        ForgeClientRegistries.screen(ModMenus.FREIGHT_CRATE.get(), StorageScreen::new);
        ForgeClientRegistries.screen(ModMenus.REINFORCED_FREIGHT_CRATE.get(), StorageScreen::new);
        ForgeClientRegistries.screen(ModMenus.HEAVY_FREIGHT_CRATE.get(), StorageScreen::new);
        ForgeClientRegistries.screen(ModMenus.BULK_BIN.get(), BinScreen::new);
        // 26.4: no RegisterRenderers event; block-entity renderers go into the client registry here.
        ForgeClientRegistries.blockEntityRenderer(ModBlockEntities.BULK_BIN.get(), ctx -> new BinRenderer());
        //?} else {
        /*MenuScreens.register(ModMenus.FREIGHT_CRATE.get(), StorageScreen::new);
        MenuScreens.register(ModMenus.REINFORCED_FREIGHT_CRATE.get(), StorageScreen::new);
        MenuScreens.register(ModMenus.HEAVY_FREIGHT_CRATE.get(), StorageScreen::new);
        MenuScreens.register(ModMenus.BULK_BIN.get(), BinScreen::new);
        *///?}
    }

    //? if <26.4 {
    /*private static void renderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerBlockEntityRenderer(ModBlockEntities.BULK_BIN.get(), ctx -> new BinRenderer());
    }
    *///?}

    //? if >=1.21.9 {
    public static void init(net.minecraftforge.eventbus.api.bus.BusGroup modBus) {
        //? if <26.4 {
        /*EntityRenderersEvent.RegisterRenderers.BUS.addListener(ForgeStorageClient::renderers);
        *///?}
        FMLClientSetupEvent.getBus(modBus).addListener(event -> event.enqueueWork(ForgeStorageClient::setup));
    }
    //?} else if >=1.21.6 {
    /*public static void init(net.minecraftforge.eventbus.api.bus.BusGroup modBus) {
        EntityRenderersEvent.RegisterRenderers.getBus(modBus).addListener(ForgeStorageClient::renderers);
        FMLClientSetupEvent.getBus(modBus).addListener(event -> event.enqueueWork(ForgeStorageClient::setup));
    }
    *///?} else {
    /*public static void init(net.minecraftforge.eventbus.api.IEventBus modBus) {
        modBus.addListener(ForgeStorageClient::renderers);
        modBus.addListener((FMLClientSetupEvent event) -> event.enqueueWork(ForgeStorageClient::setup));
    }
    *///?}
}
