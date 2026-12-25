package za.co.neroland.nerostorage.block;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
//? if >=1.21.2 {
import net.minecraft.world.level.block.state.properties.EnumProperty;
//?} else {
/*import net.minecraft.world.level.block.state.properties.DirectionProperty;
*///?}
import net.minecraft.world.phys.BlockHitResult;

import za.co.neroland.nerolandcore.protection.ClaimChecks;
import za.co.neroland.nerolandcore.sideconfig.ConfiguratorTool;

import za.co.neroland.nerostorage.blockentity.StorageBlockEntity;
import za.co.neroland.nerostorage.item.CrateUpgradeItem;
import za.co.neroland.nerostorage.linker.LinkerGroups;

/**
 * The shared behaviour of NeroStorage's blocks: horizontal facing (the front faces the placer), keeping the contents
 * when broken (see {@link StorageBlockEntity}), and the per-line interaction plumbing, mapped from a loader-neutral
 * {@link Use}. A Configurator or crate upgrade kit in hand always goes to the item.
 */
public abstract class StorageBlock extends BaseEntityBlock {

    //? if >=1.21.2 {
    public static final EnumProperty<Direction> FACING = BlockStateProperties.HORIZONTAL_FACING;
    //?} else {
    /*public static final DirectionProperty FACING = BlockStateProperties.HORIZONTAL_FACING;
    *///?}

    /** A loader-neutral interaction result. */
    protected enum Use { PASS, SUCCESS }

    @SuppressWarnings("this-escape")
    protected StorageBlock(Properties properties) {
        super(properties);
        this.registerDefaultState(this.stateDefinition.any().setValue(FACING, Direction.NORTH));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        return this.defaultBlockState().setValue(FACING, context.getHorizontalDirection().getOpposite());
    }

    @Override
    protected BlockState rotate(BlockState state, Rotation rotation) {
        return state.setValue(FACING, rotation.rotate(state.getValue(FACING)));
    }

    @Override
    protected BlockState mirror(BlockState state, Mirror mirror) {
        return state.rotate(mirror.getRotation(state.getValue(FACING)));
    }

    @Override
    protected RenderShape getRenderShape(BlockState state) {
        return RenderShape.MODEL;
    }

    // ============================================================================================
    // Interaction
    // ============================================================================================

    /** Use with an item in hand (not a Configurator or kit). PASS falls through to {@link #useEmpty}. */
    protected Use useWith(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player) {
        return Use.PASS;
    }

    /** Use with an empty hand (or an item {@link #useWith} passed on). */
    protected abstract Use useEmpty(BlockState state, Level level, BlockPos pos, Player player);

    /** Left click on the block (server and client). */
    protected void clicked(BlockState state, Level level, BlockPos pos, Player player) {
    }

    private static boolean goesToItem(ItemStack stack) {
        return stack.getItem() instanceof ConfiguratorTool || stack.getItem() instanceof CrateUpgradeItem;
    }

    //? if >=1.20.5 {
    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player,
            BlockHitResult hit) {
    //?} else {
    /*private InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player,
            BlockHitResult hit) {
    *///?}
        return this.useEmpty(state, level, pos, player) == Use.SUCCESS ? InteractionResult.SUCCESS
                : InteractionResult.PASS;
    }

    //? if >=1.21.2 {
    @Override
    protected InteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos,
            Player player, InteractionHand hand, BlockHitResult hit) {
        if (goesToItem(stack)) {
            return InteractionResult.PASS;
        }
        return this.useWith(stack, state, level, pos, player) == Use.SUCCESS ? InteractionResult.SUCCESS
                : InteractionResult.TRY_WITH_EMPTY_HAND;
    }
    //?} else if >=1.20.5 {
    /*@Override
    protected net.minecraft.world.ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level,
            BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
        if (goesToItem(stack)) {
            return net.minecraft.world.ItemInteractionResult.SKIP_DEFAULT_BLOCK_INTERACTION;
        }
        return this.useWith(stack, state, level, pos, player) == Use.SUCCESS
                ? net.minecraft.world.ItemInteractionResult.SUCCESS
                : net.minecraft.world.ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
    }
    *///?} else {
    /*@Override
    public InteractionResult use(BlockState state, Level level, BlockPos pos, Player player,
            InteractionHand hand, BlockHitResult hit) {
        ItemStack stack = player.getItemInHand(hand);
        if (goesToItem(stack)) {
            return InteractionResult.PASS;
        }
        if (!stack.isEmpty() && this.useWith(stack, state, level, pos, player) == Use.SUCCESS) {
            return InteractionResult.sidedSuccess(level.isClientSide());
        }
        return hand == InteractionHand.MAIN_HAND ? this.useWithoutItem(state, level, pos, player, hit)
                : InteractionResult.PASS;
    }
    *///?}

    @Override
    public void setPlacedBy(Level level, BlockPos pos, BlockState state,
            net.minecraft.world.entity.LivingEntity by, ItemStack stack) {
        super.setPlacedBy(level, pos, state, by, stack);
        //? if <1.20.5 {
        /*if (!level.isClientSide() && level.getBlockEntity(pos) instanceof StorageBlockEntity storage) {
            storage.readItem(stack);
        }
        *///?}
        if (by instanceof ServerPlayer player && level instanceof net.minecraft.server.level.ServerLevel server) {
            LinkerGroups.placed(player, server, pos);
        }
    }

    //? if >=1.20.5 {
    @Override
    protected void attack(BlockState state, Level level, BlockPos pos, Player player) {
    //?} else {
    /*@Override
    public void attack(BlockState state, Level level, BlockPos pos, Player player) {
    *///?}
        this.clicked(state, level, pos, player);
        super.attack(state, level, pos, player);
    }

    // ============================================================================================
    // Breaking keeps the contents
    // ============================================================================================

    @Override
    //? if >=1.20.3 {
    public BlockState playerWillDestroy(Level level, BlockPos pos, BlockState state, Player player) {
    //?} else {
    /*public void playerWillDestroy(Level level, BlockPos pos, BlockState state, Player player) {
    *///?}
        if (player.isCreative() && level.getBlockEntity(pos) instanceof StorageBlockEntity storage) {
            storage.markCreativeBreak();
        }
        //? if >=1.20.3 {
        return super.playerWillDestroy(level, pos, state, player);
        //?} else {
        /*super.playerWillDestroy(level, pos, state, player);
        *///?}
    }

    //? if <1.21.5 {
    /*@Override
    protected void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean moved) {
        if (!state.is(newState.getBlock()) && level.getBlockEntity(pos) instanceof StorageBlockEntity storage) {
            storage.beforeRemoved();
        }
        super.onRemove(state, level, pos, newState, moved);
    }
    *///?}

    /**
     * Whether a player may use this block under Core's claim checks (any protection mod Core bridges). Client side
     * always answers yes; the server decides.
     */
    public static boolean mayUse(Player player, Level level, BlockPos pos) {
        if (player instanceof ServerPlayer server && level instanceof net.minecraft.server.level.ServerLevel serverLevel) {
            return ClaimChecks.mayInteract(server, serverLevel, pos);
        }
        return true;
    }

    /** An action-bar line to a server player (no-op on the client). */
    public static void actionBar(Player player, Component message) {
        if (player instanceof ServerPlayer server) {
            //? if >=1.21.6 {
            server.sendSystemMessage(message, true);
            //?} else {
            /*server.displayClientMessage(message, true);
            *///?}
        }
    }
}
