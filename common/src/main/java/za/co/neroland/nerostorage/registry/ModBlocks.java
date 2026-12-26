package za.co.neroland.nerostorage.registry;

import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.block.Block;
//? if >=26.4 {
import net.minecraft.world.level.block.sounds.BlockSoundSets;
//?} else {
/*import net.minecraft.world.level.block.SoundType;
*///?}
import net.minecraft.world.level.material.PushReaction;

import za.co.neroland.nerolandcore.registry.PropertiesCompat;
import za.co.neroland.nerolandcore.registry.RegistrationProvider;
import za.co.neroland.nerolandcore.registry.RegistrationProvider.RegistryEntry;

import za.co.neroland.nerostorage.NeroStorageCommon;
import za.co.neroland.nerostorage.block.BulkBinBlock;
import za.co.neroland.nerostorage.block.FreightCrateBlock;
import za.co.neroland.nerostorage.camp.BedrollBlock;
import za.co.neroland.nerostorage.camp.CampPackBlock;
import za.co.neroland.nerostorage.shared.LockerBlock;
import za.co.neroland.nerostorage.shared.SharedBlock;
import za.co.neroland.nerostorage.linker.BinLinkerBlock;
import za.co.neroland.nerostorage.station.PackStationBlock;
import za.co.neroland.nerostorage.storage.BinSize;
import za.co.neroland.nerostorage.storage.CrateTier;

/**
 * NeroStorage's blocks: three Freight Crate tiers, three Bulk Bin sizes, the Pack Station, the shared blocks, the Bin
 * Linker and a camp's pack and bedroll.
 */
public final class ModBlocks {

    public static final RegistrationProvider<Block> BLOCKS =
            RegistrationProvider.get(Registries.BLOCK, NeroStorageCommon.MOD_ID);

    public static final RegistryEntry<Block> FREIGHT_CRATE = crate(CrateTier.BASIC, 2.5F);
    public static final RegistryEntry<Block> REINFORCED_FREIGHT_CRATE = crate(CrateTier.REINFORCED, 3.5F);
    public static final RegistryEntry<Block> HEAVY_FREIGHT_CRATE = crate(CrateTier.HEAVY, 5.0F);
    public static final RegistryEntry<Block> SMALL_BULK_BIN = bin(BinSize.SMALL);
    public static final RegistryEntry<Block> BULK_BIN = bin(BinSize.MEDIUM);
    public static final RegistryEntry<Block> LARGE_BULK_BIN = bin(BinSize.LARGE);
    public static final RegistryEntry<Block> PACK_STATION = BLOCKS.register(StorageIds.PACK_STATION,
            key -> new PackStationBlock(PropertiesCompat.block(key)
                    //? if >=26.4 {
                    .strength(3.0F, 6.0F).sound(BlockSoundSets.METAL)));
                    //?} else {
                    /*.strength(3.0F, 6.0F).sound(SoundType.METAL)));
                    *///?}
    /** Two blocks tall; every player has their own compartment. */
    public static final RegistryEntry<Block> LOCKER = BLOCKS.register(StorageIds.LOCKER,
            key -> new LockerBlock(PropertiesCompat.block(key).strength(3.0F, 6.0F)
                    //? if >=26.3 {
                    .pushReaction(PushReaction.IMMOVEABLE)
                    //?} else {
                    /*.pushReaction(PushReaction.BLOCK)
                    *///?}
                    //? if >=26.4 {
                    .sound(BlockSoundSets.METAL)));
                    //?} else {
                    /*.sound(SoundType.METAL)));
                    *///?}
    /** Belong to a player, so nothing blows them up; {@code SharedBlock} keeps others from breaking them. */
    public static final RegistryEntry<Block> DROP_BOX = shared(StorageIds.DROP_BOX, SharedBlock.Kind.DROP_BOX);
    public static final RegistryEntry<Block> SUPPLY_CACHE = shared(StorageIds.SUPPLY_CACHE,
            SharedBlock.Kind.SUPPLY_CACHE);
    public static final RegistryEntry<Block> BIN_LINKER = BLOCKS.register(StorageIds.BIN_LINKER,
            key -> new BinLinkerBlock(PropertiesCompat.block(key)
                    //? if >=26.4 {
                    .strength(3.0F, 6.0F).sound(BlockSoundSets.METAL)));
                    //?} else {
                    /*.strength(3.0F, 6.0F).sound(SoundType.METAL)));
                    *///?}
    /** A pitched camp's pack (no item; cannot be broken in survival: sneak-use packs the camp up). */
    public static final RegistryEntry<Block> CAMP_PACK = BLOCKS.register(StorageIds.CAMP_PACK,
            key -> new CampPackBlock(PropertiesCompat.block(key).strength(-1.0F, 3600000.0F).noOcclusion()
                    .noLootTable()
                    //? if >=26.4 {
                    .sound(BlockSoundSets.WOOL)));
                    //?} else {
                    /*.sound(SoundType.WOOL)));
                    *///?}
    /** A camp's bedroll (no item; rolls away with the camp). */
    public static final RegistryEntry<Block> BEDROLL = BLOCKS.register(StorageIds.BEDROLL,
            key -> new BedrollBlock(PropertiesCompat.block(key).strength(-1.0F, 3600000.0F).noOcclusion()
                    .noLootTable()
                    //? if >=26.4 {
                    .sound(BlockSoundSets.WOOL)));
                    //?} else {
                    /*.sound(SoundType.WOOL)));
                    *///?}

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

    private static RegistryEntry<Block> shared(String id, SharedBlock.Kind kind) {
        return BLOCKS.register(id, key -> new SharedBlock(kind, PropertiesCompat.block(key)
                //? if >=26.4 {
                .strength(3.0F, 3600000.0F).sound(BlockSoundSets.METAL)));
                //?} else {
                /*.strength(3.0F, 3600000.0F).sound(SoundType.METAL)));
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
