package za.co.neroland.nerostorage.client.screen;

import java.util.ArrayList;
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

import za.co.neroland.nerolandcore.client.UpgradeSlotTooltip;

import za.co.neroland.nerostorage.linker.BinLinkerBlockEntity;
import za.co.neroland.nerostorage.linker.BinLinkerMenu;
import za.co.neroland.nerostorage.storage.LinkerRules;

/**
 * The Bin Linker screen: what the group is doing and how big it is, the switch, the outline button, two Range module
 * slots and the nine slots it files from. Client only.
 */
public class BinLinkerScreen extends AbstractContainerScreen<BinLinkerMenu> {

    private static final int W = 176;
    private static final int H = 208;
    private static final int BUTTON_X = 112;
    private static final int BUTTON_W = 56;
    private static final int BUTTON_H = 14;
    private static final int TOGGLE_Y = 18;
    private static final int OUTLINE_Y = 36;
    private static final int LINE_W = BUTTON_X - 12;
    private static final int OFF = 0xFFA3A9B1;
    private static final int WARN = 0xFFE0A030;

    public BinLinkerScreen(BinLinkerMenu menu, Inventory inventory, Component title) {
        //? if >=26.1 {
        super(menu, inventory, title, W, H);
        //?} else {
        /*super(menu, inventory, title);
        this.imageWidth = W;
        this.imageHeight = H;
        *///?}
    }

    private static String tr(String key, Object... args) {
        return Component.translatable("screen.nerostorage.linker." + key, args).getString();
    }

    private void line(GuiGraphicsExtractor g, String text, int y, int width, int colour) {
        Gui.text(g, this.font, Gui.fit(this.font, text, width), this.leftPos + 8, this.topPos + y, colour);
    }

    private void drawBackground(GuiGraphicsExtractor g, int mx, int my) {
        int x = this.leftPos;
        int y = this.topPos;
        Gui.panel(g, x, y, W, H, Gui.PANEL, Gui.PANEL_EDGE);
        for (Slot slot : this.menu.slots) {
            Gui.well(g, x + slot.x, y + slot.y);
        }
        BinLinkerBlockEntity.State state = this.menu.state();
        int colour = switch (state) {
            case WORKING -> Gui.ACCENT;
            case STANDBY -> WARN;
            default -> OFF;
        };
        String name = tr("state." + state.name().toLowerCase(java.util.Locale.ROOT));
        g.fill(x + 8, y + 20, x + 13, y + 25, colour);
        Gui.text(g, this.font, Gui.fit(this.font, name, LINE_W - 8), x + 17, y + 19, colour);
        this.line(g, tr("members", this.menu.members(), this.menu.cap()), 31, LINE_W, Gui.TEXT);
        this.line(g, tr("split", this.menu.bins(), this.menu.crates()), 42, LINE_W, Gui.TEXT_2);
        this.button(g, mx, my, TOGGLE_Y, tr(this.menu.enabled() ? "on" : "off"), this.menu.enabled());
        this.button(g, mx, my, OUTLINE_Y, tr("outline"), false);
        this.line(g, tr("modules"), 62, BinLinkerMenu.MODULE_X - 12, Gui.TEXT_2);
        List<Component> warnings = this.warnings();
        if (warnings.isEmpty()) {
            this.line(g, tr("intake"), 81, W - 16, Gui.TEXT_2);
        } else {
            this.line(g, tr(this.menu.cut() ? "cut" : "left_out", this.menu.leftOut()), 81, W - 16, WARN);
        }
    }

    private void button(GuiGraphicsExtractor g, int mx, int my, int y, String label, boolean on) {
        int bx = this.leftPos + BUTTON_X;
        int by = this.topPos + y;
        Gui.button(g, this.font, bx, by, BUTTON_W, BUTTON_H, label, Gui.inside(mx, my, bx, by, BUTTON_W, BUTTON_H), on);
    }

    /** What is keeping containers out, one line each. */
    private List<Component> warnings() {
        List<Component> out = new ArrayList<>();
        if (this.menu.cut()) {
            out.add(Component.translatable("screen.nerostorage.linker.cut.hint", this.menu.cap()));
        }
        if (this.menu.leftOut() > 0) {
            out.add(Component.translatable("screen.nerostorage.linker.left_out.hint", this.menu.leftOut()));
        }
        return out;
    }

    private boolean over(double mx, double my, int y) {
        return Gui.inside(mx, my, this.leftPos + BUTTON_X, this.topPos + y, BUTTON_W, BUTTON_H);
    }

    private void drawOverlays(GuiGraphicsExtractor g, int mx, int my) {
        if (this.over(mx, my, TOGGLE_Y)) {
            Gui.tooltip(g, this.font, List.of(Component.translatable("screen.nerostorage.linker.toggle.hint")), mx, my);
        } else if (this.over(mx, my, OUTLINE_Y)) {
            Gui.tooltip(g, this.font, List.of(Component.translatable("screen.nerostorage.linker.outline.hint")), mx, my);
        } else if (Gui.inside(mx, my, this.leftPos + 8, this.topPos + 18, LINE_W, 12)) {
            String key = "screen.nerostorage.linker.state."
                    + this.menu.state().name().toLowerCase(java.util.Locale.ROOT) + ".hint";
            Gui.tooltip(g, this.font, List.of(Component.translatable(key)), mx, my);
        } else if (Gui.inside(mx, my, this.leftPos + 8, this.topPos + 79, W - 16, 12)) {
            List<Component> warnings = this.warnings();
            if (!warnings.isEmpty()) {
                Gui.tooltip(g, this.font, warnings, mx, my);
            }
        } else {
            for (int i = 0; i < LinkerRules.MODULE_SLOTS; i++) {
                Slot slot = this.menu.getSlot(i);
                if (!slot.hasItem()
                        && Gui.inside(mx, my, this.leftPos + slot.x - 1, this.topPos + slot.y - 1, 18, 18)) {
                    UpgradeSlotTooltip.show(g, this.font, slot, mx, my);
                }
            }
        }
    }

    private void drawLabels(GuiGraphicsExtractor g) {
        Gui.text(g, this.font, this.title, 8, 6, Gui.TEXT);
        Gui.text(g, this.font, this.playerInventoryTitle, 8, BinLinkerMenu.INVENTORY_Y - 11, Gui.TEXT_2);
    }

    private boolean click(double mx, double my, int button) {
        int id = this.over(mx, my, TOGGLE_Y) ? BinLinkerMenu.BUTTON_TOGGLE
                : this.over(mx, my, OUTLINE_Y) ? BinLinkerMenu.BUTTON_OUTLINE : -1;
        if (button == InputConstants.MOUSE_BUTTON_LEFT && id >= 0 && this.minecraft != null
                && this.minecraft.gameMode != null) {
            this.minecraft.gameMode.handleInventoryButtonClick(this.menu.containerId, id);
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
