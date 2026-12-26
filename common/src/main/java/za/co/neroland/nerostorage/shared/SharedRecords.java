package za.co.neroland.nerostorage.shared;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import java.util.function.Predicate;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;

import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;

import org.jetbrains.annotations.Nullable;

import za.co.neroland.nerostorage.config.NeroStorageConfig;
import za.co.neroland.nerostorage.content.CrateContents;
import za.co.neroland.nerostorage.content.Stacks;
import za.co.neroland.nerostorage.storage.SharedRules;

/**
 * The server's side of the shared storage rows ({@link SharedStore}): ids, owners, kits taken, locker compartments,
 * retention, erasure and export. Nothing here logs a player, an item or a place. Server thread only.
 */
public final class SharedRecords {

    @Nullable
    private static volatile SharedStore detached;

    /** The compartments open now, one per player (session memory). */
    private static final Map<UUID, LockerView> OPEN = new HashMap<>();

    private SharedRecords() {
    }

    /** Tests only: the store used when there is no server. */
    public static void useDetachedForTest(@Nullable SharedStore store) {
        detached = store;
    }

    /** The store, swept when a sweep is due. */
    public static SharedStore live(MinecraftServer server) {
        SharedStore store = SharedStore.get(server);
        long now = System.currentTimeMillis();
        if (store.claimSweep(now) && store.table().sweep(now, NeroStorageConfig.sharedStorageRetentionDays())) {
            store.changed();
        }
        return store;
    }

    // --- Drop Boxes and Supply Caches -----------------------------------------------------------------

    /** Gives a block an owner under a new id (a copied block may still carry the original's id). */
    public static long own(MinecraftServer server, UUID owner) {
        SharedStore store = live(server);
        long id = store.table().newId();
        store.table().own(id, owner, System.currentTimeMillis());
        store.changed();
        return id;
    }

    @Nullable
    public static SharedTable.Access access(MinecraftServer server, long id) {
        return id == 0L ? null : live(server).table().access(id).orElse(null);
    }

    public static void touch(MinecraftServer server, long id) {
        SharedStore store = live(server);
        if (store.table().touch(id, System.currentTimeMillis())) {
            store.changed();
        }
    }

    public static boolean addHelper(MinecraftServer server, long id, UUID player) {
        SharedStore store = live(server);
        boolean added = store.table().addHelper(id, player);
        if (added) {
            store.changed();
        }
        return added;
    }

    public static boolean removeHelper(MinecraftServer server, long id, UUID player) {
        SharedStore store = live(server);
        boolean removed = store.table().removeHelper(id, player);
        if (removed) {
            store.changed();
        }
        return removed;
    }

    /** The block is gone. */
    public static void removeBlock(MinecraftServer server, long id) {
        SharedStore store = live(server);
        if (id != 0L && store.table().removeBlock(id)) {
            store.changed();
        }
    }

    public static int minutesToNextKit(MinecraftServer server, long id, UUID player) {
        return SharedRules.minutesLeft(live(server).table().claimedUntil(id, player), System.currentTimeMillis());
    }

    public static void claimKit(MinecraftServer server, long id, UUID player, int wait) {
        SharedStore store = live(server);
        store.table().claim(id, player, SharedRules.nextKitAt(System.currentTimeMillis(), wait));
        store.changed();
    }

    // --- Lockers --------------------------------------------------------------------------------------

    public static long newLocker(MinecraftServer server) {
        SharedStore store = live(server);
        long id = store.table().newId();
        store.changed();
        return id;
    }

    /** What opening a locker gave: the view, and how many stacks moved in from (or still wait for) lost lockers. */
    public record Opened(LockerView view, int moved, int waiting) { }

    /** Opens a player's compartment; null when they already keep things in too many lockers. */
    @Nullable
    public static Opened openLocker(ServerPlayer player, long locker, Predicate<Player> reachable) {
        MinecraftServer server = player.level().getServer();
        SharedStore store = live(server);
        UUID id = player.getUUID();
        if (store.table().compartment(locker, id).isEmpty()
                && !SharedRules.mayUseAnotherLocker(store.table().lockersOf(id))) {
            return null;
        }
        LockerView old = OPEN.remove(id);
        if (old != null) {
            old.shut();
        }
        LockerView view = new LockerView(store, locker, id, reachable);
        OPEN.put(id, view);
        int[] loose = view.takeLoose();
        return new Opened(view, loose[0], loose[1]);
    }

    /** The screen closed: the view writes nothing more. */
    public static void closeLocker(LockerView view) {
        if (OPEN.get(view.player()) == view) {
            OPEN.remove(view.player());
        }
        view.shut();
    }

    /** The locker is gone: whoever has it open is shut out, and everything in it waits for its owner. */
    public static void removeLocker(MinecraftServer server, long locker) {
        if (locker == 0L) {
            return;
        }
        shut(view -> view.locker() == locker);
        SharedStore store = live(server);
        if (store.table().loosen(locker)) {
            store.changed();
        }
    }

    private static void shut(Predicate<LockerView> which) {
        OPEN.values().removeIf(view -> {
            if (which.test(view)) {
                view.shut();
                return true;
            }
            return false;
        });
    }

    /** The server is stopping: nothing is open any more. */
    public static void onServerStopping() {
        shut(view -> true);
    }

    // --- Erasure and export ----------------------------------------------------------------------------

    /** Core's eraser: every row that names the player goes, then the backup is refreshed. */
    public static void erase(@Nullable MinecraftServer server, UUID player) {
        SharedStore store = server == null ? detached : SharedStore.get(server);
        if (store == null || player == null) {
            return;
        }
        shut(view -> view.player().equals(player));
        if (store.table().erase(player)) {
            store.changed();
            if (server != null) {
                store.backupNow(server);
            }
        }
    }

    /** The player's own rows; other players are counted, never named. Null when there are none. */
    @Nullable
    public static JsonElement export(@Nullable MinecraftServer server, UUID player) {
        SharedStore store = server == null ? detached : SharedStore.get(server);
        if (store == null || player == null || !store.table().mentions(player)) {
            return null;
        }
        JsonObject out = new JsonObject();
        JsonArray owned = new JsonArray();
        int helping = 0;
        for (SharedTable.Access row : store.table().accessRows()) {
            if (row.owner().equals(player)) {
                JsonObject o = new JsonObject();
                o.addProperty("block", row.id());
                o.addProperty("players_let_in", row.helpers().size());
                o.addProperty("last_used_epoch_millis", row.used());
                owned.add(o);
            } else if (row.helpers().contains(player)) {
                helping++;
            }
        }
        out.add("owned_blocks", owned);
        out.addProperty("blocks_let_into", helping);
        JsonArray kits = new JsonArray();
        for (SharedTable.Claim claim : store.table().claims()) {
            if (claim.player().equals(player)) {
                JsonObject o = new JsonObject();
                o.addProperty("supply_cache", claim.id());
                o.addProperty("next_kit_epoch_millis", claim.until());
                kits.add(o);
            }
        }
        out.add("kits_taken", kits);
        JsonArray lockers = new JsonArray();
        for (SharedTable.Compartment row : store.table().compartments()) {
            if (!row.player().equals(player)) {
                continue;
            }
            JsonObject o = new JsonObject();
            o.addProperty("locker", row.locker() == SharedTable.LOOSE ? "removed lockers" : Long.toString(row.locker()));
            o.addProperty("last_used_epoch_millis", row.used());
            JsonArray items = new JsonArray();
            for (CrateContents.Entry entry : row.items()) {
                JsonObject item = new JsonObject();
                item.addProperty("item", Stacks.itemId(entry.stack()));
                item.addProperty("count", entry.stack().getCount());
                items.add(item);
            }
            o.add("items", items);
            lockers.add(o);
        }
        out.add("locker_compartments", lockers);
        return out;
    }
}
