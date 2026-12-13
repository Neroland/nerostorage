package za.co.neroland.nerostorage.content;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.item.ItemStack;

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
}
