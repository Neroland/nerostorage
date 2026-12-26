package za.co.neroland.nerostorage.client.finder;

import java.util.List;

import com.mojang.blaze3d.platform.InputConstants;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
//? if >=1.21.9 {
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
//?}
import net.minecraft.network.chat.Component;

import za.co.neroland.nerostorage.client.screen.Gui;
import za.co.neroland.nerostorage.storage.FinderRules;

/** The Item Finder's text box: type a name, an id or {@code @mod}, press Enter. Client only; opens no menu. */
public final class FinderScreen extends Screen {

    private static final int W = 200;
    private static final int H = 78;
    private static final int BOX_W = 128;
    private static final int BUTTON_W = 50;
    private static final int SHOWN = 10;

    private final List<ClientFinder.Entry> entries = ClientFinder.entries();
    private List<ClientFinder.Entry> matches = List.of();
    private EditBox box;
    private int left;
    private int top;

    FinderScreen() {
        super(Component.translatable("item.nerostorage.item_finder"));
    }

    @Override
    protected void init() {
        this.left = (this.width - W) / 2;
        this.top = this.height / 3 - H / 2;
        String text = this.box == null ? ClientFinder.lastText() : this.box.getValue();
        this.box = new EditBox(this.font, this.left + 8, this.top + 20, BOX_W, 14,
                Component.translatable("screen.nerostorage.finder.box"));
        this.box.setMaxLength(FinderRules.MAX_TEXT);
        this.box.setHint(Component.translatable("screen.nerostorage.finder.hint"));
        this.box.setResponder(value -> this.matches = ClientFinder.matches(this.entries, value));
        this.box.setValue(text);
        this.addRenderableWidget(this.box);
        this.setInitialFocus(this.box);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }

    private boolean tooBroad() {
        return this.matches.size() > FinderRules.MAX_ITEMS;
    }

    private boolean ready() {
        return !this.box.getValue().isBlank() && !this.tooBroad();
    }

    private void submit() {
        if (this.ready()) {
            ClientFinder.search(this.box.getValue().trim(), this.matches);
            this.onClose();
        }
    }

    private boolean overButton(double mx, double my) {
        return Gui.inside(mx, my, this.left + W - 8 - BUTTON_W, this.top + 20, BUTTON_W, 14);
    }

    private void draw(GuiGraphicsExtractor g, int mx, int my) {
        Gui.panel(g, this.left, this.top, W, H, Gui.PANEL, Gui.PANEL_EDGE);
        Gui.text(g, this.font, this.title, this.left + 8, this.top + 7, Gui.TEXT);
        Gui.button(g, this.font, this.left + W - 8 - BUTTON_W, this.top + 20, BUTTON_W, 14,
                Component.translatable("screen.nerostorage.finder.search").getString(), this.overButton(mx, my),
                this.ready());
        Component line = this.box.getValue().isBlank() ? Component.empty()
                : this.matches.isEmpty() ? Component.translatable("screen.nerostorage.finder.empty")
                : this.tooBroad() ? Component.translatable("screen.nerostorage.finder.broad")
                : Component.translatable("screen.nerostorage.finder.kinds", this.matches.size());
        Gui.text(g, this.font, Gui.fit(this.font, line.getString(), W - 16), this.left + 8, this.top + 41,
                this.tooBroad() ? Gui.LOCK : Gui.TEXT_2);
        for (int i = 0; i < Math.min(SHOWN, this.matches.size()); i++) {
            Gui.item(g, this.matches.get(i).stack(), this.left + 10 + i * 18, this.top + 55);
        }
    }

    // ============================================================================================
    // Input and per-line entry points
    // ============================================================================================

    private boolean enter(int key) {
        if (key == InputConstants.KEY_RETURN || key == InputConstants.KEY_NUMPADENTER) {
            this.submit();
            return true;
        }
        return false;
    }

    private boolean click(double mx, double my, int button) {
        if (button == InputConstants.MOUSE_BUTTON_LEFT && this.overButton(mx, my)) {
            this.submit();
            return true;
        }
        return false;
    }

    //? if >=1.21.9 {
    @Override
    public boolean keyPressed(KeyEvent event) {
        return this.enter(event.key()) || super.keyPressed(event);
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        return this.click(event.x(), event.y(), event.button()) || super.mouseClicked(event, doubleClick);
    }
    //?} else {
    /*@Override
    public boolean keyPressed(int key, int scanCode, int modifiers) {
        return this.enter(key) || super.keyPressed(key, scanCode, modifiers);
    }

    @Override
    public boolean mouseClicked(double mx, double my, int button) {
        return this.click(mx, my, button) || super.mouseClicked(mx, my, button);
    }
    *///?}

    //? if >=26.4 {
    @Override
    public void extractBackground(GuiGraphicsExtractor graphics) {
        // The world stays visible behind the panel.
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor graphics) {
        this.draw(graphics, graphics.mouseX(), graphics.mouseY());
        super.extractRenderState(graphics);
    }
    //?} else if >=26.1 {
    /*@Override
    public void extractBackground(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
        // The world stays visible behind the panel.
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
        this.draw(graphics, mouseX, mouseY);
        super.extractRenderState(graphics, mouseX, mouseY, partialTick);
    }
    *///?} else if >=1.20.2 {
    /*@Override
    public void renderBackground(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
        // The world stays visible behind the panel.
    }

    @Override
    public void render(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
        this.draw(graphics, mouseX, mouseY);
        super.render(graphics, mouseX, mouseY, partialTick);
    }
    *///?} else {
    /*@Override
    public void render(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
        this.draw(graphics, mouseX, mouseY);
        super.render(graphics, mouseX, mouseY, partialTick);
    }
    *///?}
}
