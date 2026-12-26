package za.co.neroland.nerostorage.registry;

import net.minecraft.core.GlobalPos;
//? if >=1.20.5 {
import net.minecraft.core.component.DataComponentType;
import net.minecraft.network.codec.ByteBufCodecs;
//?}
import net.minecraft.core.registries.Registries;

import za.co.neroland.nerolandcore.registry.RegistrationProvider;
import za.co.neroland.nerolandcore.registry.RegistrationProvider.RegistryEntry;

import za.co.neroland.nerostorage.NeroStorageCommon;
import za.co.neroland.nerostorage.content.BinContents;
import za.co.neroland.nerostorage.content.CrateContents;
import za.co.neroland.nerostorage.content.DollyLoad;
import za.co.neroland.nerostorage.content.PackModules;
import za.co.neroland.nerostorage.content.SharedSetup;

/**
 * NeroStorage's item data components: the contents a broken crate or bin keeps, what a field pack holds and its modules. Items
 * only, never a player.
 */
public final class ModDataComponents {

    //? if >=1.20.5 {
    public static final RegistrationProvider<DataComponentType<?>> COMPONENTS =
            RegistrationProvider.get(Registries.DATA_COMPONENT_TYPE, NeroStorageCommon.MOD_ID);

    /** {@code nerostorage:crate_contents}. */
    public static final RegistryEntry<DataComponentType<CrateContents>> CRATE_CONTENTS =
            COMPONENTS.register(StorageIds.COMPONENT_CRATE_CONTENTS, key -> DataComponentType.<CrateContents>builder()
                    .persistent(CrateContents.CODEC)
                    .networkSynchronized(ByteBufCodecs.fromCodecWithRegistries(CrateContents.CODEC))
                    .build());

    /** {@code nerostorage:bin_contents}. */
    public static final RegistryEntry<DataComponentType<BinContents>> BIN_CONTENTS =
            COMPONENTS.register(StorageIds.COMPONENT_BIN_CONTENTS, key -> DataComponentType.<BinContents>builder()
                    .persistent(BinContents.CODEC)
                    .networkSynchronized(ByteBufCodecs.fromCodecWithRegistries(BinContents.CODEC))
                    .build());

    /** {@code nerostorage:pack_contents}: a field pack's slots and locks, the same shape as a crate's. */
    public static final RegistryEntry<DataComponentType<CrateContents>> PACK_CONTENTS =
            COMPONENTS.register(StorageIds.COMPONENT_PACK_CONTENTS, key -> DataComponentType.<CrateContents>builder()
                    .persistent(CrateContents.CODEC)
                    .networkSynchronized(ByteBufCodecs.fromCodecWithRegistries(CrateContents.CODEC))
                    .build());

    /** {@code nerostorage:pack_modules}: a pack's module items, filter entries and module settings. */
    public static final RegistryEntry<DataComponentType<PackModules>> PACK_MODULES =
            COMPONENTS.register(StorageIds.COMPONENT_PACK_MODULES, key -> DataComponentType.<PackModules>builder()
                    .persistent(PackModules.CODEC)
                    .networkSynchronized(ByteBufCodecs.fromCodecWithRegistries(PackModules.CODEC))
                    .build());

    /**
     * {@code nerostorage:lost_marker}: on a worn pack that dropped on its owner's death, the id of the owner-only
     * lost-pack marker (a number; the owner and place live in the pack record store, never on the item).
     */
    public static final RegistryEntry<DataComponentType<Long>> LOST_MARKER =
            COMPONENTS.register(StorageIds.COMPONENT_LOST_MARKER, key -> DataComponentType.<Long>builder()
                    .persistent(com.mojang.serialization.Codec.LONG)
                    .networkSynchronized(ByteBufCodecs.VAR_LONG)
                    .build());

    /** {@code nerostorage:pouch_contents}: a pouch's slots, the same shape as a crate's. */
    public static final RegistryEntry<DataComponentType<CrateContents>> POUCH_CONTENTS =
            COMPONENTS.register(StorageIds.COMPONENT_POUCH_CONTENTS, key -> DataComponentType.<CrateContents>builder()
                    .persistent(CrateContents.CODEC)
                    .networkSynchronized(ByteBufCodecs.fromCodecWithRegistries(CrateContents.CODEC))
                    .build());

    /** {@code nerostorage:pouch_auto}: present and false when a pouch's auto-collect (a Tool Roll's swap) is off. */
    public static final RegistryEntry<DataComponentType<Boolean>> POUCH_AUTO =
            COMPONENTS.register(StorageIds.COMPONENT_POUCH_AUTO, key -> DataComponentType.<Boolean>builder()
                    .persistent(com.mojang.serialization.Codec.BOOL)
                    .networkSynchronized(ByteBufCodecs.BOOL)
                    .build());

    /** {@code nerostorage:dolly_load}: the block a Crate Dolly carries, with its block entity's own saved data. */
    public static final RegistryEntry<DataComponentType<DollyLoad>> DOLLY_LOAD =
            COMPONENTS.register(StorageIds.COMPONENT_DOLLY_LOAD, key -> DataComponentType.<DollyLoad>builder()
                    .persistent(DollyLoad.CODEC)
                    .networkSynchronized(ByteBufCodecs.fromCodecWithRegistries(DollyLoad.CODEC))
                    .build());

    /** A Drop Box's or Supply Cache's settings, kept on the broken block's item. */
    public static final RegistryEntry<DataComponentType<SharedSetup>> SHARED_SETUP =
            COMPONENTS.register(StorageIds.COMPONENT_SHARED_SETUP, key -> DataComponentType.<SharedSetup>builder()
                    .persistent(SharedSetup.CODEC)
                    .networkSynchronized(ByteBufCodecs.fromCodecWithRegistries(SharedSetup.CODEC))
                    .build());

    /** {@code nerostorage:battery_charge}: the Nero energy in a Battery Module. */
    public static final RegistryEntry<DataComponentType<Long>> BATTERY_CHARGE =
            COMPONENTS.register(StorageIds.COMPONENT_BATTERY_CHARGE, key -> DataComponentType.<Long>builder()
                    .persistent(com.mojang.serialization.Codec.LONG)
                    .networkSynchronized(ByteBufCodecs.VAR_LONG)
                    .build());

    /** {@code nerostorage:uplink_target}: the dimension and position of the block an Uplink Module is linked to. */
    public static final RegistryEntry<DataComponentType<GlobalPos>> UPLINK_TARGET =
            COMPONENTS.register(StorageIds.COMPONENT_UPLINK_TARGET, key -> DataComponentType.<GlobalPos>builder()
                    .persistent(GlobalPos.CODEC)
                    .networkSynchronized(GlobalPos.STREAM_CODEC)
                    .build());
    //?} else {
    /*public static final LegacyComponent<Long> BATTERY_CHARGE = new LegacyComponent<>(
            "nerostorage:battery_charge", com.mojang.serialization.Codec.LONG);
    public static final LegacyComponent<GlobalPos> UPLINK_TARGET = new LegacyComponent<>(
            "nerostorage:uplink_target", GlobalPos.CODEC);
    public static final LegacyComponent<CrateContents> POUCH_CONTENTS = new LegacyComponent<>(
            "nerostorage:pouch_contents", CrateContents.CODEC);
    public static final LegacyComponent<Boolean> POUCH_AUTO = new LegacyComponent<>(
            "nerostorage:pouch_auto", com.mojang.serialization.Codec.BOOL);
    public static final LegacyComponent<DollyLoad> DOLLY_LOAD = new LegacyComponent<>(
            "nerostorage:dolly_load", DollyLoad.CODEC);
    public static final LegacyComponent<SharedSetup> SHARED_SETUP = new LegacyComponent<>(
            "nerostorage:shared_setup", SharedSetup.CODEC);
    public static final LegacyComponent<Long> LOST_MARKER = new LegacyComponent<>(
            "nerostorage:lost_marker", com.mojang.serialization.Codec.LONG);
    public static final LegacyComponent<CrateContents> CRATE_CONTENTS = new LegacyComponent<>(
            "nerostorage:crate_contents", CrateContents.CODEC);
    public static final LegacyComponent<BinContents> BIN_CONTENTS = new LegacyComponent<>(
            "nerostorage:bin_contents", BinContents.CODEC);
    public static final LegacyComponent<CrateContents> PACK_CONTENTS = new LegacyComponent<>(
            "nerostorage:pack_contents", CrateContents.CODEC);
    public static final LegacyComponent<PackModules> PACK_MODULES = new LegacyComponent<>(
            "nerostorage:pack_modules", PackModules.CODEC);

    public record LegacyComponent<T>(String key, com.mojang.serialization.Codec<T> codec) {
        public T read(net.minecraft.world.item.ItemStack stack) {
            var tag = stack.getTag();
            var value = tag == null ? null : tag.get(key);
            return value == null ? null : codec.parse(net.minecraft.nbt.NbtOps.INSTANCE, value).result().orElse(null);
        }

        public void write(net.minecraft.world.item.ItemStack stack, T value) {
            var tag = codec.encodeStart(net.minecraft.nbt.NbtOps.INSTANCE, value).result()
                    .orElseThrow(() -> new IllegalArgumentException("Cannot write item key " + key));
            stack.getOrCreateTag().put(key, tag);
        }

        public void clear(net.minecraft.world.item.ItemStack stack) {
            stack.removeTagKey(key);
        }
    }
    *///?}

    private ModDataComponents() {
    }

    /** Classload-forcing no-op (common init step 3, first). */
    public static void init() {
    }
}
