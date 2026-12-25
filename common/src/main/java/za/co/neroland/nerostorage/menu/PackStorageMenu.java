package za.co.neroland.nerostorage.menu;

import java.util.ArrayList;
import java.util.List;

import org.jetbrains.annotations.Nullable;

import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.inventory.SimpleContainerData;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

import za.co.neroland.nerolandcore.upgrade.HintedSlot;
import za.co.neroland.nerolandcore.upgrade.UpgradeHints;
import za.co.neroland.nerolandcore.upgrade.UpgradeType;

import za.co.neroland.nerostorage.content.StorageComponents;
import za.co.neroland.nerostorage.pack.BackSlots;
import za.co.neroland.nerostorage.pack.PackContainer;
import za.co.neroland.nerostorage.pack.PackModuleContainer;
import za.co.neroland.nerostorage.pack.PackModuleSet;
import za.co.neroland.nerostorage.pack.PackUplink;
import za.co.neroland.nerostorage.registry.ModMenus;
import za.co.neroland.nerostorage.storage.FilterRules;
import za.co.neroland.nerostorage.storage.PackModuleKind;
import za.co.neroland.nerostorage.storage.PackModuleRules;
import za.co.neroland.nerostorage.storage.PackTier;
import za.co.neroland.nerostorage.storage.SlotLocks;
import za.co.neroland.nerostorage.storage.UplinkRules;

/**
 * A field pack's menu: the shared storage menu plus the module tab. The tab holds the pack's module slots (one to four
 * by tier, Core hover hints) and the Pickup and Void Filter ghost lists; the client switches between storage and tab,
 * the server keeps every slot live. Module settings and ghost entries change only through menu buttons, checked like
 * every other storage button.
 */
public final class PackStorageMenu extends StorageMenu {

    public static final int BUTTON_MAGNET = 100;
    public static final int BUTTON_PICKUP_DENY = 101;
    public static final int BUTTON_PICKUP_MATCH = 102;
    public static final int BUTTON_VOID_MATCH = 103;
    /** Pickup ghost entries are {@code BUTTON_PICKUP_GHOST + i}, then void ghosts; the last is 121. */
    public static final int BUTTON_PICKUP_GHOST = 104;
    public static final int BUTTON_VOID_GHOST = BUTTON_PICKUP_GHOST + PackModuleRules.FILTER_SLOTS;

    public static final int BUTTON_UPLINK = 122;
    public static final int BUTTON_SEND = 123;

    private final PackTier tier;
    private final Container modules;
    @Nullable
    private final PackModuleContainer server;
    private final ContainerData settings;
    private final int firstModuleSlot;
    private boolean moduleTab;

    public static PackStorageMenu client(PackTier tier, int id, Inventory inventory) {
        return new PackStorageMenu(tier, id, inventory, new SimpleContainer(tier.slots()),
                new SimpleContainerData(SlotLocks.words(tier.slots())), null, -1,
                new SimpleContainer(PackModuleContainer.size(tier)), null, new SimpleContainerData(2));
    }

    public static PackStorageMenu server(PackTier tier, int id, Inventory inventory, PackContainer pack,
            PackModuleContainer modules) {
        return new PackStorageMenu(tier, id, inventory, pack, new LockData(pack.locks()), pack, pack.inventoryIndex(),
                modules, modules, new SettingsData(modules, inventory.player));
    }

    @SuppressWarnings("this-escape")
    private PackStorageMenu(PackTier tier, int id, Inventory inventory, Container pack, ContainerData locks,
            @Nullable SlotStore store, int fixed, Container modules, @Nullable PackModuleContainer server,
            ContainerData settings) {
        super(ModMenus.pack(tier), tier.rows(), id, inventory, pack, locks, store, fixed);
        this.tier = tier;
        this.modules = modules;
        this.server = server;
        this.settings = settings;
        this.firstModuleSlot = this.slots.size();
        int count = PackModuleRules.slots(tier);
        for (int i = 0; i < count; i++) {
            this.addSlot(new ModuleSlot(this, i, SLOT_X + i * 18, SLOT_Y));
        }
        int pickupY = SLOT_Y + PackModuleRules.filterRow(tier, false) * 18;
        int voidY = SLOT_Y + PackModuleRules.filterRow(tier, true) * 18;
        for (int i = 0; i < PackModuleRules.FILTER_SLOTS; i++) {
            this.addSlot(new GhostSlot(this, count + i, SLOT_X + i * 18, pickupY, PackModuleKind.PICKUP_FILTER));
        }
        for (int i = 0; i < PackModuleRules.FILTER_SLOTS; i++) {
            this.addSlot(new GhostSlot(this, count + PackModuleRules.FILTER_SLOTS + i, SLOT_X + i * 18, voidY,
                    PackModuleKind.VOID_FILTER));
        }
        this.addDataSlots(settings);
    }

    public PackTier tier() {
        return this.tier;
    }

    /** Client: whether the module tab is shown instead of the pack's slots. */
    public boolean moduleTab() {
        return this.moduleTab;
    }

    public void setModuleTab(boolean on) {
        this.moduleTab = on;
    }

    @Override
    protected boolean storageVisible() {
        return !this.moduleTab;
    }

    /** The menu slot index of the first module slot. */
    public int firstModuleSlot() {
        return this.firstModuleSlot;
    }

    public int moduleSlotCount() {
        return PackModuleRules.slots(this.tier);
    }

    /** The menu slot index of a ghost entry (container index past the module slots). */
    public int ghostMenuSlot(boolean voidFilter, int i) {
        return this.firstModuleSlot + this.moduleSlotCount() + (voidFilter ? PackModuleRules.FILTER_SLOTS : 0) + i;
    }

    /** Whether a module kind sits in one of this pack's module slots (client: the synced slots). */
    public boolean fitted(PackModuleKind kind) {
        for (int i = 0; i < this.moduleSlotCount(); i++) {
            if (PackModuleSet.kindOf(this.modules.getItem(i)) == kind) {
                return true;
            }
        }
        return false;
    }

    public boolean magnetOn() {
        return (this.settings.get(0) & 1) != 0;
    }

    public boolean pickupDeny() {
        return (this.settings.get(0) & 2) != 0;
    }

    public FilterRules.Match pickupMatch() {
        return FilterRules.Match.byOrdinal((this.settings.get(0) >> 2) & 3);
    }

    public FilterRules.Match voidMatch() {
        return FilterRules.Match.byOrdinal((this.settings.get(0) >> 4) & 3);
    }

    public boolean uplinkOn() {
        return (this.settings.get(0) & 64) != 0;
    }

    /** What the fitted Uplink Module's link does for this player. */
    public UplinkRules.State uplinkState() {
        return UplinkRules.State.byOrdinal(this.settings.get(1));
    }

    /** The fitted Battery Module, or an empty stack (client: the synced slots). */
    public ItemStack battery() {
        for (int i = 0; i < this.moduleSlotCount(); i++) {
            if (PackModuleSet.kindOf(this.modules.getItem(i)) == PackModuleKind.BATTERY) {
                return this.modules.getItem(i);
            }
        }
        return ItemStack.EMPTY;
    }

    /** Server: the open module view, which owns the modules while this menu is open. */
    @Nullable
    public PackModuleContainer moduleView() {
        return this.server;
    }

    @Override
    protected int inventoryEnd() {
        return this.firstModuleSlot;
    }

    @Override
    protected boolean extraButton(ServerPlayer player, int id) {
        PackModuleContainer modules = this.server;
        if (modules == null) {
            return false;
        }
        switch (id) {
            case BUTTON_MAGNET -> modules.toggleMagnet();
            case BUTTON_PICKUP_DENY -> modules.togglePickupDeny();
            case BUTTON_PICKUP_MATCH -> modules.cyclePickupMatch();
            case BUTTON_VOID_MATCH -> modules.cycleVoidMatch();
            case BUTTON_UPLINK -> modules.toggleUplink();
            case BUTTON_SEND -> {
                // Only the pack on the back: the module works nowhere else.
                if (modules.stack() != BackSlots.worn(player)) {
                    return false;
                }
                PackUplink.sendContents(player);
            }
            default -> {
                int index = id - BUTTON_PICKUP_GHOST;
                if (index < 0 || index >= 2 * PackModuleRules.FILTER_SLOTS) {
                    return false;
                }
                ItemStack carried = this.getCarried();
                if (!carried.isEmpty() && StorageComponents.refusedInStorage(carried)) {
                    return false;
                }
                modules.setGhost(modules.pickupStart() + index, carried);
            }
        }
        this.broadcastChanges();
        return true;
    }

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        int moduleEnd = this.firstModuleSlot + this.moduleSlotCount();
        if (index >= moduleEnd) {
            return ItemStack.EMPTY;
        }
        Slot slot = this.slots.get(index);
        if (index >= this.firstModuleSlot) {
            if (!slot.hasItem()) {
                return ItemStack.EMPTY;
            }
            ItemStack stack = slot.getItem();
            ItemStack copy = stack.copy();
            int size = this.storageSlots();
            if (!this.moveItemStackTo(stack, size, size + 36, true)) {
                return ItemStack.EMPTY;
            }
            slot.setChanged();
            return copy;
        }
        if (index >= this.storageSlots() && slot.hasItem() && PackModuleSet.kindOf(slot.getItem()) != null) {
            ItemStack stack = slot.getItem();
            ItemStack copy = stack.copy();
            if (this.moveItemStackTo(stack, this.firstModuleSlot, moduleEnd, false)) {
                if (stack.isEmpty()) {
                    slot.set(ItemStack.EMPTY);
                } else {
                    slot.setChanged();
                }
                return copy;
            }
        }
        return super.quickMoveStack(player, index);
    }

    @Override
    public boolean canTakeItemForPickAll(ItemStack stack, Slot slot) {
        return !(slot instanceof GhostSlot) && super.canTakeItemForPickAll(stack, slot);
    }

    @Override
    public boolean canDragTo(Slot slot) {
        return !(slot instanceof GhostSlot) && super.canDragTo(slot);
    }

    /** A module slot: one NeroStorage pack module or Core Speed or Range Module; a unique module fits once. */
    static final class ModuleSlot extends Slot implements HintedSlot {
        private final PackStorageMenu menu;

        ModuleSlot(PackStorageMenu menu, int index, int x, int y) {
            //? if >=26.4 {
            super(menu.modules, index, x, y, Slot.Section.CONTAINER);
            //?} else {
            /*super(menu.modules, index, x, y);
            *///?}
            this.menu = menu;
        }

        @Override
        public boolean isActive() {
            return this.menu.moduleTab;
        }

        @Override
        public boolean mayPlace(ItemStack stack) {
            List<PackModuleKind> others = new ArrayList<>();
            for (int i = 0; i < this.menu.moduleSlotCount(); i++) {
                if (i != this.getContainerSlot()) {
                    PackModuleKind kind = PackModuleSet.kindOf(this.container.getItem(i));
                    if (kind != null) {
                        others.add(kind);
                    }
                }
            }
            return PackModuleRules.mayInstall(PackModuleSet.kindOf(stack), others);
        }

        @Override
        public int getMaxStackSize() {
            return 1;
        }

        @Override
        public List<Component> slotHint() {
            return UpgradeHints.builder(Component.translatable("screen.nerostorage.pack.module_slot"))
                    .accepts(Component.translatable("item.nerostorage.magnet_module"))
                    .accepts(Component.translatable("item.nerostorage.pickup_filter_module"))
                    .accepts(Component.translatable("item.nerostorage.void_filter_module"))
                    .accepts(Component.translatable("item.nerostorage.refill_module"))
                    .accepts(Component.translatable("item.nerostorage.compactor_module"))
                    .accepts(Component.translatable("item.nerostorage.battery_module"))
                    .accepts(Component.translatable("item.nerostorage.uplink_module"))
                    .accepts(UpgradeType.RANGE, UpgradeType.SPEED)
                    .note(Component.translatable("screen.nerostorage.pack.module_slot.note"))
                    .build();
        }
    }

    /** A filter entry: shows an item, holds none. Set and cleared through menu buttons. */
    public static final class GhostSlot extends Slot {
        private final PackStorageMenu menu;
        private final PackModuleKind filter;

        GhostSlot(PackStorageMenu menu, int index, int x, int y, PackModuleKind filter) {
            //? if >=26.4 {
            super(menu.modules, index, x, y, Slot.Section.CONTAINER);
            //?} else {
            /*super(menu.modules, index, x, y);
            *///?}
            this.menu = menu;
            this.filter = filter;
        }

        public boolean voidFilter() {
            return this.filter == PackModuleKind.VOID_FILTER;
        }

        @Override
        public boolean isActive() {
            if (!this.menu.moduleTab || !this.menu.fitted(this.filter)) {
                return false;
            }
            // A Satchel shows its one fitted filter on the shared row.
            return !(this.filter == PackModuleKind.VOID_FILTER
                    && PackModuleRules.filterRow(this.menu.tier, true) == PackModuleRules.filterRow(this.menu.tier, false)
                    && this.menu.fitted(PackModuleKind.PICKUP_FILTER));
        }

        @Override
        public boolean mayPlace(ItemStack stack) {
            return false;
        }

        @Override
        public boolean mayPickup(Player player) {
            return false;
        }
    }

    /** The module settings word, read live from the open module container, and the uplink's state (once a second). */
    static final class SettingsData implements ContainerData {
        private final PackModuleContainer modules;

        private final Player player;
        private int uplink = UplinkRules.State.UNLINKED.ordinal();
        private int checked = Integer.MIN_VALUE;

        SettingsData(PackModuleContainer modules, Player player) {
            this.modules = modules;
            this.player = player;
        }

        private int uplink() {
            if (this.player instanceof ServerPlayer server && (this.checked == Integer.MIN_VALUE
                    || server.tickCount - this.checked >= UplinkRules.RETRY_TICKS || server.tickCount < this.checked)) {
                this.checked = server.tickCount;
                int slot = this.modules.find(PackModuleKind.UPLINK);
                int range = 0;
                for (int i = 0; i < this.modules.moduleSlots(); i++) {
                    if (PackModuleSet.kindOf(this.modules.getItem(i)) == PackModuleKind.RANGE) {
                        range++;
                    }
                }
                this.uplink = slot < 0 ? UplinkRules.State.UNLINKED.ordinal() : PackUplink.state(server,
                        StorageComponents.uplinkTarget(this.modules.getItem(slot)), range).ordinal();
            }
            return this.uplink;
        }

        @Override
        public int get(int index) {
            return index == 0 ? this.modules.settings() : this.uplink();
        }

        @Override
        public void set(int index, int value) {
        }

        @Override
        public int getCount() {
            return 2;
        }
    }
}
