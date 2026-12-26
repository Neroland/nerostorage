package za.co.neroland.nerostorage.linker;

import com.mojang.serialization.MapCodec;

import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;

import org.jetbrains.annotations.Nullable;

import za.co.neroland.nerolandcore.registry.BlockCodecs;
import za.co.neroland.nerolandcore.upgrade.UpgradeModules;

import za.co.neroland.nerostorage.block.StorageBlock;
import za.co.neroland.nerostorage.content.StorageComponents;
import za.co.neroland.nerostorage.item.StorageBlockItem;
import za.co.neroland.nerostorage.menu.MenuOpener;
import za.co.neroland.nerostorage.registry.ModBlockEntities;

/**
 * The Bin Linker. Use it with an item to file that stack in the joined containers; use it with an empty hand, a
 * module, a tool or another storage block to open its screen. Its light is on while it files.
 */
public class BinLinkerBlock extends StorageBlock {

    /** Whether the linker is working: switched on, with a group of its own. */
    public static final BooleanProperty LIT = BooleanProperty.create("lit");

    private final MapCodec<BinLinkerBlock> codec;

    @SuppressWarnings("this-escape")
    public BinLinkerBlock(Properties properties) {
        super(properties);
        this.codec = BlockCodecs.simple(BinLinkerBlock::new);
        this.registerDefaultState(this.defaultBlockState().setValue(LIT, false));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        super.createBlockStateDefinition(builder);
        builder.add(LIT);
    }

    // No @Override: 26.3 removed Block.codec().
    protected MapCodec<? extends BaseEntityBlock> codec() {
        return this.codec;
    }

    @Nullable
    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new BinLinkerBlockEntity(pos, state);
    }

    @Nullable
    @Override
    @SuppressWarnings("unchecked")
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state,
            BlockEntityType<T> type) {
        if (level.isClientSide() || type != ModBlockEntities.BIN_LINKER.get()) {
            return null;
        }
        return (BlockEntityTicker<T>) (BlockEntityTicker<BinLinkerBlockEntity>) BinLinkerBlockEntity::serverTick;
    }

    /** What a hand files here; anything else opens the screen. */
    private static boolean files(ItemStack stack) {
        return stack.isStackable() && !(stack.getItem() instanceof StorageBlockItem)
                && UpgradeModules.typeOf(stack) == null && !StorageComponents.refusedInStorage(stack);
    }

    @Override
    protected Use useWith(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player) {
        if (!files(stack) || !(level.getBlockEntity(pos) instanceof BinLinkerBlockEntity linker)) {
            return Use.PASS;
        }
        if (player instanceof ServerPlayer && mayUse(player, level, pos)) {
            int moved = linker.fileHeld(stack, null);
            if (moved > 0) {
                level.playSound(null, pos, SoundEvents.BUNDLE_INSERT, SoundSource.BLOCKS, 0.6F, 1.1F);
                actionBar(player, Component.translatable("block.nerostorage.bin_linker.filed", moved));
            } else {
                actionBar(player, Component.translatable("block.nerostorage.bin_linker.no_place"));
            }
        }
        return Use.SUCCESS;
    }

    @Override
    protected Use useEmpty(BlockState state, Level level, BlockPos pos, Player player) {
        if (player instanceof ServerPlayer server && mayUse(player, level, pos)
                && level.getBlockEntity(pos) instanceof BinLinkerBlockEntity linker) {
            linker.approveAll(server);
            MenuOpener.open(server, BinLinkerMenu.provider(linker));
        }
        return Use.SUCCESS;
    }
}
