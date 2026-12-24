package za.co.neroland.nerostorage.item;

//? if <1.21.5 {
/*import java.util.List;
*///?}
import java.util.function.Consumer;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.context.UseOnContext;
//? if >=1.21.5 {
import net.minecraft.world.item.component.TooltipDisplay;
//?}
//? if <1.20.5 {
/*import net.minecraft.world.level.Level;
*///?}

import za.co.neroland.nerostorage.content.DollyLoad;
import za.co.neroland.nerostorage.content.StorageComponents;
import za.co.neroland.nerostorage.dolly.Dollies;

/**
 * The Crate Dolly: sneak and use it on a container to lift it with everything inside; use it on a block face to set
 * the container down there. It carries one block at a time ({@code nerostorage:dolly_load}) and slows whoever carries
 * it while loaded. Every check is in {@link Dollies}.
 */
public class DollyItem extends Item {

    public DollyItem(Properties properties) {
        super(properties);
    }

    /** Never inside a bundle or a shulker box: a loaded dolly carries a whole container. */
    @Override
    public boolean canFitInsideContainerItems() {
        return false;
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        Player player = context.getPlayer();
        ItemStack stack = context.getItemInHand();
        boolean loaded = StorageComponents.dollyLoad(stack) != null;
        if (player == null || (!loaded && !player.isShiftKeyDown())) {
            return InteractionResult.PASS;
        }
        if (player instanceof ServerPlayer server && context.getLevel() instanceof ServerLevel level) {
            if (loaded) {
                Dollies.place(server, level, context, stack);
            } else {
                Dollies.lift(server, level, context.getClickedPos(), stack);
            }
        }
        //? if >=1.21.2 {
        return InteractionResult.SUCCESS;
        //?} else {
        /*return InteractionResult.sidedSuccess(context.getLevel().isClientSide());
        *///?}
    }

    private void lines(ItemStack stack, Consumer<Component> out) {
        DollyLoad load = StorageComponents.dollyLoad(stack);
        if (load != null) {
            out.accept(Component.translatable("tooltip.nerostorage.dolly.carrying", load.state().getBlock().getName())
                    .withStyle(ChatFormatting.GOLD));
            out.accept(Component.translatable("tooltip.nerostorage.dolly.place").withStyle(ChatFormatting.DARK_GRAY));
        } else {
            out.accept(Component.translatable("tooltip.nerostorage.dolly.empty").withStyle(ChatFormatting.GRAY));
            out.accept(Component.translatable("tooltip.nerostorage.dolly.lift").withStyle(ChatFormatting.DARK_GRAY));
        }
    }

    //? if >=1.21.5 {
    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, TooltipDisplay display,
            Consumer<Component> out, TooltipFlag flag) {
        super.appendHoverText(stack, context, display, out, flag);
        this.lines(stack, out);
    }
    //?} else if >=1.20.5 {
    /*@Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> lines, TooltipFlag flag) {
        super.appendHoverText(stack, context, lines, flag);
        this.lines(stack, lines::add);
    }
    *///?} else {
    /*@Override
    public void appendHoverText(ItemStack stack, Level context, List<Component> lines, TooltipFlag flag) {
        super.appendHoverText(stack, context, lines, flag);
        this.lines(stack, lines::add);
    }
    *///?}
}
