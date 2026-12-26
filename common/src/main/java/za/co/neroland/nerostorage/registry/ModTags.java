package za.co.neroland.nerostorage.registry;

import net.minecraft.core.registries.Registries;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;

import za.co.neroland.nerostorage.storage.PouchKind;

/** NeroStorage's item tags. */
public final class ModTags {

    /**
     * Items a crate or bin refuses, so storage never nests: NeroStorage's own crates and bins (with contents) and
     * anything a pack adds here, such as another mod's portable storage.
     */
    public static final TagKey<Item> NO_NESTING = TagKey.create(Registries.ITEM, StorageIds.id("no_nesting"));

    /** What each pouch takes: {@code nerostorage:pouch/ores}, {@code pouch/seeds}, {@code pouch/tools}, {@code pouch/charges}. */
    public static final TagKey<Item> POUCH_ORES = pouch(PouchKind.ORE_POUCH);
    public static final TagKey<Item> POUCH_SEEDS = pouch(PouchKind.SEED_POUCH);
    public static final TagKey<Item> POUCH_TOOLS = pouch(PouchKind.TOOL_ROLL);
    public static final TagKey<Item> POUCH_CHARGES = pouch(PouchKind.CHARGE_POUCH);

    /** Blocks the Crate Dolly never lifts, whatever else says. */
    public static final TagKey<Block> DOLLY_BLACKLIST = TagKey.create(Registries.BLOCK, StorageIds.id("dolly_blacklist"));
    /** Blocks the Crate Dolly lifts (with {@code dollyAllowAnyContainer} off, the only ones). */
    public static final TagKey<Block> DOLLY_ALLOWED = TagKey.create(Registries.BLOCK, StorageIds.id("dolly_allowed"));

    /** Carried energy items a Battery Module draws from instead of charging: NeroPower's power cells, when present. */
    public static final TagKey<Item> BATTERY_SOURCES = TagKey.create(Registries.ITEM, StorageIds.id("battery_sources"));

    private ModTags() {
    }

    private static TagKey<Item> pouch(PouchKind kind) {
        return TagKey.create(Registries.ITEM, StorageIds.id(kind.tagPath()));
    }

    public static TagKey<Item> pouchTag(PouchKind kind) {
        return switch (kind) {
            case ORE_POUCH -> POUCH_ORES;
            case SEED_POUCH -> POUCH_SEEDS;
            case TOOL_ROLL -> POUCH_TOOLS;
            case CHARGE_POUCH -> POUCH_CHARGES;
        };
    }
}
