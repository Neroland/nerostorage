package za.co.neroland.nerostorage.blockentity;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
//? if >=1.21.5 {
import net.minecraft.core.component.DataComponentGetter;
//?}
//? if >=1.20.5 {
import net.minecraft.core.component.DataComponentMap;
//?}
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.world.Container;
import net.minecraft.world.Containers;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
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
import za.co.neroland.nerolandcore.upgrade.UpgradeContainer;
import za.co.neroland.nerolandcore.upgrade.UpgradeModifiers;
import za.co.neroland.nerolandcore.upgrade.UpgradeModules;

import za.co.neroland.nerostorage.block.BulkBinBlock;
import za.co.neroland.nerostorage.content.BinContents;
import za.co.neroland.nerostorage.content.CrateContents;
import za.co.neroland.nerostorage.content.Stacks;
import za.co.neroland.nerostorage.content.StorageComponents;
import za.co.neroland.nerostorage.storage.BinMath;
import za.co.neroland.nerostorage.storage.BinSize;
import za.co.neroland.nerostorage.storage.CapacityMath;

/**
 * A Bulk Bin: a large count of one item. Its capacity is the size's stacks times the item's stack size, multiplied by
 * Core Capacity modules in its four upgrade slots (up to 8x).
 *
 * <p>To automation it looks like a two-slot container: slot 0 takes the bin's item in (its limit is the room left),
 * slot 1 offers up to one stack out. The buffers are folded into the count only from {@link #setChanged()} and the
 * server tick, never from {@code setItem} or {@code removeItem}, so a loader transaction that rolls back by calling
 * {@code setItem} again restores exactly what it saw. Stores the item, the count, the lock, modules and side config.
 */
public class BulkBinBlockEntity extends StorageBlockEntity {

    public static final int SLOT_IN = 0;
    public static final int SLOT_OUT = 1;
    /** Ticks between face updates sent to clients while the count changes. */
    private static final int SYNC_INTERVAL = 10;
    private static final String TEMPLATE_KEY = "item";
    private static final String COUNT_KEY = "count";
    private static final String LOCKED_KEY = "locked";
    private static final String BUFFERS_KEY = "buffers";
    private static final String SHOWN_KEY = "shown";
    private static final Codec<List<CrateContents.Entry>> ENTRIES = CrateContents.lenientList(CrateContents.Entry.CODEC);

    private final BinSize size;
    private final UpgradeContainer upgrades;
    private final SideConfigComponent sideConfig;
    private ItemStack template = ItemStack.EMPTY;
    private int count;
    private boolean locked;
    private ItemStack inBuffer = ItemStack.EMPTY;
    private ItemStack outBuffer = ItemStack.EMPTY;
    private boolean pending;
    private boolean syncDirty;
    private int syncCooldown;
    /** Client side: what the face shows. */
    private int shownTotal;

    public BulkBinBlockEntity(BlockPos pos, BlockState state) {
        super(za.co.neroland.nerostorage.registry.ModBlockEntities.BULK_BIN.get(), pos, state);
        this.size = state.getBlock() instanceof BulkBinBlock bin ? bin.size() : BinSize.MEDIUM;
        this.upgrades = new UpgradeContainer(BinSize.MODULE_SLOTS, UpgradeModules.CLASSIFIER, this::modulesChanged);
        SideConfig config = SideConfig.builder()
                .channel(Channel.ITEM, SlotGroup.of(SlotGroup.INPUT, SLOT_IN), SlotGroup.of(SlotGroup.OUTPUT, SLOT_OUT))
                .defaultPreset(SidePreset.STORAGE)
                .build();
        this.sideConfig = new SideConfigComponent(config, this).withItems(() -> this);
    }

    public BinSize size() {
        return this.size;
    }

    public UpgradeContainer upgrades() {
        return this.upgrades;
    }

    @Override
    public SideConfigComponent sideConfig() {
        return this.sideConfig;
    }

    public ItemStack template() {
        return this.template;
    }

    public boolean locked() {
        return this.locked;
    }

    /** Everything stored, buffers included. */
    public int total() {
        return this.count + this.inBuffer.getCount() + this.outBuffer.getCount();
    }

    /** What the face shows on the client (the total, as last synced). */
    public int shownTotal() {
        return this.shownTotal;
    }

    private int stackSize() {
        return this.template.isEmpty() ? 64 : this.template.getMaxStackSize();
    }

    public int capacity() {
        return capacityWith(new UpgradeModifiers(this.upgrades).capacityMultiplier());
    }

    private int capacityWith(double multiplier) {
        return CapacityMath.capacity(this.size.baseStacks(), this.stackSize(), multiplier);
    }

    /** Capacity if module slot {@code slot} were emptied (a module may only leave while what is stored still fits). */
    public int capacityWithout(int slot) {
        ItemStack saved = this.upgrades.getStack(slot);
        this.upgrades.items().set(slot, ItemStack.EMPTY);
        int capacity = this.capacityWith(new UpgradeModifiers(this.upgrades).capacityMultiplier());
        this.upgrades.items().set(slot, saved);
        return capacity;
    }

    private void modulesChanged() {
        this.contentsChanged();
    }

    /** Whether {@code stack} may go into this bin at all (same item, or the bin is free to take a new one). */
    public boolean accepts(ItemStack stack) {
        if (stack.isEmpty() || StorageComponents.refusedInStorage(stack)) {
            return false;
        }
        if (!this.template.isEmpty()) {
            return Stacks.same(this.template, stack);
        }
        return !this.inBuffer.isEmpty() ? Stacks.same(this.inBuffer, stack) : true;
    }

    public void toggleLock() {
        this.locked = !this.locked;
        this.normalize();
        this.contentsChanged();
    }

    // ============================================================================================
    // Normalisation and sync
    // ============================================================================================

    /** Folds the input buffer into the count and refills the output buffer. Idempotent. */
    private void normalize() {
        if (this.level != null && this.level.isClientSide()) {
            return;
        }
        this.pending = false;
        if (!this.inBuffer.isEmpty()) {
            if (this.template.isEmpty()) {
                this.template = this.inBuffer.copyWithCount(1);
            }
            if (Stacks.same(this.template, this.inBuffer)) {
                this.count += this.inBuffer.getCount();
                this.inBuffer = ItemStack.EMPTY;
            }
        }
        if (!this.outBuffer.isEmpty() && !this.template.isEmpty() && !Stacks.same(this.template, this.outBuffer)) {
            // Cannot happen through the slot rules; keep the items rather than lose them.
            this.dropStack(this.outBuffer);
            this.outBuffer = ItemStack.EMPTY;
        }
        if (!this.template.isEmpty()) {
            int want = this.template.getMaxStackSize() - this.outBuffer.getCount();
            int move = Math.min(want, this.count);
            if (move > 0) {
                this.outBuffer = this.template.copyWithCount(this.outBuffer.getCount() + move);
                this.count -= move;
            }
        }
        if (this.total() == 0 && !BinMath.keepsTemplate(0, this.locked)) {
            this.template = ItemStack.EMPTY;
        }
        if (this.total() != this.shownTotal) {
            this.syncDirty = true;
        }
    }

    private void dropStack(ItemStack stack) {
        Level level = this.level;
        if (level != null && !level.isClientSide()) {
            BlockPos pos = this.worldPosition;
            Containers.dropItemStack(level, pos.getX() + 0.5D, pos.getY() + 1.0D, pos.getZ() + 0.5D, stack);
        }
    }

    @Override
    public void setChanged() {
        this.normalize();
        super.setChanged();
    }

    /** Marks a change made through this class's own methods: normalise, save and send the face. */
    private void contentsChanged() {
        this.setChanged();
        this.syncDirty = true;
    }

    public static void serverTick(Level level, BlockPos pos, BlockState state, BulkBinBlockEntity bin) {
        if (bin.pending) {
            bin.setChanged();
        }
        if (bin.syncCooldown > 0) {
            bin.syncCooldown--;
        } else if (bin.syncDirty) {
            bin.syncDirty = false;
            bin.syncCooldown = SYNC_INTERVAL;
            bin.shownTotal = bin.total();
            bin.sync();
        }
    }

    // ============================================================================================
    // Player use
    // ============================================================================================

    /** Puts what the player holds in (or, with {@code all}, every matching stack they carry). Returns the amount. */
    public int insertFrom(Player player, ItemStack held, boolean all) {
        int moved = 0;
        ItemStack kind = !held.isEmpty() ? held : this.template;
        if (kind.isEmpty() || !this.accepts(kind)) {
            return 0;
        }
        if (!held.isEmpty()) {
            moved += this.absorb(held);
        }
        if (all) {
            var inventory = player.getInventory();
            for (int i = 0; i < inventory.getContainerSize(); i++) {
                ItemStack stack = inventory.getItem(i);
                if (!stack.isEmpty() && stack != held && Stacks.same(stack, kind)) {
                    moved += this.absorb(stack);
                }
            }
        }
        if (moved > 0) {
            player.getInventory().setChanged();
            this.contentsChanged();
        }
        return moved;
    }

    /** Puts as much of {@code stack} in as fits (shrinking it); for quick-stack. Returns the amount. */
    public int insert(ItemStack stack) {
        int moved = this.absorb(stack);
        if (moved > 0) {
            this.contentsChanged();
        }
        return moved;
    }

    /** Takes up to {@code amount} out without handing it to anyone (a Bin Linker filed it elsewhere). */
    public int take(int amount) {
        this.normalize();
        int fromCount = BinMath.take(this.count, amount);
        this.count -= fromCount;
        int fromOut = BinMath.take(this.outBuffer.getCount(), amount - fromCount);
        this.outBuffer.shrink(fromOut);
        if (fromCount + fromOut > 0) {
            this.contentsChanged();
        }
        return fromCount + fromOut;
    }

    private int absorb(ItemStack stack) {
        if (!this.accepts(stack)) {
            return 0;
        }
        int n = BinMath.accept(this.total(), this.capacity(), stack.getCount());
        if (n <= 0) {
            return 0;
        }
        if (this.template.isEmpty()) {
            this.template = stack.copyWithCount(1);
        }
        this.count += n;
        stack.shrink(n);
        return n;
    }

    /** Takes one item, or a stack, out for the player. Returns what was taken (already handed over). */
    public int extractTo(Player player, boolean one) {
        this.normalize();
        if (this.template.isEmpty() || this.total() == 0) {
            return 0;
        }
        int want = one ? 1 : this.template.getMaxStackSize();
        int fromOut = Math.min(want, this.outBuffer.getCount());
        this.outBuffer.shrink(fromOut);
        int fromCount = BinMath.take(this.count, want - fromOut);
        this.count -= fromCount;
        int taken = fromOut + fromCount;
        if (taken <= 0) {
            return 0;
        }
        ItemStack out = this.template.copyWithCount(taken);
        if (!player.getInventory().add(out) && !out.isEmpty()) {
            net.minecraft.world.Containers.dropItemStack(player.level(), player.getX(), player.getY(), player.getZ(), out);
        }
        this.contentsChanged();
        return taken;
    }

    // ============================================================================================
    // Container (automation)
    // ============================================================================================

    @Override
    public int getContainerSize() {
        return 2;
    }

    @Override
    public boolean isEmpty() {
        return this.total() == 0;
    }

    @Override
    public ItemStack getItem(int slot) {
        return slot == SLOT_IN ? this.inBuffer : slot == SLOT_OUT ? this.outBuffer : ItemStack.EMPTY;
    }

    @Override
    public void setItem(int slot, ItemStack stack) {
        if (slot == SLOT_IN) {
            this.inBuffer = stack;
            if (this.template.isEmpty() && !stack.isEmpty()) {
                this.template = stack.copyWithCount(1);
            }
        } else if (slot == SLOT_OUT) {
            this.outBuffer = stack;
        } else {
            return;
        }
        this.pending = true;
        if (this.level != null) {
            net.minecraft.world.level.block.entity.BlockEntity.setChanged(this.level, this.worldPosition,
                    this.getBlockState());
        }
    }

    @Override
    public ItemStack removeItem(int slot, int amount) {
        ItemStack source = this.getItem(slot);
        if (source.isEmpty() || amount <= 0) {
            return ItemStack.EMPTY;
        }
        ItemStack out = source.split(amount);
        this.pending = true;
        if (this.level != null) {
            net.minecraft.world.level.block.entity.BlockEntity.setChanged(this.level, this.worldPosition,
                    this.getBlockState());
        }
        return out;
    }

    @Override
    public ItemStack removeItemNoUpdate(int slot) {
        ItemStack out = this.getItem(slot);
        if (slot == SLOT_IN) {
            this.inBuffer = ItemStack.EMPTY;
        } else if (slot == SLOT_OUT) {
            this.outBuffer = ItemStack.EMPTY;
        }
        this.pending = true;
        return out;
    }

    /** Room left for the input slot: what it holds plus the free capacity (1 to 99). */
    @Override
    public int getMaxStackSize() {
        int room = this.inBuffer.getCount() + Math.max(0, this.capacity() - this.total());
        return Math.max(1, Math.min(99, room));
    }

    @Override
    public boolean canPlaceItem(int slot, ItemStack stack) {
        return slot == SLOT_IN && this.accepts(stack) && this.total() < this.capacity();
    }

    @Override
    public boolean stillValid(Player player) {
        return Container.stillValidBlockEntity(this, player);
    }

    @Override
    public void clearContent() {
        this.inBuffer = ItemStack.EMPTY;
        this.outBuffer = ItemStack.EMPTY;
        this.count = 0;
        this.contentsChanged();
    }

    @Override
    public int[] getSlotsForFace(Direction side) {
        return this.sideConfig.itemSlotsForFace(side);
    }

    @Override
    public boolean canPlaceItemThroughFace(int slot, ItemStack stack, @Nullable Direction side) {
        return this.canPlaceItem(slot, stack) && (side == null || this.sideConfig.canInsertItem(slot, side));
    }

    @Override
    public boolean canTakeItemThroughFace(int slot, ItemStack stack, Direction side) {
        return slot == SLOT_OUT && this.sideConfig.canExtractItem(slot, side);
    }

    // ============================================================================================
    // Contents kept on the item
    // ============================================================================================

    public BinContents contents() {
        this.normalize();
        List<CrateContents.Entry> modules = new ArrayList<>();
        for (int i = 0; i < this.upgrades.slots(); i++) {
            ItemStack module = this.upgrades.getStack(i);
            if (!module.isEmpty()) {
                modules.add(new CrateContents.Entry(i, module.copy()));
            }
        }
        return new BinContents(this.template.isEmpty() ? Optional.empty() : Optional.of(this.template.copy()),
                this.total(), this.locked, modules);
    }

    public void applyContents(@Nullable BinContents contents) {
        this.inBuffer = ItemStack.EMPTY;
        this.outBuffer = ItemStack.EMPTY;
        for (int i = 0; i < this.upgrades.slots(); i++) {
            this.upgrades.items().set(i, ItemStack.EMPTY);
        }
        if (contents == null) {
            this.template = ItemStack.EMPTY;
            this.count = 0;
            this.locked = false;
        } else {
            this.template = contents.template().orElse(ItemStack.EMPTY);
            this.count = this.template.isEmpty() ? 0 : contents.count();
            this.locked = contents.locked();
            for (CrateContents.Entry module : contents.modules()) {
                if (module.slot() >= 0 && module.slot() < this.upgrades.slots()) {
                    this.upgrades.items().set(module.slot(), module.stack().copy());
                }
            }
        }
        this.contentsChanged();
    }

    @Override
    public ItemStack toItem() {
        ItemStack stack = new ItemStack(this.getBlockState().getBlock());
        StorageComponents.setBin(stack, this.contents());
        return stack;
    }

    @Override
    public boolean hasContents() {
        return !this.contents().isEmpty();
    }

    @Override
    public void readItem(ItemStack stack) {
        this.applyContents(StorageComponents.bin(stack));
    }

    //? if >=1.20.5 {
    @Override
    protected void collectImplicitComponents(DataComponentMap.Builder components) {
        super.collectImplicitComponents(components);
        BinContents contents = this.contents();
        if (!contents.isEmpty()) {
            components.set(za.co.neroland.nerostorage.registry.ModDataComponents.BIN_CONTENTS.get(), contents);
        }
    }
    //?}

    //? if >=1.21.5 {
    @Override
    protected void applyImplicitComponents(DataComponentGetter components) {
        super.applyImplicitComponents(components);
        this.applyContents(components.get(za.co.neroland.nerostorage.registry.ModDataComponents.BIN_CONTENTS.get()));
    }
    //?} else if >=1.20.5 {
    /*@Override
    protected void applyImplicitComponents(net.minecraft.world.level.block.entity.BlockEntity.DataComponentInput components) {
        super.applyImplicitComponents(components);
        this.applyContents(components.get(za.co.neroland.nerostorage.registry.ModDataComponents.BIN_CONTENTS.get()));
    }
    *///?}

    // ============================================================================================
    // Persistence and client sync
    // ============================================================================================

    @Override
    protected void writeData(ValueOutput output) {
        if (!this.template.isEmpty()) {
            output.store(TEMPLATE_KEY, ItemStack.CODEC, this.template);
        }
        output.store(COUNT_KEY, Codec.INT, this.count);
        output.putBoolean(LOCKED_KEY, this.locked);
        List<CrateContents.Entry> buffers = new ArrayList<>();
        if (!this.inBuffer.isEmpty()) {
            buffers.add(new CrateContents.Entry(SLOT_IN, this.inBuffer));
        }
        if (!this.outBuffer.isEmpty()) {
            buffers.add(new CrateContents.Entry(SLOT_OUT, this.outBuffer));
        }
        if (!buffers.isEmpty()) {
            output.store(BUFFERS_KEY, ENTRIES, buffers);
        }
        this.upgrades.save(output);
        this.sideConfig.save(output);
    }

    @Override
    protected void readData(ValueInput input) {
        this.template = input.read(TEMPLATE_KEY, ItemStack.CODEC).orElse(ItemStack.EMPTY);
        this.count = Math.max(0, input.read(COUNT_KEY, Codec.INT).orElse(0));
        this.locked = input.getBooleanOr(LOCKED_KEY, false);
        this.inBuffer = ItemStack.EMPTY;
        this.outBuffer = ItemStack.EMPTY;
        for (CrateContents.Entry entry : input.read(BUFFERS_KEY, ENTRIES).orElse(List.of())) {
            if (entry.slot() == SLOT_IN) {
                this.inBuffer = entry.stack();
            } else if (entry.slot() == SLOT_OUT) {
                this.outBuffer = entry.stack();
            }
        }
        this.upgrades.load(input);
        this.sideConfig.load(input);
        // The client reads only the update tag's total.
        this.shownTotal = input.read(SHOWN_KEY, Codec.INT).orElse(this.total());
    }

    @Override
    //? if >=26.4 {
    public CompoundTag getUpdateTag(net.minecraft.core.HolderGetter.Provider registries) {
    //?} else if >=1.20.5 {
    /*public CompoundTag getUpdateTag(net.minecraft.core.HolderLookup.Provider registries) {
    *///?} else {
    /*public CompoundTag getUpdateTag() {
    *///?}
        CompoundTag tag = new CompoundTag();
        //? if >=1.20.5 {
        var ops = registries.createSerializationContext(NbtOps.INSTANCE);
        //?} else {
        /*var ops = NbtOps.INSTANCE;
        *///?}
        if (!this.template.isEmpty()) {
            ItemStack.CODEC.encodeStart(ops, this.template).result().ifPresent(t -> tag.put(TEMPLATE_KEY, t));
        }
        tag.putInt(SHOWN_KEY, this.total());
        tag.putBoolean(LOCKED_KEY, this.locked);
        return tag;
    }

    @Override
    public Packet<ClientGamePacketListener> getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }
}
