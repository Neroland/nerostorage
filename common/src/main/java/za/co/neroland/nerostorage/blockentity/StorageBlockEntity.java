package za.co.neroland.nerostorage.blockentity;

import net.minecraft.core.BlockPos;
import net.minecraft.world.Containers;
import net.minecraft.world.WorldlyContainer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;

import org.jetbrains.annotations.Nullable;

import za.co.neroland.nerolandcore.sideconfig.SideConfigured;

import za.co.neroland.nerostorage.linker.BinLinkerBlockEntity;
import za.co.neroland.nerostorage.linker.LinkerGroups;

/**
 * The shared base of NeroStorage's block entities. Breaking the block keeps what is inside: when the block entity
 * is removed for real, it drops its block's item carrying the contents (the loot tables drop nothing). It does not
 * drop when an upgrade replaces it or the gallery clears it, nor for an empty block a creative player breaks.
 * Saves items, settings and at most an opaque id; no player is ever recorded here.
 */
public abstract class StorageBlockEntity extends BlockEntity implements WorldlyContainer, SideConfigured {

    private static final String GALLERY_KEY = "gallery";

    private boolean gallery;
    private boolean suppressDrop;
    private boolean creativeBreak;
    /** Counts changes, so a Bin Linker sees at a glance whether to look inside. Memory only. */
    private long revision;
    /** The Bin Linker that joins this container, if any. Memory only. */
    @Nullable
    private BinLinkerBlockEntity linker;

    protected StorageBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    /** The block's item carrying this block's contents (no contents component when there is nothing to keep). */
    public abstract ItemStack toItem();

    /** Whether there is anything to keep (items, locks, modules). */
    public abstract boolean hasContents();

    /** Writes the persisted state (items, locks, side config, modules). */
    protected abstract void writeData(ValueOutput output);

    /** Reads what {@link #writeData} wrote. */
    protected abstract void readData(ValueInput input);

    /** Restores contents from a placed item (null when the item carries none). */
    public abstract void readItem(ItemStack stack);

    /**
     * Whether the contents belong to somebody: quick stack never reaches in from outside, and automation gets no
     * handler without a side (such a handler would see and empty every slot).
     */
    public boolean isPrivate() {
        return false;
    }

    /** The next real removal drops nothing (an upgrade or the gallery's clear replaces the block). */
    public void suppressDrop() {
        this.suppressDrop = true;
    }

    /** A creative player broke the block: drop only if it holds something. */
    public void markCreativeBreak() {
        this.creativeBreak = true;
    }

    /** Placed by {@code /nerostorage gallery}; only flagged blocks are removed by {@code gallery clear}. */
    public boolean isGallery() {
        return this.gallery;
    }

    public void setGallery(boolean gallery) {
        this.gallery = gallery;
        this.setChanged();
    }

    /** Called once, on the server, when the block is really removed. */
    public void beforeRemoved() {
        Level level = this.level;
        if (level == null || level.isClientSide() || this.suppressDrop) {
            return;
        }
        if (this.creativeBreak && !this.hasContents()) {
            return;
        }
        BlockPos pos = this.worldPosition;
        Containers.dropItemStack(level, pos.getX() + 0.5D, pos.getY() + 0.5D, pos.getZ() + 0.5D, this.toItem());
        this.suppressDrop = true;
    }

    //? if >=1.21.5 {
    /** Never calls vanilla's version, which spills every container: the contents already left on the dropped item. */
    @Override
    public void preRemoveSideEffects(BlockPos pos, BlockState state) {
        this.beforeRemoved();
    }
    //?}

    //? if >=1.21.6 {
    @Override
    protected void saveAdditional(ValueOutput output) {
        super.saveAdditional(output);
    //?} else if >=1.20.5 {
    /*@Override
    protected void saveAdditional(net.minecraft.nbt.CompoundTag tag, net.minecraft.core.HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        ValueOutput output = ValueOutput.of(tag, registries);
    *///?} else {
    /*@Override
    protected void saveAdditional(net.minecraft.nbt.CompoundTag tag) {
        super.saveAdditional(tag);
        ValueOutput output = ValueOutput.of(tag, this.level == null ? net.minecraft.core.RegistryAccess.EMPTY
                : this.level.registryAccess());
    *///?}
        if (this.gallery) {
            output.putBoolean(GALLERY_KEY, true);
        }
        this.writeData(output);
    }

    //? if >=1.21.6 {
    @Override
    protected void loadAdditional(ValueInput input) {
        super.loadAdditional(input);
    //?} else if >=1.20.5 {
    /*@Override
    protected void loadAdditional(net.minecraft.nbt.CompoundTag tag, net.minecraft.core.HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        ValueInput input = ValueInput.of(tag, registries);
    *///?} else {
    /*@Override
    public void load(net.minecraft.nbt.CompoundTag tag) {
        super.load(tag);
        ValueInput input = ValueInput.of(tag, this.level == null ? net.minecraft.core.RegistryAccess.EMPTY
                : this.level.registryAccess());
    *///?}
        this.gallery = input.getBooleanOr(GALLERY_KEY, false);
        this.readData(input);
    }

    /** Goes up whenever the contents, locks or settings change. */
    public long revision() {
        return this.revision;
    }

    @Override
    public void setChanged() {
        this.revision++;
        super.setChanged();
    }

    /** The working Bin Linker this container belongs to, or null. */
    @Nullable
    public BinLinkerBlockEntity linker() {
        return this.linker == null || this.linker.isRemoved() ? null : this.linker;
    }

    public void setLinker(@Nullable BinLinkerBlockEntity linker) {
        this.linker = linker;
    }

    @Override
    public void setLevel(Level level) {
        super.setLevel(level);
        if (!level.isClientSide()) {
            LinkerGroups.changed(level, this.worldPosition);
        }
    }

    /** Also runs when the chunk unloads, so it only leaves notes in memory. */
    @Override
    public void setRemoved() {
        super.setRemoved();
        this.linker = null;
        if (this.level != null && !this.level.isClientSide()) {
            LinkerGroups.changed(this.level, this.worldPosition);
        }
    }

    /** Re-sends this block to watching clients. */
    protected void sync() {
        if (this.level != null && !this.level.isClientSide()) {
            BlockState state = this.getBlockState();
            this.level.sendBlockUpdated(this.worldPosition, state, state, 3);
        }
    }
}
