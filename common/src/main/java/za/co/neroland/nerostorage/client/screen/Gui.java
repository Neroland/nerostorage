package za.co.neroland.nerostorage.client.screen;

import java.util.ArrayList;
import java.util.List;

import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.network.chat.Component;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.world.item.ItemStack;

/**
 * Drawing helpers for NeroStorage's screens and the one place the per-line GUI calls differ (item, tooltip). The
 * family's flat procedural chrome: fills and 1 px frames, no texture sheets. Client only.
 */
public final class Gui {

    public static final int PANEL = 0xFF2A2E35;
    public static final int PANEL_EDGE = 0xFF121418;
    public static final int WELL = 0xFF1B1E23;
    public static final int WELL_EDGE = 0xFF0B0C0E;
    public static final int TEXT = 0xFFE6E8EB;
    public static final int TEXT_2 = 0xFFA3A9B1;
    public static final int ACCENT = 0xFF3FB6C8;
    public static final int BUTTON = 0xFF363B44;
    public static final int BUTTON_HOT = 0xFF454C57;
    public static final int LOCK = 0xFFE0A030;
    public static final int DIM = 0xC0101216;
    public static final int TRACK = 0xFF15171B;

    private Gui() {
    }

    /** A filled rect with a 1 px frame. */
    public static void panel(GuiGraphicsExtractor g, int x, int y, int w, int h, int fill, int edge) {
        g.fill(x, y, x + w, y + h, edge);
        g.fill(x + 1, y + 1, x + w - 1, y + h - 1, fill);
    }

    /** A slot well behind an 16x16 item at {@code (x, y)}. */
    public static void well(GuiGraphicsExtractor g, int x, int y) {
        panel(g, x - 1, y - 1, 18, 18, WELL, WELL_EDGE);
    }

    /** A small padlock in the top-right corner of the slot whose item sits at {@code (x, y)}. */
    public static void padlock(GuiGraphicsExtractor g, int x, int y) {
        int px = x + 11;
        int py = y;
        g.fill(px + 1, py, px + 4, py + 1, LOCK);
        g.fill(px, py + 1, px + 1, py + 3, LOCK);
        g.fill(px + 4, py + 1, px + 5, py + 3, LOCK);
        g.fill(px, py + 3, px + 5, py + 6, LOCK);
        g.fill(px + 2, py + 4, px + 3, py + 5, WELL_EDGE);
    }

    /** A flat button; {@code active} draws the accent edge. */
    public static void button(GuiGraphicsExtractor g, Font font, int x, int y, int w, int h, String label, boolean hot,
            boolean active) {
        panel(g, x, y, w, h, hot ? BUTTON_HOT : BUTTON, active ? ACCENT : PANEL_EDGE);
        text(g, font, label, x + (w - font.width(label)) / 2, y + (h - 8) / 2, active ? ACCENT : TEXT);
    }

    public static void text(GuiGraphicsExtractor g, Font font, String text, int x, int y, int colour) {
        g.text(font, text, x, y, colour, false);
    }

    public static void text(GuiGraphicsExtractor g, Font font, Component text, int x, int y, int colour) {
        g.text(font, text, x, y, colour, false);
    }

    /** {@code text} cut to {@code width} px with an ellipsis. */
    public static String fit(Font font, String text, int width) {
        if (font.width(text) <= width) {
            return text;
        }
        return font.plainSubstrByWidth(text, Math.max(0, width - font.width("…"))) + "…";
    }

    public static void item(GuiGraphicsExtractor g, ItemStack stack, int x, int y) {
        //? if >=26.1 {
        g.item(stack, x, y);
        //?} else {
        /*g.renderItem(stack, x, y);
        *///?}
    }

    /** Queues a wrapped tooltip at the mouse. */
    public static void tooltip(GuiGraphicsExtractor g, Font font, List<Component> lines, int x, int y) {
        List<FormattedCharSequence> wrapped = new ArrayList<>();
        for (Component line : lines) {
            wrapped.addAll(font.split(line, 220));
        }
        //? if >=1.21.6 {
        g.setTooltipForNextFrame(wrapped, x, y);
        //?} else {
        /*g.renderTooltip(font, wrapped, x, y);
        *///?}
    }

    public static boolean inside(double mx, double my, int x, int y, int w, int h) {
        return mx >= x && my >= y && mx < x + w && my < y + h;
    }

    /** A short count: 999, 1.2k, 34k, 1.5M. */
    public static String shortCount(long count) {
        if (count < 1000L) {
            return Long.toString(count);
        }
        if (count < 10_000L) {
            return String.format(java.util.Locale.ROOT, "%.1fk", count / 1000.0D);
        }
        if (count < 1_000_000L) {
            return (count / 1000L) + "k";
        }
        return String.format(java.util.Locale.ROOT, "%.1fM", count / 1_000_000.0D);
    }
}
