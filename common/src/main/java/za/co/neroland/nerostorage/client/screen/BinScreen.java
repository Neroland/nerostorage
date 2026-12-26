package za.co.neroland.nerostorage.client.screen;

import java.util.List;

import com.mojang.blaze3d.platform.InputConstants;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
//? if >=1.21.9 {
import net.minecraft.client.input.MouseButtonEvent;
//?}
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

import za.co.neroland.nerostorage.menu.BinMenu;
import za.co.neroland.nerostorage.storage.BinMath;

/**
 * The Bulk Bin screen: the item it holds, count against capacity, the lock and four Capacity module slots. Client
 * only.
 */
public class BinScreen extends AbstractContainerScreen<BinMenu> {

    private static final int W = 176;
    private static final int H = 166;
    private static final int LOCK_X = 140;
    private static final int LOCK_Y = 20;
    private static final int LOCK_W = 28;
    private static final int LOCK_H = 14;

    public BinScreen(BinMenu menu, Inventory inventory, Component title) {
        //? if >=26.1 {
        super(menu, inventory, title, W, H);
        //?} else {
        /*super(menu, inventory, title);
        this.imageWidth = W;
        this.imageHeight = H;
        *///?}
    }

    private ItemStack shown() {
        return this.menu.slots.get(BinMenu.SHOW_SLOT).getItem();
    }

    private void drawBackground(GuiGraphicsExtractor g, int mx, int my) {
        int x = this.leftPos;
        int y = this.topPos;
        Gui.panel(g, x, y, W, H, Gui.PANEL, Gui.PANEL_EDGE);
        for (Slot slot : this.menu.slots) {
            Gui.well(g, x + slot.x, y + slot.y);
        }
        ItemStack shown = this.shown();
        int total = this.menu.total();
        int capacity = this.menu.capacity();
        String name = shown.isEmpty() ? Component.translatable("screen.nerostorage.bin.empty").getString()
                : shown.getHoverName().getString();
        Gui.text(g, this.font, Gui.fit(this.font, name, LOCK_X - 34), x + 30, y + 22, Gui.TEXT);
        Gui.text(g, this.font, Component.translatable("screen.nerostorage.bin.count", total, capacity), x + 30, y + 32,
                Gui.TEXT_2);
        int barW = 160;
        g.fill(x + 8, y + 43, x + 8 + barW, y + 47, Gui.TRACK);
        int fill = (int) Math.round(barW * BinMath.fill(total, capacity));
        g.fill(x + 8, y + 43, x + 8 + fill, y + 47, Gui.ACCENT);
        boolean hot = Gui.inside(mx, my, x + LOCK_X, y + LOCK_Y, LOCK_W, LOCK_H);
        Gui.button(g, this.font, x + LOCK_X, y + LOCK_Y, LOCK_W, LOCK_H,
                Component.translatable("screen.nerostorage.bin.lock.short").getString(), hot, this.menu.locked());
        Gui.text(g, this.font, Gui.fit(this.font, Component.translatable("screen.nerostorage.bin.modules").getString(),
                BinMenu.MODULE_X - 12), x + 8, y + 59, Gui.TEXT_2);
    }

    private void drawOverlays(GuiGraphicsExtractor g, int mx, int my) {
        if (Gui.inside(mx, my, this.leftPos + LOCK_X, this.topPos + LOCK_Y, LOCK_W, LOCK_H)) {
            Gui.tooltip(g, this.font, List.of(Component.translatable(this.menu.locked()
                    ? "screen.nerostorage.bin.locked" : "screen.nerostorage.bin.unlocked"),
                    Component.translatable("screen.nerostorage.bin.lock.hint")), mx, my);
        }
    }

    private void drawLabels(GuiGraphicsExtractor g) {
        Gui.text(g, this.font, this.title, 8, 6, Gui.TEXT);
        Gui.text(g, this.font, this.playerInventoryTitle, 8, BinMenu.INVENTORY_Y - 11, Gui.TEXT_2);
    }

    private boolean click(double mx, double my, int button) {
        if (button == InputConstants.MOUSE_BUTTON_LEFT
                && Gui.inside(mx, my, this.leftPos + LOCK_X, this.topPos + LOCK_Y, LOCK_W, LOCK_H)
                && this.minecraft != null && this.minecraft.gameMode != null) {
            this.minecraft.gameMode.handleInventoryButtonClick(this.menu.containerId, BinMenu.BUTTON_LOCK);
            return true;
        }
        return false;
    }

    //? if >=1.21.9 {
    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        if (this.click(event.x(), event.y(), event.button())) {
            return true;
        }
        return super.mouseClicked(event, doubleClick);
    }
    //?} else {
    /*@Override
    public boolean mouseClicked(double mx, double my, int button) {
        if (this.click(mx, my, button)) {
            return true;
        }
        return super.mouseClicked(mx, my, button);
    }
    *///?}

    //? if >=26.4 {
    @Override
    public void extractContents(GuiGraphicsExtractor g) {
        int mouseX = g.mouseX();
        int mouseY = g.mouseY();
        this.drawBackground(g, mouseX, mouseY);
        super.extractContents(g);
        this.drawOverlays(g, mouseX, mouseY);
    }

    @Override
    protected void extractLabels(GuiGraphicsExtractor g) {
        this.drawLabels(g);
    }
    //?} else if >=26.1 {
    /*@Override
    public void extractContents(GuiGraphicsExtractor g, int mouseX, int mouseY, float partialTick) {
        this.drawBackground(g, mouseX, mouseY);
        super.extractContents(g, mouseX, mouseY, partialTick);
        this.drawOverlays(g, mouseX, mouseY);
    }

    @Override
    protected void extractLabels(GuiGraphicsExtractor g, int mouseX, int mouseY) {
        this.drawLabels(g);
    }
    *///?} else {
    /*@Override
    protected void renderBg(GuiGraphicsExtractor g, float partialTick, int mouseX, int mouseY) {
        this.drawBackground(g, mouseX, mouseY);
    }

    @Override
    public void render(GuiGraphicsExtractor g, int mouseX, int mouseY, float partialTick) {
        super.render(g, mouseX, mouseY, partialTick);
        this.drawOverlays(g, mouseX, mouseY);
        this.renderTooltip(g, mouseX, mouseY);
    }

    @Override
    protected void renderLabels(GuiGraphicsExtractor g, int mouseX, int mouseY) {
        this.drawLabels(g);
    }
    *///?}
}
