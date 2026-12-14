package za.co.neroland.nerostorage.client.pack;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.Slot;

import za.co.neroland.nerolandcore.client.UpgradeSlotTooltip;

import za.co.neroland.nerostorage.client.screen.Gui;
import za.co.neroland.nerostorage.pack.BackSlot;

/**
 * Draws the back slot in the survival inventory screen: its well, a faint pack outline while it is empty and open,
 * and a padlock while it is locked; hovering it empty shows Core's slot hint. Drawn in code (no texture), so it looks
 * the same on every Minecraft line. Client only.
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

    @org.jetbrains.annotations.Nullable
    private static BackSlot find(AbstractContainerMenu menu) {
        for (Slot slot : menu.slots) {
            if (slot instanceof BackSlot back) {
                return back;
            }
        }
        return null;
    }

    /** After the inventory background: the well and its icon. */
    public static void background(GuiGraphicsExtractor g, AbstractContainerMenu menu, int left, int top) {
        BackSlot slot = find(menu);
        if (slot == null || !slot.isActive()) {
            return;
        }
        int x = left + slot.x;
        int y = top + slot.y;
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
        BackSlot slot = find(menu);
        if (slot == null || !slot.isActive() || slot.hasItem()
                || !Gui.inside(mouseX, mouseY, left + slot.x - 1, top + slot.y - 1, 18, 18)) {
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
