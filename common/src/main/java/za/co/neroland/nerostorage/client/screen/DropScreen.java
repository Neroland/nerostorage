package za.co.neroland.nerostorage.client.screen;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;

import za.co.neroland.nerostorage.shared.DropMenu;

/** A Drop Box for a visitor: one slot, and a line that says it cannot be undone. Client only. */
public final class DropScreen extends FlatScreen<DropMenu> {

    public DropScreen(DropMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title, DropMenu.INVENTORY_Y + 82);
    }

    @Override
    protected int inventoryY() {
        return DropMenu.INVENTORY_Y;
    }

    @Override
    protected void drawPanel(GuiGraphicsExtractor g, int mx, int my) {
        String line = Gui.fit(this.font, Component.translatable("screen.nerostorage.drop").getString(), W - 12);
        Gui.text(g, this.font, line, this.leftPos + (W - this.font.width(line)) / 2, this.topPos + 48, Gui.TEXT_2);
    }

    @Override
    protected boolean click(double mx, double my, boolean right) {
        return false;
    }
}
