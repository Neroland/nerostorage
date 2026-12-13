package za.co.neroland.nerostorage.registry;

import net.minecraft.core.registries.Registries;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;

/** NeroStorage's item tags. */
public final class ModTags {

    /**
     * Items a crate or bin refuses, so storage never nests: NeroStorage's own crates and bins (with contents) and
     * anything a pack adds here, such as another mod's portable storage.
     */
    public static final TagKey<Item> NO_NESTING = TagKey.create(Registries.ITEM, StorageIds.id("no_nesting"));

    private ModTags() {
    }
}
