package za.co.neroland.nerostorage.client.screen;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;

import za.co.neroland.nerostorage.shared.KitMenu;

/** A Supply Cache for a visitor: the kit, how many are left, and the button that takes one. Client only. */
public final class KitScreen extends FlatScreen<KitMenu> {

    private static final int BUTTON_Y = 42;

    public KitScreen(KitMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title, KitMenu.INVENTORY_Y + 82);
    }

    @Override
    protected int inventoryY() {
        return KitMenu.INVENTORY_Y;
    }

    private boolean ready() {
        return this.menu.hasKit() && this.menu.kitsInStock() > 0 && this.menu.minutesLeft() == 0;
    }

    private Component status() {
        int minutes = this.menu.minutesLeft();
        if (!this.menu.hasKit()) {
            return Component.translatable("nerostorage.kit.no_kit");
        }
        if (minutes >= 48 * 60) {
            return Component.translatable("screen.nerostorage.kit.days", (minutes + 1439) / 1440);
        }
        if (minutes >= 120) {
            return Component.translatable("screen.nerostorage.kit.hours", (minutes + 59) / 60);
        }
        if (minutes > 0) {
            return Component.translatable("screen.nerostorage.kit.minutes", minutes);
        }
        return this.menu.kitsInStock() == 0 ? Component.translatable("nerostorage.kit.out_of_stock")
                : Component.translatable("screen.nerostorage.kit.stock", this.menu.kitsInStock());
    }

    @Override
    protected void drawPanel(GuiGraphicsExtractor g, int mx, int my) {
        this.button(g, mx, my, 8, BUTTON_Y, W - 16, 16, Component.translatable("screen.nerostorage.kit.take"),
                this.ready());
        Gui.text(g, this.font, Gui.fit(this.font, this.status().getString(), W - 16), this.leftPos + 8,
                this.topPos + BUTTON_Y + 21, this.ready() ? Gui.TEXT : Gui.LOCK);
    }

    @Override
    protected boolean click(double mx, double my, boolean right) {
        if (!right && this.over(mx, my, 8, BUTTON_Y, W - 16, 16)) {
            this.send(KitMenu.BUTTON_TAKE);
            return true;
        }
        return false;
    }
}
