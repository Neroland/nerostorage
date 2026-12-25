package za.co.neroland.nerostorage.registry;

import net.minecraft.core.registries.Registries;
import net.minecraft.world.flag.FeatureFlags;
import net.minecraft.world.inventory.MenuType;

import za.co.neroland.nerolandcore.registry.RegistrationProvider;
import za.co.neroland.nerolandcore.registry.RegistrationProvider.RegistryEntry;

import za.co.neroland.nerostorage.NeroStorageCommon;
import za.co.neroland.nerostorage.linker.BinLinkerMenu;
import za.co.neroland.nerostorage.menu.BinMenu;
import za.co.neroland.nerostorage.menu.PackMenu;
import za.co.neroland.nerostorage.menu.PouchMenu;
import za.co.neroland.nerostorage.menu.StorageMenu;
import za.co.neroland.nerostorage.station.PackStationMenu;
import za.co.neroland.nerostorage.storage.CrateTier;
import za.co.neroland.nerostorage.storage.PackTier;
import za.co.neroland.nerostorage.storage.PouchKind;

/**
 * Menu types: the shared storage screen once per crate tier and once per pack tier (plain vanilla menu types carry
 * no open data, so the tier is the type) and the Bulk Bin, Pack Station and
 * Bin Linker screens. Every menu opens through {@code menu.MenuOpener}.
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
    public static final RegistryEntry<MenuType<StorageMenu>> SATCHEL = registerPack(PackTier.SATCHEL);
    public static final RegistryEntry<MenuType<StorageMenu>> FIELD_PACK = registerPack(PackTier.FIELD_PACK);
    public static final RegistryEntry<MenuType<StorageMenu>> EXPEDITION_PACK = registerPack(PackTier.EXPEDITION_PACK);
    public static final RegistryEntry<MenuType<StorageMenu>> VOID_PACK = registerPack(PackTier.VOID_PACK);
    public static final RegistryEntry<MenuType<StorageMenu>> ORE_POUCH = registerPouch(PouchKind.ORE_POUCH);
    public static final RegistryEntry<MenuType<StorageMenu>> SEED_POUCH = registerPouch(PouchKind.SEED_POUCH);
    public static final RegistryEntry<MenuType<StorageMenu>> TOOL_ROLL = registerPouch(PouchKind.TOOL_ROLL);
    public static final RegistryEntry<MenuType<StorageMenu>> CHARGE_POUCH = registerPouch(PouchKind.CHARGE_POUCH);
    public static final RegistryEntry<MenuType<BinMenu>> BULK_BIN = MENUS.register(StorageIds.BULK_BIN,
            key -> new MenuType<>(BinMenu::client, FeatureFlags.VANILLA_SET));
    public static final RegistryEntry<MenuType<PackStationMenu>> PACK_STATION = MENUS.register(
            StorageIds.PACK_STATION, key -> new MenuType<>(PackStationMenu::client, FeatureFlags.VANILLA_SET));
    public static final RegistryEntry<MenuType<BinLinkerMenu>> BIN_LINKER = MENUS.register(StorageIds.BIN_LINKER,
            key -> new MenuType<>(BinLinkerMenu::client, FeatureFlags.VANILLA_SET));

    private ModMenus() {
    }

    public static MenuType<StorageMenu> crate(CrateTier tier) {
        return switch (tier) {
            case BASIC -> FREIGHT_CRATE.get();
            case REINFORCED -> REINFORCED_FREIGHT_CRATE.get();
            case HEAVY -> HEAVY_FREIGHT_CRATE.get();
        };
    }

    private static RegistryEntry<MenuType<StorageMenu>> registerPack(PackTier tier) {
        return MENUS.register(tier.id(), key -> new MenuType<>((id, inv) -> PackMenu.client(tier, id, inv),
                FeatureFlags.VANILLA_SET));
    }

    public static MenuType<StorageMenu> pack(PackTier tier) {
        return switch (tier) {
            case SATCHEL -> SATCHEL.get();
            case FIELD_PACK -> FIELD_PACK.get();
            case EXPEDITION_PACK -> EXPEDITION_PACK.get();
            case VOID_PACK -> VOID_PACK.get();
        };
    }

    private static RegistryEntry<MenuType<StorageMenu>> registerPouch(PouchKind kind) {
        return MENUS.register(kind.id(), key -> new MenuType<>((id, inv) -> PouchMenu.client(kind, id, inv),
                FeatureFlags.VANILLA_SET));
    }

    public static MenuType<StorageMenu> pouch(PouchKind kind) {
        return switch (kind) {
            case ORE_POUCH -> ORE_POUCH.get();
            case SEED_POUCH -> SEED_POUCH.get();
            case TOOL_ROLL -> TOOL_ROLL.get();
            case CHARGE_POUCH -> CHARGE_POUCH.get();
        };
    }

    /** Every menu type that uses the shared storage screen (crates, packs and pouches), for the loaders' screen wiring. */
    public static java.util.List<MenuType<StorageMenu>> storageScreens() {
        return java.util.List.of(FREIGHT_CRATE.get(), REINFORCED_FREIGHT_CRATE.get(), HEAVY_FREIGHT_CRATE.get(),
                SATCHEL.get(), FIELD_PACK.get(), EXPEDITION_PACK.get(), VOID_PACK.get(), ORE_POUCH.get(),
                SEED_POUCH.get(), TOOL_ROLL.get(), CHARGE_POUCH.get());
    }

    /** Classload-forcing no-op (common init step 3). */
    public static void init() {
    }
}
