package za.co.neroland.nerostorage.item;

//? if <1.21.5 {
/*import java.util.List;
*///?}
import java.util.function.Consumer;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
//? if >=1.21.5 {
import net.minecraft.world.item.component.TooltipDisplay;
//?}
//? if <1.20.5 {
/*import net.minecraft.world.level.Level;
*///?}

/**
 * The Pack Tether: a charm. In the inventory or the worn pack at death, it keeps the worn pack on the player through
 * respawn and is used up ({@code pack.BackSlots.tetherOnDeath}). Does nothing when the server already keeps packs
 * ({@code keepPackOnDeath}) or switches the charm off ({@code packTetherEnabled}).
 */
public class PackTetherItem extends Item {

    public PackTetherItem(Properties properties) {
        super(properties);
    }

    private void lines(Consumer<Component> out) {
        out.accept(Component.translatable("tooltip.nerostorage.pack_tether").withStyle(ChatFormatting.GRAY));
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
