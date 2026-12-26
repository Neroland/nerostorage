package za.co.neroland.nerostorage.shared;

import java.util.ArrayList;
import java.util.List;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.NonNullList;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Containers;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;

import org.jetbrains.annotations.Nullable;

import za.co.neroland.nerostorage.content.CrateContents;
import za.co.neroland.nerostorage.content.SharedSetup;
import za.co.neroland.nerostorage.content.Stacks;
import za.co.neroland.nerostorage.registry.ModBlockEntities;
import za.co.neroland.nerostorage.storage.SharedRules;

/**
 * A Supply Cache: the owner stocks it and lays out a kit of up to nine stacks; everyone else takes one whole kit from
 * the stock, then waits. Kit slots are pictures of items, never items: a kit is only ever paid out of the stock.
 * Hoppers may bring what the kit uses; nothing takes from it.
 */
public final class SupplyCacheBlockEntity extends SharedBlockEntity {

    /** Why a kit was, or was not, handed over. */
    public enum Outcome { GIVEN, WAIT, NO_KIT, OUT_OF_STOCK, NO_ROOM }

    private final NonNullList<ItemStack> kit = NonNullList.withSize(SharedRules.KIT_SLOTS, ItemStack.EMPTY);
    private int wait = SharedRules.DEFAULT_WAIT;

    public SupplyCacheBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.SUPPLY_CACHE.get(), pos, state);
    }

    public ItemStack kitItem(int slot) {
        return slot >= 0 && slot < this.kit.size() ? this.kit.get(slot) : ItemStack.EMPTY;
    }

    /** Lays out one kit slot (a copy; an empty stack clears it). Things that may not go into storage are refused. */
    public void setKitItem(int slot, ItemStack stack) {
        if (slot >= 0 && slot < this.kit.size() && (stack.isEmpty() || this.canPlaceItem(0, stack))) {
            this.kit.set(slot, stack.copy());
            this.setChanged();
        }
    }

    public int waitIndex() {
        return this.wait;
    }

    public void nextWait() {
        this.wait = SharedRules.nextWait(this.wait);
        this.setChanged();
    }

    public boolean hasKit() {
        return this.kit.stream().anyMatch(stack -> !stack.isEmpty());
    }

    /** The kit with equal stacks added up. */
    private List<ItemStack> kinds() {
        List<ItemStack> kinds = new ArrayList<>();
        for (ItemStack stack : this.kit) {
            if (stack.isEmpty()) {
                continue;
            }
            ItemStack known = kinds.stream().filter(k -> Stacks.same(k, stack)).findFirst().orElse(null);
            if (known == null) {
                kinds.add(stack.copy());
            } else {
                known.grow(stack.getCount());
            }
        }
        return kinds;
    }

    /** Whole kits in stock. */
    public int kitsInStock() {
        List<ItemStack> kinds = this.kinds();
        int[] need = new int[kinds.size()];
        int[] have = new int[kinds.size()];
        for (int k = 0; k < need.length; k++) {
            need[k] = kinds.get(k).getCount();
            for (int slot = 0; slot < this.getContainerSize(); slot++) {
                if (Stacks.same(this.getItem(slot), kinds.get(k))) {
                    have[k] += this.getItem(slot).getCount();
                }
            }
        }
        return SharedRules.kits(need, have);
    }

    /** Hands a player one kit: whole, from the stock, into their inventory, once per wait. */
    public Outcome give(ServerPlayer player) {
        if (!this.hasKit()) {
            return Outcome.NO_KIT;
        }
        MinecraftServer server = player.level().getServer();
        if (SharedRecords.minutesToNextKit(server, this.sharedId(), player.getUUID()) > 0) {
            return Outcome.WAIT;
        }
        if (this.kitsInStock() < 1) {
            return Outcome.OUT_OF_STOCK;
        }
        List<ItemStack> kinds = this.kinds();
        if (!fits(player.getInventory(), kinds)) {
            return Outcome.NO_ROOM;
        }
        for (ItemStack kind : kinds) {
            int left = kind.getCount();
            for (int slot = 0; slot < this.getContainerSize() && left > 0; slot++) {
                if (Stacks.same(this.getItem(slot), kind)) {
                    ItemStack out = this.removeItem(slot, left);
                    left -= out.getCount();
                    if (!player.getInventory().add(out) && !out.isEmpty()) {
                        Containers.dropItemStack(player.level(), player.getX(), player.getY(), player.getZ(), out);
                    }
                }
            }
        }
        SharedRecords.claimKit(server, this.sharedId(), player.getUUID(), this.wait);
        this.setChanged();
        return Outcome.GIVEN;
    }

    /** Whether everything in {@code kinds} fits into a player's 36 main slots. */
    private static boolean fits(Inventory inventory, List<ItemStack> kinds) {
        int free = 0;
        int needed = 0;
        for (int slot = 0; slot < 36; slot++) {
            if (inventory.getItem(slot).isEmpty()) {
                free++;
            }
        }
        for (ItemStack kind : kinds) {
            int left = kind.getCount();
            for (int slot = 0; slot < 36; slot++) {
                ItemStack in = inventory.getItem(slot);
                if (!in.isEmpty() && Stacks.same(in, kind)) {
                    left -= Math.max(0, in.getMaxStackSize() - in.getCount());
                }
            }
            if (left > 0) {
                needed += (left + kind.getMaxStackSize() - 1) / kind.getMaxStackSize();
            }
        }
        return needed <= free;
    }

    @Override
    public boolean canPlaceItemThroughFace(int slot, ItemStack stack, @Nullable Direction side) {
        return this.kit.stream().anyMatch(want -> !want.isEmpty() && Stacks.same(want, stack))
                && super.canPlaceItemThroughFace(slot, stack, side);
    }

    @Override
    public boolean canTakeItemThroughFace(int slot, ItemStack stack, Direction side) {
        return false;
    }

    @Nullable
    @Override
    protected SharedSetup setup() {
        if (!this.hasKit() && this.wait == SharedRules.DEFAULT_WAIT) {
            return null;
        }
        List<CrateContents.Entry> entries = new ArrayList<>();
        for (int i = 0; i < this.kit.size(); i++) {
            if (!this.kit.get(i).isEmpty()) {
                entries.add(new CrateContents.Entry(i, this.kit.get(i).copy()));
            }
        }
        return new SharedSetup(entries, this.wait, false);
    }

    @Override
    protected void applySetup(@Nullable SharedSetup setup) {
        this.kit.clear();
        this.wait = setup == null ? SharedRules.DEFAULT_WAIT : SharedRules.waitIndex(setup.waitIndex());
        if (setup != null) {
            for (CrateContents.Entry entry : setup.kit()) {
                if (entry.slot() < this.kit.size()) {
                    this.kit.set(entry.slot(), entry.stack().copy());
                }
            }
        }
    }
}
