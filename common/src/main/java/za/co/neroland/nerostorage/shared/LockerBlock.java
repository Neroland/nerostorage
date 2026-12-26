package za.co.neroland.nerostorage.shared;

import com.mojang.serialization.MapCodec;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
//? if >=1.21.2 {
import net.minecraft.world.level.ScheduledTickAccess;
//?} else {
/*import net.minecraft.world.level.LevelAccessor;
*///?}
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.level.block.state.properties.EnumProperty;

import org.jetbrains.annotations.Nullable;

import za.co.neroland.nerolandcore.registry.BlockCodecs;

import za.co.neroland.nerostorage.block.StorageBlock;
import za.co.neroland.nerostorage.menu.MenuOpener;

/**
 * A locker, two blocks tall: every player who opens it sees their own compartment. The lower half has the block
 * entity; either half opens it, and breaking either removes both and drops one plain locker. What players keep in a
 * broken locker waits for them in the next locker they open.
 */
public final class LockerBlock extends StorageBlock {

    public static final EnumProperty<DoubleBlockHalf> HALF = BlockStateProperties.DOUBLE_BLOCK_HALF;

    private final MapCodec<LockerBlock> codec = BlockCodecs.simple(LockerBlock::new);

    public LockerBlock(Properties properties) {
        super(properties);
        this.registerDefaultState(this.defaultBlockState().setValue(HALF, DoubleBlockHalf.LOWER));
    }

    // No @Override: 26.3 removed Block.codec().
    protected MapCodec<? extends BaseEntityBlock> codec() {
        return this.codec;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        super.createBlockStateDefinition(builder);
        builder.add(HALF);
    }

    private static boolean lower(BlockState state) {
        return state.getValue(HALF) == DoubleBlockHalf.LOWER;
    }

    @Nullable
    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return lower(state) ? new LockerBlockEntity(pos, state) : null;
    }

    @Nullable
    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        BlockPos above = context.getClickedPos().above();
        Level level = context.getLevel();
        if (level.isOutsideBuildHeight(above) || !level.getWorldBorder().isWithinBounds(above)
                || !level.getBlockState(above).canBeReplaced(context)) {
            return null;
        }
        return super.getStateForPlacement(context);
    }

    @Override
    public void setPlacedBy(Level level, BlockPos pos, BlockState state, @Nullable LivingEntity placer,
            ItemStack stack) {
        super.setPlacedBy(level, pos, state, placer, stack);
        if (!level.isClientSide() && level.getBlockEntity(pos) instanceof LockerBlockEntity locker) {
            locker.reset();
        }
        level.setBlock(pos.above(), state.setValue(HALF, DoubleBlockHalf.UPPER), Block.UPDATE_ALL);
    }

    /** A half whose other half is gone becomes air. */
    //? if >=1.21.2 {
    @Override
    protected BlockState updateShape(BlockState state, LevelReader level, ScheduledTickAccess ticks, BlockPos pos,
            Direction direction, BlockPos neighbourPos, BlockState neighbourState, RandomSource random) {
    //?} else {
    /*@Override
    public BlockState updateShape(BlockState state, Direction direction, BlockState neighbourState,
            LevelAccessor level, BlockPos pos, BlockPos neighbourPos) {
    *///?}
        if (direction == (lower(state) ? Direction.UP : Direction.DOWN)
                && !(neighbourState.is(this) && neighbourState.getValue(HALF) != state.getValue(HALF))) {
            return Blocks.AIR.defaultBlockState();
        }
        //? if >=1.21.2 {
        return super.updateShape(state, level, ticks, pos, direction, neighbourPos, neighbourState, random);
        //?} else {
        /*return super.updateShape(state, direction, neighbourState, level, pos, neighbourPos);
        *///?}
    }

    @Override
    //? if >=1.20.3 {
    public BlockState playerWillDestroy(Level level, BlockPos pos, BlockState state, Player player) {
    //?} else {
    /*public void playerWillDestroy(Level level, BlockPos pos, BlockState state, Player player) {
    *///?}
        // The upper half has no block entity: tell the lower one that a creative player took the locker away.
        if (!lower(state) && player.isCreative()
                && level.getBlockEntity(pos.below()) instanceof LockerBlockEntity locker) {
            locker.markCreativeBreak();
        }
        //? if >=1.20.3 {
        return super.playerWillDestroy(level, pos, state, player);
        //?} else {
        /*super.playerWillDestroy(level, pos, state, player);
        *///?}
    }

    @Override
    protected Use useEmpty(BlockState state, Level level, BlockPos pos, Player player) {
        BlockPos base = lower(state) ? pos : pos.below();
        if (player instanceof ServerPlayer server && mayUse(player, level, base)
                && level.getBlockEntity(base) instanceof LockerBlockEntity locker) {
            if (locker.isGallery()) {
                actionBar(player, Component.translatable("nerostorage.shared.gallery"));
                return Use.SUCCESS;
            }
            SharedRecords.Opened opened = locker.open(server);
            if (opened == null) {
                actionBar(player, Component.translatable("nerostorage.locker.too_many"));
                return Use.SUCCESS;
            }
            if (MenuOpener.open(server, SharedMenu.locker(opened.view())).isEmpty()) {
                SharedRecords.closeLocker(opened.view());
            }
            if (opened.waiting() > 0) {
                actionBar(player, Component.translatable("nerostorage.locker.waiting", opened.moved(),
                        opened.waiting()));
            } else if (opened.moved() > 0) {
                actionBar(player, Component.translatable("nerostorage.locker.moved", opened.moved()));
            }
        }
        return Use.SUCCESS;
    }
}
