package za.co.neroland.nerostorage.shared;

import net.minecraft.world.SimpleContainer;
import net.minecraft.world.item.ItemStack;

import za.co.neroland.nerostorage.storage.SharedRules;

/** A Supply Cache's kit, read live for the menus that show it; nothing can be taken from or put into it. */
final class KitView extends SimpleContainer {

    private final SupplyCacheBlockEntity cache;

    KitView(SupplyCacheBlockEntity cache) {
        super(SharedRules.KIT_SLOTS);
        this.cache = cache;
    }

    @Override
    public ItemStack getItem(int slot) {
        return this.cache.kitItem(slot).copy();
    }

    @Override
    public ItemStack removeItem(int slot, int amount) {
        return ItemStack.EMPTY;
    }

    @Override
    public ItemStack removeItemNoUpdate(int slot) {
        return ItemStack.EMPTY;
    }

    @Override
    public void setItem(int slot, ItemStack stack) {
    }
}
