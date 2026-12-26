package za.co.neroland.nerostorage.item;

//? if <1.21.5 {
/*import java.util.List;
*///?}
import java.util.function.Consumer;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
//? if >=1.21.5 {
import net.minecraft.world.item.component.TooltipDisplay;
//?}
import net.minecraft.world.level.Level;

import za.co.neroland.nerostorage.network.ClientSink;

/**
 * The Item Finder. Use it to name an item; sneak and use it to search for what the other hand holds, or, with that
 * hand empty, to repeat the last search. The client only asks: {@code finder.Finder} searches on the server.
 */
public class ItemFinderItem extends Item {

    public ItemFinderItem(Properties properties) {
        super(properties);
    }

    @Override
    //? if >=1.21.2 {
    public InteractionResult use(Level level, Player player, InteractionHand hand) {
    //?} else {
    /*public net.minecraft.world.InteractionResultHolder<ItemStack> use(Level level, Player player,
            InteractionHand hand) {
    *///?}
        if (level.isClientSide()) {
            ClientSink.Holder.get().useFinder(player, hand);
        }
        //? if >=1.21.2 {
        return InteractionResult.SUCCESS;
        //?} else {
        /*return net.minecraft.world.InteractionResultHolder.success(player.getItemInHand(hand));
        *///?}
    }

    private void lines(Consumer<Component> out) {
        out.accept(Component.translatable("tooltip.nerostorage.item_finder").withStyle(ChatFormatting.GRAY));
        out.accept(Component.translatable("tooltip.nerostorage.item_finder.sneak").withStyle(ChatFormatting.DARK_GRAY));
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
    public void appendHoverText(ItemStack stack, Level context, List<Component> lines, TooltipFlag flag) {
        super.appendHoverText(stack, context, lines, flag);
        this.lines(lines::add);
    }
    *///?}
}
