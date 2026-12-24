package za.co.neroland.nerostorage.camp;

import java.util.UUID;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BedPart;

import za.co.neroland.nerolandcore.protection.ClaimChecks;

import za.co.neroland.nerostorage.block.StorageBlock;
import za.co.neroland.nerostorage.command.StorageGallery;
import za.co.neroland.nerostorage.config.NeroStorageConfig;
import za.co.neroland.nerostorage.item.PackItem;
import za.co.neroland.nerostorage.lost.PackRecordStore;
import za.co.neroland.nerostorage.lost.PackRecordTable;
import za.co.neroland.nerostorage.lost.PackRecords;
import za.co.neroland.nerostorage.menu.MenuOpener;
import za.co.neroland.nerostorage.pack.BackSlots;
import za.co.neroland.nerostorage.registry.ModBlocks;
import za.co.neroland.nerostorage.storage.CampRules;

/**
 * Pitching and packing up camps (server side). A camp is the pack set down in front of the player with a bedroll
 * beyond it. It is locked to the player who pitched it (and operators) for {@code campLockDays}: the lock is a row in
 * the pack record store holding only the player's id and when it was pitched, erased with the player's data. Nothing
 * here logs a player or a place.
 */
public final class Camps {

    private Camps() {
    }

    /** The three cells (pack, bedroll foot, bedroll head) in front of {@code feet} along {@code facing}. */
    public static BlockPos[] cells(BlockPos feet, Direction facing) {
        int[][] offsets = CampRules.cells(facing.getStepX(), facing.getStepZ());
        BlockPos[] out = new BlockPos[offsets.length];
        for (int i = 0; i < offsets.length; i++) {
            out[i] = feet.offset(offsets[i][0], 0, offsets[i][1]);
        }
        return out;
    }

    /**
     * Pitches {@code pack} (taken by {@code take} only when the camp stands) in front of {@code player}. Returns
     * whether it was pitched; a refusal is said on the action bar.
     */
    public static boolean pitch(ServerPlayer player, ItemStack pack, Runnable take) {
        if (!(pack.getItem() instanceof PackItem)) {
            return false;
        }
        ServerLevel level = (ServerLevel) player.level();
        Direction facing = player.getDirection();
        BlockPos[] cells = cells(player.blockPosition(), facing);
        boolean room = true;
        boolean ground = true;
        boolean claims = true;
        for (BlockPos cell : cells) {
            BlockState state = level.getBlockState(cell);
            room &= level.isLoaded(cell) && state.canBeReplaced() && state.getFluidState().isEmpty();
            ground &= level.getBlockState(cell.below()).isFaceSturdy(level, cell.below(), Direction.UP);
            claims &= ClaimChecks.mayInteract(player, level, cell);
        }
        PackRecordStore store = PackRecords.live(level.getServer());
        CampRules.Pitch result = CampRules.pitch(NeroStorageConfig.campEnabled(), room, ground, claims,
                store.table().campsOf(player.getUUID()));
        if (result != CampRules.Pitch.OK) {
            StorageBlock.actionBar(player, Component.translatable(CampRules.message(result)));
            return false;
        }
        ItemStack stack = pack.copy();
        take.run();
        place(level, cells, facing, stack, store.table().addCamp(player.getUUID(), System.currentTimeMillis()),
                false);
        store.changed();
        level.playSound(null, cells[0], SoundEvents.BUNDLE_INSERT, SoundSource.BLOCKS, 1.0F, 0.9F);
        StorageBlock.actionBar(player, Component.translatable("nerostorage.camp.pitched"));
        za.co.neroland.nerostorage.progression.StorageMilestones.record(player, za.co.neroland.nerostorage.progression.StorageMilestones.FIRST_CAMP);
        return true;
    }

    /** Places a camp's blocks (no checks: the caller made them). The pack faces back towards the player. */
    public static void place(ServerLevel level, BlockPos[] cells, Direction facing, ItemStack stack, long camp,
            boolean gallery) {
        level.setBlock(cells[0], ModBlocks.CAMP_PACK.get().defaultBlockState()
                .setValue(StorageBlock.FACING, facing.getOpposite()), Block.UPDATE_ALL);
        if (level.getBlockEntity(cells[0]) instanceof CampPackBlockEntity be) {
            be.pitch(stack, camp, gallery);
        }
        BlockState bed = ModBlocks.BEDROLL.get().defaultBlockState().setValue(BedrollBlock.FACING, facing);
        level.setBlock(cells[1], bed.setValue(BedrollBlock.PART, BedPart.FOOT), Block.UPDATE_ALL);
        level.setBlock(cells[2], bed.setValue(BedrollBlock.PART, BedPart.HEAD), Block.UPDATE_ALL);
    }

    /** Whether {@code player} may open or pack up the camp: the player who pitched it, operators, or anyone once the lock is gone. */
    public static boolean mayAccess(ServerPlayer player, CampPackBlockEntity camp) {
        PackRecordStore store = PackRecords.live(player.level().getServer());
        UUID owner = store.table().camp(camp.camp()).map(PackRecordTable.Camp::owner).orElse(null);
        boolean operator = owner != null && !owner.equals(player.getUUID())
                && StorageGallery.operators().test(player.createCommandSourceStack());
        return CampRules.mayAccess(owner != null, player.getUUID().equals(owner), operator);
    }

    /** Opens the camp's pack. */
    public static void open(ServerPlayer player, CampPackBlockEntity camp) {
        if (!mayAccess(player, camp)) {
            StorageBlock.actionBar(player, Component.translatable("nerostorage.camp.not_yours"));
            return;
        }
        var menu = camp.pack().menu();
        if (menu != null) {
            MenuOpener.open(player, menu);
        }
    }

    /** Packs the camp up: the same pack stack goes back to the player, the bedroll rolls away, the lock is forgotten. */
    public static void packUp(ServerPlayer player, CampPackBlockEntity camp) {
        if (!mayAccess(player, camp)) {
            StorageBlock.actionBar(player, Component.translatable("nerostorage.camp.not_yours"));
            return;
        }
        ServerLevel level = (ServerLevel) player.level();
        BlockPos pos = camp.getBlockPos();
        long id = camp.camp();
        ItemStack stack = camp.takeForPackUp();
        removeBedroll(level, pos, camp.getBlockState().getValue(StorageBlock.FACING).getOpposite());
        level.setBlock(pos, Blocks.AIR.defaultBlockState(), Block.UPDATE_ALL);
        forget(level, id);
        BackSlots.giveOrDrop(player, stack);
        level.playSound(null, pos, SoundEvents.BUNDLE_REMOVE_ONE, SoundSource.BLOCKS, 1.0F, 1.1F);
        StorageBlock.actionBar(player, Component.translatable("nerostorage.camp.packed_up"));
    }

    /** Removes the bedroll in front of a camp pack ({@code facing} = the way the camp was pitched). */
    public static void removeBedroll(ServerLevel level, BlockPos packPos, Direction facing) {
        for (int i = 1; i <= 2; i++) {
            BlockPos cell = packPos.relative(facing, i);
            if (level.getBlockState(cell).is(ModBlocks.BEDROLL.get())) {
                level.setBlock(cell, Blocks.AIR.defaultBlockState(), Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE);
            }
        }
    }

    /** Forgets a camp's lock row. */
    public static void forget(ServerLevel level, long id) {
        if (id == 0L) {
            return;
        }
        PackRecordStore store = PackRecordStore.get(level.getServer());
        if (store.table().removeCamp(id)) {
            store.changed();
        }
    }
}
