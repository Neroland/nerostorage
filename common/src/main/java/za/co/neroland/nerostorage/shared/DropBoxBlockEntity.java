package za.co.neroland.nerostorage.shared;

import java.util.List;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;

import org.jetbrains.annotations.Nullable;

import za.co.neroland.nerostorage.content.SharedSetup;
import za.co.neroland.nerostorage.registry.ModBlockEntities;
import za.co.neroland.nerostorage.storage.SharedRules;

/**
 * A Drop Box: anyone and any hopper puts items in, only the owner and the players they let in take them out. The
 * owner may let a hopper below empty it (off at first).
 */
public final class DropBoxBlockEntity extends SharedBlockEntity {

    private boolean hopperOut;

    public DropBoxBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.DROP_BOX.get(), pos, state);
    }

    public boolean hopperOut() {
        return this.hopperOut;
    }

    public void setHopperOut(boolean on) {
        this.hopperOut = on;
        this.setChanged();
    }

    @Override
    public boolean canTakeItemThroughFace(int slot, ItemStack stack, Direction side) {
        return this.hopperOut && side == Direction.DOWN && !this.locks().isLocked(slot);
    }

    @Nullable
    @Override
    protected SharedSetup setup() {
        return this.hopperOut ? new SharedSetup(List.of(), SharedRules.DEFAULT_WAIT, true) : null;
    }

    @Override
    protected void applySetup(@Nullable SharedSetup setup) {
        this.hopperOut = setup != null && setup.hopperOut();
    }
}
