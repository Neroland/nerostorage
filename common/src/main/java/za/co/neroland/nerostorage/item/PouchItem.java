package za.co.neroland.nerostorage.item;

//? if <1.21.5 {
/*import java.util.List;
*///?}
import java.util.function.Consumer;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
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

import za.co.neroland.nerostorage.block.StorageBlock;
import za.co.neroland.nerostorage.content.CrateContents;
import za.co.neroland.nerostorage.content.StorageComponents;
import za.co.neroland.nerostorage.menu.MenuOpener;
import za.co.neroland.nerostorage.menu.PouchMenu;
import za.co.neroland.nerostorage.pack.PackSource;
import za.co.neroland.nerostorage.progression.StorageMilestones;
import za.co.neroland.nerostorage.registry.ModTags;
import za.co.neroland.nerostorage.storage.PouchKind;
import za.co.neroland.nerostorage.storage.PouchRules;

/**
 * A pouch: the Ore Pouch, Seed Pouch, Tool Roll or Charge Pouch. It takes only what its item tag
 * ({@code nerostorage:pouch/*}, datapack-editable) lists, never another pouch, pack or storage item. Use opens it;
 * sneak and use switches its auto-collect (the Tool Roll's auto-swap). A pouch may ride in a field pack, the one
 * exception to {@code nerostorage:no_nesting}, and its contents travel on the item.
 */
public class PouchItem extends Item {

    private final PouchKind kind;

    public PouchItem(PouchKind kind, Properties properties) {
        super(properties);
        this.kind = kind;
    }

    public PouchKind kind() {
        return this.kind;
    }

    /** Whether a pouch of {@code kind} takes {@code stack}. */
    public static boolean accepts(PouchKind kind, ItemStack stack) {
        if (stack.isEmpty()) {
            return false;
        }
        return PouchRules.accepts(stack.getItem().builtInRegistryHolder().is(ModTags.pouchTag(kind)),
                stack.getItem() instanceof PouchItem, StorageComponents.refusedInStorage(stack));
    }

    /** Never inside a bundle or a shulker box: a pouch carries its contents. */
    @Override
    public boolean canFitInsideContainerItems() {
        return false;
    }

    @Override
    //? if >=1.21.2 {
    public InteractionResult use(Level level, Player player, InteractionHand hand) {
    //?} else {
    /*public net.minecraft.world.InteractionResultHolder<ItemStack> use(Level level, Player player,
            InteractionHand hand) {
    *///?}
        ItemStack stack = player.getItemInHand(hand);
        if (player instanceof ServerPlayer server) {
            if (player.isShiftKeyDown()) {
                boolean on = !StorageComponents.pouchAuto(stack);
                StorageComponents.setPouchAuto(stack, on);
                String key = this.kind.swapsTools() ? (on ? "message.nerostorage.tool_roll.swap_on"
                        : "message.nerostorage.tool_roll.swap_off")
                        : (on ? "message.nerostorage.pouch.auto_on" : "message.nerostorage.pouch.auto_off");
                StorageBlock.actionBar(server, Component.translatable(key));
            } else {
                MenuOpener.open(server, PouchMenu.provider(server, PackSource.of(hand), stack, this.kind));
                StorageMilestones.record(server, StorageMilestones.FIRST_POUCH);
            }
        }
        //? if >=1.21.2 {
        return InteractionResult.SUCCESS;
        //?} else {
        /*return net.minecraft.world.InteractionResultHolder.success(stack);
        *///?}
    }

    private void lines(ItemStack stack, Consumer<Component> out) {
        out.accept(Component.translatable("tooltip.nerostorage.pouch." + this.kind.id())
                .withStyle(ChatFormatting.GRAY));
        CrateContents contents = StorageComponents.pouch(stack);
        if (contents != null && !contents.items().isEmpty()) {
            out.accept(Component.translatable("tooltip.nerostorage.crate.contents", contents.itemCount(),
                    contents.items().size()).withStyle(ChatFormatting.GOLD));
        }
        boolean on = StorageComponents.pouchAuto(stack);
        if (this.kind.swapsTools()) {
            out.accept(Component.translatable(on ? "tooltip.nerostorage.tool_roll.swap_on"
                    : "tooltip.nerostorage.tool_roll.swap_off").withStyle(ChatFormatting.DARK_AQUA));
        } else {
            out.accept(Component.translatable(on ? "tooltip.nerostorage.pouch.auto_on"
                    : "tooltip.nerostorage.pouch.auto_off").withStyle(ChatFormatting.DARK_AQUA));
        }
        out.accept(Component.translatable("tooltip.nerostorage.pouch.use").withStyle(ChatFormatting.DARK_GRAY));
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
