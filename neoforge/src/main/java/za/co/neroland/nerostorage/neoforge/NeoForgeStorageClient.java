package za.co.neroland.nerostorage.neoforge;

import net.neoforged.bus.api.IEventBus;
//? if <26.4 {
/*import net.neoforged.neoforge.client.event.EntityRenderersEvent;
*///?}
//? if >=1.20.4 <26.4 {
/*import net.neoforged.neoforge.client.event.RegisterMenuScreensEvent;
*///?}

import za.co.neroland.nerostorage.client.render.BinRenderer;
import za.co.neroland.nerostorage.client.screen.BinScreen;
import za.co.neroland.nerostorage.client.screen.StorageScreen;
import za.co.neroland.nerostorage.registry.ModBlockEntities;
import za.co.neroland.nerostorage.registry.ModMenus;

/** NeoForge client wiring: the Bulk Bin face renderer and the two screens. Called on the client dist only. */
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
                screen(helper, ModMenus.FREIGHT_CRATE.get(), StorageScreen::new);
                screen(helper, ModMenus.REINFORCED_FREIGHT_CRATE.get(), StorageScreen::new);
                screen(helper, ModMenus.HEAVY_FREIGHT_CRATE.get(), StorageScreen::new);
                screen(helper, ModMenus.BULK_BIN.get(), BinScreen::new);
            });
        });
        //?} else {
        /*modBus.addListener((EntityRenderersEvent.RegisterRenderers event) ->
                event.registerBlockEntityRenderer(ModBlockEntities.BULK_BIN.get(), ctx -> new BinRenderer()));
        *///?}
        //? if >=26.4 {
        //?} else if >=1.20.4 {
        /*modBus.addListener((RegisterMenuScreensEvent event) -> {
            event.register(ModMenus.FREIGHT_CRATE.get(), StorageScreen::new);
            event.register(ModMenus.REINFORCED_FREIGHT_CRATE.get(), StorageScreen::new);
            event.register(ModMenus.HEAVY_FREIGHT_CRATE.get(), StorageScreen::new);
            event.register(ModMenus.BULK_BIN.get(), BinScreen::new);
        });
        *///?} else {
        /*// NeoForge 20.2 / 20.3 have no RegisterMenuScreensEvent: screens go through vanilla MenuScreens.
        modBus.addListener((net.neoforged.fml.event.lifecycle.FMLClientSetupEvent event) -> event.enqueueWork(() -> {
            net.minecraft.client.gui.screens.MenuScreens.register(ModMenus.FREIGHT_CRATE.get(), StorageScreen::new);
            net.minecraft.client.gui.screens.MenuScreens.register(ModMenus.REINFORCED_FREIGHT_CRATE.get(), StorageScreen::new);
            net.minecraft.client.gui.screens.MenuScreens.register(ModMenus.HEAVY_FREIGHT_CRATE.get(), StorageScreen::new);
            net.minecraft.client.gui.screens.MenuScreens.register(ModMenus.BULK_BIN.get(), BinScreen::new);
        }));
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
        helper.register(net.minecraft.core.registries.BuiltInRegistries.MENU.getKey(type), constructor);
    }
    //?}
}
