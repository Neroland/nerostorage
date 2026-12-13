package za.co.neroland.nerostorage.item;

//? if <1.21.5 {
/*import java.util.List;
*///?}
import java.util.Map;
import java.util.function.Consumer;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
//? if >=1.21.5 {
import net.minecraft.world.item.component.TooltipDisplay;
//?}
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

import za.co.neroland.nerolandcore.protection.ClaimChecks;
import za.co.neroland.nerolandcore.sideconfig.Channel;

import za.co.neroland.nerostorage.block.FreightCrateBlock;
import za.co.neroland.nerostorage.block.StorageBlock;
import za.co.neroland.nerostorage.blockentity.FreightCrateBlockEntity;
import za.co.neroland.nerostorage.content.CrateContents;
import za.co.neroland.nerostorage.registry.ModBlocks;
import za.co.neroland.nerostorage.storage.CrateTier;

/**
 * A crate upgrade kit: used on a crate of its tier, turns it into the next tier in place, keeping its items, locks,
 * side config and facing. Respects Core's claim checks.
 */
public class CrateUpgradeItem extends Item {

    private final CrateTier from;

    public CrateUpgradeItem(CrateTier from, Properties properties) {
        super(properties);
        this.from = from;
    }

    public CrateTier from() {
        return this.from;
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        BlockPos pos = context.getClickedPos();
        BlockState state = context.getLevel().getBlockState(pos);
        CrateTier to = this.from.next();
        if (to == null || !(state.getBlock() instanceof FreightCrateBlock crate) || crate.tier() != this.from) {
            return InteractionResult.PASS;
        }
        if (!(context.getLevel() instanceof ServerLevel level)) {
            return InteractionResult.SUCCESS;
        }
        Player player = context.getPlayer();
        if (player instanceof ServerPlayer server
                && (!server.mayInteract(level, pos) || !ClaimChecks.mayInteract(server, level, pos))) {
            StorageBlock.actionBar(player, Component.translatable("item.nerostorage.crate_kit.protected"));
            return InteractionResult.FAIL;
        }
        if (!(level.getBlockEntity(pos) instanceof FreightCrateBlockEntity old)) {
            return InteractionResult.PASS;
        }
        upgrade(level, pos, state, old, to);
        if (player == null || !player.isCreative()) {
            context.getItemInHand().shrink(1);
        }
        level.playSound(null, pos, SoundEvents.SMITHING_TABLE_USE, SoundSource.BLOCKS, 0.8F, 1.1F);
        return InteractionResult.SUCCESS;
    }

    /** Replaces the crate at {@code pos} with tier {@code to}, carrying everything over. */
    public static void upgrade(ServerLevel level, BlockPos pos, BlockState state, FreightCrateBlockEntity old,
            CrateTier to) {
        CrateContents contents = old.contents();
        Map<Channel, Integer> sides = old.packedSides();
        boolean gallery = old.isGallery();
        old.suppressDrop();
        // Empty the old crate first, so nothing can be read twice while the block swaps.
        old.clearContent();
        BlockState next = ModBlocks.crate(to).defaultBlockState()
                .setValue(StorageBlock.FACING, state.getValue(StorageBlock.FACING));
        level.setBlock(pos, next, Block.UPDATE_ALL);
        if (level.getBlockEntity(pos) instanceof FreightCrateBlockEntity fresh) {
            fresh.applyContents(contents);
            fresh.applySides(sides);
            fresh.setGallery(gallery);
        }
    }

    private void lines(Consumer<Component> out) {
        CrateTier to = this.from.next();
        if (to != null) {
            out.accept(Component.translatable("tooltip.nerostorage.crate_kit",
                    Component.translatable("block.nerostorage." + this.from.id()),
                    Component.translatable("block.nerostorage." + to.id())).withStyle(ChatFormatting.GRAY));
        }
    }

    //? if >=1.21.5 {
    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, TooltipDisplay display,
            Consumer<Component> out, TooltipFlag flag) {
        super.appendHoverText(stack, context, display, out, flag);
        this.lines(out);
    }
    //?} else if >=1.20.5 {
    /*@Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> lines, TooltipFlag flag) {
        super.appendHoverText(stack, context, lines, flag);
        this.lines(lines::add);
    }
    *///?} else {
    /*@Override
    public void appendHoverText(ItemStack stack, net.minecraft.world.level.Level context, List<Component> lines, TooltipFlag flag) {
        super.appendHoverText(stack, context, lines, flag);
        this.lines(lines::add);
    }
    *///?}
}
