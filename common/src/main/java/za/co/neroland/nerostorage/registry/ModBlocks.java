package za.co.neroland.nerostorage.registry;

import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.block.Block;
//? if >=26.4 {
import net.minecraft.world.level.block.sounds.BlockSoundSets;
//?} else {
/*import net.minecraft.world.level.block.SoundType;
*///?}

import za.co.neroland.nerolandcore.registry.PropertiesCompat;
import za.co.neroland.nerolandcore.registry.RegistrationProvider;
import za.co.neroland.nerolandcore.registry.RegistrationProvider.RegistryEntry;

import za.co.neroland.nerostorage.NeroStorageCommon;
import za.co.neroland.nerostorage.block.BulkBinBlock;
import za.co.neroland.nerostorage.block.FreightCrateBlock;
import za.co.neroland.nerostorage.storage.BinSize;
import za.co.neroland.nerostorage.storage.CrateTier;

/** NeroStorage's blocks: three Freight Crate tiers and three Bulk Bin sizes. */
public final class ModBlocks {

    public static final RegistrationProvider<Block> BLOCKS =
            RegistrationProvider.get(Registries.BLOCK, NeroStorageCommon.MOD_ID);

    public static final RegistryEntry<Block> FREIGHT_CRATE = crate(CrateTier.BASIC, 2.5F);
    public static final RegistryEntry<Block> REINFORCED_FREIGHT_CRATE = crate(CrateTier.REINFORCED, 3.5F);
    public static final RegistryEntry<Block> HEAVY_FREIGHT_CRATE = crate(CrateTier.HEAVY, 5.0F);
    public static final RegistryEntry<Block> SMALL_BULK_BIN = bin(BinSize.SMALL);
    public static final RegistryEntry<Block> BULK_BIN = bin(BinSize.MEDIUM);
    public static final RegistryEntry<Block> LARGE_BULK_BIN = bin(BinSize.LARGE);

    private ModBlocks() {
    }

    private static RegistryEntry<Block> crate(CrateTier tier, float strength) {
        return BLOCKS.register(tier.id(), key -> new FreightCrateBlock(tier, PropertiesCompat.block(key)
                //? if >=26.4 {
                .strength(strength, 6.0F).sound(BlockSoundSets.METAL)));
                //?} else {
                /*.strength(strength, 6.0F).sound(SoundType.METAL)));
                *///?}
    }

    private static RegistryEntry<Block> bin(BinSize size) {
        return BLOCKS.register(size.id(), key -> new BulkBinBlock(size, PropertiesCompat.block(key)
                //? if >=26.4 {
                .strength(3.0F, 6.0F).sound(BlockSoundSets.METAL)));
                //?} else {
                /*.strength(3.0F, 6.0F).sound(SoundType.METAL)));
                *///?}
    }

    public static Block crate(CrateTier tier) {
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
