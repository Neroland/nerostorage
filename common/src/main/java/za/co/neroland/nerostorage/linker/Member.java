package za.co.neroland.nerostorage.linker;

import java.util.Arrays;

import net.minecraft.core.Direction;
import net.minecraft.world.item.ItemStack;

import org.jetbrains.annotations.Nullable;

import za.co.neroland.nerostorage.blockentity.BulkBinBlockEntity;
import za.co.neroland.nerostorage.blockentity.FreightCrateBlockEntity;
import za.co.neroland.nerostorage.blockentity.StorageBlockEntity;
import za.co.neroland.nerostorage.content.Stacks;
import za.co.neroland.nerostorage.menu.StorageActions;
import za.co.neroland.nerostorage.storage.LinkerRules;
import za.co.neroland.nerostorage.storage.SlotLocks;

/**
 * One container of a Bin Linker's group and what the linker last saw in it. What it holds more of than last time has
 * arrived since; everything that was there when it joined stays. Memory only, server thread only.
 */
final class Member {

    final StorageBlockEntity be;
    /** What was here at the last look, locked slots left out; null until the first look. */
    @Nullable
    private KindCounts counts;
    private long seen = -1L;
    private int locks;
    private int empties;
    /** Whether any face takes items in, and whether any lets them out (Configurator side config). */
    private boolean takesIn;
    private boolean letsOut;

    Member(StorageBlockEntity be) {
        this.be = be;
    }

    boolean isBin() {
        return this.be instanceof BulkBinBlockEntity;
    }

    /** Whether nothing changed since the last look. */
    boolean unchanged() {
        return this.seen == this.be.revision();
    }

    boolean letsOut() {
        return this.letsOut;
    }

    /** The kinds held now. */
    KindCounts read() {
        KindCounts now = new KindCounts();
        if (this.be instanceof BulkBinBlockEntity bin) {
            if (!bin.template().isEmpty() && bin.total() > 0) {
                now.add(bin.template(), bin.total(), 0);
            }
        } else if (this.be instanceof FreightCrateBlockEntity crate) {
            for (int slot = 0; slot < crate.getContainerSize(); slot++) {
                ItemStack stack = crate.getItem(slot);
                if (!stack.isEmpty() && !crate.locks().isLocked(slot)) {
                    now.add(stack, stack.getCount(), Math.max(0, stack.getMaxStackSize() - stack.getCount()));
                }
            }
        }
        return now;
    }

    /** Takes {@code now} as what belongs here. {@code settled} is false when some arrivals still wait. */
    void adopt(KindCounts now, boolean settled) {
        this.counts = now;
        this.locks = this.lockHash();
        this.seen = settled ? this.be.revision() : -1L;
        this.empties = 0;
        if (this.be instanceof FreightCrateBlockEntity crate) {
            for (int slot = 0; slot < crate.getContainerSize(); slot++) {
                if (crate.getItem(slot).isEmpty() && !crate.locks().isLocked(slot)) {
                    this.empties++;
                }
            }
        }
        this.takesIn = false;
        this.letsOut = false;
        int in = 0;
        int out = this.isBin() ? BulkBinBlockEntity.SLOT_OUT : 0;
        for (Direction side : Direction.values()) {
            this.takesIn |= this.be.sideConfig().canInsertItem(in, side);
            this.letsOut |= this.be.sideConfig().canExtractItem(out, side);
        }
    }

    /** What was here at the last look; null when there was none, or slots were locked or unlocked since. */
    @Nullable
    KindCounts baseline() {
        return this.locks == this.lockHash() ? this.counts : null;
    }

    private int lockHash() {
        if (this.be instanceof FreightCrateBlockEntity crate) {
            SlotLocks l = crate.locks();
            return l.count() == 0 ? 0 : Arrays.hashCode(l.toArray());
        }
        return 0;
    }

    /** What this container is to {@code kind} now. */
    LinkerRules.Rank rank(ItemStack kind) {
        if (!this.takesIn) {
            return LinkerRules.Rank.NONE;
        }
        if (this.be instanceof BulkBinBlockEntity bin) {
            return LinkerRules.bin(!bin.template().isEmpty() && Stacks.same(bin.template(), kind), bin.total() > 0);
        }
        return LinkerRules.crate(this.counts != null && this.counts.count(kind) > 0);
    }

    /** Whether at least one more of {@code kind} fits, as of the last look. */
    boolean hasRoom(ItemStack kind) {
        if (this.be instanceof BulkBinBlockEntity bin) {
            return bin.total() < bin.capacity();
        }
        if (this.empties > 0) {
            return true;
        }
        KindCounts.Kind held = this.counts == null ? null : this.counts.find(kind);
        return held != null && held.room > 0;
    }

    /** Puts up to {@code amount} of {@code kind} in. What the linker files is never seen as an arrival. */
    int insert(ItemStack kind, int amount) {
        boolean clean = this.unchanged();
        ItemStack offer = kind.copyWithCount(amount);
        int moved = 0;
        if (this.be instanceof BulkBinBlockEntity bin) {
            moved = bin.insert(offer);
        } else if (this.be instanceof FreightCrateBlockEntity crate) {
            moved = StorageActions.insertUnlocked(crate, offer);
        }
        if (moved > 0 && this.counts != null) {
            if (clean) {
                this.adopt(this.read(), true);
            } else {
                this.counts.add(kind, moved, 0);
            }
        }
        return moved;
    }

    /** Takes exactly {@code amount} of {@code kind} out of the unlocked slots, last slots first. Returns the amount. */
    int remove(ItemStack kind, int amount) {
        if (this.be instanceof BulkBinBlockEntity bin) {
            return bin.take(amount);
        }
        int left = amount;
        if (this.be instanceof FreightCrateBlockEntity crate) {
            for (int slot = crate.getContainerSize() - 1; slot >= 0 && left > 0; slot--) {
                ItemStack in = crate.getItem(slot);
                if (!in.isEmpty() && !crate.locks().isLocked(slot) && Stacks.same(in, kind)) {
                    left -= crate.removeItem(slot, Math.min(left, in.getCount())).getCount();
                }
            }
        }
        return amount - left;
    }
}
