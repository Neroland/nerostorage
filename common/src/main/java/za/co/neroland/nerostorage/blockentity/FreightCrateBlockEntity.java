package za.co.neroland.nerostorage.blockentity;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.IntStream;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.NonNullList;
//? if >=1.21.5 {
import net.minecraft.core.component.DataComponentGetter;
//?}
//? if >=1.20.5 {
import net.minecraft.core.component.DataComponentMap;
//?}
import net.minecraft.world.Container;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;

import com.mojang.serialization.Codec;

import org.jetbrains.annotations.Nullable;

import za.co.neroland.nerolandcore.sideconfig.Channel;
import za.co.neroland.nerolandcore.sideconfig.SideConfig;
import za.co.neroland.nerolandcore.sideconfig.SideConfigComponent;
import za.co.neroland.nerolandcore.sideconfig.SidePreset;
import za.co.neroland.nerolandcore.sideconfig.SlotGroup;

import za.co.neroland.nerostorage.block.FreightCrateBlock;
import za.co.neroland.nerostorage.content.CrateContents;
import za.co.neroland.nerostorage.content.StorageComponents;
import za.co.neroland.nerostorage.menu.SlotStore;
import za.co.neroland.nerostorage.registry.ModBlockEntities;
import za.co.neroland.nerostorage.registry.ModBlocks;
import za.co.neroland.nerostorage.storage.CrateTier;
import za.co.neroland.nerostorage.storage.SlotLocks;

/**
 * A Freight Crate of any tier (27, 54 or 81 slots). Locked slots keep their place: sorting, quick-stack, shift-click
 * and automation leave them alone, while a player can still take from or put into them by hand. Automation goes
 * through the Configurator's side config (every face both ways by default). Stores items, locks and side config.
 */
public class FreightCrateBlockEntity extends StorageBlockEntity implements SlotStore {

    private static final String ITEMS_KEY = "items";
    private static final String LOCKS_KEY = "locks";
    private static final Codec<List<CrateContents.Entry>> ITEMS_CODEC =
            CrateContents.lenientList(CrateContents.Entry.CODEC);

    private final CrateTier tier;
    private final NonNullList<ItemStack> items;
    private final SlotLocks locks;
    private final SideConfigComponent sideConfig;

    public FreightCrateBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.FREIGHT_CRATE.get(), pos, state);
        this.tier = state.getBlock() instanceof FreightCrateBlock crate ? crate.tier() : CrateTier.BASIC;
        this.items = NonNullList.withSize(this.tier.slots(), ItemStack.EMPTY);
        this.locks = new SlotLocks(this.tier.slots());
        int[] all = IntStream.range(0, this.tier.slots()).toArray();
        SideConfig config = SideConfig.builder()
                .channel(Channel.ITEM, SlotGroup.of(SlotGroup.INPUT, all), SlotGroup.of(SlotGroup.OUTPUT, all))
                .defaultPreset(SidePreset.STORAGE)
                .build();
        this.sideConfig = new SideConfigComponent(config, this).withItems(() -> this);
    }

    public CrateTier tier() {
        return this.tier;
    }

    @Override
    public SlotLocks locks() {
        return this.locks;
    }

    @Override
    public SideConfigComponent sideConfig() {
        return this.sideConfig;
    }

    @Override
    public void toggleLock(int slot) {
        this.locks.toggle(slot);
        this.setChanged();
    }

    // ============================================================================================
    // Container
    // ============================================================================================

    @Override
    public int getContainerSize() {
        return this.items.size();
    }

    @Override
    public boolean isEmpty() {
        for (ItemStack stack : this.items) {
            if (!stack.isEmpty()) {
                return false;
            }
        }
        return true;
    }

    @Override
    public ItemStack getItem(int slot) {
        return slot >= 0 && slot < this.items.size() ? this.items.get(slot) : ItemStack.EMPTY;
    }

    @Override
    public ItemStack removeItem(int slot, int amount) {
        ItemStack out = ContainerHelper.removeItem(this.items, slot, amount);
        if (!out.isEmpty()) {
            this.setChanged();
        }
        return out;
    }

    @Override
    public ItemStack removeItemNoUpdate(int slot) {
        return ContainerHelper.takeItem(this.items, slot);
    }

    @Override
    public void setItem(int slot, ItemStack stack) {
        if (slot < 0 || slot >= this.items.size()) {
            return;
        }
        this.items.set(slot, stack);
        this.setChanged();
    }

    @Override
    public boolean canPlaceItem(int slot, ItemStack stack) {
        return !StorageComponents.refusedInStorage(stack);
    }

    @Override
    public boolean stillValid(Player player) {
        return Container.stillValidBlockEntity(this, player);
    }

    @Override
    public void clearContent() {
        this.items.clear();
        this.setChanged();
    }

    // ============================================================================================
    // Automation: side config, minus locked slots
    // ============================================================================================

    @Override
    public int[] getSlotsForFace(Direction side) {
        int[] faceSlots = this.sideConfig.itemSlotsForFace(side);
        if (this.locks.count() == 0) {
            return faceSlots;
        }
        return IntStream.of(faceSlots).filter(i -> !this.locks.isLocked(i)).toArray();
    }

    @Override
    public boolean canPlaceItemThroughFace(int slot, ItemStack stack, @Nullable Direction side) {
        if (this.locks.isLocked(slot) || !this.canPlaceItem(slot, stack)) {
            return false;
        }
        return side == null || this.sideConfig.canInsertItem(slot, side);
    }

    @Override
    public boolean canTakeItemThroughFace(int slot, ItemStack stack, Direction side) {
        return !this.locks.isLocked(slot) && this.sideConfig.canExtractItem(slot, side);
    }

    // ============================================================================================
    // Contents kept on the item; upgrades
    // ============================================================================================

    public CrateContents contents() {
        List<CrateContents.Entry> entries = new ArrayList<>();
        for (int i = 0; i < this.items.size(); i++) {
            ItemStack stack = this.items.get(i);
            if (!stack.isEmpty()) {
                entries.add(new CrateContents.Entry(i, stack.copy()));
            }
        }
        List<Integer> locked = new ArrayList<>();
        for (int i : this.locks.toArray()) {
            locked.add(i);
        }
        return new CrateContents(entries, locked);
    }

    /** Replaces the contents (placement from an item, an upgrade). Slots beyond this tier are ignored. */
    public void applyContents(@Nullable CrateContents contents) {
        this.items.clear();
        this.locks.clear();
        if (contents != null) {
            for (CrateContents.Entry entry : contents.items()) {
                if (entry.slot() >= 0 && entry.slot() < this.items.size() && !entry.stack().isEmpty()) {
                    this.items.set(entry.slot(), entry.stack().copy());
                }
            }
            this.locks.load(contents.locks().stream().mapToInt(Integer::intValue).toArray());
        }
        this.setChanged();
    }

    /** The packed side config, carried across an upgrade. */
    public Map<Channel, Integer> packedSides() {
        return this.sideConfig.config().packAll();
    }

    public void applySides(Map<Channel, Integer> packed) {
        this.sideConfig.paste(packed);
    }

    @Override
    public ItemStack toItem() {
        ItemStack stack = new ItemStack(ModBlocks.crate(this.tier));
        StorageComponents.setCrate(stack, this.contents());
        return stack;
    }

    @Override
    public boolean hasContents() {
        return !this.isEmpty() || this.locks.count() > 0;
    }

    @Override
    public void readItem(ItemStack stack) {
        this.applyContents(StorageComponents.crate(stack));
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
        CrateContents contents = this.contents();
        output.store(ITEMS_KEY, ITEMS_CODEC, contents.items());
        if (!contents.locks().isEmpty()) {
            output.store(LOCKS_KEY, Codec.INT.listOf(), contents.locks());
        }
        this.sideConfig.save(output);
    }

    @Override
    protected void readData(ValueInput input) {
        this.items.clear();
        for (CrateContents.Entry entry : input.read(ITEMS_KEY, ITEMS_CODEC).orElse(List.of())) {
            if (entry.slot() < this.items.size()) {
                this.items.set(entry.slot(), entry.stack());
            }
        }
        this.locks.load(input.read(LOCKS_KEY, Codec.INT.listOf()).orElse(List.of()).stream()
                .mapToInt(Integer::intValue).toArray());
        this.sideConfig.load(input);
    }
}
