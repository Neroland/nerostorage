package za.co.neroland.nerostorage.shared;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Container;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;

import com.mojang.serialization.Codec;

import org.jetbrains.annotations.Nullable;

import za.co.neroland.nerolandcore.sideconfig.SideConfigComponent;

import za.co.neroland.nerostorage.blockentity.StorageBlockEntity;
import za.co.neroland.nerostorage.registry.ModBlockEntities;

/**
 * A locker's lower half. It holds no items itself: only an opaque id, under which {@link SharedStore} keeps each
 * player's compartment. To automation and to every other mod it is a container without slots.
 */
public final class LockerBlockEntity extends StorageBlockEntity {

    private static final int[] NONE = new int[0];
    private static final String ID_KEY = "shared_id";

    private long lockerId;

    public LockerBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.LOCKER.get(), pos, state);
    }

    /** A freshly placed locker is always a new one, whatever its item carried. */
    void reset() {
        this.lockerId = 0L;
        this.setChanged();
    }

    /** Opens the player's compartment; null when they already use too many lockers. */
    @Nullable
    SharedRecords.Opened open(ServerPlayer player) {
        if (this.lockerId == 0L) {
            this.lockerId = SharedRecords.newLocker(player.level().getServer());
            this.setChanged();
        }
        return SharedRecords.openLocker(player, this.lockerId, viewer -> Container.stillValidBlockEntity(this, viewer));
    }

    @Override
    public boolean isPrivate() {
        return true;
    }

    @Nullable
    @Override
    public SideConfigComponent sideConfig() {
        return null;
    }

    @Override
    public void beforeRemoved() {
        super.beforeRemoved();
        MinecraftServer server = this.level == null ? null : this.level.getServer();
        if (server != null && this.lockerId != 0L) {
            SharedRecords.removeLocker(server, this.lockerId);
            this.lockerId = 0L;
        }
    }

    @Override
    public ItemStack toItem() {
        return new ItemStack(this.getBlockState().getBlock());
    }

    @Override
    public boolean hasContents() {
        return false;
    }

    @Override
    public void readItem(ItemStack stack) {
    }

    @Override
    protected void writeData(ValueOutput output) {
        if (this.lockerId != 0L) {
            output.store(ID_KEY, Codec.LONG, this.lockerId);
        }
    }

    @Override
    protected void readData(ValueInput input) {
        this.lockerId = input.read(ID_KEY, Codec.LONG).orElse(0L);
    }

    @Override
    public int getContainerSize() {
        return 0;
    }

    @Override
    public boolean isEmpty() {
        return true;
    }

    @Override
    public ItemStack getItem(int slot) {
        return ItemStack.EMPTY;
    }

    @Override
    public ItemStack removeItem(int slot, int amount) {
        return ItemStack.EMPTY;
    }

    @Override
    public ItemStack removeItemNoUpdate(int slot) {
        return ItemStack.EMPTY;
    }

    @Override
    public void setItem(int slot, ItemStack stack) {
    }

    @Override
    public boolean canPlaceItem(int slot, ItemStack stack) {
        return false;
    }

    @Override
    public boolean stillValid(Player player) {
        return Container.stillValidBlockEntity(this, player);
    }

    @Override
    public void clearContent() {
    }

    @Override
    public int[] getSlotsForFace(Direction side) {
        return NONE;
    }

    @Override
    public boolean canPlaceItemThroughFace(int slot, ItemStack stack, @Nullable Direction side) {
        return false;
    }

    @Override
    public boolean canTakeItemThroughFace(int slot, ItemStack stack, Direction side) {
        return false;
    }
}
