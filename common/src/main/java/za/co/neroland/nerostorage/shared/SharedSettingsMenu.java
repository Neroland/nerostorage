package za.co.neroland.nerostorage.shared;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.UUID;

import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.DataSlot;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

import org.jetbrains.annotations.Nullable;

import za.co.neroland.nerostorage.menu.MenuOpener;
import za.co.neroland.nerostorage.network.StorageNetwork;
import za.co.neroland.nerostorage.network.StoragePayloads;
import za.co.neroland.nerostorage.registry.ModMenus;
import za.co.neroland.nerostorage.registry.StorageIds;
import za.co.neroland.nerostorage.storage.ClickLimiter;
import za.co.neroland.nerostorage.storage.SharedRules;

/**
 * The owner's settings of a Drop Box (may a hopper below empty it) or a Supply Cache (its kit, and the wait between
 * two kits), and for both the players let in. Every action is a menu button checked here; a button that names a
 * player counts into the lists last sent, so the client never sends a name or an id.
 */
public final class SharedSettingsMenu extends AbstractContainerMenu {

    public static final int BUTTON_BACK = 0;
    public static final int BUTTON_OPTION = 1;
    /** Lays out kit slot {@code id - BUTTON_KIT} from the item on the cursor (an empty cursor clears it). */
    public static final int BUTTON_KIT = 10;
    /** One item less in kit slot {@code id - BUTTON_KIT_LESS}. */
    public static final int BUTTON_KIT_LESS = 20;
    public static final int BUTTON_REMOVE = 40;
    public static final int BUTTON_ADD = 60;

    public static final int KIT_Y = 115;
    public static final int INVENTORY_Y = 147;

    private final boolean cache;
    @Nullable
    private final SharedBlockEntity block;
    private final DataSlot option;
    private final ClickLimiter limiter = new ClickLimiter();
    /** Server: whom the client was last told about, in button order. */
    private List<UUID> helperIds = List.of();
    private List<UUID> candidateIds = List.of();
    /** Client: the names to show, in button order. */
    private List<String> helperNames = List.of();
    private List<String> candidateNames = List.of();

    public static SharedSettingsMenu client(boolean cache, int id, Inventory inventory) {
        return new SharedSettingsMenu(cache, id, inventory, new SimpleContainer(SharedRules.KIT_SLOTS), null);
    }

    private SharedSettingsMenu(boolean cache, int id, Inventory inventory, Container kit,
            @Nullable SharedBlockEntity block) {
        super(cache ? ModMenus.SUPPLY_CACHE_SETTINGS.get() : ModMenus.DROP_BOX_SETTINGS.get(), id);
        this.cache = cache;
        this.block = block;
        if (cache) {
            for (int i = 0; i < SharedRules.KIT_SLOTS; i++) {
                this.addSlot(new InventorySlots.Shown(kit, i, 8 + i * 18, KIT_Y));
            }
            InventorySlots.add(this::addSlot, inventory, INVENTORY_Y);
        }
        this.option = this.addDataSlot(block == null ? DataSlot.standalone() : new DataSlot() {
            @Override
            public int get() {
                return block instanceof SupplyCacheBlockEntity c ? c.waitIndex()
                        : block instanceof DropBoxBlockEntity box && box.hopperOut() ? 1 : 0;
            }

            @Override
            public void set(int value) {
            }
        });
    }

    /** Opens the settings and tells the owner's client who is let in. */
    static void open(ServerPlayer player, SharedBlockEntity block) {
        boolean cache = block instanceof SupplyCacheBlockEntity;
        Container kit = block instanceof SupplyCacheBlockEntity c ? new KitView(c)
                : new SimpleContainer(SharedRules.KIT_SLOTS);
        MenuOpener.open(player, new SimpleMenuProvider((id, inventory, p) -> new SharedSettingsMenu(cache, id,
                inventory, kit, block), Component.translatable("block.nerostorage."
                        + (cache ? StorageIds.SUPPLY_CACHE : StorageIds.DROP_BOX))));
        if (player.containerMenu instanceof SharedSettingsMenu menu && menu.block == block) {
            menu.sendPeople(player);
        }
    }

    public boolean isCache() {
        return this.cache;
    }

    /** Drop Box: 1 when a hopper below may empty it. Supply Cache: the wait's index. */
    public int option() {
        return this.option.get();
    }

    public List<String> helperNames() {
        return this.helperNames;
    }

    public List<String> candidateNames() {
        return this.candidateNames;
    }

    /** Client: the names the server sent. */
    public void showPeople(List<String> helpers, List<String> candidates) {
        this.helperNames = List.copyOf(helpers);
        this.candidateNames = List.copyOf(candidates);
    }

    private void sendPeople(ServerPlayer player) {
        MinecraftServer server = player.level().getServer();
        SharedTable.Access row = SharedRecords.access(server, this.block.sharedId());
        this.helperIds = row == null ? List.of() : List.copyOf(row.helpers());
        List<ServerPlayer> online = new ArrayList<>();
        for (ServerPlayer other : server.getPlayerList().getPlayers()) {
            if (row != null && !other.getUUID().equals(row.owner()) && !this.helperIds.contains(other.getUUID())) {
                online.add(other);
            }
        }
        online.sort(Comparator.comparing(other -> nameOf(server, other.getUUID()), String.CASE_INSENSITIVE_ORDER));
        this.candidateIds = online.stream().limit(SharedRules.MAX_CANDIDATES).map(ServerPlayer::getUUID).toList();
        StorageNetwork.send(player, new StoragePayloads.SharedPeople(this.containerId,
                this.helperIds.stream().map(id -> nameOf(server, id)).toList(),
                this.candidateIds.stream().map(id -> nameOf(server, id)).toList()));
    }

    /** A player's current name, for display now only; empty when the server does not know it. Never stored. */
    private static String nameOf(MinecraftServer server, UUID id) {
        ServerPlayer online = server.getPlayerList().getPlayer(id);
        if (online != null) {
            return online.getGameProfile().name();
        }
        try {
            //? if >=1.21.10 {
            return server.services().nameToIdCache().get(id).map(n -> n.name()).orElse("");
            //?} else {
            /*// On 1.21.8 and older the name cache is the server's profile cache.
            net.minecraft.server.players.GameProfileCache cache = server.getProfileCache();
            return cache == null ? "" : cache.get(id).map(p -> p.getName()).orElse("");
            *///?}
        } catch (RuntimeException e) {
            return "";
        }
    }

    @Override
    public boolean clickMenuButton(Player player, int id) {
        if (this.block == null || !(player instanceof ServerPlayer server) || !this.stillValid(player)
                || !this.limiter.tryAcquire(player.level().getGameTime(), 1)) {
            return false;
        }
        if (id == BUTTON_BACK) {
            MenuOpener.open(server, SharedMenu.storage(this.block, SharedRules.Role.OWNER));
            return true;
        }
        if (id == BUTTON_OPTION) {
            if (this.block instanceof SupplyCacheBlockEntity c) {
                c.nextWait();
            } else if (this.block instanceof DropBoxBlockEntity box) {
                box.setHopperOut(!box.hopperOut());
            }
            return true;
        }
        if (this.block instanceof SupplyCacheBlockEntity c) {
            int slot = id - BUTTON_KIT;
            if (slot >= 0 && slot < SharedRules.KIT_SLOTS) {
                c.setKitItem(slot, this.getCarried());
                return true;
            }
            slot = id - BUTTON_KIT_LESS;
            if (slot >= 0 && slot < SharedRules.KIT_SLOTS) {
                ItemStack less = c.kitItem(slot).copy();
                less.shrink(1);
                c.setKitItem(slot, less);
                return true;
            }
        }
        MinecraftServer running = server.level().getServer();
        boolean changed = false;
        if (id >= BUTTON_REMOVE && id - BUTTON_REMOVE < this.helperIds.size()) {
            changed = SharedRecords.removeHelper(running, this.block.sharedId(), this.helperIds.get(id - BUTTON_REMOVE));
        } else if (id >= BUTTON_ADD && id - BUTTON_ADD < this.candidateIds.size()) {
            changed = SharedRecords.addHelper(running, this.block.sharedId(), this.candidateIds.get(id - BUTTON_ADD));
        }
        if (changed) {
            this.sendPeople(server);
        }
        return changed;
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
        return this.block == null || this.block.stillValid(player) && player instanceof ServerPlayer server
                && this.block.role(server) == SharedRules.Role.OWNER;
    }
}
