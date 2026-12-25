package za.co.neroland.nerostorage.shared;

import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Container;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.inventory.SimpleContainerData;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

import org.jetbrains.annotations.Nullable;

import za.co.neroland.nerostorage.block.StorageBlock;
import za.co.neroland.nerostorage.registry.ModMenus;
import za.co.neroland.nerostorage.storage.ClickLimiter;
import za.co.neroland.nerostorage.storage.SharedRules;

/** A Supply Cache for everyone but its owner: what the kit is, and one button that takes a whole one. */
public final class KitMenu extends AbstractContainerMenu {

    public static final int BUTTON_TAKE = 0;
    public static final int KIT_Y = 20;
    public static final int INVENTORY_Y = 92;

    /** Data words: has a kit, kits in stock, and the minutes to wait in two words (a word holds 15 bits). */
    private static final int WORDS = 4;
    private static final int WORD = 1 << 15;

    @Nullable
    private final SupplyCacheBlockEntity cache;
    private final ContainerData data;
    private final ClickLimiter limiter = new ClickLimiter();

    public static KitMenu client(int id, Inventory inventory) {
        return new KitMenu(id, inventory, new SimpleContainer(SharedRules.KIT_SLOTS), new SimpleContainerData(WORDS),
                null);
    }

    private KitMenu(int id, Inventory inventory, Container kit, ContainerData data,
            @Nullable SupplyCacheBlockEntity cache) {
        super(ModMenus.KIT.get(), id);
        this.cache = cache;
        this.data = data;
        for (int i = 0; i < SharedRules.KIT_SLOTS; i++) {
            this.addSlot(new InventorySlots.Shown(kit, i, 8 + i * 18, KIT_Y));
        }
        InventorySlots.add(this::addSlot, inventory, INVENTORY_Y);
        this.addDataSlots(data);
    }

    static MenuProvider provider(SupplyCacheBlockEntity cache) {
        return new SimpleMenuProvider((id, inventory, player) -> new KitMenu(id, inventory, new KitView(cache),
                new Live(cache, (ServerPlayer) player), cache), Component.translatable("block.nerostorage.supply_cache"));
    }

    public boolean hasKit() {
        return this.data.get(0) != 0;
    }

    public int kitsInStock() {
        return this.data.get(1);
    }

    public int minutesLeft() {
        return this.data.get(2) + this.data.get(3) * WORD;
    }

    @Override
    public boolean clickMenuButton(Player player, int id) {
        if (id != BUTTON_TAKE || this.cache == null || !(player instanceof ServerPlayer server)
                || !this.stillValid(player) || !this.limiter.tryAcquire(player.level().getGameTime(), 1)) {
            return false;
        }
        SupplyCacheBlockEntity.Outcome outcome = this.cache.give(server);
        StorageBlock.actionBar(player, Component.translatable("nerostorage.kit."
                + outcome.name().toLowerCase(java.util.Locale.ROOT)));
        return outcome == SupplyCacheBlockEntity.Outcome.GIVEN;
    }

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        return ItemStack.EMPTY;
    }

    @Override
    public boolean canTakeItemForPickAll(ItemStack stack, Slot slot) {
        return !(slot instanceof InventorySlots.Shown);
    }

    @Override
    public boolean stillValid(Player player) {
        return this.cache == null || this.cache.stillValid(player);
    }

    /** The words, read live for one viewer. */
    private record Live(SupplyCacheBlockEntity cache, ServerPlayer viewer) implements ContainerData {
        @Override
        public int get(int index) {
            return switch (index) {
                case 0 -> this.cache.hasKit() ? 1 : 0;
                case 1 -> Math.min(999, this.cache.kitsInStock());
                case 2 -> this.minutes() % WORD;
                default -> this.minutes() / WORD;
            };
        }

        private int minutes() {
            return SharedRecords.minutesToNextKit(this.viewer.level().getServer(), this.cache.sharedId(),
                    this.viewer.getUUID());
        }

        @Override
        public void set(int index, int value) {
        }

        @Override
        public int getCount() {
            return WORDS;
        }
    }
}
