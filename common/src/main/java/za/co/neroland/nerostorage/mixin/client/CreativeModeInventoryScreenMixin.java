package za.co.neroland.nerostorage.mixin.client;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.CreativeModeInventoryScreen;
import net.minecraft.world.inventory.Slot;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import za.co.neroland.nerostorage.client.pack.BackSlotView;
import za.co.neroland.nerostorage.pack.BackContainer;
import za.co.neroland.nerostorage.pack.BackSlots;

/**
 * Shows the back slot in the creative inventory tab. Vanilla wraps every inventory-menu slot there and places it by
 * index, which would put the back slot below the panel; this moves its wrapper right of the armour and draws its well
 * and hint. Targets by line:
 * <ul>
 *   <li>The tab layout: {@code showTab(CreativeModeTab)} on 26.4, {@code selectTab(CreativeModeTab)} below; the
 *       {@code SlotWrapper(Slot, int, int, int)} it builds is the same on every line</li>
 *   <li>26.4: {@code extractBackground(GuiGraphicsExtractor)} and {@code extractRenderState(GuiGraphicsExtractor)}</li>
 *   <li>26.1-26.3: the four-argument {@code extractBackground} / {@code extractRenderState}</li>
 *   <li>1.20-1.21.11: {@code renderBg(GuiGraphics, float, int, int)} and {@code render(GuiGraphics, int, int,
 *       float)}</li>
 * </ul>
 */
@Mixin(CreativeModeInventoryScreen.class)
abstract class CreativeModeInventoryScreenMixin {

    @Unique
    private static final String WRAPPER =
            "Lnet/minecraft/client/gui/screens/inventory/CreativeModeInventoryScreen$SlotWrapper;"
                    + "<init>(Lnet/minecraft/world/inventory/Slot;III)V";

    //? if >=26.4 {
    @Unique
    private static final String LAYOUT = "showTab";
    //?} else {
    /*@Unique
    private static final String LAYOUT = "selectTab";
    *///?}

    @ModifyArg(method = LAYOUT, at = @At(value = "INVOKE", target = WRAPPER), index = 2)
    private int nerostorage$backSlotX(Slot target, int index, int x, int y) {
        return target.container instanceof BackContainer ? BackSlots.CREATIVE_X : x;
    }

    @ModifyArg(method = LAYOUT, at = @At(value = "INVOKE", target = WRAPPER), index = 3)
    private int nerostorage$backSlotY(Slot target, int index, int x, int y) {
        return target.container instanceof BackContainer ? BackSlots.CREATIVE_Y : y;
    }

    @Unique
    private AbstractContainerScreenAccessor nerostorage$self() {
        return (AbstractContainerScreenAccessor) (Object) this;
    }

    @Unique
    private CreativeModeInventoryScreen nerostorage$screen() {
        return (CreativeModeInventoryScreen) (Object) this;
    }

    //? if >=26.4 {
    @Inject(method = "extractBackground", at = @At("TAIL"))
    private void nerostorage$backSlot(GuiGraphicsExtractor g, CallbackInfo ci) {
        BackSlotView.background(g, this.nerostorage$screen().getMenu(), this.nerostorage$self().nerostorage$leftPos(),
                this.nerostorage$self().nerostorage$topPos());
    }

    @Inject(method = "extractRenderState", at = @At("TAIL"))
    private void nerostorage$backSlotHint(GuiGraphicsExtractor g, CallbackInfo ci) {
        BackSlotView.tooltip(g, this.nerostorage$screen().getMenu(), this.nerostorage$self().nerostorage$leftPos(),
                this.nerostorage$self().nerostorage$topPos(), g.mouseX(), g.mouseY());
    }
    //?} else if >=26.1 {
    /*@Inject(method = "extractBackground", at = @At("TAIL"))
    private void nerostorage$backSlot(GuiGraphicsExtractor g, int mouseX, int mouseY, float partialTick,
            CallbackInfo ci) {
        BackSlotView.background(g, this.nerostorage$screen().getMenu(), this.nerostorage$self().nerostorage$leftPos(),
                this.nerostorage$self().nerostorage$topPos());
    }

    @Inject(method = "extractRenderState", at = @At("TAIL"))
    private void nerostorage$backSlotHint(GuiGraphicsExtractor g, int mouseX, int mouseY, float partialTick,
            CallbackInfo ci) {
        BackSlotView.tooltip(g, this.nerostorage$screen().getMenu(), this.nerostorage$self().nerostorage$leftPos(),
                this.nerostorage$self().nerostorage$topPos(), mouseX, mouseY);
    }
    *///?} else {
    /*@Inject(method = "renderBg", at = @At("TAIL"))
    private void nerostorage$backSlot(GuiGraphicsExtractor g, float partialTick, int mouseX, int mouseY,
            CallbackInfo ci) {
        BackSlotView.background(g, this.nerostorage$screen().getMenu(), this.nerostorage$self().nerostorage$leftPos(),
                this.nerostorage$self().nerostorage$topPos());
    }

    @Inject(method = "render", at = @At("TAIL"))
    private void nerostorage$backSlotHint(GuiGraphicsExtractor g, int mouseX, int mouseY, float partialTick,
            CallbackInfo ci) {
        BackSlotView.tooltip(g, this.nerostorage$screen().getMenu(), this.nerostorage$self().nerostorage$leftPos(),
                this.nerostorage$self().nerostorage$topPos(), mouseX, mouseY);
    }
    *///?}
}
