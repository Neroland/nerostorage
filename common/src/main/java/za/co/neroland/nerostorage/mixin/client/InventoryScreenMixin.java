package za.co.neroland.nerostorage.mixin.client;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import za.co.neroland.nerostorage.client.pack.BackSlotView;

/**
 * Draws the back slot in the survival inventory and its hint. Targets by line:
 * <ul>
 *   <li>26.4: {@code extractBackground(GuiGraphicsExtractor)} and {@code extractRenderState(GuiGraphicsExtractor)}</li>
 *   <li>26.1-26.3: {@code extractBackground(GuiGraphicsExtractor, int, int, float)} and
 *       {@code extractRenderState(GuiGraphicsExtractor, int, int, float)}</li>
 *   <li>1.20-1.21.11: {@code renderBg(GuiGraphics, float, int, int)} and {@code render(GuiGraphics, int, int,
 *       float)}</li>
 * </ul>
 * All are declared by {@code InventoryScreen} itself on their lines.
 */
@Mixin(InventoryScreen.class)
abstract class InventoryScreenMixin {

    @Unique
    private AbstractContainerScreenAccessor nerostorage$self() {
        return (AbstractContainerScreenAccessor) (Object) this;
    }

    @Unique
    private InventoryScreen nerostorage$screen() {
        return (InventoryScreen) (Object) this;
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
