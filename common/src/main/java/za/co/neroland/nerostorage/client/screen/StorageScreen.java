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

import za.co.neroland.nerolandcore.client.UpgradeSlotTooltip;

import za.co.neroland.nerostorage.config.NeroStorageConfig;
import za.co.neroland.nerostorage.content.Stacks;
import za.co.neroland.nerostorage.content.StorageComponents;
import za.co.neroland.nerostorage.menu.PackStorageMenu;
import za.co.neroland.nerostorage.menu.StorageMenu;
import za.co.neroland.nerostorage.shared.SharedMenu;
import za.co.neroland.nerostorage.storage.BatteryRules;
import za.co.neroland.nerostorage.storage.PackModuleKind;
import za.co.neroland.nerostorage.storage.PackModuleRules;
import za.co.neroland.nerostorage.storage.SearchFilter;
import za.co.neroland.nerostorage.storage.UplinkRules;

/**
 * The shared storage screen of every Freight Crate, field pack, pouch, locker, Drop Box and Supply Cache: search (dims what does not match), sort by name,
 * count or mod, quick-stack to nearby storage and slot locks; for a pack also the module tab (module slots with Core's
 * hover hints, the two filter lists and the module switches). Every action is a vanilla menu button the server checks;
 * the search and the tab are client only. Client only.
 */
public class StorageScreen extends AbstractContainerScreen<StorageMenu> {

    private static final int W = 176;
    private static final int BUTTON_W = 20;
    private static final int BUTTON_H = 16;
    private static final int SEARCH_X = 82;
    private static final int SEARCH_W = 86;

    private static final String[] LABELS = {"screen.nerostorage.sort.name", "screen.nerostorage.sort.count",
            "screen.nerostorage.sort.mod", "screen.nerostorage.quick_stack", "screen.nerostorage.lock_mode"};
    /** The module tab button, then the module switches (packs only; a switch shows while its module is fitted). */
    private static final int TAB = 5;
    private static final int MAGNET = TAB + 1;
    private static final int PICKUP_LIST = TAB + 2;
    private static final int PICKUP_MATCH = TAB + 3;
    private static final int VOID_MATCH = TAB + 4;
    private static final int UPLINK = TAB + 5;
    private static final int SEND = TAB + 6;
    private static final int GHOST_TINT = 0x60101216;
    private static final int PICKUP_EDGE = 0xFFFFA940;
    private static final int VOID_EDGE = 0xFFC478FF;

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

    /** Shown buttons follow each other without gaps. */
    private int buttonY(int index) {
        int row = 0;
        for (int i = 0; i < index; i++) {
            if (this.buttonShown(i)) {
                row++;
            }
        }
        return this.topPos + 4 + row * (BUTTON_H + 2);
    }

    private PackStorageMenu pack() {
        return this.menu instanceof PackStorageMenu pack ? pack : null;
    }

    /** Whether this is a Drop Box or Supply Cache whose settings the player may open. */
    private boolean settings() {
        return this.menu instanceof SharedMenu shared && shared.maySettings();
    }

    private boolean moduleTab() {
        PackStorageMenu pack = this.pack();
        return pack != null && pack.moduleTab();
    }

    /** How many side buttons show: the five storage ones, then for a pack the tab and the fitted modules' switches. */
    private int buttonCount() {
        PackStorageMenu pack = this.pack();
        if (pack == null) {
            return this.settings() ? TAB + 1 : LABELS.length;
        }
        return pack.moduleTab() ? SEND + 1 : TAB + 1;
    }

    private boolean buttonShown(int i) {
        PackStorageMenu pack = this.pack();
        if (i < TAB) {
            return true;
        }
        if (pack == null) {
            return i == TAB && this.settings();
        }
        return switch (i) {
            case TAB -> true;
            case MAGNET -> pack.moduleTab() && pack.fitted(PackModuleKind.MAGNET);
            case PICKUP_LIST, PICKUP_MATCH -> pack.moduleTab() && pack.fitted(PackModuleKind.PICKUP_FILTER);
            case VOID_MATCH -> pack.moduleTab() && pack.fitted(PackModuleKind.VOID_FILTER);
            case UPLINK, SEND -> pack.moduleTab() && pack.fitted(PackModuleKind.UPLINK);
            default -> false;
        };
    }

    private String buttonKey(int i) {
        return switch (i) {
            case TAB -> this.settings() ? "screen.nerostorage.settings" : "screen.nerostorage.modules";
            case MAGNET -> "screen.nerostorage.magnet";
            case PICKUP_LIST -> "screen.nerostorage.pickup_list";
            case PICKUP_MATCH -> "screen.nerostorage.pickup_match";
            case VOID_MATCH -> "screen.nerostorage.void_match";
            case UPLINK -> "screen.nerostorage.uplink";
            case SEND -> "screen.nerostorage.uplink_send";
            default -> LABELS[i];
        };
    }

    private String buttonShort(int i) {
        PackStorageMenu pack = this.pack();
        return switch (i) {
            case MAGNET -> Component.translatable(pack.magnetOn() ? "screen.nerostorage.on.short"
                    : "screen.nerostorage.off.short").getString();
            case UPLINK -> Component.translatable(pack.uplinkOn() ? "screen.nerostorage.on.short"
                    : "screen.nerostorage.off.short").getString();
            case PICKUP_LIST -> Component.translatable(pack.pickupDeny() ? "screen.nerostorage.pickup_list.deny.short"
                    : "screen.nerostorage.pickup_list.allow.short").getString();
            case PICKUP_MATCH -> Component.translatable("screen.nerostorage.match."
                    + pack.pickupMatch().name().toLowerCase(java.util.Locale.ROOT) + ".short").getString();
            case VOID_MATCH -> Component.translatable("screen.nerostorage.match."
                    + pack.voidMatch().name().toLowerCase(java.util.Locale.ROOT) + ".short").getString();
            default -> Component.translatable(this.buttonKey(i) + ".short").getString();
        };
    }

    /** The current state of a module switch, for its tooltip, or null. */
    private Component buttonState(int i) {
        PackStorageMenu pack = this.pack();
        return switch (i) {
            case MAGNET -> Component.translatable(pack.magnetOn() ? "screen.nerostorage.magnet.on"
                    : "screen.nerostorage.magnet.off");
            case PICKUP_LIST -> Component.translatable(pack.pickupDeny() ? "screen.nerostorage.pickup_list.deny"
                    : "screen.nerostorage.pickup_list.allow");
            case PICKUP_MATCH -> Component.translatable("screen.nerostorage.match."
                    + pack.pickupMatch().name().toLowerCase(java.util.Locale.ROOT));
            case VOID_MATCH -> Component.translatable("screen.nerostorage.match."
                    + pack.voidMatch().name().toLowerCase(java.util.Locale.ROOT));
            case UPLINK -> pack.uplinkOn() ? uplinkState(pack)
                    : Component.translatable("screen.nerostorage.uplink.off");
            case SEND -> uplinkState(pack);
            default -> null;
        };
    }

    private void drawBackground(GuiGraphicsExtractor g, int mx, int my) {
        int x = this.leftPos;
        int y = this.topPos;
        int h = height(this.menu);
        Gui.panel(g, x, y, W, h, Gui.PANEL, Gui.PANEL_EDGE);
        for (Slot slot : this.menu.slots) {
            if (!slot.isActive()) {
                continue;
            }
            if (slot instanceof PackStorageMenu.GhostSlot ghost) {
                int edge = ghost.voidFilter() ? VOID_EDGE : PICKUP_EDGE;
                g.fill(x + slot.x - 1, y + slot.y + 16, x + slot.x + 17, y + slot.y + 17, edge);
            }
            Gui.well(g, x + slot.x, y + slot.y);
        }
        int shown = 0;
        for (int i = 0; i < this.buttonCount(); i++) {
            if (this.buttonShown(i)) {
                shown++;
            }
        }
        Gui.panel(g, this.buttonX() - 2, y, BUTTON_W + 4, 4 + shown * (BUTTON_H + 2) + 2, Gui.PANEL,
                Gui.PANEL_EDGE);
        for (int i = 0; i < this.buttonCount(); i++) {
            if (!this.buttonShown(i)) {
                continue;
            }
            boolean hot = Gui.inside(mx, my, this.buttonX(), this.buttonY(i), BUTTON_W, BUTTON_H);
            boolean on = (i == 4 && this.lockMode) || (i == TAB && this.moduleTab())
                    || (i == MAGNET && this.pack().magnetOn()) || (i == UPLINK && this.pack().uplinkOn());
            Gui.button(g, this.font, this.buttonX(), this.buttonY(i), BUTTON_W, BUTTON_H, this.buttonShort(i), hot, on);
        }
        if (this.moduleTab()) {
            PackStorageMenu pack = this.pack();
            int filled = 0;
            for (int i = 0; i < pack.moduleSlotCount(); i++) {
                if (pack.getSlot(pack.firstModuleSlot() + i).hasItem()) {
                    filled++;
                }
            }
            if (filled == 0) {
                Gui.text(g, this.font, Gui.fit(this.font, Component.translatable("screen.nerostorage.modules.empty")
                        .getString(), W - 16 - pack.moduleSlotCount() * 18), x + 12 + pack.moduleSlotCount() * 18,
                        y + StorageMenu.SLOT_Y + 4, Gui.TEXT_2);
            }
            this.drawReadouts(g, pack);
        }
    }

    private static Component uplinkState(PackStorageMenu pack) {
        return Component.translatable("screen.nerostorage.uplink.state." + pack.uplinkState().key());
    }

    private int readoutX(PackStorageMenu pack) {
        return this.leftPos + 13 + pack.moduleSlotCount() * 18;
    }

    /** Beside the module slots: the Battery Module's charge with a bar, and what the Uplink Module's link does. */
    private void drawReadouts(GuiGraphicsExtractor g, PackStorageMenu pack) {
        int x = this.readoutX(pack);
        int width = this.leftPos + W - 9 - x;
        int y = this.topPos + StorageMenu.SLOT_Y - 1;
        ItemStack battery = pack.battery();
        boolean uplink = pack.fitted(PackModuleKind.UPLINK);
        if (!battery.isEmpty()) {
            long charge = StorageComponents.batteryCharge(battery);
            long capacity = NeroStorageConfig.batteryCapacity();
            int top = uplink ? y - 1 : y + 3;
            Gui.text(g, this.font, Gui.fit(this.font, Component.translatable("screen.nerostorage.battery.charge",
                    Gui.shortCount(charge), Gui.shortCount(capacity)).getString(), width), x, top, Gui.TEXT);
            g.fill(x, top + 8, x + width, top + 10, Gui.TRACK);
            g.fill(x, top + 8, x + BatteryRules.bar(charge, capacity, width), top + 10, Gui.ACCENT);
        }
        if (uplink) {
            boolean ready = pack.uplinkOn() && pack.uplinkState() == UplinkRules.State.READY;
            Component text = pack.uplinkOn() ? Component.translatable("screen.nerostorage.uplink.state."
                    + pack.uplinkState().key() + ".short") : Component.translatable("screen.nerostorage.uplink.off.short");
            Gui.text(g, this.font, Gui.fit(this.font, text.getString(), width), x, battery.isEmpty() ? y + 5 : y + 10,
                    ready ? Gui.ACCENT : Gui.TEXT_2);
        }
    }

    /** Drawn over the slots: search dimming and padlocks. */
    private void drawOverlays(GuiGraphicsExtractor g, int mx, int my) {
        int storage = this.moduleTab() ? 0 : this.menu.storageSlots();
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
        for (int i = 0; i < this.buttonCount(); i++) {
            if (this.buttonShown(i) && Gui.inside(mx, my, this.buttonX(), this.buttonY(i), BUTTON_W, BUTTON_H)) {
                String key = this.buttonKey(i);
                Component state = this.buttonState(i);
                Component hint = Component.translatable(key + ".hint");
                Gui.tooltip(g, this.font, state == null ? List.of(Component.translatable(key), hint)
                        : List.of(Component.translatable(key), state, hint), mx, my);
            }
        }
        if (this.moduleTab()) {
            this.drawModuleOverlays(g, mx, my);
        }
        if (this.lockMode && this.storageSlotAt(mx, my) >= 0) {
            Gui.tooltip(g, this.font, List.of(Component.translatable("screen.nerostorage.lock_mode.slot")), mx, my);
        }
    }

    private void drawModuleOverlays(GuiGraphicsExtractor g, int mx, int my) {
        PackStorageMenu pack = this.pack();
        for (Slot slot : this.menu.slots) {
            if (!(slot instanceof PackStorageMenu.GhostSlot ghost) || !slot.isActive()) {
                continue;
            }
            int sx = this.leftPos + slot.x;
            int sy = this.topPos + slot.y;
            if (slot.hasItem()) {
                g.fill(sx, sy, sx + 16, sy + 16, GHOST_TINT);
            }
            if (Gui.inside(mx, my, sx - 1, sy - 1, 18, 18) && !slot.hasItem()) {
                String key = ghost.voidFilter() ? "screen.nerostorage.void_filter" : "screen.nerostorage.pickup_filter";
                Gui.tooltip(g, this.font, List.of(Component.translatable(key),
                        Component.translatable(key + ".hint")), mx, my);
            }
        }
        ItemStack battery = pack.battery();
        int readout = this.readoutX(pack);
        boolean uplink = pack.fitted(PackModuleKind.UPLINK);
        int top = this.topPos + StorageMenu.SLOT_Y - 1;
        int width = this.leftPos + W - 9 - readout;
        if (!battery.isEmpty() && Gui.inside(mx, my, readout, top, width, uplink ? 9 : 18)) {
            Gui.tooltip(g, this.font, List.of(Component.translatable("item.nerostorage.battery_module"),
                    Component.translatable("tooltip.nerostorage.battery_module.charge",
                            String.format(java.util.Locale.ROOT, "%,d", StorageComponents.batteryCharge(battery)),
                            String.format(java.util.Locale.ROOT, "%,d", NeroStorageConfig.batteryCapacity())),
                    Component.translatable("tooltip.nerostorage.battery_module")), mx, my);
        } else if (uplink && Gui.inside(mx, my, readout, battery.isEmpty() ? top : top + 9, width,
                battery.isEmpty() ? 18 : 9)) {
            Gui.tooltip(g, this.font, List.of(Component.translatable("item.nerostorage.uplink_module"),
                    uplinkState(pack), Component.translatable("tooltip.nerostorage.uplink_module")), mx, my);
        }
        for (int i = 0; i < pack.moduleSlotCount(); i++) {
            Slot slot = pack.getSlot(pack.firstModuleSlot() + i);
            if (!slot.hasItem() && Gui.inside(mx, my, this.leftPos + slot.x - 1, this.topPos + slot.y - 1, 18, 18)) {
                UpgradeSlotTooltip.show(g, this.font, slot, mx, my);
            }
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
        if (this.moduleTab()) {
            return -1;
        }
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
        for (int i = 0; i < this.buttonCount(); i++) {
            if (this.buttonShown(i) && Gui.inside(mx, my, this.buttonX(), this.buttonY(i), BUTTON_W, BUTTON_H)) {
                switch (i) {
                    case 0 -> this.send(StorageMenu.BUTTON_SORT_NAME);
                    case 1 -> this.send(StorageMenu.BUTTON_SORT_COUNT);
                    case 2 -> this.send(StorageMenu.BUTTON_SORT_MOD);
                    case 3 -> this.send(StorageMenu.BUTTON_QUICK_STACK);
                    case 4 -> this.lockMode = !this.lockMode;
                    case TAB -> {
                        if (this.settings()) {
                            this.send(SharedMenu.BUTTON_SETTINGS);
                            return true;
                        }
                        this.pack().setModuleTab(!this.pack().moduleTab());
                        this.lockMode = false;
                    }
                    case MAGNET -> this.send(PackStorageMenu.BUTTON_MAGNET);
                    case PICKUP_LIST -> this.send(PackStorageMenu.BUTTON_PICKUP_DENY);
                    case PICKUP_MATCH -> this.send(PackStorageMenu.BUTTON_PICKUP_MATCH);
                    case UPLINK -> this.send(PackStorageMenu.BUTTON_UPLINK);
                    case SEND -> this.send(PackStorageMenu.BUTTON_SEND);
                    default -> this.send(PackStorageMenu.BUTTON_VOID_MATCH);
                }
                return true;
            }
        }
        if (this.moduleTab()) {
            PackStorageMenu pack = this.pack();
            for (int i = 0; i < PackModuleRules.FILTER_SLOTS; i++) {
                for (boolean voids : new boolean[] {false, true}) {
                    Slot slot = pack.getSlot(pack.ghostMenuSlot(voids, i));
                    if (slot.isActive() && Gui.inside(mx, my, this.leftPos + slot.x - 1, this.topPos + slot.y - 1,
                            18, 18)) {
                        this.send((voids ? PackStorageMenu.BUTTON_VOID_GHOST : PackStorageMenu.BUTTON_PICKUP_GHOST)
                                + i);
                        return true;
                    }
                }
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
