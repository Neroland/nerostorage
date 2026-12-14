package za.co.neroland.nerostorage.pack;

import java.util.ArrayList;
import java.util.List;

import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

import za.co.neroland.nerostorage.content.CrateContents;
import za.co.neroland.nerostorage.content.StorageComponents;
import za.co.neroland.nerostorage.item.PackItem;
import za.co.neroland.nerostorage.menu.SlotStore;
import za.co.neroland.nerostorage.storage.PackRules;
import za.co.neroland.nerostorage.storage.PackTier;
import za.co.neroland.nerostorage.storage.SlotLocks;

/**
 * An open field pack, server side: a view over the pack stack's {@code nerostorage:pack_contents}. Every change is
 * written straight back to that one stack, so there is never a second copy of the contents. The view stays valid
 * only while that exact stack is still where it was opened from (hand or back slot) and the player is alive; the
 * menu closes as soon as it is not.
 */
public final class PackContainer extends SimpleContainer implements SlotStore {

    private final Player owner;
    private final PackSource source;
    private final ItemStack stack;
    private final PackTier tier;
    private final SlotLocks locks;
    private boolean loading;
    /** The contents value this view last read or wrote, to tell whether the stack changed behind its back. */
    private CrateContents written;

    private PackContainer(Player owner, PackSource source, ItemStack stack, PackTier tier) {
        super(tier.slots());
        this.owner = owner;
        this.source = source;
        this.stack = stack;
        this.tier = tier;
        this.locks = new SlotLocks(tier.slots());
    }

    /** Opens {@code stack}'s contents. Stacks that do not fit (edited data only) go to the player, never lost. */
    public static PackContainer open(Player owner, PackSource source, ItemStack stack, PackTier tier) {
        PackContainer container = new PackContainer(owner, source, stack, tier);
        container.loading = true;
        CrateContents contents = StorageComponents.pack(stack);
        container.written = contents;
        boolean spilled = false;
        if (contents != null) {
            List<Integer> recorded = new ArrayList<>();
            for (CrateContents.Entry entry : contents.items()) {
                recorded.add(entry.slot());
            }
            int[] target = PackRules.place(recorded, tier.slots());
            for (int i = 0; i < target.length; i++) {
                ItemStack item = contents.items().get(i).stack().copy();
                if (target[i] >= 0) {
                    container.setItem(target[i], item);
                } else {
                    source.spill(owner, item);
                    spilled = true;
                }
            }
            for (int slot : contents.locks()) {
                if (slot >= 0 && slot < tier.slots()) {
                    container.locks.set(slot, true);
                }
            }
        }
        container.loading = false;
        if (spilled) {
            container.save();
        }
        return container;
    }

    public PackTier tier() {
        return this.tier;
    }

    /** The pack stack this view writes to. */
    public ItemStack stack() {
        return this.stack;
    }

    /**
     * Whether the stack still holds exactly what this view last read or wrote (nothing else changed the contents
     * since), so a kept view may be reused. Before 1.20.5 every read decodes a new value, so a kept view is always
     * reloaded there.
     */
    public boolean fresh() {
        return StorageComponents.pack(this.stack) == this.written;
    }

    /** The player inventory index (0 to 35) holding the open pack, or -1 when it is not in the main inventory. */
    public int inventoryIndex() {
        if (this.owner == null || !this.source.inInventory()) {
            return -1;
        }
        for (int i = 0; i < 36; i++) {
            if (this.owner.getInventory().getItem(i) == this.stack) {
                return i;
            }
        }
        return -1;
    }

    @Override
    public SlotLocks locks() {
        return this.locks;
    }

    @Override
    public void toggleLock(int slot) {
        this.locks.toggle(slot);
        this.setChanged();
    }

    @Override
    public boolean canPlaceItem(int slot, ItemStack item) {
        return !StorageComponents.refusedInStorage(item);
    }

    @Override
    public boolean stillValid(Player player) {
        return (this.source.shared() || player == this.owner) && player.isAlive() && this.source.current(player) == this.stack
                && this.stack.getItem() instanceof PackItem pack && pack.tier() == this.tier;
    }

    @Override
    public void setChanged() {
        super.setChanged();
        if (!this.loading) {
            this.save();
        }
    }

    /** Writes the slots and locks onto the pack stack. */
    private void save() {
        List<CrateContents.Entry> entries = new ArrayList<>();
        for (int i = 0; i < this.getContainerSize(); i++) {
            ItemStack item = this.getItem(i);
            if (!item.isEmpty()) {
                entries.add(new CrateContents.Entry(i, item.copy()));
            }
        }
        List<Integer> locked = new ArrayList<>();
        for (int i : this.locks.toArray()) {
            locked.add(i);
        }
        CrateContents contents = new CrateContents(entries, locked);
        StorageComponents.setPack(this.stack, contents);
        this.written = StorageComponents.pack(this.stack);
        this.source.changed();
    }
}
