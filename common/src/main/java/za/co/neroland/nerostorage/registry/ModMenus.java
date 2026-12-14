package za.co.neroland.nerostorage.registry;

import net.minecraft.core.registries.Registries;
import net.minecraft.world.flag.FeatureFlags;
import net.minecraft.world.inventory.MenuType;

import za.co.neroland.nerolandcore.registry.RegistrationProvider;
import za.co.neroland.nerolandcore.registry.RegistrationProvider.RegistryEntry;

import za.co.neroland.nerostorage.NeroStorageCommon;
import za.co.neroland.nerostorage.menu.BinMenu;
import za.co.neroland.nerostorage.menu.StorageMenu;
import za.co.neroland.nerostorage.storage.CrateTier;

/**
 * Menu types: the shared storage screen once per crate tier (plain vanilla menu types carry no open data, so the
 * tier is the type) and the Bulk Bin screen. Every menu opens through {@code menu.MenuOpener}.
 */
public final class ModMenus {

    public static final RegistrationProvider<MenuType<?>> MENUS =
            RegistrationProvider.get(Registries.MENU, NeroStorageCommon.MOD_ID);

    public static final RegistryEntry<MenuType<StorageMenu>> FREIGHT_CRATE = MENUS.register(StorageIds.FREIGHT_CRATE,
            key -> new MenuType<>((id, inv) -> StorageMenu.client(CrateTier.BASIC, id, inv), FeatureFlags.VANILLA_SET));
    public static final RegistryEntry<MenuType<StorageMenu>> REINFORCED_FREIGHT_CRATE =
            MENUS.register(StorageIds.REINFORCED_FREIGHT_CRATE, key -> new MenuType<>(
                    (id, inv) -> StorageMenu.client(CrateTier.REINFORCED, id, inv), FeatureFlags.VANILLA_SET));
    public static final RegistryEntry<MenuType<StorageMenu>> HEAVY_FREIGHT_CRATE =
            MENUS.register(StorageIds.HEAVY_FREIGHT_CRATE, key -> new MenuType<>(
                    (id, inv) -> StorageMenu.client(CrateTier.HEAVY, id, inv), FeatureFlags.VANILLA_SET));
    public static final RegistryEntry<MenuType<BinMenu>> BULK_BIN = MENUS.register(StorageIds.BULK_BIN,
            key -> new MenuType<>(BinMenu::client, FeatureFlags.VANILLA_SET));

    private ModMenus() {
    }

    public static MenuType<StorageMenu> crate(CrateTier tier) {
        return switch (tier) {
            case BASIC -> FREIGHT_CRATE.get();
            case REINFORCED -> REINFORCED_FREIGHT_CRATE.get();
            case HEAVY -> HEAVY_FREIGHT_CRATE.get();
        };
    }

    /** Classload-forcing no-op (common init step 3). */
    public static void init() {
    }
}
