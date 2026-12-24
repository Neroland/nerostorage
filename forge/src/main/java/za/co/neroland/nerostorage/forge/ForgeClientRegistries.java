package za.co.neroland.nerostorage.forge;

//? if >=26.4 {
import net.minecraft.client.core.registries.BuiltInClientRegistries;
import net.minecraft.core.MappedRegistry;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;

// Forge 26.4 client-registry helpers. 26.4 keeps menu screens and block-entity renderers in client registries; Forge
// 26.4 freezes them before mods load and fires no register event for them, so each registry is opened just long
// enough to add this mod's entries. Call from {@code FMLClientSetupEvent#enqueueWork}.
final class ForgeClientRegistries {

    private ForgeClientRegistries() {
    }

    @SuppressWarnings("unchecked")
    static <T> void registerClient(Registry<T> registry, Identifier id, T value) {
        MappedRegistry<T> mapped = (MappedRegistry<T>) registry;
        synchronized (mapped) {
            mapped.unfreeze();
            try {
                Registry.register(mapped, id, value);
            } finally {
                mapped.freeze();
            }
        }
    }

    static <M extends net.minecraft.world.inventory.AbstractContainerMenu,
            U extends net.minecraft.client.gui.screens.Screen & net.minecraft.client.gui.screens.inventory.MenuAccess<M>>
            void screen(net.minecraft.world.inventory.MenuType<? extends M> type,
                    net.minecraft.client.gui.screens.MenuScreens.ScreenConstructor<M, U> ctor) {
        // The registry refuses a value it already holds, and a constructor reference shared by several menu types is
        // one JVM-cached instance, so each type gets its own wrapper.
        registerClient(BuiltInClientRegistries.MENU_SCREEN, BuiltInRegistries.MENU.getKey(type),
                (net.minecraft.client.gui.screens.MenuScreens.ScreenConstructor<M, U>) (menu, inventory, title) ->
                        ctor.create(menu, inventory, title));
    }

    static <T extends net.minecraft.world.level.block.entity.BlockEntity,
            S extends net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState> void blockEntityRenderer(
            net.minecraft.world.level.block.entity.BlockEntityType<? extends T> type,
            net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider<T, S> provider) {
        registerClient(BuiltInClientRegistries.BLOCK_ENTITY_RENDERER,
                BuiltInRegistries.BLOCK_ENTITY_TYPE.getKey(type), provider);
    }
}
//?}
