package za.co.neroland.nerostorage.menu;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

import net.minecraft.core.BlockPos;
import net.minecraft.core.SectionPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.chunk.LevelChunk;

import za.co.neroland.nerolandcore.protection.ClaimChecks;

import za.co.neroland.nerostorage.block.StorageBlock;
import za.co.neroland.nerostorage.blockentity.BulkBinBlockEntity;
import za.co.neroland.nerostorage.blockentity.FreightCrateBlockEntity;
import za.co.neroland.nerostorage.blockentity.StorageBlockEntity;
import za.co.neroland.nerostorage.content.Stacks;
import za.co.neroland.nerostorage.content.StorageComponents;
import za.co.neroland.nerostorage.storage.QuickStackRules;
import za.co.neroland.nerostorage.storage.SlotLocks;
import za.co.neroland.nerostorage.storage.StorageSort;

/** The storage screen's server-side actions: sort and quick-stack. Server only; nothing is recorded. */
public final class StorageActions {

    private StorageActions() {
    }

    // ============================================================================================
    // Sort
    // ============================================================================================

    /** Sorts a crate's unlocked slots in {@code mode}. */
    public static void sort(FreightCrateBlockEntity crate, StorageSort.Mode mode) {
        int size = crate.getContainerSize();
        SlotLocks locks = crate.locks();
        List<ItemStack> kinds = new ArrayList<>();
        List<StorageSort.Entry> entries = new ArrayList<>();
        for (int slot = 0; slot < size; slot++) {
            ItemStack stack = crate.getItem(slot);
            if (stack.isEmpty() || locks.isLocked(slot)) {
                continue;
            }
            int variant = -1;
            for (int k = 0; k < kinds.size(); k++) {
                if (Stacks.same(kinds.get(k), stack)) {
                    variant = k;
                    break;
                }
            }
            if (variant < 0) {
                variant = kinds.size();
                kinds.add(stack.copyWithCount(1));
            }
            entries.add(new StorageSort.Entry(slot, variant, stack.getCount(), stack.getMaxStackSize(),
                    stack.getHoverName().getString(), Stacks.namespace(stack)));
        }
        List<StorageSort.Placement> plan = StorageSort.plan(size, entries, locks, mode);
        if (plan == null) {
            return;
        }
        for (StorageSort.Placement placement : plan) {
            ItemStack next = placement.variant() < 0 ? ItemStack.EMPTY
                    : kinds.get(placement.variant()).copyWithCount(placement.count());
            crate.setItem(placement.slot(), next);
        }
        crate.setChanged();
    }

    // ============================================================================================
    // Quick-stack
    // ============================================================================================

    /**
     * Moves the player's main-inventory stacks into the open crate and then into NeroStorage crates and bins within
     * {@link QuickStackRules#RADIUS} blocks that already hold the same kind of item. Claims are respected for every
     * target; locked crate slots never receive.
     */
    public static void quickStack(ServerPlayer player, FreightCrateBlockEntity open) {
        if (!(open.getLevel() instanceof ServerLevel level)) {
            return;
        }
        List<StorageBlockEntity> targets = new ArrayList<>();
        targets.add(open);
        for (StorageBlockEntity nearby : nearby(level, player.blockPosition())) {
            if (nearby != open && ClaimChecks.mayInteract(player, level, nearby.getBlockPos())) {
                targets.add(nearby);
            }
        }
        Inventory inventory = player.getInventory();
        int moved = 0;
        int used = 0;
        boolean[] touched = new boolean[targets.size()];
        for (int index = QuickStackRules.FIRST_MAIN_SLOT; index <= QuickStackRules.LAST_MAIN_SLOT; index++) {
            ItemStack stack = inventory.getItem(index);
            if (stack.isEmpty() || !QuickStackRules.moves(true, StorageComponents.refusedInStorage(stack))) {
                continue;
            }
            for (int t = 0; t < targets.size() && !stack.isEmpty(); t++) {
                int n = 0;
                if (targets.get(t) instanceof FreightCrateBlockEntity crate) {
                    if (holdsKind(crate, stack)) {
                        n = insertUnlocked(crate, stack);
                    }
                } else if (targets.get(t) instanceof BulkBinBlockEntity bin) {
                    if (!bin.template().isEmpty() && Stacks.same(bin.template(), stack)) {
                        n = bin.insert(stack);
                    }
                }
                if (n > 0) {
                    moved += n;
                    if (!touched[t]) {
                        touched[t] = true;
                        used++;
                    }
                }
            }
        }
        if (moved > 0) {
            inventory.setChanged();
        }
        StorageBlock.actionBar(player, moved > 0
                ? Component.translatable("nerostorage.quick_stack.done", moved, used)
                : Component.translatable("nerostorage.quick_stack.none"));
    }

    private static boolean holdsKind(FreightCrateBlockEntity crate, ItemStack stack) {
        for (int slot = 0; slot < crate.getContainerSize(); slot++) {
            if (!crate.locks().isLocked(slot) && Stacks.same(crate.getItem(slot), stack)) {
                return true;
            }
        }
        return false;
    }

    /**
     * Inserts {@code stack} into a crate's unlocked slots: first onto matching stacks, then into empty slots.
     * Shrinks {@code stack}; returns the amount moved.
     */
    public static int insertUnlocked(FreightCrateBlockEntity crate, ItemStack stack) {
        if (!crate.canPlaceItem(0, stack)) {
            return 0;
        }
        int before = stack.getCount();
        int size = crate.getContainerSize();
        for (int pass = 0; pass < 2 && !stack.isEmpty(); pass++) {
            for (int slot = 0; slot < size && !stack.isEmpty(); slot++) {
                if (crate.locks().isLocked(slot)) {
                    continue;
                }
                ItemStack in = crate.getItem(slot);
                if (pass == 0 && !in.isEmpty() && Stacks.same(in, stack)) {
                    int room = QuickStackRules.room(in.getCount(), in.getMaxStackSize(), stack.getCount());
                    if (room > 0) {
                        in.grow(room);
                        stack.shrink(room);
                    }
                } else if (pass == 1 && in.isEmpty()) {
                    int n = Math.min(stack.getCount(), stack.getMaxStackSize());
                    crate.setItem(slot, stack.split(n));
                }
            }
        }
        int moved = before - stack.getCount();
        if (moved > 0) {
            crate.setChanged();
        }
        return moved;
    }

    /** NeroStorage storage within the radius, nearest first, in loaded chunks only (never loads a chunk). */
    static List<StorageBlockEntity> nearby(ServerLevel level, BlockPos centre) {
        int r = QuickStackRules.RADIUS;
        List<StorageBlockEntity> out = new ArrayList<>();
        int minCx = SectionPos.blockToSectionCoord(centre.getX() - r);
        int maxCx = SectionPos.blockToSectionCoord(centre.getX() + r);
        int minCz = SectionPos.blockToSectionCoord(centre.getZ() - r);
        int maxCz = SectionPos.blockToSectionCoord(centre.getZ() + r);
        for (int cx = minCx; cx <= maxCx; cx++) {
            for (int cz = minCz; cz <= maxCz; cz++) {
                LevelChunk chunk = level.getChunkSource().getChunkNow(cx, cz);
                if (chunk == null) {
                    continue;
                }
                for (BlockEntity be : chunk.getBlockEntities().values()) {
                    BlockPos pos = be.getBlockPos();
                    if (be instanceof StorageBlockEntity storage && !be.isRemoved()
                            && Math.abs(pos.getX() - centre.getX()) <= r && Math.abs(pos.getY() - centre.getY()) <= r
                            && Math.abs(pos.getZ() - centre.getZ()) <= r) {
                        out.add(storage);
                    }
                }
            }
        }
        out.sort(Comparator.comparingDouble(s -> s.getBlockPos().distSqr(centre)));
        return out;
    }
}
