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
import net.minecraft.world.item.context.UseOnContext;
//? if >=1.21.5 {
import net.minecraft.world.item.component.TooltipDisplay;
//?}
import net.minecraft.world.level.Level;

import za.co.neroland.nerostorage.config.NeroStorageConfig;
import za.co.neroland.nerostorage.content.CrateContents;
import za.co.neroland.nerostorage.content.PackModules;
import za.co.neroland.nerostorage.content.StorageComponents;
import za.co.neroland.nerostorage.menu.MenuOpener;
import za.co.neroland.nerostorage.menu.PackMenu;
import za.co.neroland.nerostorage.pack.BackSlots;
import za.co.neroland.nerostorage.pack.PackModuleSet;
import za.co.neroland.nerostorage.pack.PackSource;
import za.co.neroland.nerostorage.storage.PackModuleKind;
import za.co.neroland.nerostorage.storage.PackTier;

/**
 * A field pack. Use it to open it in the shared storage screen; sneak and use it in the air to put it on your back,
 * or on the ground to pitch a camp. Its contents
 * travel on the item ({@code nerostorage:pack_contents}); a pack never goes inside other NeroStorage storage.
 */
public class PackItem extends Item {

    private final PackTier tier;

    public PackItem(PackTier tier, Properties properties) {
        super(properties);
        this.tier = tier;
    }

    public PackTier tier() {
        return this.tier;
    }

    /** Sneak and use on the ground: pitches a camp with this pack (sneak and use in the air puts it on). */
    @Override
    public InteractionResult useOn(UseOnContext context) {
        Player player = context.getPlayer();
        if (player == null || !player.isShiftKeyDown()) {
            return InteractionResult.PASS;
        }
        if (player instanceof ServerPlayer server) {
            InteractionHand hand = context.getHand();
            ItemStack stack = player.getItemInHand(hand);
            za.co.neroland.nerostorage.camp.Camps.pitch(server, stack,
                    () -> player.setItemInHand(hand, ItemStack.EMPTY));
        }
        //? if >=1.21.2 {
        return InteractionResult.SUCCESS;
        //?} else {
        /*return InteractionResult.sidedSuccess(context.getLevel().isClientSide());
        *///?}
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
                BackSlots.tryWear(server, stack);
            } else {
                MenuOpener.open(server, PackMenu.provider(server, PackSource.of(hand), stack, this.tier));
            }
        }
        //? if >=1.21.2 {
        return InteractionResult.SUCCESS;
        //?} else {
        /*return net.minecraft.world.InteractionResultHolder.success(stack);
        *///?}
    }

    private void lines(ItemStack stack, Consumer<Component> out) {
        out.accept(Component.translatable("tooltip.nerostorage.crate.slots", this.tier.slots())
                .withStyle(ChatFormatting.GRAY));
        CrateContents contents = StorageComponents.pack(stack);
        if (contents != null && !contents.items().isEmpty()) {
            out.accept(Component.translatable("tooltip.nerostorage.crate.contents", contents.itemCount(),
                    contents.items().size()).withStyle(ChatFormatting.GOLD));
        }
        PackModules modules = StorageComponents.modules(stack);
        if (modules != PackModules.EMPTY) {
            PackModuleSet fitted = PackModuleSet.of(modules, this.tier);
            if (fitted.has(PackModuleKind.OXYGEN_RESERVOIR)) {
                out.accept(Component.translatable("tooltip.nerostorage.pack.air", modules.air(),
                        NeroStorageConfig.oxygenReservoirCapacity()).withStyle(ChatFormatting.AQUA));
            }
            if (fitted.has(PackModuleKind.SHIELDED_LINING)) {
                out.accept(Component.translatable("tooltip.nerostorage.pack.shielded").withStyle(ChatFormatting.AQUA));
            }
        }
        out.accept(Component.translatable("tooltip.nerostorage.pack.use").withStyle(ChatFormatting.DARK_GRAY));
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
