package za.co.neroland.nerostorage.station;

import java.util.ArrayList;
import java.util.List;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.TagKey;
import net.minecraft.world.Container;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.DyeItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;

import za.co.neroland.nerolandcore.palette.Finish;
import za.co.neroland.nerolandcore.palette.PaletteRegistry;

import za.co.neroland.nerostorage.block.StorageBlock;
import za.co.neroland.nerostorage.content.PackColour;
import za.co.neroland.nerostorage.item.PackItem;
import za.co.neroland.nerostorage.menu.MenuOpener;
import za.co.neroland.nerostorage.registry.ModItems;
import za.co.neroland.nerostorage.registry.ModMenus;
import za.co.neroland.nerostorage.storage.ClickLimiter;
import za.co.neroland.nerostorage.storage.PackDye;
import za.co.neroland.nerostorage.storage.PackTier;
import za.co.neroland.nerostorage.storage.StationRules;

/**
 * The Pack Station screen: the dock, the two upgrade material slots (the smithing recipe's template and addition),
 * a dye slot and the palette. Buttons: {@link #BUTTON_UPGRADE}, {@link #BUTTON_OPEN} (the docked pack's own screen,
 * with its Modules tab), {@link #BUTTON_CLEAR} and {@link #BUTTON_SWATCH} + index. Every button is checked on the
 * server against the open menu, reach, claims and a rate limit. Materials are returned when the screen closes.
 */
public class PackStationMenu extends AbstractContainerMenu {

    public static final int BUTTON_UPGRADE = 0;
    public static final int BUTTON_OPEN = 1;
    public static final int BUTTON_CLEAR = 2;
    public static final int BUTTON_SWATCH = 10;

    public static final int DOCK_X = 26;
    public static final int DOCK_Y = 26;
    public static final int TEMPLATE_X = 62;
    public static final int ADDITION_X = 80;
    public static final int MATERIAL_Y = 26;
    public static final int DYE_X = 8;
    public static final int DYE_Y = 62;
    public static final int INVENTORY_Y = 106;
    public static final int SLOT_DOCK = 0;
    public static final int SLOT_TEMPLATE = 1;
    public static final int SLOT_ADDITION = 2;
    public static final int SLOT_DYE = 3;
    private static final int OWN_SLOTS = 4;

    private final Container dockSlot;
    private final SimpleContainer materials = new SimpleContainer(3);
    @Nullable
    private final PackStationBlockEntity station;
    private final ClickLimiter limiter = new ClickLimiter();

    public static PackStationMenu client(int id, Inventory inventory) {
        return new PackStationMenu(id, inventory, new SimpleContainer(1), null);
    }

    public static MenuProvider provider(PackStationBlockEntity station) {
        return new SimpleMenuProvider((id, inventory, player) -> new PackStationMenu(id, inventory,
                new DockContainer(station), station), Component.translatable("block.nerostorage.pack_station"));
    }

    @SuppressWarnings("this-escape")
    protected PackStationMenu(int id, Inventory inventory, Container dockSlot, @Nullable PackStationBlockEntity station) {
        super(ModMenus.PACK_STATION.get(), id);
        this.dockSlot = dockSlot;
        this.station = station;
        this.addSlot(new FilteredSlot(dockSlot, 0, DOCK_X, DOCK_Y, s -> s.getItem() instanceof PackItem, 1));
        this.addSlot(new FilteredSlot(this.materials, 0, TEMPLATE_X, MATERIAL_Y, s -> true, 64));
        this.addSlot(new FilteredSlot(this.materials, 1, ADDITION_X, MATERIAL_Y, s -> true, 64));
        this.addSlot(new FilteredSlot(this.materials, 2, DYE_X, DYE_Y, s -> s.getItem() instanceof DyeItem, 64));
        for (int row = 0; row < 3; row++) {
            for (int col = 0; col < 9; col++) {
                //? if >=26.4 {
                this.addSlot(new Slot(inventory, 9 + row * 9 + col, 8 + col * 18, INVENTORY_Y + row * 18, Slot.Section.INVENTORY));
                //?} else {
                /*this.addSlot(new Slot(inventory, 9 + row * 9 + col, 8 + col * 18, INVENTORY_Y + row * 18));
                *///?}
            }
        }
        for (int col = 0; col < 9; col++) {
            //? if >=26.4 {
            this.addSlot(new Slot(inventory, col, 8 + col * 18, INVENTORY_Y + 58, Slot.Section.HOTBAR));
            //?} else {
            /*this.addSlot(new Slot(inventory, col, 8 + col * 18, INVENTORY_Y + 58));
            *///?}
        }
    }

    /** Neroland Core's shared palette as the station shows it (the same on both sides). */
    public static List<PackDye.Swatch> palette() {
        List<PackDye.Swatch> finishes = new ArrayList<>();
        for (Finish finish : PaletteRegistry.all()) {
            finishes.add(new PackDye.Swatch(finish.id().toString(), finish.rgb()));
        }
        return PackDye.palette(finishes);
    }

    /** The docked pack (synced through the dock slot), or empty. */
    public ItemStack docked() {
        return this.slots.get(SLOT_DOCK).getItem();
    }

    @Nullable
    public PackTier dockedTier() {
        return this.docked().getItem() instanceof PackItem pack ? pack.tier() : null;
    }

    /** Whether an item satisfies a recipe ingredient ({@code #tag} or an item id). */
    public static boolean matches(String ingredient, ItemStack stack) {
        if (stack.isEmpty()) {
            return false;
        }
        if (ingredient.startsWith("#")) {
            TagKey<Item> tag = TagKey.create(Registries.ITEM, Identifier.parse(ingredient.substring(1)));
            return stack.getItem().builtInRegistryHolder().is(tag);
        }
        return BuiltInRegistries.ITEM.getKey(stack.getItem()).toString().equals(ingredient);
    }

    public StationRules.Upgrade upgradeState() {
        PackTier tier = this.dockedTier();
        StationRules.Cost cost = tier == null ? null : StationRules.cost(tier).orElse(null);
        return StationRules.upgrade(tier, cost != null && matches(cost.template(), this.slots.get(SLOT_TEMPLATE).getItem()),
                cost != null && matches(cost.addition(), this.slots.get(SLOT_ADDITION).getItem()));
    }

    @Override
    public boolean clickMenuButton(Player player, int id) {
        PackStationBlockEntity station = this.station;
        if (station == null || !(player instanceof ServerPlayer server) || !this.stillValid(player)
                || !StorageBlock.mayUse(player, station.getLevel(), station.getBlockPos())
                || !this.limiter.tryAcquire(player.level().getGameTime(), 1)) {
            return false;
        }
        if (id == BUTTON_UPGRADE) {
            return this.upgrade(server, station);
        }
        if (id == BUTTON_OPEN) {
            MenuProvider menu = station.dock().menu();
            if (menu == null) {
                return false;
            }
            MenuOpener.open(server, menu);
            return true;
        }
        if (id == BUTTON_CLEAR || id >= BUTTON_SWATCH) {
            return this.recolour(server, station, id == BUTTON_CLEAR ? -1 : id - BUTTON_SWATCH);
        }
        return false;
    }

    private boolean upgrade(ServerPlayer player, PackStationBlockEntity station) {
        if (this.upgradeState() != StationRules.Upgrade.DONE) {
            return false;
        }
        ItemStack docked = station.dock().stack();
        PackTier tier = ((PackItem) docked.getItem()).tier();
        Item next = ModItems.pack(StationRules.cost(tier).orElseThrow().to());
        //? if >=1.20.5 {
        ItemStack upgraded = new ItemStack(next.builtInRegistryHolder(), 1, docked.getComponentsPatch());
        //?} else {
        /*ItemStack upgraded = new ItemStack(next);
        upgraded.setTag(docked.getTag() == null ? null : docked.getTag().copy());
        *///?}
        this.slots.get(SLOT_TEMPLATE).remove(1);
        this.slots.get(SLOT_ADDITION).remove(1);
        station.setDocked(upgraded);
        player.level().playSound(null, station.getBlockPos(), SoundEvents.SMITHING_TABLE_USE, SoundSource.BLOCKS,
                1.0F, 1.0F);
        this.broadcastChanges();
        za.co.neroland.nerostorage.progression.StorageMilestones.record(player, za.co.neroland.nerostorage.progression.StorageMilestones.FIRST_UPGRADE);
        return true;
    }

    private boolean recolour(ServerPlayer player, PackStationBlockEntity station, int index) {
        ItemStack docked = station.dock().stack();
        List<PackDye.Swatch> palette = palette();
        Slot dye = this.slots.get(SLOT_DYE);
        PackDye.Recolour result = PackDye.recolour(!station.dock().isEmpty(), index, palette, dye.hasItem(),
                PackColour.get(docked));
        switch (result) {
            case DYE -> {
                dye.remove(1);
                PackColour.set(docked, palette.get(index).rgb());
            }
            case CLEAR -> PackColour.set(docked, null);
            case NO_DYE -> {
                StorageBlock.actionBar(player, Component.translatable("nerostorage.station.no_dye"));
                return false;
            }
            default -> {
                return false;
            }
        }
        station.setChanged();
        player.level().playSound(null, station.getBlockPos(), SoundEvents.DYE_USE, SoundSource.BLOCKS, 1.0F, 1.0F);
        this.broadcastChanges();
        return true;
    }

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        Slot slot = this.slots.get(index);
        if (!slot.hasItem()) {
            return ItemStack.EMPTY;
        }
        ItemStack stack = slot.getItem();
        ItemStack copy = stack.copy();
        int end = this.slots.size();
        if (index < OWN_SLOTS) {
            if (!this.moveItemStackTo(stack, OWN_SLOTS, end, true)) {
                return ItemStack.EMPTY;
            }
        } else if (stack.getItem() instanceof PackItem) {
            if (!this.moveItemStackTo(stack, SLOT_DOCK, SLOT_DOCK + 1, false)) {
                return ItemStack.EMPTY;
            }
        } else if (stack.getItem() instanceof DyeItem) {
            if (!this.moveItemStackTo(stack, SLOT_DYE, SLOT_DYE + 1, false)) {
                return ItemStack.EMPTY;
            }
        } else if (!this.moveItemStackTo(stack, SLOT_TEMPLATE, SLOT_ADDITION + 1, false)) {
            return ItemStack.EMPTY;
        }
        if (stack.isEmpty()) {
            slot.set(ItemStack.EMPTY);
        } else {
            slot.setChanged();
        }
        return copy;
    }

    @Override
    public boolean stillValid(Player player) {
        return this.station == null || (!this.station.isRemoved() && this.station.stillValid(player));
    }

    @Override
    public void removed(Player player) {
        super.removed(player);
        if (this.station != null) {
            this.clearContainer(player, this.materials);
        }
    }

    /** A slot that takes only what {@code accepts} allows, up to {@code max}. */
    static final class FilteredSlot extends Slot {
        private final java.util.function.Predicate<ItemStack> accepts;
        private final int max;

        FilteredSlot(Container container, int index, int x, int y, java.util.function.Predicate<ItemStack> accepts,
                int max) {
            //? if >=26.4 {
            super(container, index, x, y, Slot.Section.CONTAINER);
            //?} else {
            /*super(container, index, x, y);
            *///?}
            this.accepts = accepts;
            this.max = max;
        }

        @Override
        public boolean mayPlace(ItemStack stack) {
            return this.accepts.test(stack);
        }

        @Override
        public int getMaxStackSize() {
            return this.max;
        }
    }

    /** The station's dock as a one-slot container (the pack itself, never a copy). */
    static final class DockContainer implements Container {
        private final PackStationBlockEntity station;

        DockContainer(PackStationBlockEntity station) {
            this.station = station;
        }

        @Override
        public int getContainerSize() {
            return 1;
        }

        @Override
        public boolean isEmpty() {
            return this.station.dock().isEmpty();
        }

        @Override
        public ItemStack getItem(int slot) {
            return this.station.dock().stack();
        }

        @Override
        public ItemStack removeItem(int slot, int amount) {
            return amount <= 0 ? ItemStack.EMPTY : this.removeItemNoUpdate(slot);
        }

        @Override
        public ItemStack removeItemNoUpdate(int slot) {
            ItemStack out = this.station.dock().stack();
            this.station.setDocked(ItemStack.EMPTY);
            return out;
        }

        @Override
        public void setItem(int slot, ItemStack stack) {
            this.station.setDocked(stack);
        }

        @Override
        public int getMaxStackSize() {
            return 1;
        }

        @Override
        public void setChanged() {
            this.station.setChanged();
        }

        @Override
        public boolean stillValid(Player player) {
            return this.station.stillValid(player);
        }

        @Override
        public void clearContent() {
            this.station.setDocked(ItemStack.EMPTY);
        }
    }
}
