package za.co.neroland.nerostorage.content;

import java.util.HashSet;
import java.util.Set;

//? if >=1.20.5 {
import net.minecraft.core.component.DataComponents;
//?}
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.item.ItemStack;

import za.co.neroland.nerostorage.storage.FilterRules;

/** Small item-stack helpers that differ by Minecraft line. */
public final class Stacks {

    private Stacks() {
    }

    /** Same item and same components (item NBT before 1.20.5): the stacks may merge. */
    public static boolean same(ItemStack a, ItemStack b) {
        //? if >=1.20.5 {
        return ItemStack.isSameItemSameComponents(a, b);
        //?} else {
        /*return ItemStack.isSameItemSameTags(a, b);
        *///?}
    }

    /** The registry namespace of a stack's item (the mod that adds it). */
    public static String namespace(ItemStack stack) {
        return BuiltInRegistries.ITEM.getKey(stack.getItem()).getNamespace();
    }

    /** The stack's item id, {@code namespace:path}. */
    public static String itemId(ItemStack stack) {
        return BuiltInRegistries.ITEM.getKey(stack.getItem()).toString();
    }

    /** The stack's own data compared by the components filter mode (item NBT before 1.20.5), never null. */
    public static Object components(ItemStack stack) {
        //? if >=1.20.5 {
        return stack.getComponentsPatch();
        //?} else {
        /*return stack.getTag() == null ? "" : stack.getTag();
        *///?}
    }

    /** The stack's common ({@code c:}) item tags. */
    public static Set<String> commonTags(ItemStack stack) {
        Set<String> tags = new HashSet<>();
        stack.getItem().builtInRegistryHolder().tags().forEach(tag -> {
            if ("c".equals(tag.location().getNamespace())) {
                tags.add(tag.location().toString());
            }
        });
        return tags;
    }

    /** How a pack filter sees the stack. */
    public static FilterRules.Key filterKey(ItemStack stack) {
        return new FilterRules.Key(itemId(stack), namespace(stack), components(stack), commonTags(stack));
    }

    /** Whether the stack carries something its owner gave it: a custom name or enchantments. */
    public static boolean personal(ItemStack stack) {
        //? if >=1.20.5 {
        boolean named = stack.has(DataComponents.CUSTOM_NAME);
        //?} else {
        /*boolean named = stack.hasCustomHoverName();
        *///?}
        return named || stack.isEnchanted();
    }

    /** Whether the stack carries nothing beyond its item's defaults. */
    public static boolean plain(ItemStack stack) {
        //? if >=1.20.5 {
        return stack.getComponentsPatch().isEmpty();
        //?} else {
        /*return stack.getTag() == null || stack.getTag().isEmpty();
        *///?}
    }
}
