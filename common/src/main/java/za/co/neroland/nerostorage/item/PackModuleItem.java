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

import za.co.neroland.nerostorage.platform.Services;
import za.co.neroland.nerostorage.storage.PackModuleKind;

/**
 * One of NeroStorage's pack modules. It does nothing on its own: fitted to a pack's module slot (the module tab
 * of the pack screen), it works while that pack is worn in the back slot
 * (the Shielded Lining also while it is carried).
 */
public class PackModuleItem extends Item {

    private final PackModuleKind kind;

    public PackModuleItem(PackModuleKind kind, Properties properties) {
        super(properties);
        this.kind = kind;
    }

    public PackModuleKind kind() {
        return this.kind;
    }

    /** Whether the mod this module works with is installed (always, for a module that needs none). */
    public static boolean available(PackModuleKind kind) {
        return kind.requiredMod() == null || Services.PLATFORM.isModLoaded(kind.requiredMod());
    }

    /** More tooltip lines for a module that keeps something on its item. */
    protected void details(ItemStack stack, Consumer<Component> out) {
    }

    private void lines(ItemStack stack, Consumer<Component> out) {
        out.accept(Component.translatable("tooltip.nerostorage." + this.kind.id()).withStyle(ChatFormatting.GRAY));
        if (this.kind == PackModuleKind.VOID_FILTER) {
            out.accept(Component.translatable("tooltip.nerostorage.void_filter_module.warning")
                    .withStyle(ChatFormatting.RED));
        }
        this.details(stack, out);
        out.accept(Component.translatable(this.kind == PackModuleKind.SHIELDED_LINING
                ? "tooltip.nerostorage.pack_module.carried" : "tooltip.nerostorage.pack_module.worn")
                .withStyle(ChatFormatting.DARK_GRAY));
        if (!available(this.kind)) {
            out.accept(Component.translatable("tooltip.nerostorage." + this.kind.id() + ".needs")
                    .withStyle(ChatFormatting.RED));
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
