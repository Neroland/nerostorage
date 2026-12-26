package za.co.neroland.nerostorage.registry;

import java.util.function.Supplier;

import net.minecraft.core.registries.Registries;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;

import za.co.neroland.nerolandcore.registry.PropertiesCompat;
import za.co.neroland.nerolandcore.registry.RegistrationProvider;
import za.co.neroland.nerolandcore.registry.RegistrationProvider.RegistryEntry;

import za.co.neroland.nerostorage.NeroStorageCommon;
import za.co.neroland.nerostorage.item.BatteryModuleItem;
import za.co.neroland.nerostorage.item.CrateUpgradeItem;
import za.co.neroland.nerostorage.item.DollyItem;
import za.co.neroland.nerostorage.item.ItemFinderItem;
import za.co.neroland.nerostorage.item.PackHarnessItem;
import za.co.neroland.nerostorage.item.PackItem;
import za.co.neroland.nerostorage.item.PackModuleItem;
import za.co.neroland.nerostorage.item.PackTetherItem;
import za.co.neroland.nerostorage.item.PouchItem;
import za.co.neroland.nerostorage.item.StorageBlockItem;
import za.co.neroland.nerostorage.item.UplinkModuleItem;
import za.co.neroland.nerostorage.storage.CrateTier;
import za.co.neroland.nerostorage.storage.PackModuleKind;
import za.co.neroland.nerostorage.storage.PackTier;
import za.co.neroland.nerostorage.storage.PouchKind;

/**
 * NeroStorage's items: the storage block items (crates, bins, the Pack Station, the shared blocks, the Bin Linker), the
 * two crate upgrade kits, the four field packs, the Pack Harness, the seven pack modules, the four pouches, the Crate Dolly, the Pack Tether and the Item Finder.
 */
public final class ModItems {

    public static final RegistrationProvider<Item> ITEMS =
            RegistrationProvider.get(Registries.ITEM, NeroStorageCommon.MOD_ID);

    public static final RegistryEntry<Item> FREIGHT_CRATE = block(StorageIds.FREIGHT_CRATE, ModBlocks.FREIGHT_CRATE);
    public static final RegistryEntry<Item> REINFORCED_FREIGHT_CRATE =
            block(StorageIds.REINFORCED_FREIGHT_CRATE, ModBlocks.REINFORCED_FREIGHT_CRATE);
    public static final RegistryEntry<Item> HEAVY_FREIGHT_CRATE =
            block(StorageIds.HEAVY_FREIGHT_CRATE, ModBlocks.HEAVY_FREIGHT_CRATE);
    public static final RegistryEntry<Item> SMALL_BULK_BIN = block(StorageIds.SMALL_BULK_BIN, ModBlocks.SMALL_BULK_BIN);
    public static final RegistryEntry<Item> BULK_BIN = block(StorageIds.BULK_BIN, ModBlocks.BULK_BIN);
    public static final RegistryEntry<Item> LARGE_BULK_BIN = block(StorageIds.LARGE_BULK_BIN, ModBlocks.LARGE_BULK_BIN);
    public static final RegistryEntry<Item> PACK_STATION = block(StorageIds.PACK_STATION, ModBlocks.PACK_STATION);
    public static final RegistryEntry<Item> LOCKER = block(StorageIds.LOCKER, ModBlocks.LOCKER);
    public static final RegistryEntry<Item> DROP_BOX = block(StorageIds.DROP_BOX, ModBlocks.DROP_BOX);
    public static final RegistryEntry<Item> SUPPLY_CACHE = block(StorageIds.SUPPLY_CACHE, ModBlocks.SUPPLY_CACHE);
    public static final RegistryEntry<Item> BIN_LINKER = block(StorageIds.BIN_LINKER, ModBlocks.BIN_LINKER);
    public static final RegistryEntry<Item> REINFORCED_CRATE_KIT = ITEMS.register(StorageIds.REINFORCED_CRATE_KIT,
            key -> new CrateUpgradeItem(CrateTier.BASIC, PropertiesCompat.item(key).stacksTo(16)));
    public static final RegistryEntry<Item> HEAVY_CRATE_KIT = ITEMS.register(StorageIds.HEAVY_CRATE_KIT,
            key -> new CrateUpgradeItem(CrateTier.REINFORCED, PropertiesCompat.item(key).stacksTo(16)));

    public static final RegistryEntry<Item> SATCHEL = registerPack(PackTier.SATCHEL);
    public static final RegistryEntry<Item> FIELD_PACK = registerPack(PackTier.FIELD_PACK);
    public static final RegistryEntry<Item> EXPEDITION_PACK = registerPack(PackTier.EXPEDITION_PACK);
    public static final RegistryEntry<Item> VOID_PACK = registerPack(PackTier.VOID_PACK);
    public static final RegistryEntry<Item> PACK_HARNESS = ITEMS.register(StorageIds.PACK_HARNESS,
            key -> new PackHarnessItem(PropertiesCompat.item(key).stacksTo(16)));

    public static final RegistryEntry<Item> MAGNET_MODULE = registerModule(PackModuleKind.MAGNET);
    public static final RegistryEntry<Item> PICKUP_FILTER_MODULE = registerModule(PackModuleKind.PICKUP_FILTER);
    public static final RegistryEntry<Item> VOID_FILTER_MODULE = registerModule(PackModuleKind.VOID_FILTER);
    public static final RegistryEntry<Item> REFILL_MODULE = registerModule(PackModuleKind.REFILL);
    public static final RegistryEntry<Item> COMPACTOR_MODULE = registerModule(PackModuleKind.COMPACTOR);
    // One per stack: a battery carries its charge, an uplink its link.
    public static final RegistryEntry<Item> BATTERY_MODULE = ITEMS.register(PackModuleKind.BATTERY.id(),
            key -> new BatteryModuleItem(PropertiesCompat.item(key).stacksTo(1)));
    public static final RegistryEntry<Item> UPLINK_MODULE = ITEMS.register(PackModuleKind.UPLINK.id(),
            key -> new UplinkModuleItem(PropertiesCompat.item(key).stacksTo(1)));
    public static final RegistryEntry<Item> OXYGEN_RESERVOIR_MODULE = registerModule(PackModuleKind.OXYGEN_RESERVOIR);
    public static final RegistryEntry<Item> SHIELDED_LINING_MODULE = registerModule(PackModuleKind.SHIELDED_LINING);

    public static final RegistryEntry<Item> ORE_POUCH = registerPouch(PouchKind.ORE_POUCH);
    public static final RegistryEntry<Item> SEED_POUCH = registerPouch(PouchKind.SEED_POUCH);
    public static final RegistryEntry<Item> TOOL_ROLL = registerPouch(PouchKind.TOOL_ROLL);
    public static final RegistryEntry<Item> CHARGE_POUCH = registerPouch(PouchKind.CHARGE_POUCH);
    public static final RegistryEntry<Item> CRATE_DOLLY = ITEMS.register(StorageIds.CRATE_DOLLY,
            key -> new DollyItem(PropertiesCompat.item(key).stacksTo(1)));
    public static final RegistryEntry<Item> PACK_TETHER = ITEMS.register(StorageIds.PACK_TETHER,
            key -> new PackTetherItem(PropertiesCompat.item(key).stacksTo(16)));

    public static final RegistryEntry<Item> ITEM_FINDER = ITEMS.register(StorageIds.ITEM_FINDER,
            key -> new ItemFinderItem(PropertiesCompat.item(key).stacksTo(1)));

    private ModItems() {
    }

    private static RegistryEntry<Item> registerPouch(PouchKind kind) {
        // One per stack: a pouch carries its contents.
        return ITEMS.register(kind.id(), key -> new PouchItem(kind, PropertiesCompat.item(key).stacksTo(1)));
    }

    /** The item of a pouch kind. */
    public static Item pouch(PouchKind kind) {
        return switch (kind) {
            case ORE_POUCH -> ORE_POUCH.get();
            case SEED_POUCH -> SEED_POUCH.get();
            case TOOL_ROLL -> TOOL_ROLL.get();
            case CHARGE_POUCH -> CHARGE_POUCH.get();
        };
    }

    private static RegistryEntry<Item> block(String id, Supplier<Block> block) {
        // Stacks to one like a shulker box: a crate or bin item may carry contents.
        return ITEMS.register(id, key -> new StorageBlockItem(block.get(),
                PropertiesCompat.item(key).stacksTo(1).useBlockDescriptionPrefix()));
    }

    private static RegistryEntry<Item> registerPack(PackTier tier) {
        // One per stack: a pack carries its contents.
        return ITEMS.register(tier.id(), key -> new PackItem(tier, PropertiesCompat.item(key).stacksTo(1)));
    }

    private static RegistryEntry<Item> registerModule(PackModuleKind kind) {
        return ITEMS.register(kind.id(), key -> new PackModuleItem(kind, PropertiesCompat.item(key).stacksTo(16)));
    }

    /** The pack item of a tier. */
    public static Item pack(PackTier tier) {
        return switch (tier) {
            case SATCHEL -> SATCHEL.get();
            case FIELD_PACK -> FIELD_PACK.get();
            case EXPEDITION_PACK -> EXPEDITION_PACK.get();
            case VOID_PACK -> VOID_PACK.get();
        };
    }

    /** The item of one of NeroStorage's own pack modules (never a Core module). */
    public static Item module(PackModuleKind kind) {
        return switch (kind) {
            case MAGNET -> MAGNET_MODULE.get();
            case PICKUP_FILTER -> PICKUP_FILTER_MODULE.get();
            case VOID_FILTER -> VOID_FILTER_MODULE.get();
            case REFILL -> REFILL_MODULE.get();
            case COMPACTOR -> COMPACTOR_MODULE.get();
            case BATTERY -> BATTERY_MODULE.get();
            case UPLINK -> UPLINK_MODULE.get();
            case OXYGEN_RESERVOIR -> OXYGEN_RESERVOIR_MODULE.get();
            case SHIELDED_LINING -> SHIELDED_LINING_MODULE.get();
            default -> throw new IllegalArgumentException("Core module: " + kind.id());
        };
    }

    /** Forces registration and queues the items in NeroStorage's creative tab (common init step 3). */
    public static void init() {
        ModCreativeTab.add(FREIGHT_CRATE::get);
        ModCreativeTab.add(REINFORCED_FREIGHT_CRATE::get);
        ModCreativeTab.add(HEAVY_FREIGHT_CRATE::get);
        ModCreativeTab.add(REINFORCED_CRATE_KIT::get);
        ModCreativeTab.add(HEAVY_CRATE_KIT::get);
        ModCreativeTab.add(SMALL_BULK_BIN::get);
        ModCreativeTab.add(BULK_BIN::get);
        ModCreativeTab.add(LARGE_BULK_BIN::get);
        ModCreativeTab.add(LOCKER::get);
        ModCreativeTab.add(DROP_BOX::get);
        ModCreativeTab.add(SUPPLY_CACHE::get);
        ModCreativeTab.add(BIN_LINKER::get);
        ModCreativeTab.add(PACK_HARNESS::get);
        ModCreativeTab.add(PACK_STATION::get);
        ModCreativeTab.add(SATCHEL::get);
        ModCreativeTab.add(FIELD_PACK::get);
        ModCreativeTab.add(EXPEDITION_PACK::get);
        ModCreativeTab.add(VOID_PACK::get);
        ModCreativeTab.add(MAGNET_MODULE::get);
        ModCreativeTab.add(PICKUP_FILTER_MODULE::get);
        ModCreativeTab.add(VOID_FILTER_MODULE::get);
        ModCreativeTab.add(REFILL_MODULE::get);
        ModCreativeTab.add(COMPACTOR_MODULE::get);
        ModCreativeTab.add(BATTERY_MODULE::get);
        ModCreativeTab.add(UPLINK_MODULE::get);
        // Registered everywhere, so a world never loses them, but offered only with the mod they work with.
        if (PackModuleItem.available(PackModuleKind.OXYGEN_RESERVOIR)) {
            ModCreativeTab.add(OXYGEN_RESERVOIR_MODULE::get);
        }
        if (PackModuleItem.available(PackModuleKind.SHIELDED_LINING)) {
            ModCreativeTab.add(SHIELDED_LINING_MODULE::get);
        }
        ModCreativeTab.add(ORE_POUCH::get);
        ModCreativeTab.add(SEED_POUCH::get);
        ModCreativeTab.add(TOOL_ROLL::get);
        ModCreativeTab.add(CHARGE_POUCH::get);
        ModCreativeTab.add(CRATE_DOLLY::get);
        ModCreativeTab.add(PACK_TETHER::get);
        ModCreativeTab.add(ITEM_FINDER::get);
    }
}
