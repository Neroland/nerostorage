package za.co.neroland.nerostorage.shared;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.function.Predicate;

import net.minecraft.core.NonNullList;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

import za.co.neroland.nerostorage.content.CrateContents;
import za.co.neroland.nerostorage.content.StorageComponents;
import za.co.neroland.nerostorage.menu.SlotStore;
import za.co.neroland.nerostorage.storage.SharedRules;
import za.co.neroland.nerostorage.storage.SlotLocks;

/**
 * One player's compartment of one locker while they have it open: a container over their row in {@link SharedStore},
 * written back on every change. It is shut for good when the locker goes or the player's data is erased; a shut view
 * is empty, takes nothing and writes nothing, so its items exist in one place only.
 */
public final class LockerView implements SlotStore {

    private final SharedStore store;
    private final long locker;
    private final UUID player;
    private final Predicate<Player> reachable;
    private final NonNullList<ItemStack> items = NonNullList.withSize(SharedRules.SLOTS, ItemStack.EMPTY);
    private final SlotLocks locks = new SlotLocks(SharedRules.SLOTS);
    private boolean shut;

    LockerView(SharedStore store, long locker, UUID player, Predicate<Player> reachable) {
        this.store = store;
        this.locker = locker;
        this.player = player;
        this.reachable = reachable;
        store.table().compartment(locker, player).ifPresent(row -> {
            for (CrateContents.Entry entry : row.items()) {
                if (entry.slot() < this.items.size()) {
                    this.items.set(entry.slot(), entry.stack().copy());
                }
            }
            this.locks.load(row.locks().stream().mapToInt(Integer::intValue).toArray());
            // Opening it counts as use, so the retention limit runs from the last visit.
            this.write();
        });
    }

    long locker() {
        return this.locker;
    }

    UUID player() {
        return this.player;
    }

    void shut() {
        this.shut = true;
        this.items.clear();
        this.locks.clear();
    }

    /** Moves what waits from lockers that are gone into free slots; returns {stacks moved, stacks still waiting}. */
    int[] takeLoose() {
        SharedTable.Compartment waiting = this.store.table().compartment(SharedTable.LOOSE, this.player).orElse(null);
        if (waiting == null) {
            return new int[] {0, 0};
        }
        List<CrateContents.Entry> left = new ArrayList<>();
        int moved = 0;
        int slot = 0;
        for (CrateContents.Entry entry : waiting.items()) {
            while (slot < this.items.size() && (!this.items.get(slot).isEmpty() || this.locks.isLocked(slot))) {
                slot++;
            }
            if (slot < this.items.size()) {
                this.items.set(slot, entry.stack().copy());
                moved++;
            } else {
                left.add(entry);
            }
        }
        this.store.table().put(new SharedTable.Compartment(SharedTable.LOOSE, this.player, left, List.of(),
                System.currentTimeMillis()));
        this.write();
        return new int[] {moved, left.size()};
    }

    private void write() {
        if (this.shut) {
            return;
        }
        List<CrateContents.Entry> entries = new ArrayList<>();
        for (int i = 0; i < this.items.size(); i++) {
            if (!this.items.get(i).isEmpty()) {
                entries.add(new CrateContents.Entry(i, this.items.get(i).copy()));
            }
        }
        List<Integer> locked = new ArrayList<>();
        for (int i : this.locks.toArray()) {
            locked.add(i);
        }
        this.store.table().put(new SharedTable.Compartment(this.locker, this.player, entries, locked,
                System.currentTimeMillis()));
        this.store.changed();
    }

    @Override
    public SlotLocks locks() {
        return this.locks;
    }

    @Override
    public void toggleLock(int slot) {
        this.locks.toggle(slot);
        this.write();
    }

    @Override
    public int getContainerSize() {
        return this.items.size();
    }

    @Override
    public boolean isEmpty() {
        return this.items.stream().allMatch(ItemStack::isEmpty);
    }

    @Override
    public ItemStack getItem(int slot) {
        return slot >= 0 && slot < this.items.size() ? this.items.get(slot) : ItemStack.EMPTY;
    }

    @Override
    public ItemStack removeItem(int slot, int amount) {
        ItemStack out = ContainerHelper.removeItem(this.items, slot, amount);
        if (!out.isEmpty()) {
            this.write();
        }
        return out;
    }

    @Override
    public ItemStack removeItemNoUpdate(int slot) {
        ItemStack out = ContainerHelper.takeItem(this.items, slot);
        this.write();
        return out;
    }

    @Override
    public void setItem(int slot, ItemStack stack) {
        if (!this.shut && slot >= 0 && slot < this.items.size()) {
            this.items.set(slot, stack);
            this.write();
        }
    }

    @Override
    public void setChanged() {
        this.write();
    }

    @Override
    public boolean canPlaceItem(int slot, ItemStack stack) {
        return !this.shut && !StorageComponents.refusedInStorage(stack);
    }

    @Override
    public boolean stillValid(Player viewer) {
        return !this.shut && viewer.getUUID().equals(this.player) && this.reachable.test(viewer);
    }

    @Override
    public void clearContent() {
        this.items.clear();
        this.write();
    }
}
