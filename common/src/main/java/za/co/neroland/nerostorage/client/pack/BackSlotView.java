package za.co.neroland.nerostorage.client.pack;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.Slot;

import za.co.neroland.nerolandcore.client.UpgradeSlotTooltip;

import za.co.neroland.nerostorage.client.screen.Gui;
import za.co.neroland.nerostorage.pack.BackContainer;
import za.co.neroland.nerostorage.pack.BackSlot;

/**
 * Draws the back slot in the survival inventory screen and the creative inventory tab: its well, a faint pack outline
 * while it is empty and open, and a padlock while it is locked; hovering it empty shows Core's slot hint. Drawn in code
 * (no texture), so it looks the same on every Minecraft line. The creative tab shows a wrapper of the slot, found by
 * its container; the rules come from the player's own {@link BackSlot}. Client only.
 */
public final class BackSlotView {

    /** The pack outline, one string per row of a 16 x 16 icon ('#' drawn). */
    private static final String[] PACK = {
        "                ",
        "      ####      ",
        "     #    #     ",
        "   ##########   ",
        "  #          #  ",
        "  #  ######  #  ",
        "  #  #    #  #  ",
        "  #  ######  #  ",
        "  #          #  ",
        "  #          #  ",
        "  #  ######  #  ",
        "  #  #    #  #  ",
        "  #  ######  #  ",
        "  #          #  ",
        "   ##########   ",
        "                ",
    };
    /** A padlock, centred in the slot. */
    private static final String[] LOCK = {
        "                ",
        "                ",
        "      ####      ",
        "     #    #     ",
        "     #    #     ",
        "     #    #     ",
        "    ########    ",
        "    ########    ",
        "    ###  ###    ",
        "    ###  ###    ",
        "    ########    ",
        "    ########    ",
        "                ",
        "                ",
        "                ",
        "                ",
    };
    private static final int OUTLINE = 0x40FFFFFF;

    private BackSlotView() {
    }

    /** The slot the screen shows for the back slot: the slot itself, or the creative tab's wrapper of it. */
    @org.jetbrains.annotations.Nullable
    private static Slot shown(AbstractContainerMenu menu) {
        for (Slot slot : menu.slots) {
            if (slot.container instanceof BackContainer) {
                return slot;
            }
        }
        return null;
    }

    @org.jetbrains.annotations.Nullable
    private static BackSlot rules(Slot shown) {
        if (shown instanceof BackSlot back) {
            return back;
        }
        var player = Minecraft.getInstance().player;
        if (player == null) {
            return null;
        }
        for (Slot slot : player.inventoryMenu.slots) {
            if (slot instanceof BackSlot back) {
                return back;
            }
        }
        return null;
    }

    /** After the inventory background: the well and its icon. */
    public static void background(GuiGraphicsExtractor g, AbstractContainerMenu menu, int left, int top) {
        Slot shown = shown(menu);
        BackSlot slot = shown == null ? null : rules(shown);
        if (slot == null) {
            return;
        }
        int x = left + shown.x;
        int y = top + shown.y;
        Gui.well(g, x, y);
        if (slot.locked()) {
            pixels(g, x, y, LOCK, Gui.LOCK);
        } else if (!slot.hasItem()) {
            pixels(g, x, y, PACK, OUTLINE);
        }
    }

    /** After the screen: the hint for the empty back slot under the mouse. */
    public static void tooltip(GuiGraphicsExtractor g, AbstractContainerMenu menu, int left, int top, int mouseX,
            int mouseY) {
        Slot shown = shown(menu);
        BackSlot slot = shown == null ? null : rules(shown);
        if (slot == null || slot.hasItem()
                || !Gui.inside(mouseX, mouseY, left + shown.x - 1, top + shown.y - 1, 18, 18)) {
            return;
        }
        UpgradeSlotTooltip.show(g, Minecraft.getInstance().font, slot, mouseX, mouseY);
    }

    private static void pixels(GuiGraphicsExtractor g, int x, int y, String[] rows, int colour) {
        for (int row = 0; row < rows.length; row++) {
            String line = rows[row];
            int run = -1;
            for (int col = 0; col <= line.length(); col++) {
                boolean on = col < line.length() && line.charAt(col) == '#';
                if (on && run < 0) {
                    run = col;
                } else if (!on && run >= 0) {
                    g.fill(x + run, y + row, x + col, y + row + 1, colour);
                    run = -1;
                }
            }
        }
    }
}
