package za.co.neroland.nerostorage.registry;

import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.block.entity.BlockEntityType;

import za.co.neroland.nerolandcore.registry.BlockEntityTypeCompat;
import za.co.neroland.nerolandcore.registry.RegistrationProvider;
import za.co.neroland.nerolandcore.registry.RegistrationProvider.RegistryEntry;

import za.co.neroland.nerostorage.NeroStorageCommon;
import za.co.neroland.nerostorage.blockentity.BulkBinBlockEntity;
import za.co.neroland.nerostorage.blockentity.FreightCrateBlockEntity;
import za.co.neroland.nerostorage.camp.CampPackBlockEntity;
import za.co.neroland.nerostorage.linker.BinLinkerBlockEntity;
import za.co.neroland.nerostorage.shared.DropBoxBlockEntity;
import za.co.neroland.nerostorage.shared.LockerBlockEntity;
import za.co.neroland.nerostorage.shared.SupplyCacheBlockEntity;
import za.co.neroland.nerostorage.station.PackStationBlockEntity;

/**
 * Block-entity types: one for every crate tier, one for every bin size (the block says which), the Pack Station, the
 * locker, the Drop Box, the Supply Cache, the Bin Linker and a camp's pack.
 */
public final class ModBlockEntities {

    public static final RegistrationProvider<BlockEntityType<?>> BLOCK_ENTITIES =
            RegistrationProvider.get(Registries.BLOCK_ENTITY_TYPE, NeroStorageCommon.MOD_ID);

    public static final RegistryEntry<BlockEntityType<FreightCrateBlockEntity>> FREIGHT_CRATE =
            BLOCK_ENTITIES.register(StorageIds.FREIGHT_CRATE, key -> BlockEntityTypeCompat.create(
                    FreightCrateBlockEntity::new, ModBlocks.FREIGHT_CRATE.get(),
                    ModBlocks.REINFORCED_FREIGHT_CRATE.get(), ModBlocks.HEAVY_FREIGHT_CRATE.get()));
    public static final RegistryEntry<BlockEntityType<BulkBinBlockEntity>> BULK_BIN =
            BLOCK_ENTITIES.register(StorageIds.BULK_BIN, key -> BlockEntityTypeCompat.create(
                    BulkBinBlockEntity::new, ModBlocks.SMALL_BULK_BIN.get(), ModBlocks.BULK_BIN.get(),
                    ModBlocks.LARGE_BULK_BIN.get()));
    public static final RegistryEntry<BlockEntityType<PackStationBlockEntity>> PACK_STATION =
            BLOCK_ENTITIES.register(StorageIds.PACK_STATION, key -> BlockEntityTypeCompat.create(
                    PackStationBlockEntity::new, ModBlocks.PACK_STATION.get()));
    public static final RegistryEntry<BlockEntityType<BinLinkerBlockEntity>> BIN_LINKER =
            BLOCK_ENTITIES.register(StorageIds.BIN_LINKER, key -> BlockEntityTypeCompat.create(
                    BinLinkerBlockEntity::new, ModBlocks.BIN_LINKER.get()));
    public static final RegistryEntry<BlockEntityType<CampPackBlockEntity>> CAMP_PACK =
            BLOCK_ENTITIES.register(StorageIds.CAMP_PACK, key -> BlockEntityTypeCompat.create(
                    CampPackBlockEntity::new, ModBlocks.CAMP_PACK.get()));

    public static final RegistryEntry<BlockEntityType<LockerBlockEntity>> LOCKER =
            BLOCK_ENTITIES.register(StorageIds.LOCKER, key -> BlockEntityTypeCompat.create(
                    LockerBlockEntity::new, ModBlocks.LOCKER.get()));
    public static final RegistryEntry<BlockEntityType<DropBoxBlockEntity>> DROP_BOX =
            BLOCK_ENTITIES.register(StorageIds.DROP_BOX, key -> BlockEntityTypeCompat.create(
                    DropBoxBlockEntity::new, ModBlocks.DROP_BOX.get()));
    public static final RegistryEntry<BlockEntityType<SupplyCacheBlockEntity>> SUPPLY_CACHE =
            BLOCK_ENTITIES.register(StorageIds.SUPPLY_CACHE, key -> BlockEntityTypeCompat.create(
                    SupplyCacheBlockEntity::new, ModBlocks.SUPPLY_CACHE.get()));

    private ModBlockEntities() {
    }

    /** Classload-forcing no-op (common init step 3). */
    public static void init() {
    }
}
