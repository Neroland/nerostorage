package za.co.neroland.nerostorage.camp;

import java.util.Optional;

import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
//? if >=26.3 {
import net.minecraft.world.attribute.BedRule;
import net.minecraft.world.attribute.EnvironmentAttribute;
import net.minecraft.world.attribute.EnvironmentAttributes;
import net.minecraft.world.level.block.AbstractBedBlock;
//?} else {
/*import net.minecraft.world.item.DyeColor;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.properties.BedPart;
import net.minecraft.world.phys.BlockHitResult;
*///?}

/**
 * A camp's bedroll: sleep on it to pass the night where beds work, but it never sets your spawn point (and never
 * explodes: where a bed would, it only says that you cannot sleep here). It drops nothing; picking the camp's pack up
 * rolls it away.
 */
//? if >=26.3 {
public class BedrollBlock extends AbstractBedBlock {
//?} else {
/*public class BedrollBlock extends net.minecraft.world.level.block.BedBlock {
*///?}

    private static final VoxelShape SHAPE = Block.box(0.0D, 0.0D, 0.0D, 16.0D, 3.0D, 16.0D);

    public BedrollBlock(Properties properties) {
        //? if >=26.3 {
        super(properties);
        //?} else {
        /*super(DyeColor.BROWN, properties);
        *///?}
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPE;
    }

    //? if >=26.3 {
    @Override
    protected EnvironmentAttribute<BedRule> getBedEnvironmentAttribute() {
        return EnvironmentAttributes.BED_RULE;
    }

    /** The place's bed rule, but a bedroll never sets a spawn point and is never destroyed by using it. */
    @Override
    public BedRule getBedRule(Level level, BlockPos pos) {
        BedRule rule = super.getBedRule(level, pos);
        Optional<Component> message = rule.errorMessage().isPresent() ? rule.errorMessage()
                : Optional.of(Component.translatable("block.nerostorage.bedroll.no_sleep"));
        return new BedRule(rule.destroyOnUse() ? BedRule.Rule.NEVER : rule.canSleep(), BedRule.Rule.NEVER, false,
                false, message);
    }

    @Override
    protected InteractionResult destroyOnUse(BlockState state, Level level, BlockPos pos, Player player) {
        return InteractionResult.SUCCESS_SERVER;
    }

    @Override
    protected void destroyOnLeave(Level level, BlockPos pos) {
    }
    //?} else {
    /*@Override
    protected RenderShape getRenderShape(BlockState state) {
        return RenderShape.MODEL;
    }

    private InteractionResult sleep(BlockState state, Level level, BlockPos pos, Player player) {
        if (level.isClientSide()) {
            return InteractionResult.SUCCESS;
        }
        if (state.getValue(PART) != BedPart.HEAD) {
            pos = pos.relative(state.getValue(FACING));
            state = level.getBlockState(pos);
            if (!state.is(this)) {
                return InteractionResult.CONSUME;
            }
        }
        if (state.getValue(OCCUPIED)) {
            za.co.neroland.nerostorage.block.StorageBlock.actionBar(player,
                    Component.translatable("block.minecraft.bed.occupied"));
            return InteractionResult.SUCCESS;
        }
        if (!canSleepHere(level, pos)) {
            za.co.neroland.nerostorage.block.StorageBlock.actionBar(player,
                    Component.translatable("block.nerostorage.bedroll.no_sleep"));
            return InteractionResult.SUCCESS;
        }
        // Sleeping without vanilla's bed path, which would set the spawn point.
        player.startSleeping(pos);
        if (level instanceof net.minecraft.server.level.ServerLevel server) {
            server.updateSleepingPlayerList();
        }
        return InteractionResult.SUCCESS;
    }
    *///?}

    //? if <26.2 {
    /*@Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return null;
    }
    *///?}

    //? if >=1.21.11 <26.3 {
    /*private static boolean canSleepHere(Level level, BlockPos pos) {
        return level.environmentAttributes().getValue(net.minecraft.world.attribute.EnvironmentAttributes.BED_RULE,
                pos).canSleep(level);
    }
    *///?}

    //? if >=1.21.5 <1.21.11 {
    /*private static boolean canSleepHere(Level level, BlockPos pos) {
        return level.dimensionType().bedWorks() && !level.isBrightOutside();
    }
    *///?}

    //? if <1.21.5 {
    /*private static boolean canSleepHere(Level level, BlockPos pos) {
        return level.dimensionType().bedWorks() && !level.isDay();
    }
    *///?}

    //? if >=1.20.5 <26.3 {
    /*@Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player,
            BlockHitResult hit) {
        return this.sleep(state, level, pos, player);
    }
    *///?}

    //? if <1.20.5 {
    /*@Override
    public InteractionResult use(BlockState state, Level level, BlockPos pos, Player player,
            net.minecraft.world.InteractionHand hand, BlockHitResult hit) {
        return this.sleep(state, level, pos, player);
    }
    *///?}
}
