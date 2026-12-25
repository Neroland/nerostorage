package za.co.neroland.nerostorage.forge;

//? if <26.4 {
/*import net.minecraft.client.gui.screens.MenuScreens;
import net.minecraftforge.client.event.EntityRenderersEvent;
*///?}
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;

import za.co.neroland.nerostorage.client.pack.PackKeys;
import za.co.neroland.nerostorage.client.render.BinRenderer;
import za.co.neroland.nerostorage.client.screen.BinLinkerScreen;
import za.co.neroland.nerostorage.client.screen.BinScreen;
import za.co.neroland.nerostorage.client.screen.DropScreen;
import za.co.neroland.nerostorage.client.screen.KitScreen;
import za.co.neroland.nerostorage.client.screen.SharedSettingsScreen;
import za.co.neroland.nerostorage.client.screen.PackStationScreen;
import za.co.neroland.nerostorage.client.screen.StorageScreen;
import za.co.neroland.nerostorage.registry.ModBlockEntities;
import za.co.neroland.nerostorage.registry.ModMenus;

/**
 * Forge client wiring: the Bulk Bin face renderer, the storage, bin and Pack Station screens (crates and packs share the storage
 * screen) and the Open Pack key; the worn-pack layer joins the player renderer through a common mixin. From 1.21.9 each event has its own static
 * bus; 1.21.6-1.21.8 take mod-bus events from the bus group; before that from the mod bus. Client dist only.
 */
public final class ForgeStorageClient {

    private ForgeStorageClient() {
    }

    private static void setup() {
        //? if >=26.4 {
        ModMenus.storageScreens().forEach(type -> ForgeClientRegistries.screen(type, StorageScreen::new));
        ForgeClientRegistries.screen(ModMenus.BULK_BIN.get(), BinScreen::new);
        ForgeClientRegistries.screen(ModMenus.PACK_STATION.get(), PackStationScreen::new);
        ForgeClientRegistries.screen(ModMenus.DROP_BOX_SETTINGS.get(), SharedSettingsScreen::new);
        ForgeClientRegistries.screen(ModMenus.SUPPLY_CACHE_SETTINGS.get(), SharedSettingsScreen::new);
        ForgeClientRegistries.screen(ModMenus.DROP.get(), DropScreen::new);
        ForgeClientRegistries.screen(ModMenus.KIT.get(), KitScreen::new);
        ForgeClientRegistries.screen(ModMenus.BIN_LINKER.get(), BinLinkerScreen::new);
        // 26.4: no RegisterRenderers event; block-entity renderers go into the client registry here.
        ForgeClientRegistries.blockEntityRenderer(ModBlockEntities.BULK_BIN.get(), ctx -> new BinRenderer());
        //?} else {
        /*ModMenus.storageScreens().forEach(type -> MenuScreens.register(type, StorageScreen::new));
        MenuScreens.register(ModMenus.BULK_BIN.get(), BinScreen::new);
        MenuScreens.register(ModMenus.PACK_STATION.get(), PackStationScreen::new);
        MenuScreens.register(ModMenus.DROP_BOX_SETTINGS.get(), SharedSettingsScreen::new);
        MenuScreens.register(ModMenus.SUPPLY_CACHE_SETTINGS.get(), SharedSettingsScreen::new);
        MenuScreens.register(ModMenus.DROP.get(), DropScreen::new);
        MenuScreens.register(ModMenus.KIT.get(), KitScreen::new);
        MenuScreens.register(ModMenus.BIN_LINKER.get(), BinLinkerScreen::new);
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
        colours(modBus);
        PackKeys.init();
        net.minecraftforge.client.event.RegisterKeyMappingsEvent.BUS.addListener(event ->
                PackKeys.all().forEach(event::register));
        net.minecraftforge.event.TickEvent.ClientTickEvent.Post.BUS.addListener(event -> PackKeys.tick());
    }
    //?} else if >=1.21.6 {
    /*public static void init(net.minecraftforge.eventbus.api.bus.BusGroup modBus) {
        EntityRenderersEvent.RegisterRenderers.getBus(modBus).addListener(ForgeStorageClient::renderers);
        FMLClientSetupEvent.getBus(modBus).addListener(event -> event.enqueueWork(ForgeStorageClient::setup));
        colours(modBus);
        PackKeys.init();
        net.minecraftforge.client.event.RegisterKeyMappingsEvent.getBus(modBus).addListener(event ->
                PackKeys.all().forEach(event::register));
        net.minecraftforge.event.TickEvent.ClientTickEvent.Post.BUS.addListener(event -> PackKeys.tick());
    }
    *///?} else if >=1.20.5 {
    /*public static void init(net.minecraftforge.eventbus.api.IEventBus modBus) {
        modBus.addListener(ForgeStorageClient::renderers);
        modBus.addListener((FMLClientSetupEvent event) -> event.enqueueWork(ForgeStorageClient::setup));
        colours(modBus);
        PackKeys.init();
        modBus.addListener((net.minecraftforge.client.event.RegisterKeyMappingsEvent event) ->
                PackKeys.all().forEach(event::register));
        net.minecraftforge.common.MinecraftForge.EVENT_BUS.addListener(
                (net.minecraftforge.event.TickEvent.ClientTickEvent.Post event) -> PackKeys.tick());
    }
    *///?} else {
    /*public static void init(net.minecraftforge.eventbus.api.IEventBus modBus) {
        modBus.addListener(ForgeStorageClient::renderers);
        modBus.addListener((FMLClientSetupEvent event) -> event.enqueueWork(ForgeStorageClient::setup));
        colours(modBus);
        PackKeys.init();
        modBus.addListener((net.minecraftforge.client.event.RegisterKeyMappingsEvent event) ->
                PackKeys.all().forEach(event::register));
        net.minecraftforge.common.MinecraftForge.EVENT_BUS.addListener(
                (net.minecraftforge.event.TickEvent.ClientTickEvent event) -> {
                    if (event.phase == net.minecraftforge.event.TickEvent.Phase.END) {
                        PackKeys.tick();
                    }
                });
    }
    *///?}

    /** Below 1.21.4 a pack's body is tinted by an item colour handler (from 1.21.4 by its item definition). */
    private static void colours(Object modBus) {
        //? if <1.21.4 {
        /*((net.minecraftforge.eventbus.api.IEventBus) modBus).addListener(
                (net.minecraftforge.client.event.RegisterColorHandlersEvent.Item event) ->
                        event.register(za.co.neroland.nerostorage.client.pack.PackItemColour::of,
                                java.util.Arrays.stream(za.co.neroland.nerostorage.storage.PackTier.values())
                                        .map(za.co.neroland.nerostorage.registry.ModItems::pack)
                                        .toArray(net.minecraft.world.level.ItemLike[]::new)));
        *///?}
    }
}
