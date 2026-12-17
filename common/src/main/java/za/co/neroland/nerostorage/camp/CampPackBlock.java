package za.co.neroland.nerostorage.camp;

import com.mojang.serialization.MapCodec;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.Nullable;

import za.co.neroland.nerolandcore.registry.BlockCodecs;
import za.co.neroland.nerostorage.block.StorageBlock;

/**
 * A pitched camp's pack, standing on the ground. Use it to open the pack; sneak and use it with an empty hand to pack
 * the camp up (the very same pack comes back, the bedroll rolls away). Only the player who pitched it and operators
 * may do either while the camp's lock lasts. It cannot be broken, and hoppers do not reach it.
 */
public class CampPackBlock extends StorageBlock {

    private static final VoxelShape SHAPE = Block.box(3.0D, 0.0D, 3.0D, 13.0D, 12.0D, 13.0D);

    private final MapCodec<CampPackBlock> codec;

    public CampPackBlock(Properties properties) {
        super(properties);
        this.codec = BlockCodecs.simple(CampPackBlock::new);
    }

    // No @Override: 26.3 removed Block.codec().
    protected MapCodec<? extends BaseEntityBlock> codec() {
        return this.codec;
    }

    @Nullable
    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new CampPackBlockEntity(pos, state);
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPE;
    }

    @Override
    protected Use useEmpty(BlockState state, Level level, BlockPos pos, Player player) {
        if (player instanceof ServerPlayer server && level.getBlockEntity(pos) instanceof CampPackBlockEntity camp) {
            if (player.isShiftKeyDown()) {
                Camps.packUp(server, camp);
            } else {
                Camps.open(server, camp);
            }
        }
        return Use.SUCCESS;
    }

    //? if <1.21.5 {
    /*@Override
    protected void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean moved) {
        if (!state.is(newState.getBlock()) && level.getBlockEntity(pos) instanceof CampPackBlockEntity camp) {
            camp.beforeRemoved();
        }
        super.onRemove(state, level, pos, newState, moved);
    }
    *///?}

    /** A camp removed any other way than packing up still loses its bedroll and its lock row. */
    @Override
    //? if >=1.20.3 {
    public BlockState playerWillDestroy(Level level, BlockPos pos, BlockState state, Player player) {
    //?} else {
    /*public void playerWillDestroy(Level level, BlockPos pos, BlockState state, Player player) {
    *///?}
        if (level instanceof ServerLevel server && level.getBlockEntity(pos) instanceof CampPackBlockEntity camp) {
            Camps.removeBedroll(server, pos, state.getValue(FACING).getOpposite());
            Camps.forget(server, camp.camp());
        }
        //? if >=1.20.3 {
        return super.playerWillDestroy(level, pos, state, player);
        //?} else {
        /*super.playerWillDestroy(level, pos, state, player);
        *///?}
    }
}
