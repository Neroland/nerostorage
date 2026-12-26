package za.co.neroland.nerostorage.item;

//? if <1.21.5 {
/*import java.util.List;
*///?}
import java.util.function.Consumer;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
//? if >=1.21.5 {
import net.minecraft.world.item.component.TooltipDisplay;
//?}
import net.minecraft.world.level.block.Block;

import za.co.neroland.nerostorage.block.BulkBinBlock;
import za.co.neroland.nerostorage.block.FreightCrateBlock;
import za.co.neroland.nerostorage.content.BinContents;
import za.co.neroland.nerostorage.content.CrateContents;
import za.co.neroland.nerostorage.content.StorageComponents;
import za.co.neroland.nerostorage.shared.LockerBlock;
import za.co.neroland.nerostorage.shared.SharedBlock;

/** A storage block's item: its tooltip says how big it is and what it holds. */
public class StorageBlockItem extends BlockItem {

    public StorageBlockItem(Block block, Properties properties) {
        super(block, properties);
    }

    private void lines(ItemStack stack, Consumer<Component> out) {
        if (this.getBlock() instanceof FreightCrateBlock crate) {
            out.accept(Component.translatable("tooltip.nerostorage.crate.slots", crate.tier().slots())
                    .withStyle(ChatFormatting.GRAY));
            contentsLine(stack, out);
        } else if (this.getBlock() instanceof za.co.neroland.nerostorage.station.PackStationBlock) {
            CrateContents contents = StorageComponents.crate(stack);
            if (contents != null && !contents.items().isEmpty()) {
                out.accept(Component.translatable("tooltip.nerostorage.station.docked",
                        contents.items().get(0).stack().getHoverName()).withStyle(ChatFormatting.GOLD));
            }
            out.accept(Component.translatable("tooltip.nerostorage.station.use").withStyle(ChatFormatting.DARK_GRAY));
        } else if (this.getBlock() instanceof LockerBlock) {
            out.accept(Component.translatable("tooltip.nerostorage.locker").withStyle(ChatFormatting.GRAY));
            out.accept(Component.translatable("tooltip.nerostorage.locker.kept").withStyle(ChatFormatting.DARK_GRAY));
        } else if (this.getBlock() instanceof SharedBlock shared) {
            out.accept(Component.translatable("tooltip.nerostorage." + shared.kind().id())
                    .withStyle(ChatFormatting.GRAY));
            contentsLine(stack, out);
        } else if (this.getBlock() instanceof za.co.neroland.nerostorage.linker.BinLinkerBlock) {
            out.accept(Component.translatable("tooltip.nerostorage.bin_linker").withStyle(ChatFormatting.GRAY));
            contentsLine(stack, out);
        } else if (this.getBlock() instanceof BulkBinBlock bin) {
            out.accept(Component.translatable("tooltip.nerostorage.bin.stacks", bin.size().baseStacks())
                    .withStyle(ChatFormatting.GRAY));
            BinContents contents = StorageComponents.bin(stack);
            if (contents != null && contents.template().isPresent() && contents.count() > 0) {
                out.accept(Component.translatable("tooltip.nerostorage.bin.contents", contents.count(),
                        contents.template().get().getHoverName()).withStyle(ChatFormatting.GOLD));
            }
            if (contents != null && contents.locked()) {
                out.accept(Component.translatable("tooltip.nerostorage.bin.locked").withStyle(ChatFormatting.GRAY));
            }
            if (contents != null && !contents.modules().isEmpty()) {
                out.accept(Component.translatable("tooltip.nerostorage.bin.modules", contents.modules().size())
                        .withStyle(ChatFormatting.GRAY));
            }
        }
    }

    /** How much is inside, when anything is. */
    private static void contentsLine(ItemStack stack, Consumer<Component> out) {
        CrateContents contents = StorageComponents.crate(stack);
        if (contents != null && !contents.items().isEmpty()) {
            out.accept(Component.translatable("tooltip.nerostorage.crate.contents", contents.itemCount(),
                    contents.items().size()).withStyle(ChatFormatting.GOLD));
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
    public void appendHoverText(ItemStack stack, net.minecraft.world.level.Level context, List<Component> lines, TooltipFlag flag) {
        super.appendHoverText(stack, context, lines, flag);
        this.lines(stack, lines::add);
    }
    *///?}
}
