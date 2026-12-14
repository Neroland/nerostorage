package za.co.neroland.nerostorage.client.screen;

import java.util.List;

import com.mojang.blaze3d.platform.InputConstants;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
//? if >=1.21.9 {
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
//?}
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

import za.co.neroland.nerostorage.content.Stacks;
import za.co.neroland.nerostorage.menu.StorageMenu;
import za.co.neroland.nerostorage.storage.SearchFilter;

/**
 * The shared storage screen of every Freight Crate: search (dims what does not match), sort by name, count or mod,
 * quick-stack to nearby storage and slot locks. Every action is a vanilla menu button the server checks; the search
 * is client only. Client only.
 */
public class StorageScreen extends AbstractContainerScreen<StorageMenu> {

    private static final int W = 176;
    private static final int BUTTON_W = 20;
    private static final int BUTTON_H = 16;
    private static final int SEARCH_X = 82;
    private static final int SEARCH_W = 86;

    private static final String[] LABELS = {"screen.nerostorage.sort.name", "screen.nerostorage.sort.count",
            "screen.nerostorage.sort.mod", "screen.nerostorage.quick_stack", "screen.nerostorage.lock_mode"};

    private EditBox search;
    private SearchFilter filter = SearchFilter.of("");
    private boolean lockMode;

    public StorageScreen(StorageMenu menu, Inventory inventory, Component title) {
        //? if >=26.1 {
        super(menu, inventory, title, W, height(menu));
        //?} else {
        /*super(menu, inventory, title);
        this.imageWidth = W;
        this.imageHeight = height(menu);
        *///?}
    }

    private static int height(StorageMenu menu) {
        return StorageMenu.inventoryY(menu.rows()) + 82;
    }

    @Override
    protected void init() {
        super.init();
        String previous = this.search == null ? "" : this.search.getValue();
        this.search = new EditBox(this.font, this.leftPos + SEARCH_X, this.topPos + 4, SEARCH_W, 11,
                Component.translatable("screen.nerostorage.search"));
        this.search.setMaxLength(48);
        this.search.setHint(Component.translatable("screen.nerostorage.search.hint"));
        this.search.setValue(previous);
        this.search.setResponder(text -> this.filter = SearchFilter.of(text));
        this.addRenderableWidget(this.search);
    }

    // ============================================================================================
    // Drawing
    // ============================================================================================

    private int buttonX() {
        return this.leftPos + W + 2;
    }

    private int buttonY(int index) {
        return this.topPos + 4 + index * (BUTTON_H + 2);
    }

    private void drawBackground(GuiGraphicsExtractor g, int mx, int my) {
        int x = this.leftPos;
        int y = this.topPos;
        int h = height(this.menu);
        Gui.panel(g, x, y, W, h, Gui.PANEL, Gui.PANEL_EDGE);
        for (Slot slot : this.menu.slots) {
            Gui.well(g, x + slot.x, y + slot.y);
        }
        Gui.panel(g, this.buttonX() - 2, y, BUTTON_W + 4, 4 + LABELS.length * (BUTTON_H + 2) + 2, Gui.PANEL,
                Gui.PANEL_EDGE);
        for (int i = 0; i < LABELS.length; i++) {
            boolean hot = Gui.inside(mx, my, this.buttonX(), this.buttonY(i), BUTTON_W, BUTTON_H);
            Gui.button(g, this.font, this.buttonX(), this.buttonY(i), BUTTON_W, BUTTON_H,
                    Component.translatable(LABELS[i] + ".short").getString(), hot,
                    i == 4 && this.lockMode);
        }
    }

    /** Drawn over the slots: search dimming and padlocks. */
    private void drawOverlays(GuiGraphicsExtractor g, int mx, int my) {
        int storage = this.menu.storageSlots();
        boolean searching = !this.filter.isEmpty();
        for (int i = 0; i < storage; i++) {
            Slot slot = this.menu.slots.get(i);
            int sx = this.leftPos + slot.x;
            int sy = this.topPos + slot.y;
            ItemStack stack = slot.getItem();
            if (searching && (stack.isEmpty() || !this.filter.matches(stack.getHoverName().getString(),
                    Stacks.namespace(stack)))) {
                g.fill(sx, sy, sx + 16, sy + 16, Gui.DIM);
            }
            if (this.menu.isLocked(i)) {
                Gui.padlock(g, sx, sy);
            }
        }
        for (int i = 0; i < LABELS.length; i++) {
            if (Gui.inside(mx, my, this.buttonX(), this.buttonY(i), BUTTON_W, BUTTON_H)) {
                Component hint = Component.translatable(LABELS[i] + ".hint");
                Gui.tooltip(g, this.font, List.of(Component.translatable(LABELS[i]), hint), mx, my);
            }
        }
        if (this.lockMode && this.storageSlotAt(mx, my) >= 0) {
            Gui.tooltip(g, this.font, List.of(Component.translatable("screen.nerostorage.lock_mode.slot")), mx, my);
        }
    }

    private void drawLabels(GuiGraphicsExtractor g) {
        Gui.text(g, this.font, Gui.fit(this.font, this.title.getString(), SEARCH_X - 12), 8, 6, Gui.TEXT);
        Gui.text(g, this.font, this.playerInventoryTitle, 8, StorageMenu.inventoryY(this.menu.rows()) - 11,
                Gui.TEXT_2);
    }

    // ============================================================================================
    // Input
    // ============================================================================================

    private int storageSlotAt(double mx, double my) {
        for (int i = 0; i < this.menu.storageSlots(); i++) {
            Slot slot = this.menu.slots.get(i);
            if (Gui.inside(mx, my, this.leftPos + slot.x - 1, this.topPos + slot.y - 1, 18, 18)) {
                return i;
            }
        }
        return -1;
    }

    private void send(int button) {
        if (this.minecraft != null && this.minecraft.gameMode != null) {
            this.minecraft.gameMode.handleInventoryButtonClick(this.menu.containerId, button);
        }
    }

    private boolean click(double mx, double my, int button) {
        if (button != InputConstants.MOUSE_BUTTON_LEFT) {
            return false;
        }
        for (int i = 0; i < LABELS.length; i++) {
            if (Gui.inside(mx, my, this.buttonX(), this.buttonY(i), BUTTON_W, BUTTON_H)) {
                switch (i) {
                    case 0 -> this.send(StorageMenu.BUTTON_SORT_NAME);
                    case 1 -> this.send(StorageMenu.BUTTON_SORT_COUNT);
                    case 2 -> this.send(StorageMenu.BUTTON_SORT_MOD);
                    case 3 -> this.send(StorageMenu.BUTTON_QUICK_STACK);
                    default -> this.lockMode = !this.lockMode;
                }
                return true;
            }
        }
        if (this.lockMode) {
            int slot = this.storageSlotAt(mx, my);
            if (slot >= 0) {
                this.send(StorageMenu.BUTTON_LOCK + slot);
                return true;
            }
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

    @Override
    public boolean keyPressed(KeyEvent event) {
        if (this.search != null && this.search.isFocused() && event.key() != InputConstants.KEY_ESCAPE) {
            this.search.keyPressed(event);
            return true;
        }
        return super.keyPressed(event);
    }
    //?} else {
    /*@Override
    public boolean mouseClicked(double mx, double my, int button) {
        if (this.click(mx, my, button)) {
            return true;
        }
        return super.mouseClicked(mx, my, button);
    }

    @Override
    public boolean keyPressed(int key, int scanCode, int modifiers) {
        if (this.search != null && this.search.isFocused() && key != InputConstants.KEY_ESCAPE) {
            this.search.keyPressed(key, scanCode, modifiers);
            return true;
        }
        return super.keyPressed(key, scanCode, modifiers);
    }
    *///?}

    // ============================================================================================
    // Per-line entry points
    // ============================================================================================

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
