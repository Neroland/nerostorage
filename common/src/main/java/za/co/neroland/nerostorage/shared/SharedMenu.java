package za.co.neroland.nerostorage.shared;

import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Container;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.inventory.DataSlot;
import net.minecraft.world.inventory.SimpleContainerData;

import org.jetbrains.annotations.Nullable;

import za.co.neroland.nerostorage.menu.SlotStore;
import za.co.neroland.nerostorage.menu.StorageMenu;
import za.co.neroland.nerostorage.registry.ModMenus;
import za.co.neroland.nerostorage.registry.StorageIds;
import za.co.neroland.nerostorage.storage.SharedRules;
import za.co.neroland.nerostorage.storage.SlotLocks;

/**
 * The storage screen of a locker compartment, or of a Drop Box or Supply Cache for its owner and the players they
 * let in. It closes as soon as the player may no longer look inside.
 */
public final class SharedMenu extends StorageMenu {

    /** Opens the settings (owner only). */
    public static final int BUTTON_SETTINGS = 100;

    @Nullable
    private final SharedBlockEntity block;
    private final DataSlot settings;

    public static SharedMenu client(String name, int id, Inventory inventory) {
        return new SharedMenu(name, id, inventory, new SimpleContainer(SharedRules.SLOTS),
                new SimpleContainerData(SlotLocks.words(SharedRules.SLOTS)), null, null, false);
    }

    private SharedMenu(String name, int id, Inventory inventory, Container container, ContainerData data,
            @Nullable SlotStore store, @Nullable SharedBlockEntity block, boolean settings) {
        super(ModMenus.shared(name), SharedRules.ROWS, id, inventory, container, data, store, -1);
        this.block = block;
        this.settings = this.addDataSlot(DataSlot.standalone());
        this.settings.set(settings ? 1 : 0);
    }

    static MenuProvider locker(LockerView view) {
        return new SimpleMenuProvider((id, inventory, player) -> new SharedMenu(StorageIds.LOCKER, id, inventory,
                view, new LockData(view.locks()), view, null, false),
                Component.translatable("block.nerostorage.locker"));
    }

    static MenuProvider storage(SharedBlockEntity block, SharedRules.Role role) {
        String name = block instanceof DropBoxBlockEntity ? StorageIds.DROP_BOX : StorageIds.SUPPLY_CACHE;
        return new SimpleMenuProvider((id, inventory, player) -> new SharedMenu(name, id, inventory, block,
                new LockData(block.locks()), block, block, role == SharedRules.Role.OWNER),
                Component.translatable("block.nerostorage." + name));
    }

    /** Whether the settings button shows. */
    public boolean maySettings() {
        return this.settings.get() != 0;
    }

    @Override
    protected boolean extraButton(ServerPlayer player, int id) {
        if (id == BUTTON_SETTINGS && this.block != null && this.block.role(player) == SharedRules.Role.OWNER) {
            SharedSettingsMenu.open(player, this.block);
            return true;
        }
        return false;
    }

    @Override
    public boolean stillValid(Player player) {
        return super.stillValid(player) && (this.block == null || !(player instanceof ServerPlayer server)
                || this.block.role(server).opensStorage());
    }

    @Override
    public void removed(Player player) {
        super.removed(player);
        if (this.storage() instanceof LockerView view) {
            SharedRecords.closeLocker(view);
        }
    }
}
