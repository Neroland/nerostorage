package za.co.neroland.nerostorage.registry;

import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.block.entity.BlockEntityType;

import za.co.neroland.nerolandcore.registry.BlockEntityTypeCompat;
import za.co.neroland.nerolandcore.registry.RegistrationProvider;
import za.co.neroland.nerolandcore.registry.RegistrationProvider.RegistryEntry;

import za.co.neroland.nerostorage.NeroStorageCommon;
import za.co.neroland.nerostorage.blockentity.BulkBinBlockEntity;
import za.co.neroland.nerostorage.blockentity.FreightCrateBlockEntity;

/** Two block-entity types: one for every crate tier, one for every bin size (the block says which). */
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

    private ModBlockEntities() {
    }

    /** Classload-forcing no-op (common init step 3). */
    public static void init() {
    }
}
