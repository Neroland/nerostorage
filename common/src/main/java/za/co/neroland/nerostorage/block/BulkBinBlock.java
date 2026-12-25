package za.co.neroland.nerostorage.block;

import com.mojang.serialization.MapCodec;

import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

import org.jetbrains.annotations.Nullable;

import za.co.neroland.nerolandcore.registry.BlockCodecs;

import za.co.neroland.nerostorage.blockentity.BulkBinBlockEntity;
import za.co.neroland.nerostorage.linker.BinLinkerBlockEntity;
import za.co.neroland.nerostorage.menu.BinMenu;
import za.co.neroland.nerostorage.menu.MenuOpener;
import za.co.neroland.nerostorage.registry.ModBlockEntities;
import za.co.neroland.nerostorage.storage.BinSize;

/**
 * A Bulk Bin. Use with an item to put it in; use with an empty hand to put in every matching item you carry; sneak
 * and use with an empty hand to open its screen (modules, lock). Left click takes a stack out; sneak and left click
 * takes one.
 */
public class BulkBinBlock extends StorageBlock {

    private final BinSize size;
    private final MapCodec<BulkBinBlock> codec;

    public BulkBinBlock(BinSize size, Properties properties) {
        super(properties);
        this.size = size;
        this.codec = BlockCodecs.simple(p -> new BulkBinBlock(size, p));
    }

    public BinSize size() {
        return this.size;
    }

    // No @Override: 26.3 removed Block.codec().
    protected MapCodec<? extends BaseEntityBlock> codec() {
        return this.codec;
    }

    @Nullable
    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new BulkBinBlockEntity(pos, state);
    }

    @Nullable
    @Override
    @SuppressWarnings("unchecked")
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state,
            BlockEntityType<T> type) {
        if (level.isClientSide() || type != ModBlockEntities.BULK_BIN.get()) {
            return null;
        }
        return (BlockEntityTicker<T>) (BlockEntityTicker<BulkBinBlockEntity>) BulkBinBlockEntity::serverTick;
    }

    @Override
    protected Use useWith(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player) {
        if (!(level.getBlockEntity(pos) instanceof BulkBinBlockEntity bin)) {
            return Use.PASS;
        }
        if (!bin.accepts(stack)) {
            // Joined by a Bin Linker, the stack may have a place in another container of the group.
            BinLinkerBlockEntity linker = bin.linker();
            return !level.isClientSide() && linker != null && mayUse(player, level, pos)
                    && linker.fileHeld(stack, bin) > 0 ? Use.SUCCESS : Use.PASS;
        }
        if (!level.isClientSide() && mayUse(player, level, pos)) {
            int moved = bin.insertFrom(player, stack, false);
            BinLinkerBlockEntity linker = bin.linker();
            if (linker != null && !stack.isEmpty()) {
                moved += linker.fileHeld(stack, bin);
            }
            if (moved == 0) {
                actionBar(player, Component.translatable("block.nerostorage.bulk_bin.full"));
            }
        }
        return Use.SUCCESS;
    }

    @Override
    protected Use useEmpty(BlockState state, Level level, BlockPos pos, Player player) {
        if (!(level.getBlockEntity(pos) instanceof BulkBinBlockEntity bin)) {
            return Use.PASS;
        }
        if (player instanceof ServerPlayer server && mayUse(player, level, pos)) {
            if (player.isShiftKeyDown()) {
                MenuOpener.open(server, BinMenu.provider(bin));
            } else if (!bin.template().isEmpty()) {
                bin.insertFrom(player, ItemStack.EMPTY, true);
            } else {
                actionBar(player, Component.translatable("block.nerostorage.bulk_bin.hint"));
            }
        }
        return Use.SUCCESS;
    }

    @Override
    protected void clicked(BlockState state, Level level, BlockPos pos, Player player) {
        if (!level.isClientSide() && !player.isCreative() && mayUse(player, level, pos)
                && level.getBlockEntity(pos) instanceof BulkBinBlockEntity bin) {
            bin.extractTo(player, player.isShiftKeyDown());
        }
    }
}
