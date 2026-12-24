package za.co.neroland.nerostorage.station;

import java.util.List;
import java.util.stream.IntStream;

import com.mojang.serialization.Codec;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
//? if >=1.21.5 {
import net.minecraft.core.component.DataComponentGetter;
//?}
//? if >=1.20.5 {
import net.minecraft.core.component.DataComponentMap;
//?}
import net.minecraft.world.Container;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import org.jetbrains.annotations.Nullable;

import za.co.neroland.nerolandcore.sideconfig.Channel;
import za.co.neroland.nerolandcore.sideconfig.SideConfig;
import za.co.neroland.nerolandcore.sideconfig.SideConfigComponent;
import za.co.neroland.nerolandcore.sideconfig.SidePreset;
import za.co.neroland.nerolandcore.sideconfig.SlotGroup;

import za.co.neroland.nerostorage.blockentity.StorageBlockEntity;
import za.co.neroland.nerostorage.content.CrateContents;
import za.co.neroland.nerostorage.content.StorageComponents;
import za.co.neroland.nerostorage.item.PackItem;
import za.co.neroland.nerostorage.pack.PackContainer;
import za.co.neroland.nerostorage.registry.ModBlockEntities;
import za.co.neroland.nerostorage.registry.ModBlocks;
import za.co.neroland.nerostorage.storage.PackTier;

/**
 * The Pack Station: holds one docked pack. To automation it is the docked pack's contents (as many slots as the pack
 * has, locked slots skipped, side config by the Configurator like a crate), read and written through the pack's one
 * shared view. Breaking it keeps the docked pack on the station item ({@code nerostorage:crate_contents}, slot 0).
 * Stores the docked pack and side config only; never a player.
 */
public class PackStationBlockEntity extends StorageBlockEntity {

    private static final String DOCK_KEY = "dock";
    private static final Codec<List<CrateContents.Entry>> DOCK_CODEC =
            CrateContents.lenientList(CrateContents.Entry.CODEC);
    private static final int MAX_SLOTS = PackTier.VOID_PACK.slots();

    private final DockedPack dock = new DockedPack(this);
    private final SideConfigComponent sideConfig;

    @SuppressWarnings("this-escape")
    public PackStationBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.PACK_STATION.get(), pos, state);
        int[] all = IntStream.range(0, MAX_SLOTS).toArray();
        SideConfig config = SideConfig.builder()
                .channel(Channel.ITEM, SlotGroup.of(SlotGroup.INPUT, all), SlotGroup.of(SlotGroup.OUTPUT, all))
                .defaultPreset(SidePreset.STORAGE)
                .build();
        this.sideConfig = new SideConfigComponent(config, this).withItems(() -> this);
    }

    public DockedPack dock() {
        return this.dock;
    }

    /** Docks {@code stack} (empty undocks), updates the block's look and saves. */
    public void setDocked(ItemStack stack) {
        this.dock.set(stack.getItem() instanceof PackItem ? stack : ItemStack.EMPTY);
        this.setChanged();
        if (this.level != null && !this.level.isClientSide()) {
            BlockState state = this.getBlockState();
            boolean docked = !this.dock.isEmpty();
            if (state.hasProperty(PackStationBlock.DOCKED) && state.getValue(PackStationBlock.DOCKED) != docked) {
                this.level.setBlock(this.worldPosition, state.setValue(PackStationBlock.DOCKED, docked), 3);
            }
        }
    }

    @Override
    public SideConfigComponent sideConfig() {
        return this.sideConfig;
    }

    // ============================================================================================
    // Container: the docked pack's contents
    // ============================================================================================

    @Nullable
    private PackContainer view() {
        return this.dock.view();
    }

    @Override
    public int getContainerSize() {
        PackContainer view = this.view();
        return view == null ? 0 : view.getContainerSize();
    }

    @Override
    public boolean isEmpty() {
        PackContainer view = this.view();
        return view == null || view.isEmpty();
    }

    @Override
    public ItemStack getItem(int slot) {
        PackContainer view = this.view();
        return view == null ? ItemStack.EMPTY : view.getItem(slot);
    }

    @Override
    public ItemStack removeItem(int slot, int amount) {
        PackContainer view = this.view();
        return view == null ? ItemStack.EMPTY : view.removeItem(slot, amount);
    }

    @Override
    public ItemStack removeItemNoUpdate(int slot) {
        PackContainer view = this.view();
        return view == null ? ItemStack.EMPTY : view.removeItemNoUpdate(slot);
    }

    @Override
    public void setItem(int slot, ItemStack stack) {
        PackContainer view = this.view();
        if (view != null && slot >= 0 && slot < view.getContainerSize()) {
            view.setItem(slot, stack);
        }
    }

    @Override
    public boolean canPlaceItem(int slot, ItemStack stack) {
        PackContainer view = this.view();
        return view != null && view.canPlaceItem(slot, stack);
    }

    @Override
    public boolean stillValid(Player player) {
        return Container.stillValidBlockEntity(this, player);
    }

    @Override
    public void clearContent() {
        PackContainer view = this.view();
        if (view != null) {
            view.clearContent();
        }
    }

    @Override
    public int[] getSlotsForFace(Direction side) {
        PackContainer view = this.view();
        if (view == null) {
            return new int[0];
        }
        int size = view.getContainerSize();
        return IntStream.of(this.sideConfig.itemSlotsForFace(side))
                .filter(i -> i < size && !view.locks().isLocked(i)).toArray();
    }

    @Override
    public boolean canPlaceItemThroughFace(int slot, ItemStack stack, @Nullable Direction side) {
        PackContainer view = this.view();
        if (view == null || slot >= view.getContainerSize() || view.locks().isLocked(slot)
                || !view.canPlaceItem(slot, stack)) {
            return false;
        }
        return side == null || this.sideConfig.canInsertItem(slot, side);
    }

    @Override
    public boolean canTakeItemThroughFace(int slot, ItemStack stack, Direction side) {
        PackContainer view = this.view();
        return view != null && slot < view.getContainerSize() && !view.locks().isLocked(slot)
                && this.sideConfig.canExtractItem(slot, side);
    }

    // ============================================================================================
    // The docked pack kept on the item
    // ============================================================================================

    private CrateContents contents() {
        ItemStack docked = this.dock.stack();
        return docked.isEmpty() ? CrateContents.EMPTY
                : new CrateContents(List.of(new CrateContents.Entry(0, docked.copy())), List.of());
    }

    private void applyContents(@Nullable CrateContents contents) {
        ItemStack docked = ItemStack.EMPTY;
        if (contents != null) {
            for (CrateContents.Entry entry : contents.items()) {
                if (entry.slot() == 0 && entry.stack().getItem() instanceof PackItem) {
                    docked = entry.stack().copy();
                }
            }
        }
        this.dock.set(docked);
        this.setChanged();
    }

    @Override
    public ItemStack toItem() {
        ItemStack stack = new ItemStack(ModBlocks.PACK_STATION.get());
        StorageComponents.setCrate(stack, this.contents());
        return stack;
    }

    @Override
    public boolean hasContents() {
        return !this.dock.isEmpty();
    }

    @Override
    public void readItem(ItemStack stack) {
        this.setDocked(ItemStack.EMPTY);
        CrateContents contents = StorageComponents.crate(stack);
        this.applyContents(contents);
        this.setDocked(this.dock.stack());
    }

    //? if >=1.20.5 {
    @Override
    protected void collectImplicitComponents(DataComponentMap.Builder components) {
        super.collectImplicitComponents(components);
        CrateContents contents = this.contents();
        if (!contents.isEmpty()) {
            components.set(za.co.neroland.nerostorage.registry.ModDataComponents.CRATE_CONTENTS.get(), contents);
        }
    }
    //?}

    //? if >=1.21.5 {
    @Override
    protected void applyImplicitComponents(DataComponentGetter components) {
        super.applyImplicitComponents(components);
        this.applyContents(components.get(za.co.neroland.nerostorage.registry.ModDataComponents.CRATE_CONTENTS.get()));
    }
    //?} else if >=1.20.5 {
    /*@Override
    protected void applyImplicitComponents(net.minecraft.world.level.block.entity.BlockEntity.DataComponentInput components) {
        super.applyImplicitComponents(components);
        this.applyContents(components.get(za.co.neroland.nerostorage.registry.ModDataComponents.CRATE_CONTENTS.get()));
    }
    *///?}

    // ============================================================================================
    // Persistence
    // ============================================================================================

    @Override
    protected void writeData(ValueOutput output) {
        output.store(DOCK_KEY, DOCK_CODEC, this.contents().items());
        this.sideConfig.save(output);
    }

    @Override
    protected void readData(ValueInput input) {
        this.applyContents(new CrateContents(input.read(DOCK_KEY, DOCK_CODEC).orElse(List.of()), List.of()));
        this.sideConfig.load(input);
    }
}
