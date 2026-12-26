package za.co.neroland.nerostorage.shared;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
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
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Container;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;

import com.mojang.serialization.Codec;

import org.jetbrains.annotations.Nullable;

import za.co.neroland.nerolandcore.sideconfig.SideConfigComponent;

import za.co.neroland.nerostorage.blockentity.StorageBlockEntity;
import za.co.neroland.nerostorage.command.StorageGallery;
import za.co.neroland.nerostorage.content.CrateContents;
import za.co.neroland.nerostorage.content.SharedSetup;
import za.co.neroland.nerostorage.content.StorageComponents;
import za.co.neroland.nerostorage.menu.SlotStore;
import za.co.neroland.nerostorage.storage.SharedRules;
import za.co.neroland.nerostorage.storage.SlotLocks;

/**
 * What a Drop Box and a Supply Cache share: 27 slots, slot locks, and an owner. The block saves only an opaque id;
 * the owner and the players they let in are rows in {@link SharedStore}, so erasing a player reaches every block they
 * own, loaded or not. A block whose id has no row has no owner.
 */
public abstract class SharedBlockEntity extends StorageBlockEntity implements SlotStore {

    private static final String ITEMS_KEY = "items";
    private static final String LOCKS_KEY = "locks";
    private static final String ID_KEY = "shared_id";
    private static final String SETUP_KEY = "setup";
    private static final Codec<List<CrateContents.Entry>> ITEMS_CODEC =
            CrateContents.lenientList(CrateContents.Entry.CODEC);
    private static final int[] ALL_SLOTS = IntStream.range(0, SharedRules.SLOTS).toArray();

    private final NonNullList<ItemStack> items = NonNullList.withSize(SharedRules.SLOTS, ItemStack.EMPTY);
    private final SlotLocks locks = new SlotLocks(SharedRules.SLOTS);
    private long sharedId;

    protected SharedBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    // ============================================================================================
    // Ownership
    // ============================================================================================

    public long sharedId() {
        return this.sharedId;
    }

    /** Makes a player the owner (placing, or claiming a block that has none). */
    public void ownBy(ServerPlayer player) {
        if (!this.isGallery()) {
            this.sharedId = SharedRecords.own(player.level().getServer(), player.getUUID());
            this.setChanged();
        }
    }

    /** What a player is to this block. Server only. */
    public SharedRules.Role role(ServerPlayer player) {
        SharedTable.Access row = SharedRecords.access(player.level().getServer(), this.sharedId);
        UUID owner = row == null ? null : row.owner();
        boolean operator = owner != null && !owner.equals(player.getUUID())
                && StorageGallery.operators().test(player.createCommandSourceStack());
        return SharedRules.role(owner, row == null ? List.of() : row.helpers(), player.getUUID(), operator);
    }

    @Override
    public boolean isPrivate() {
        return true;
    }

    /** No side settings: a Configurator would let anyone open a side. */
    @Nullable
    @Override
    public SideConfigComponent sideConfig() {
        return null;
    }

    @Override
    public void beforeRemoved() {
        super.beforeRemoved();
        MinecraftServer server = this.level == null ? null : this.level.getServer();
        if (server != null && this.sharedId != 0L) {
            SharedRecords.removeBlock(server, this.sharedId);
            this.sharedId = 0L;
        }
    }

    /** Puts in as much of {@code stack} as fits (shrinking it); returns how many items went in. */
    public int deposit(ItemStack stack) {
        return za.co.neroland.nerostorage.menu.StorageActions.insertUnlocked(this, stack);
    }

    // ============================================================================================
    // Settings
    // ============================================================================================

    /** The settings kept on the item, or null when they are all at their defaults. */
    @Nullable
    protected abstract SharedSetup setup();

    protected abstract void applySetup(@Nullable SharedSetup setup);

    // ============================================================================================
    // Container
    // ============================================================================================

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
        if (slot >= 0 && slot < this.items.size()) {
            this.items.set(slot, stack);
            this.setChanged();
        }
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
    // Automation: in through any side; out only where the subclass says so
    // ============================================================================================

    @Override
    public int[] getSlotsForFace(Direction side) {
        return ALL_SLOTS.clone();
    }

    @Override
    public boolean canPlaceItemThroughFace(int slot, ItemStack stack, @Nullable Direction side) {
        return !this.locks.isLocked(slot) && this.canPlaceItem(slot, stack);
    }

    // ============================================================================================
    // Contents kept on the item, persistence
    // ============================================================================================

    private CrateContents contents() {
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
        return new CrateContents(entries, locked);
    }

    private void applyContents(@Nullable CrateContents contents) {
        this.items.clear();
        this.locks.clear();
        if (contents != null) {
            for (CrateContents.Entry entry : contents.items()) {
                if (entry.slot() < this.items.size()) {
                    this.items.set(entry.slot(), entry.stack().copy());
                }
            }
            this.locks.load(contents.locks().stream().mapToInt(Integer::intValue).toArray());
        }
        this.setChanged();
    }

    @Override
    public ItemStack toItem() {
        ItemStack stack = new ItemStack(this.getBlockState().getBlock());
        StorageComponents.setCrate(stack, this.contents());
        StorageComponents.setSharedSetup(stack, this.setup());
        return stack;
    }

    @Override
    public boolean hasContents() {
        return !this.isEmpty() || this.locks.count() > 0 || this.setup() != null;
    }

    @Override
    public void readItem(ItemStack stack) {
        this.applyContents(StorageComponents.crate(stack));
        this.applySetup(StorageComponents.sharedSetup(stack));
    }

    //? if >=1.20.5 {
    @Override
    protected void collectImplicitComponents(DataComponentMap.Builder components) {
        super.collectImplicitComponents(components);
        CrateContents contents = this.contents();
        if (!contents.isEmpty()) {
            components.set(za.co.neroland.nerostorage.registry.ModDataComponents.CRATE_CONTENTS.get(), contents);
        }
        SharedSetup setup = this.setup();
        if (setup != null) {
            components.set(za.co.neroland.nerostorage.registry.ModDataComponents.SHARED_SETUP.get(), setup);
        }
    }
    //?}

    //? if >=1.21.5 {
    @Override
    protected void applyImplicitComponents(DataComponentGetter components) {
        super.applyImplicitComponents(components);
    //?} else if >=1.20.5 {
    /*@Override
    protected void applyImplicitComponents(net.minecraft.world.level.block.entity.BlockEntity.DataComponentInput components) {
        super.applyImplicitComponents(components);
    *///?}
    //? if >=1.20.5 {
        this.applyContents(components.get(za.co.neroland.nerostorage.registry.ModDataComponents.CRATE_CONTENTS.get()));
        this.applySetup(components.get(za.co.neroland.nerostorage.registry.ModDataComponents.SHARED_SETUP.get()));
    }
    //?}

    @Override
    protected void writeData(ValueOutput output) {
        CrateContents contents = this.contents();
        output.store(ITEMS_KEY, ITEMS_CODEC, contents.items());
        if (!contents.locks().isEmpty()) {
            output.store(LOCKS_KEY, Codec.INT.listOf(), contents.locks());
        }
        SharedSetup setup = this.setup();
        if (setup != null) {
            output.store(SETUP_KEY, SharedSetup.CODEC, setup);
        }
        if (this.sharedId != 0L) {
            output.store(ID_KEY, Codec.LONG, this.sharedId);
        }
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
        this.applySetup(input.read(SETUP_KEY, SharedSetup.CODEC).orElse(null));
        this.sharedId = input.read(ID_KEY, Codec.LONG).orElse(0L);
    }
}
