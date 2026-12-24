package za.co.neroland.nerostorage.dolly;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Container;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BaseContainerBlockEntity;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.ChestType;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.phys.shapes.CollisionContext;

import za.co.neroland.nerolandcore.protection.ClaimChecks;

import za.co.neroland.nerostorage.block.StorageBlock;
import za.co.neroland.nerostorage.blockentity.StorageBlockEntity;
import za.co.neroland.nerostorage.config.NeroStorageConfig;
import za.co.neroland.nerostorage.content.DollyLoad;
import za.co.neroland.nerostorage.content.StorageComponents;
import za.co.neroland.nerostorage.item.DollyItem;
import za.co.neroland.nerostorage.progression.StorageMilestones;
import za.co.neroland.nerostorage.registry.ModTags;
import za.co.neroland.nerostorage.storage.DollyRules;

/**
 * The Crate Dolly, server side. Lifting saves the block entity's own data onto the dolly first, then empties and
 * removes the block without drops, so the contents exist exactly once: on the dolly while it is carried, in the
 * block once it is set down. Both ends ask Core's {@link ClaimChecks} (which includes every protection mod that
 * registers with Core, NeroSecurity's installations among them) and vanilla's spawn protection; the
 * {@code nerostorage:dolly_blacklist} block tag always wins, and only {@code nerostorage:dolly_allowed} blocks (or,
 * with {@code dollyAllowAnyContainer}, any container) are lifted. Nothing about the player is stored.
 */
public final class Dollies {

    private Dollies() {
    }

    /** Sneak-use on a block with an empty dolly. */
    public static DollyRules.Lift lift(ServerPlayer player, ServerLevel level, BlockPos pos, ItemStack dolly) {
        BlockState state = level.getBlockState(pos);
        BlockEntity be = level.getBlockEntity(pos);
        boolean twoPart = state.hasProperty(BlockStateProperties.DOUBLE_BLOCK_HALF)
                || state.hasProperty(BlockStateProperties.BED_PART);
        boolean mayInteract = player.mayInteract(level, pos) && ClaimChecks.mayInteract(player, level, pos);
        boolean locked = be instanceof BaseContainerBlockEntity container && mayInteract && !container.canOpen(player);
        DollyRules.Lift result = DollyRules.lift(NeroStorageConfig.dollyEnabled(),
                StorageComponents.dollyLoad(dolly) != null, be != null, state.is(ModTags.DOLLY_BLACKLIST), twoPart,
                state.getDestroySpeed(level, pos) < 0, state.is(ModTags.DOLLY_ALLOWED),
                NeroStorageConfig.dollyAllowAnyContainer(), be instanceof Container, mayInteract, locked);
        if (result != DollyRules.Lift.OK) {
            if (result != DollyRules.Lift.LOCKED) {
                StorageBlock.actionBar(player, Component.translatable(DollyRules.message(result)));
            }
            return result;
        }
        //? if >=1.20.5 {
        CompoundTag data = be.saveWithFullMetadata(level.registryAccess());
        //?} else {
        /*CompoundTag data = be.saveWithFullMetadata();
        *///?}
        data.remove("x");
        data.remove("y");
        data.remove("z");
        // The contents now live on the dolly: empty the block before it goes, so nothing drops.
        if (be instanceof StorageBlockEntity storage) {
            storage.suppressDrop();
        }
        if (be instanceof Container container) {
            container.clearContent();
        }
        level.removeBlockEntity(pos);
        BlockState after = level.getFluidState(pos).createLegacyBlock();
        if (!level.setBlock(pos, after, Block.UPDATE_ALL)) {
            // The block stayed: put its data back where it was.
            BlockEntity back = load(level, pos, state, data);
            if (back != null) {
                level.setBlockEntity(back);
            }
            return DollyRules.Lift.NOT_ALLOWED;
        }
        StorageComponents.setDollyLoad(dolly, new DollyLoad(state, data));
        StorageBlock.actionBar(player, Component.translatable("message.nerostorage.dolly.lifted",
                state.getBlock().getName()));
        return DollyRules.Lift.OK;
    }

    /** Use on a block face with a loaded dolly: sets the carried block down. */
    public static DollyRules.Place place(ServerPlayer player, ServerLevel level, UseOnContext context,
            ItemStack dolly) {
        DollyLoad load = StorageComponents.dollyLoad(dolly);
        BlockPlaceContext ctx = new BlockPlaceContext(context);
        BlockPos pos = ctx.getClickedPos();
        BlockState state = load == null ? null : orient(load.state(), ctx, level, pos);
        boolean replaceable = ctx.canPlace();
        boolean free = state != null && level.isUnobstructed(state, pos, CollisionContext.empty());
        boolean survives = state != null && state.canSurvive(level, pos);
        boolean mayInteract = player.mayInteract(level, pos) && ClaimChecks.mayInteract(player, level, pos);
        DollyRules.Place result = DollyRules.place(NeroStorageConfig.dollyEnabled(), load != null, replaceable, free,
                survives, mayInteract);
        if (result != DollyRules.Place.OK) {
            StorageBlock.actionBar(player, Component.translatable(DollyRules.message(result)));
            return result;
        }
        BlockEntity be = load(level, pos, state, load.data().copy());
        if (be == null || !level.setBlock(pos, state, Block.UPDATE_ALL)) {
            // Nothing was placed: the load stays on the dolly.
            StorageBlock.actionBar(player, Component.translatable(DollyRules.message(DollyRules.Place.NO_ROOM)));
            return DollyRules.Place.NO_ROOM;
        }
        level.setBlockEntity(be);
        be.setChanged();
        level.sendBlockUpdated(pos, state, state, Block.UPDATE_CLIENTS);
        StorageComponents.setDollyLoad(dolly, null);
        StorageMilestones.record(player, StorageMilestones.FIRST_DOLLY_MOVE);
        return DollyRules.Place.OK;
    }

    private static BlockEntity load(ServerLevel level, BlockPos pos, BlockState state, CompoundTag data) {
        //? if >=1.20.5 {
        return BlockEntity.loadStatic(pos, state, data, level.registryAccess());
        //?} else {
        /*return BlockEntity.loadStatic(pos, state, data);
        *///?}
    }

    /** The carried state turned to face the player, unlinked from any old neighbour, and waterlogged as the spot is. */
    private static BlockState orient(BlockState state, BlockPlaceContext ctx, ServerLevel level, BlockPos pos) {
        BlockState out = state;
        if (out.hasProperty(BlockStateProperties.HORIZONTAL_FACING)) {
            out = out.setValue(BlockStateProperties.HORIZONTAL_FACING, ctx.getHorizontalDirection().getOpposite());
        } else if (out.hasProperty(BlockStateProperties.FACING)) {
            Direction look = ctx.getNearestLookingDirection().getOpposite();
            out = out.setValue(BlockStateProperties.FACING, look);
        }
        if (out.hasProperty(BlockStateProperties.CHEST_TYPE)) {
            out = out.setValue(BlockStateProperties.CHEST_TYPE, ChestType.SINGLE);
        }
        if (out.hasProperty(BlockStateProperties.WATERLOGGED)) {
            out = out.setValue(BlockStateProperties.WATERLOGGED,
                    level.getFluidState(pos).getType() == Fluids.WATER);
        }
        return out;
    }

    /** Whether a stack is a Crate Dolly carrying a block. */
    public static boolean loaded(ItemStack stack) {
        return stack.getItem() instanceof DollyItem && StorageComponents.dollyLoad(stack) != null;
    }

    /** Once per server tick: slows a player who carries a loaded dolly (one block at a time). */
    public static void tick(ServerPlayer player) {
        if (player.tickCount % DollyRules.SLOWNESS_EVERY != 0 || !player.isAlive() || player.isSpectator()) {
            return;
        }
        Inventory inventory = player.getInventory();
        for (int i = 0; i < inventory.getContainerSize(); i++) {
            if (loaded(inventory.getItem(i))) {
                //? if >=1.21.5 {
                player.addEffect(new MobEffectInstance(MobEffects.SLOWNESS, DollyRules.SLOWNESS_EVERY + 10,
                        DollyRules.SLOWNESS_AMPLIFIER, false, false, true));
                //?} else {
                /*player.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, DollyRules.SLOWNESS_EVERY + 10,
                        DollyRules.SLOWNESS_AMPLIFIER, false, false, true));
                *///?}
                return;
            }
        }
    }
}
