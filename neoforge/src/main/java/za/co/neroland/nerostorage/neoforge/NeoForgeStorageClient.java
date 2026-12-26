package za.co.neroland.nerostorage.neoforge;

import net.neoforged.bus.api.IEventBus;
//? if <26.4 {
/*import net.neoforged.neoforge.client.event.EntityRenderersEvent;
*///?}
//? if >=1.20.4 <26.4 {
/*import net.neoforged.neoforge.client.event.RegisterMenuScreensEvent;
*///?}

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
 * NeoForge client wiring: the Bulk Bin face renderer, the storage, bin and Pack Station screens (crates and packs share the
 * storage screen) and the Open Pack key. The worn-pack layer joins the player renderer through a common mixin.
 * Called on the client dist only.
 */
public final class NeoForgeStorageClient {

    private NeoForgeStorageClient() {
    }

    public static void init(IEventBus modBus) {
        //? if >=26.4 {
        // 26.4 keeps block-entity renderers and menu screens in client registries, filled through RegisterEvent.
        modBus.addListener((net.neoforged.neoforge.registries.RegisterEvent event) -> {
            event.register(net.minecraft.client.core.registries.ClientRegistries.BLOCK_ENTITY_RENDERER, helper ->
                    renderer(helper, ModBlockEntities.BULK_BIN.get(), ctx -> new BinRenderer()));
            event.register(net.minecraft.client.core.registries.ClientRegistries.MENU_SCREEN, helper -> {
                ModMenus.storageScreens().forEach(type -> screen(helper, type, StorageScreen::new));
                screen(helper, ModMenus.BULK_BIN.get(), BinScreen::new);
                screen(helper, ModMenus.PACK_STATION.get(), PackStationScreen::new);
                screen(helper, ModMenus.DROP_BOX_SETTINGS.get(), SharedSettingsScreen::new);
                screen(helper, ModMenus.SUPPLY_CACHE_SETTINGS.get(), SharedSettingsScreen::new);
                screen(helper, ModMenus.DROP.get(), DropScreen::new);
                screen(helper, ModMenus.KIT.get(), KitScreen::new);
                screen(helper, ModMenus.BIN_LINKER.get(), BinLinkerScreen::new);
            });
        });
        //?} else {
        /*modBus.addListener((EntityRenderersEvent.RegisterRenderers event) ->
                event.registerBlockEntityRenderer(ModBlockEntities.BULK_BIN.get(), ctx -> new BinRenderer()));
        *///?}
        //? if >=26.4 {
        //?} else if >=1.20.4 {
        /*modBus.addListener((RegisterMenuScreensEvent event) -> {
            ModMenus.storageScreens().forEach(type -> event.register(type, StorageScreen::new));
            event.register(ModMenus.BULK_BIN.get(), BinScreen::new);
            event.register(ModMenus.PACK_STATION.get(), PackStationScreen::new);
            event.register(ModMenus.DROP_BOX_SETTINGS.get(), SharedSettingsScreen::new);
            event.register(ModMenus.SUPPLY_CACHE_SETTINGS.get(), SharedSettingsScreen::new);
            event.register(ModMenus.DROP.get(), DropScreen::new);
            event.register(ModMenus.KIT.get(), KitScreen::new);
            event.register(ModMenus.BIN_LINKER.get(), BinLinkerScreen::new);
        });
        *///?} else {
        /*// NeoForge 20.2 / 20.3 have no RegisterMenuScreensEvent: screens go through vanilla MenuScreens.
        modBus.addListener((net.neoforged.fml.event.lifecycle.FMLClientSetupEvent event) -> event.enqueueWork(() -> {
            ModMenus.storageScreens().forEach(type ->
                    net.minecraft.client.gui.screens.MenuScreens.register(type, StorageScreen::new));
            net.minecraft.client.gui.screens.MenuScreens.register(ModMenus.BULK_BIN.get(), BinScreen::new);
            net.minecraft.client.gui.screens.MenuScreens.register(ModMenus.PACK_STATION.get(),
                    PackStationScreen::new);
            net.minecraft.client.gui.screens.MenuScreens.register(ModMenus.DROP_BOX_SETTINGS.get(), SharedSettingsScreen::new);
            net.minecraft.client.gui.screens.MenuScreens.register(ModMenus.SUPPLY_CACHE_SETTINGS.get(), SharedSettingsScreen::new);
            net.minecraft.client.gui.screens.MenuScreens.register(ModMenus.DROP.get(), DropScreen::new);
            net.minecraft.client.gui.screens.MenuScreens.register(ModMenus.KIT.get(), KitScreen::new);
            net.minecraft.client.gui.screens.MenuScreens.register(ModMenus.BIN_LINKER.get(), BinLinkerScreen::new);
        }));
        *///?}
        //? if <1.21.4 {
        /*// Below 1.21.4 a pack's body is tinted by an item colour handler (from 1.21.4 by its item definition).
        modBus.addListener((net.neoforged.neoforge.client.event.RegisterColorHandlersEvent.Item event) ->
                event.register(za.co.neroland.nerostorage.client.pack.PackItemColour::of,
                        java.util.Arrays.stream(za.co.neroland.nerostorage.storage.PackTier.values())
                                .map(za.co.neroland.nerostorage.registry.ModItems::pack)
                                .toArray(net.minecraft.world.level.ItemLike[]::new)));
        *///?}
        // The Open Pack key and the client tick that answers it.
        PackKeys.init();
        modBus.addListener((net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent event) ->
                PackKeys.all().forEach(event::register));
        //? if >=1.20.5 {
        net.neoforged.neoforge.common.NeoForge.EVENT_BUS.addListener(
                (net.neoforged.neoforge.client.event.ClientTickEvent.Post event) -> PackKeys.tick());
        //?} else {
        /*net.neoforged.neoforge.common.NeoForge.EVENT_BUS.addListener(
                (net.neoforged.neoforge.event.TickEvent.ClientTickEvent event) -> {
                    if (event.phase == net.neoforged.neoforge.event.TickEvent.Phase.END) {
                        PackKeys.tick();
                    }
                });
        *///?}
    }
    //? if >=26.4 {

    private static <T extends net.minecraft.world.level.block.entity.BlockEntity,
            S extends net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState> void renderer(
            net.neoforged.neoforge.registries.RegisterEvent.RegisterHelper<
                    net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider<?, ?>> helper,
            net.minecraft.world.level.block.entity.BlockEntityType<? extends T> type,
            net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider<T, S> provider) {
        helper.register(net.minecraft.core.registries.BuiltInRegistries.BLOCK_ENTITY_TYPE.getKey(type), provider);
    }

    private static <M extends net.minecraft.world.inventory.AbstractContainerMenu,
            U extends net.minecraft.client.gui.screens.Screen & net.minecraft.client.gui.screens.inventory.MenuAccess<M>>
            void screen(net.neoforged.neoforge.registries.RegisterEvent.RegisterHelper<
                    net.minecraft.client.gui.screens.MenuScreens.ScreenConstructor<?, ?>> helper,
                    net.minecraft.world.inventory.MenuType<M> type,
                    net.minecraft.client.gui.screens.MenuScreens.ScreenConstructor<M, U> constructor) {
        // The menu-screen registry refuses a value it already holds, and a constructor reference shared by several menu
        // types is one JVM-cached instance, so each type gets its own wrapper.
        helper.register(net.minecraft.core.registries.BuiltInRegistries.MENU.getKey(type),
                (net.minecraft.client.gui.screens.MenuScreens.ScreenConstructor<M, U>) (menu, inventory, title) ->
                        constructor.create(menu, inventory, title));
    }
    //?}
}
