package za.co.neroland.nerostorage.pouch;

import java.util.ArrayList;
import java.util.List;

import org.jetbrains.annotations.Nullable;

import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

import za.co.neroland.nerostorage.content.CrateContents;
import za.co.neroland.nerostorage.content.StorageComponents;
import za.co.neroland.nerostorage.item.PouchItem;
import za.co.neroland.nerostorage.menu.SlotStore;
import za.co.neroland.nerostorage.pack.BackSlots;
import za.co.neroland.nerostorage.pack.PackSource;
import za.co.neroland.nerostorage.storage.PackRules;
import za.co.neroland.nerostorage.storage.PouchKind;
import za.co.neroland.nerostorage.storage.SlotLocks;

/**
 * A pouch's slots, server side: a view over the pouch stack's {@code nerostorage:pouch_contents}, written straight
 * back to that one stack on every change. A view opened for a menu stays valid while that exact stack is still in the
 * hand it was opened from; a detached view (auto-collect, the Tool Roll swap) is used at once and dropped.
 */
public final class PouchContainer extends SimpleContainer implements SlotStore {

    @Nullable
    private final Player owner;
    @Nullable
    private final PackSource source;
    private final ItemStack stack;
    private final PouchKind kind;
    private final SlotLocks locks;
    private final Runnable onChange;
    private boolean loading;

    private PouchContainer(@Nullable Player owner, @Nullable PackSource source, ItemStack stack, PouchKind kind,
            Runnable onChange) {
        super(kind.slots());
        this.owner = owner;
        this.source = source;
        this.stack = stack;
        this.kind = kind;
        this.locks = new SlotLocks(kind.slots());
        this.onChange = onChange;
    }

    /** A view for a menu opened from {@code source}. */
    public static PouchContainer open(Player owner, PackSource source, ItemStack stack, PouchKind kind) {
        return load(new PouchContainer(owner, source, stack, kind, () -> { }), owner);
    }

    /**
     * A view used at once by server logic; {@code onChange} runs after each write (for a pouch inside a pack: save
     * the pack). Stacks that do not fit (edited data only) go to {@code owner}.
     */
    public static PouchContainer detached(Player owner, ItemStack stack, PouchKind kind, Runnable onChange) {
        return load(new PouchContainer(owner, null, stack, kind, onChange), owner);
    }

    private static PouchContainer load(PouchContainer container, Player owner) {
        container.loading = true;
        CrateContents contents = StorageComponents.pouch(container.stack);
        boolean spilled = false;
        if (contents != null) {
            List<Integer> recorded = new ArrayList<>();
            for (CrateContents.Entry entry : contents.items()) {
                recorded.add(entry.slot());
            }
            int size = container.kind.slots();
            int[] target = PackRules.place(recorded, size);
            for (int i = 0; i < target.length; i++) {
                ItemStack item = contents.items().get(i).stack().copy();
                if (target[i] >= 0) {
                    container.setItem(target[i], item);
                } else {
                    BackSlots.giveOrDrop(owner, item);
                    spilled = true;
                }
            }
            for (int slot : contents.locks()) {
                if (slot >= 0 && slot < size) {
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

    public PouchKind kind() {
        return this.kind;
    }

    public ItemStack stack() {
        return this.stack;
    }

    /** The player inventory index (0 to 35) of the open pouch, or -1. */
    public int inventoryIndex() {
        if (this.owner == null || this.source == null || !this.source.inInventory()) {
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
        return PouchItem.accepts(this.kind, item);
    }

    @Override
    public boolean stillValid(Player player) {
        return this.source != null && player == this.owner && player.isAlive()
                && this.source.current(player) == this.stack && this.stack.getItem() instanceof PouchItem pouch
                && pouch.kind() == this.kind;
    }

    @Override
    public void setChanged() {
        super.setChanged();
        if (!this.loading) {
            this.save();
        }
    }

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
        StorageComponents.setPouch(this.stack, new CrateContents(entries, locked));
        this.onChange.run();
    }
}
