package za.co.neroland.nerostorage.registry;

import java.util.function.Supplier;

import net.minecraft.core.registries.Registries;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;

import za.co.neroland.nerolandcore.registry.PropertiesCompat;
import za.co.neroland.nerolandcore.registry.RegistrationProvider;
import za.co.neroland.nerolandcore.registry.RegistrationProvider.RegistryEntry;

import za.co.neroland.nerostorage.NeroStorageCommon;
import za.co.neroland.nerostorage.item.CrateUpgradeItem;
import za.co.neroland.nerostorage.item.StorageBlockItem;
import za.co.neroland.nerostorage.storage.CrateTier;

/** NeroStorage's items: the six storage block items and the two crate upgrade kits. */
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
    public static final RegistryEntry<Item> REINFORCED_CRATE_KIT = ITEMS.register(StorageIds.REINFORCED_CRATE_KIT,
            key -> new CrateUpgradeItem(CrateTier.BASIC, PropertiesCompat.item(key).stacksTo(16)));
    public static final RegistryEntry<Item> HEAVY_CRATE_KIT = ITEMS.register(StorageIds.HEAVY_CRATE_KIT,
            key -> new CrateUpgradeItem(CrateTier.REINFORCED, PropertiesCompat.item(key).stacksTo(16)));

    private ModItems() {
    }

    private static RegistryEntry<Item> block(String id, Supplier<Block> block) {
        // Stacks to one like a shulker box: a crate or bin item may carry contents.
        return ITEMS.register(id, key -> new StorageBlockItem(block.get(),
                PropertiesCompat.item(key).stacksTo(1).useBlockDescriptionPrefix()));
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
    }
}
