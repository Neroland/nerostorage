package za.co.neroland.nerostorage.client.screen;

import java.util.List;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.Slot;

import za.co.neroland.nerostorage.shared.SharedSettingsMenu;
import za.co.neroland.nerostorage.storage.SharedRules;

/**
 * The owner's settings of a Drop Box or Supply Cache: one option button, the players let in (then the online players
 * who could be), and for a cache the kit. Client only.
 */
public final class SharedSettingsScreen extends FlatScreen<SharedSettingsMenu> {

    private static final int TOP_Y = 18;
    private static final int BACK_W = 44;
    private static final int OPTION_X = 8 + BACK_W + 4;
    private static final int PEOPLE_Y = 40;
    private static final int ROW_Y = 52;
    private static final int ROW_H = 13;
    private static final int ROW_BUTTON_W = 46;
    private static final int PAGE_W = 14;

    private int page;

    public SharedSettingsScreen(SharedSettingsMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title, menu.isCache() ? SharedSettingsMenu.INVENTORY_Y + 82 : ROW_Y + 6 * ROW_H + 6);
    }

    @Override
    protected int inventoryY() {
        return this.menu.isCache() ? SharedSettingsMenu.INVENTORY_Y : -1;
    }

    private int rows() {
        return this.menu.isCache() ? 4 : 6;
    }

    private int people() {
        return this.menu.helperNames().size() + this.menu.candidateNames().size();
    }

    private int pages() {
        return Math.max(1, (this.people() + this.rows() - 1) / this.rows());
    }

    private Component option() {
        return this.menu.isCache()
                ? Component.translatable("screen.nerostorage.shared.wait." + SharedRules.waitIndex(this.menu.option()))
                : Component.translatable(this.menu.option() != 0 ? "screen.nerostorage.shared.hopper.on"
                        : "screen.nerostorage.shared.hopper.off");
    }

    @Override
    protected void drawPanel(GuiGraphicsExtractor g, int mx, int my) {
        this.page = Math.min(this.page, this.pages() - 1);
        this.button(g, mx, my, 8, TOP_Y, BACK_W, 16, Component.translatable("screen.nerostorage.shared.back"), false);
        this.button(g, mx, my, OPTION_X, TOP_Y, W - 8 - OPTION_X, 16, this.option(),
                !this.menu.isCache() && this.menu.option() != 0);
        int x = this.leftPos + 8;
        List<String> helpers = this.menu.helperNames();
        List<String> candidates = this.menu.candidateNames();
        Gui.text(g, this.font, Component.translatable("screen.nerostorage.shared.people", helpers.size(),
                SharedRules.MAX_HELPERS), x, this.topPos + PEOPLE_Y, Gui.TEXT_2);
        if (this.pages() > 1) {
            this.button(g, mx, my, W - 8 - 2 * PAGE_W - 2, PEOPLE_Y - 3, PAGE_W, 12, Component.literal("<"), false);
            this.button(g, mx, my, W - 8 - PAGE_W, PEOPLE_Y - 3, PAGE_W, 12, Component.literal(">"), false);
        }
        for (int row = 0; row < this.rows(); row++) {
            int i = this.page * this.rows() + row;
            if (i >= this.people()) {
                if (i == 0) {
                    Gui.text(g, this.font, Component.translatable("screen.nerostorage.shared.nobody"), x,
                            this.topPos + ROW_Y + 2, Gui.TEXT_2);
                }
                break;
            }
            boolean helper = i < helpers.size();
            String name = helper ? helpers.get(i) : candidates.get(i - helpers.size());
            String shown = name.isEmpty() ? Component.translatable("screen.nerostorage.shared.unknown").getString()
                    : name;
            int y = ROW_Y + row * ROW_H;
            Gui.text(g, this.font, Gui.fit(this.font, shown, W - 24 - ROW_BUTTON_W), x, this.topPos + y + 2,
                    helper ? Gui.TEXT : Gui.TEXT_2);
            this.button(g, mx, my, W - 8 - ROW_BUTTON_W, y, ROW_BUTTON_W, ROW_H - 1, Component.translatable(helper
                    ? "screen.nerostorage.shared.remove" : "screen.nerostorage.shared.add"), helper);
        }
        if (this.menu.isCache()) {
            Gui.text(g, this.font, Component.translatable("screen.nerostorage.shared.kit"), x,
                    this.topPos + SharedSettingsMenu.KIT_Y - 11, Gui.TEXT_2);
        }
    }

    @Override
    protected void drawTop(GuiGraphicsExtractor g, int mx, int my) {
        if (this.over(mx, my, OPTION_X, TOP_Y, W - 8 - OPTION_X, 16)) {
            Gui.tooltip(g, this.font, List.of(Component.translatable(this.menu.isCache()
                    ? "screen.nerostorage.shared.wait.hint" : "screen.nerostorage.shared.hopper.hint")), mx, my);
        } else if (this.over(mx, my, 8, PEOPLE_Y - 2, W - 24 - 2 * PAGE_W, 11)) {
            Gui.tooltip(g, this.font, List.of(Component.translatable("screen.nerostorage.shared.people.hint")), mx, my);
        } else {
            int slot = this.kitSlot(mx, my);
            if (slot >= 0 && !this.menu.getSlot(slot).hasItem()) {
                Gui.tooltip(g, this.font, List.of(Component.translatable("screen.nerostorage.shared.kit.hint")), mx,
                        my);
            }
        }
    }

    private int kitSlot(double mx, double my) {
        for (int i = 0; this.menu.isCache() && i < SharedRules.KIT_SLOTS; i++) {
            Slot slot = this.menu.getSlot(i);
            if (this.over(mx, my, slot.x - 1, slot.y - 1, 18, 18)) {
                return i;
            }
        }
        return -1;
    }

    @Override
    protected boolean click(double mx, double my, boolean right) {
        int kit = this.kitSlot(mx, my);
        if (kit >= 0) {
            this.send((right ? SharedSettingsMenu.BUTTON_KIT_LESS : SharedSettingsMenu.BUTTON_KIT) + kit);
            return true;
        }
        if (right) {
            return false;
        }
        if (this.over(mx, my, 8, TOP_Y, BACK_W, 16)) {
            this.send(SharedSettingsMenu.BUTTON_BACK);
            return true;
        }
        if (this.over(mx, my, OPTION_X, TOP_Y, W - 8 - OPTION_X, 16)) {
            this.send(SharedSettingsMenu.BUTTON_OPTION);
            return true;
        }
        if (this.pages() > 1 && this.over(mx, my, W - 8 - 2 * PAGE_W - 2, PEOPLE_Y - 3, PAGE_W, 12)) {
            this.page = Math.max(0, this.page - 1);
            return true;
        }
        if (this.pages() > 1 && this.over(mx, my, W - 8 - PAGE_W, PEOPLE_Y - 3, PAGE_W, 12)) {
            this.page = Math.min(this.pages() - 1, this.page + 1);
            return true;
        }
        for (int row = 0; row < this.rows(); row++) {
            int i = this.page * this.rows() + row;
            if (i < this.people() && this.over(mx, my, W - 8 - ROW_BUTTON_W, ROW_Y + row * ROW_H, ROW_BUTTON_W,
                    ROW_H - 1)) {
                int helpers = this.menu.helperNames().size();
                this.send(i < helpers ? SharedSettingsMenu.BUTTON_REMOVE + i
                        : SharedSettingsMenu.BUTTON_ADD + i - helpers);
                return true;
            }
        }
        return false;
    }
}
