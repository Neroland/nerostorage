package za.co.neroland.nerostorage.item;

import java.util.function.Consumer;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.GlobalPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;

import za.co.neroland.nerostorage.compat.nerologistics.NeroLogisticsCompat;
import za.co.neroland.nerostorage.content.StorageComponents;
import za.co.neroland.nerostorage.pack.PackUplink;
import za.co.neroland.nerostorage.storage.PackModuleKind;

/**
 * The Uplink Module: sneak and use it on a block of a NeroLogistics item network to link it. The link (the block's
 * dimension and position, never a player) stays on the item; what it does in a worn pack is in {@link PackUplink}.
 */
public class UplinkModuleItem extends PackModuleItem {

    public UplinkModuleItem(Properties properties) {
        super(PackModuleKind.UPLINK, properties);
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        Player player = context.getPlayer();
        if (player == null || !player.isShiftKeyDown()) {
            return InteractionResult.PASS;
        }
        if (player instanceof ServerPlayer server && context.getLevel() instanceof ServerLevel level) {
            PackUplink.link(server, level, context.getClickedPos(), context.getItemInHand());
        }
        //? if >=1.21.2 {
        return InteractionResult.SUCCESS;
        //?} else {
        /*return InteractionResult.sidedSuccess(context.getLevel().isClientSide());
        *///?}
    }

    @Override
    protected void details(ItemStack stack, Consumer<Component> out) {
        if (!NeroLogisticsCompat.active()) {
            out.accept(Component.translatable("tooltip.nerostorage.uplink_module.needs_mod")
                    .withStyle(ChatFormatting.RED));
        }
        GlobalPos target = StorageComponents.uplinkTarget(stack);
        if (target == null) {
            out.accept(Component.translatable("tooltip.nerostorage.uplink_module.unlinked")
                    .withStyle(ChatFormatting.YELLOW));
        } else {
            BlockPos pos = target.pos();
            out.accept(Component.translatable("tooltip.nerostorage.uplink_module.linked", pos.getX(), pos.getY(),
                    pos.getZ(), target.dimension().identifier().toString()).withStyle(ChatFormatting.AQUA));
        }
    }
}
