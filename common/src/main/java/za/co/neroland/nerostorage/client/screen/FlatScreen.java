package za.co.neroland.nerostorage.client.screen;

import com.mojang.blaze3d.platform.InputConstants;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
//? if >=1.21.9 {
import net.minecraft.client.input.MouseButtonEvent;
//?}
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.Slot;

/**
 * The base of the small shared-storage screens: NeroStorage's flat panel with a well behind every slot, and one place
 * for the entry points that differ between Minecraft lines. Client only.
 */
abstract class FlatScreen<M extends AbstractContainerMenu> extends AbstractContainerScreen<M> {

    protected static final int W = 176;
    private final int panelHeight;

    protected FlatScreen(M menu, Inventory inventory, Component title, int height) {
        //? if >=26.1 {
        super(menu, inventory, title, W, height);
        //?} else {
        /*super(menu, inventory, title);
        this.imageWidth = W;
        this.imageHeight = height;
        *///?}
        this.panelHeight = height;
    }

    /** Draws under the slots, in screen coordinates. */
    protected abstract void drawPanel(GuiGraphicsExtractor g, int mx, int my);

    /** Draws over the slots (tooltips). */
    protected void drawTop(GuiGraphicsExtractor g, int mx, int my) {
    }

    /** A left (or right) click at screen coordinates; true when it was used. */
    protected abstract boolean click(double mx, double my, boolean right);

    /** Where the player inventory's label goes, or -1 for no inventory. */
    protected abstract int inventoryY();

    protected final void send(int button) {
        if (this.minecraft != null && this.minecraft.gameMode != null) {
            this.minecraft.gameMode.handleInventoryButtonClick(this.menu.containerId, button);
        }
    }

    /** A button in panel coordinates. */
    protected final void button(GuiGraphicsExtractor g, int mx, int my, int x, int y, int w, int h, Component label,
            boolean active) {
        Gui.button(g, this.font, this.leftPos + x, this.topPos + y, w, h, Gui.fit(this.font, label.getString(), w - 6),
                this.over(mx, my, x, y, w, h), active);
    }

    /** Whether the mouse is over a rectangle in panel coordinates. */
    protected final boolean over(double mx, double my, int x, int y, int w, int h) {
        return Gui.inside(mx, my, this.leftPos + x, this.topPos + y, w, h);
    }

    private void drawBackground(GuiGraphicsExtractor g, int mx, int my) {
        Gui.panel(g, this.leftPos, this.topPos, W, this.panelHeight, Gui.PANEL, Gui.PANEL_EDGE);
        for (Slot slot : this.menu.slots) {
            Gui.well(g, this.leftPos + slot.x, this.topPos + slot.y);
        }
        this.drawPanel(g, mx, my);
    }

    private void drawLabels(GuiGraphicsExtractor g) {
        Gui.text(g, this.font, Gui.fit(this.font, this.title.getString(), W - 16), 8, 6, Gui.TEXT);
        if (this.inventoryY() >= 0) {
            Gui.text(g, this.font, this.playerInventoryTitle, 8, this.inventoryY() - 11, Gui.TEXT_2);
        }
    }

    private boolean clicked(double mx, double my, int button) {
        return (button == InputConstants.MOUSE_BUTTON_LEFT || button == InputConstants.MOUSE_BUTTON_RIGHT)
                && this.click(mx, my, button == InputConstants.MOUSE_BUTTON_RIGHT);
    }

    //? if >=1.21.9 {
    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        return this.clicked(event.x(), event.y(), event.button()) || super.mouseClicked(event, doubleClick);
    }
    //?} else {
    /*@Override
    public boolean mouseClicked(double mx, double my, int button) {
        return this.clicked(mx, my, button) || super.mouseClicked(mx, my, button);
    }
    *///?}

    //? if >=26.4 {
    @Override
    public void extractContents(GuiGraphicsExtractor g) {
        int mouseX = g.mouseX();
        int mouseY = g.mouseY();
        this.drawBackground(g, mouseX, mouseY);
        super.extractContents(g);
        this.drawTop(g, mouseX, mouseY);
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
        this.drawTop(g, mouseX, mouseY);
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
        this.drawTop(g, mouseX, mouseY);
        this.renderTooltip(g, mouseX, mouseY);
    }

    @Override
    protected void renderLabels(GuiGraphicsExtractor g, int mouseX, int mouseY) {
        this.drawLabels(g);
    }
    *///?}
}
