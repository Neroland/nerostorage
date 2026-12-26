package za.co.neroland.nerostorage.fabric;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
//? if >=26.1 {
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
//?} else {
/*import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
*///?}
//? if <26.4 {
/*import net.fabricmc.fabric.api.client.rendering.v1.BlockEntityRendererRegistry;
*///?}
import net.minecraft.client.gui.screens.MenuScreens;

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
 * Fabric client entry point: the Bulk Bin face renderer, the storage, bin and Pack Station screens (crates and packs share the
 * storage screen) and the Open Pack key. The worn-pack layer joins the player renderer through a common mixin.
 */
public final class NeroStorageFabricClient implements ClientModInitializer {

    @Override
    public void onInitializeClient() {
        //? if >=26.4 {
        blockEntityRenderer(ModBlockEntities.BULK_BIN.get(), ctx -> new BinRenderer());
        ModMenus.storageScreens().forEach(type -> menuScreen(type, StorageScreen::new));
        menuScreen(ModMenus.BULK_BIN.get(), BinScreen::new);
        menuScreen(ModMenus.PACK_STATION.get(), PackStationScreen::new);
        menuScreen(ModMenus.DROP_BOX_SETTINGS.get(), SharedSettingsScreen::new);
        menuScreen(ModMenus.SUPPLY_CACHE_SETTINGS.get(), SharedSettingsScreen::new);
        menuScreen(ModMenus.DROP.get(), DropScreen::new);
        menuScreen(ModMenus.KIT.get(), KitScreen::new);
        menuScreen(ModMenus.BIN_LINKER.get(), BinLinkerScreen::new);
        //?} else {
        /*BlockEntityRendererRegistry.register(ModBlockEntities.BULK_BIN.get(), ctx -> new BinRenderer());
        ModMenus.storageScreens().forEach(type -> MenuScreens.register(type, StorageScreen::new));
        MenuScreens.register(ModMenus.BULK_BIN.get(), BinScreen::new);
        MenuScreens.register(ModMenus.PACK_STATION.get(), PackStationScreen::new);
        MenuScreens.register(ModMenus.DROP_BOX_SETTINGS.get(), SharedSettingsScreen::new);
        MenuScreens.register(ModMenus.SUPPLY_CACHE_SETTINGS.get(), SharedSettingsScreen::new);
        MenuScreens.register(ModMenus.DROP.get(), DropScreen::new);
        MenuScreens.register(ModMenus.KIT.get(), KitScreen::new);
        MenuScreens.register(ModMenus.BIN_LINKER.get(), BinLinkerScreen::new);
        *///?}
        //? if <1.21.4 {
        /*net.fabricmc.fabric.api.client.rendering.v1.ColorProviderRegistry.ITEM.register(
                za.co.neroland.nerostorage.client.pack.PackItemColour::of, packs());
        *///?}
        FabricStorageNetwork.registerClient();
        PackKeys.init();
        //? if >=26.1 {
        PackKeys.all().forEach(KeyMappingHelper::registerKeyMapping);
        //?} else {
        /*PackKeys.all().forEach(KeyBindingHelper::registerKeyBinding);
        *///?}
        ClientTickEvents.END_CLIENT_TICK.register(mc -> PackKeys.tick());
    }

    //? if >=26.4 {
    // 26.4 keeps block-entity renderers and menu screens in client registries; Fabric leaves them open until
    // mod initialisation ends.
    private static <T extends net.minecraft.world.level.block.entity.BlockEntity,
            S extends net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState> void blockEntityRenderer(
            net.minecraft.world.level.block.entity.BlockEntityType<? extends T> type,
            net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider<T, S> provider) {
        net.minecraft.core.Registry.register(
                net.minecraft.client.core.registries.BuiltInClientRegistries.BLOCK_ENTITY_RENDERER,
                net.minecraft.resources.ResourceKey.create(
                        net.minecraft.client.core.registries.ClientRegistries.BLOCK_ENTITY_RENDERER,
                        net.minecraft.core.registries.BuiltInRegistries.BLOCK_ENTITY_TYPE.getKey(type)),
                provider);
    }

    private static <M extends net.minecraft.world.inventory.AbstractContainerMenu,
            U extends net.minecraft.client.gui.screens.Screen & net.minecraft.client.gui.screens.inventory.MenuAccess<M>>
            void menuScreen(net.minecraft.world.inventory.MenuType<M> type, MenuScreens.ScreenConstructor<M, U> ctor) {
        net.minecraft.core.Registry.register(net.minecraft.client.core.registries.BuiltInClientRegistries.MENU_SCREEN,
                net.minecraft.resources.ResourceKey.create(
                        net.minecraft.client.core.registries.ClientRegistries.MENU_SCREEN,
                        net.minecraft.core.registries.BuiltInRegistries.MENU.getKey(type)),
                // The registry refuses a value it already holds, and a constructor reference shared by several menu
                // types is one JVM-cached instance, so each type gets its own wrapper.
                (MenuScreens.ScreenConstructor<M, U>) (menu, inventory, title) -> ctor.create(menu, inventory, title));
    }
    //?}

    //? if <1.21.4 {
    /*private static net.minecraft.world.level.ItemLike[] packs() {
        return java.util.Arrays.stream(za.co.neroland.nerostorage.storage.PackTier.values())
                .map(za.co.neroland.nerostorage.registry.ModItems::pack)
                .toArray(net.minecraft.world.level.ItemLike[]::new);
    }
    *///?}
}
