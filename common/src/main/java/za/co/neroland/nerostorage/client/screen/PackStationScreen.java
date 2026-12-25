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
import net.minecraft.world.item.ItemStack;

import za.co.neroland.nerostorage.config.NeroStorageConfig;
import za.co.neroland.nerostorage.content.PackColour;
import za.co.neroland.nerostorage.content.StorageComponents;
import za.co.neroland.nerostorage.pack.PackModuleSet;
import za.co.neroland.nerostorage.station.PackStationMenu;
import za.co.neroland.nerostorage.storage.PackDye;
import za.co.neroland.nerostorage.storage.PackModuleKind;
import za.co.neroland.nerostorage.storage.PackTier;
import za.co.neroland.nerostorage.storage.StationRules;

/**
 * The Pack Station screen: the dock, the upgrade materials and button, the open-pack button, the dye slot and Neroland
 * Core's palette. Client only; every button is decided on the server.
 */
public class PackStationScreen extends AbstractContainerScreen<PackStationMenu> {

    private static final int W = 176;
    private static final int H = 188;
    private static final int BUTTON_X = 104;
    private static final int UPGRADE_Y = 18;
    private static final int OPEN_Y = 36;
    private static final int BUTTON_W = 64;
    private static final int BUTTON_H = 14;
    private static final int SWATCH_X = 30;
    private static final int SWATCH_Y = 60;
    private static final int SWATCH = 8;
    private static final int PER_ROW = 12;
    private static final int CLEAR_X = 139;
    private static final int CLEAR_W = 31;
    private static final int CLEAR_H = 19;

    public PackStationScreen(PackStationMenu menu, Inventory inventory, Component title) {
        //? if >=26.1 {
        super(menu, inventory, title, W, H);
        //?} else {
        /*super(menu, inventory, title);
        this.imageWidth = W;
        this.imageHeight = H;
        *///?}
    }

    private static int swatchX(int i) {
        return SWATCH_X + (i % PER_ROW) * (SWATCH + 1);
    }

    private static int swatchY(int i) {
        return SWATCH_Y + (i / PER_ROW) * (SWATCH + 1);
    }

    private void drawBackground(GuiGraphicsExtractor g, int mx, int my) {
        int x = this.leftPos;
        int y = this.topPos;
        Gui.panel(g, x, y, W, H, Gui.PANEL, Gui.PANEL_EDGE);
        for (Slot slot : this.menu.slots) {
            Gui.well(g, x + slot.x, y + slot.y);
        }
        Component dock = Component.translatable("screen.nerostorage.station.dock");
        Gui.text(g, this.font, dock, x + PackStationMenu.DOCK_X + 8 - this.font.width(dock) / 2,
                y + PackStationMenu.DOCK_Y - 10, Gui.TEXT_2);
        StationRules.Upgrade state = this.menu.upgradeState();
        boolean ready = state == StationRules.Upgrade.DONE;
        Gui.button(g, this.font, x + BUTTON_X, y + UPGRADE_Y, BUTTON_W, BUTTON_H,
                Component.translatable("screen.nerostorage.station.upgrade.short").getString(),
                Gui.inside(mx, my, x + BUTTON_X, y + UPGRADE_Y, BUTTON_W, BUTTON_H), ready);
        Gui.button(g, this.font, x + BUTTON_X, y + OPEN_Y, BUTTON_W, BUTTON_H,
                Component.translatable("screen.nerostorage.station.open.short").getString(),
                Gui.inside(mx, my, x + BUTTON_X, y + OPEN_Y, BUTTON_W, BUTTON_H), false);
        Gui.text(g, this.font, Component.translatable("screen.nerostorage.station.colour"), x + 8, y + 50, Gui.TEXT_2);
        List<PackDye.Swatch> palette = PackStationMenu.palette();
        Integer current = PackColour.get(this.menu.docked());
        for (int i = 0; i < palette.size(); i++) {
            int sx = x + swatchX(i);
            int sy = y + swatchY(i);
            boolean chosen = current != null && current == palette.get(i).rgb();
            Gui.panel(g, sx, sy, SWATCH, SWATCH, 0xFF000000 | palette.get(i).rgb(),
                    chosen ? Gui.ACCENT : Gui.WELL_EDGE);
        }
        Gui.button(g, this.font, x + CLEAR_X, y + SWATCH_Y, CLEAR_W, CLEAR_H,
                Component.translatable("screen.nerostorage.station.clear.short").getString(),
                Gui.inside(mx, my, x + CLEAR_X, y + SWATCH_Y, CLEAR_W, CLEAR_H), false);
        PackTier tier = this.menu.dockedTier();
        Component status = tier == null ? Component.translatable("screen.nerostorage.station.empty")
                : Component.translatable("screen.nerostorage.station.slots", tier.slots());
        Gui.text(g, this.font, status, x + 8, y + 84, Gui.TEXT_2);
        ItemStack battery = PackModuleSet.fitted(this.menu.docked(), PackModuleKind.BATTERY);
        if (!battery.isEmpty()) {
            String charge = Component.translatable("screen.nerostorage.station.battery",
                    Gui.shortCount(StorageComponents.batteryCharge(battery)),
                    Gui.shortCount(NeroStorageConfig.batteryCapacity())).getString();
            Gui.text(g, this.font, charge, x + W - 8 - this.font.width(charge), y + 84, Gui.ACCENT);
        }
    }

    private void drawOverlays(GuiGraphicsExtractor g, int mx, int my) {
        int x = this.leftPos;
        int y = this.topPos;
        if (Gui.inside(mx, my, x + BUTTON_X, y + UPGRADE_Y, BUTTON_W, BUTTON_H)) {
            List<Component> lines = new ArrayList<>();
            lines.add(Component.translatable("screen.nerostorage.station.upgrade"));
            PackTier tier = this.menu.dockedTier();
            StationRules.Cost cost = tier == null ? null : StationRules.cost(tier).orElse(null);
            if (cost != null) {
                lines.add(Component.translatable("screen.nerostorage.station.upgrade.to",
                        Component.translatable("item.nerostorage." + cost.to().id())));
                lines.add(Component.translatable("screen.nerostorage.station.upgrade.needs",
                        Component.translatable(StationRules.materialKey(cost.template())),
                        Component.translatable(StationRules.materialKey(cost.addition()))));
            }
            lines.add(Component.translatable("screen.nerostorage.station.upgrade.state."
                    + this.menu.upgradeState().name().toLowerCase(java.util.Locale.ROOT)));
            Gui.tooltip(g, this.font, lines, mx, my);
        } else if (Gui.inside(mx, my, x + BUTTON_X, y + OPEN_Y, BUTTON_W, BUTTON_H)) {
            Gui.tooltip(g, this.font, List.of(Component.translatable("screen.nerostorage.station.open"),
                    Component.translatable("screen.nerostorage.station.open.hint")), mx, my);
        } else if (Gui.inside(mx, my, x + CLEAR_X, y + SWATCH_Y, CLEAR_W, CLEAR_H)) {
            Gui.tooltip(g, this.font, List.of(Component.translatable("screen.nerostorage.station.clear")), mx, my);
        } else {
            List<PackDye.Swatch> palette = PackStationMenu.palette();
            for (int i = 0; i < palette.size(); i++) {
                if (Gui.inside(mx, my, x + swatchX(i), y + swatchY(i), SWATCH, SWATCH)) {
                    PackDye.Swatch swatch = palette.get(i);
                    Gui.tooltip(g, this.font, List.of(Component.translatableWithFallback(swatch.langKey(), swatch.id()),
                            Component.translatable("screen.nerostorage.station.swatch.hint")), mx, my);
                }
            }
        }
    }

    private void drawLabels(GuiGraphicsExtractor g) {
        Gui.text(g, this.font, this.title, 8, 6, Gui.TEXT);
        Gui.text(g, this.font, this.playerInventoryTitle, 8, PackStationMenu.INVENTORY_Y - 11, Gui.TEXT_2);
    }

    private void press(int button) {
        if (this.minecraft != null && this.minecraft.gameMode != null) {
            this.minecraft.gameMode.handleInventoryButtonClick(this.menu.containerId, button);
        }
    }

    private boolean click(double mx, double my, int button) {
        if (button != InputConstants.MOUSE_BUTTON_LEFT) {
            return false;
        }
        int x = this.leftPos;
        int y = this.topPos;
        if (Gui.inside(mx, my, x + BUTTON_X, y + UPGRADE_Y, BUTTON_W, BUTTON_H)) {
            this.press(PackStationMenu.BUTTON_UPGRADE);
            return true;
        }
        if (Gui.inside(mx, my, x + BUTTON_X, y + OPEN_Y, BUTTON_W, BUTTON_H)) {
            this.press(PackStationMenu.BUTTON_OPEN);
            return true;
        }
        if (Gui.inside(mx, my, x + CLEAR_X, y + SWATCH_Y, CLEAR_W, CLEAR_H)) {
            this.press(PackStationMenu.BUTTON_CLEAR);
            return true;
        }
        int count = PackStationMenu.palette().size();
        for (int i = 0; i < count; i++) {
            if (Gui.inside(mx, my, x + swatchX(i), y + swatchY(i), SWATCH, SWATCH)) {
                this.press(PackStationMenu.BUTTON_SWATCH + i);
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
