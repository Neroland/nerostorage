package za.co.neroland.nerostorage.shared;

import java.util.ArrayList;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

import za.co.neroland.nerostorage.content.CrateContents;
import za.co.neroland.nerostorage.storage.SharedRules;

/**
 * The rows of {@link SharedStore}: who owns a Drop Box or Supply Cache and whom they let in, who took a kit and when
 * they may take the next, and what each player keeps in each locker. Blocks are named by an opaque id only; no
 * dimension or position is ever recorded. Server thread only.
 */
public final class SharedTable {

    /** A Drop Box or Supply Cache's owner and the players they let in. */
    public record Access(long id, UUID owner, List<UUID> helpers, long used) {
        public Access {
            helpers = List.copyOf(helpers);
        }
    }

    /** A kit taken from a cache; the row goes once the player may take the next one. */
    public record Claim(long id, UUID player, long until) { }

    /**
     * What a player keeps in one locker. Locker 0 holds what they kept in lockers that are gone, waiting for the next
     * locker they open (its entries' slots mean nothing).
     */
    public record Compartment(long locker, UUID player, List<CrateContents.Entry> items, List<Integer> locks,
            long used) {
        public Compartment {
            items = List.copyOf(items);
            locks = List.copyOf(locks);
        }
    }

    private record Key(long id, UUID player) { }

    /** The locker id of things left behind by lockers that are gone. */
    public static final long LOOSE = 0L;

    private final Map<Long, Access> access = new LinkedHashMap<>();
    private final Map<Key, Claim> claims = new LinkedHashMap<>();
    private final Map<Key, Compartment> compartments = new LinkedHashMap<>();
    private long nextId;

    public SharedTable() {
        this(1L, List.of(), List.of(), List.of());
    }

    public SharedTable(long nextId, Collection<Access> access, Collection<Claim> claims,
            Collection<Compartment> compartments) {
        long next = Math.max(1L, nextId);
        for (Access row : access) {
            this.access.put(row.id(), row);
            next = Math.max(next, row.id() + 1);
        }
        claims.forEach(row -> this.claims.put(new Key(row.id(), row.player()), row));
        for (Compartment row : compartments) {
            this.compartments.put(new Key(row.locker(), row.player()), row);
            next = Math.max(next, row.locker() + 1);
        }
        this.nextId = next;
    }

    public long nextId() {
        return this.nextId;
    }

    /** A fresh id for a placed block. */
    public long newId() {
        return this.nextId++;
    }

    // --- Drop Boxes and Supply Caches -----------------------------------------------------------------

    public List<Access> accessRows() {
        return List.copyOf(this.access.values());
    }

    public Optional<Access> access(long id) {
        return Optional.ofNullable(this.access.get(id));
    }

    public void own(long id, UUID owner, long now) {
        this.access.put(id, new Access(id, owner, List.of(), now));
    }

    /** Lets a player in; false when they already are, own the block, or the list is full. */
    public boolean addHelper(long id, UUID player) {
        Access row = this.access.get(id);
        if (row == null || !SharedRules.mayAddHelper(row.owner(), row.helpers(), player)) {
            return false;
        }
        List<UUID> helpers = new ArrayList<>(row.helpers());
        helpers.add(player);
        this.access.put(id, new Access(id, row.owner(), helpers, row.used()));
        return true;
    }

    public boolean removeHelper(long id, UUID player) {
        Access row = this.access.get(id);
        if (row == null || !row.helpers().contains(player)) {
            return false;
        }
        List<UUID> helpers = new ArrayList<>(row.helpers());
        helpers.remove(player);
        this.access.put(id, new Access(id, row.owner(), helpers, row.used()));
        return true;
    }

    /** Notes that the owner or a helper used the block; true when the time was worth writing. */
    public boolean touch(long id, long now) {
        Access row = this.access.get(id);
        if (row == null || !SharedRules.worthTouching(row.used(), now)) {
            return false;
        }
        this.access.put(id, new Access(id, row.owner(), row.helpers(), now));
        return true;
    }

    /** The block is gone: its owner, helpers and taken kits go with it. */
    public boolean removeBlock(long id) {
        boolean changed = this.access.remove(id) != null;
        changed |= this.claims.keySet().removeIf(key -> key.id() == id);
        return changed;
    }

    public List<Claim> claims() {
        return List.copyOf(this.claims.values());
    }

    /** When the player may take the next kit from a cache; 0 when they took none. */
    public long claimedUntil(long id, UUID player) {
        Claim claim = this.claims.get(new Key(id, player));
        return claim == null ? 0L : claim.until();
    }

    public void claim(long id, UUID player, long until) {
        this.claims.put(new Key(id, player), new Claim(id, player, until));
    }

    // --- Lockers --------------------------------------------------------------------------------------

    public List<Compartment> compartments() {
        return List.copyOf(this.compartments.values());
    }

    public Optional<Compartment> compartment(long locker, UUID player) {
        return Optional.ofNullable(this.compartments.get(new Key(locker, player)));
    }

    /** How many lockers a player keeps things in. */
    public int lockersOf(UUID player) {
        int n = 0;
        for (Key key : this.compartments.keySet()) {
            if (key.id() != LOOSE && key.player().equals(player)) {
                n++;
            }
        }
        return n;
    }

    /** Writes a compartment; one with nothing in it leaves no row. */
    public void put(Compartment row) {
        Key key = new Key(row.locker(), row.player());
        if (row.items().isEmpty() && row.locks().isEmpty()) {
            this.compartments.remove(key);
        } else {
            this.compartments.put(key, row);
        }
    }

    /** The locker is gone: everything in it waits for its owner's next locker. */
    public boolean loosen(long locker) {
        if (locker == LOOSE) {
            return false;
        }
        List<Compartment> rows = new ArrayList<>();
        for (Compartment row : this.compartments.values()) {
            if (row.locker() == locker) {
                rows.add(row);
            }
        }
        for (Compartment row : rows) {
            this.compartments.remove(new Key(locker, row.player()));
            Compartment waiting = this.compartments.get(new Key(LOOSE, row.player()));
            List<CrateContents.Entry> items = new ArrayList<>(waiting == null ? List.of() : waiting.items());
            items.addAll(row.items());
            this.put(new Compartment(LOOSE, row.player(), items, List.of(),
                    waiting == null ? row.used() : Math.max(waiting.used(), row.used())));
        }
        return !rows.isEmpty();
    }

    // --- Retention, erasure ----------------------------------------------------------------------------

    /** Drops claims whose wait is over, and every other row not used for {@code days} (0 keeps those). */
    public boolean sweep(long now, int days) {
        boolean changed = this.claims.values().removeIf(row -> row.until() <= now);
        changed |= this.access.values().removeIf(row -> SharedRules.expired(row.used(), now, days));
        changed |= this.compartments.values().removeIf(row -> SharedRules.expired(row.used(), now, days));
        return changed;
    }

    /** Removes a player everywhere: their blocks have no owner, lists and claims forget them, lockers empty. */
    public boolean erase(UUID player) {
        boolean changed = this.access.values().removeIf(row -> row.owner().equals(player));
        for (Access row : this.accessRows()) {
            changed |= this.removeHelper(row.id(), player);
        }
        changed |= this.claims.keySet().removeIf(key -> key.player().equals(player));
        changed |= this.compartments.keySet().removeIf(key -> key.player().equals(player));
        return changed;
    }

    public boolean mentions(UUID player) {
        return this.access.values().stream().anyMatch(r -> r.owner().equals(player) || r.helpers().contains(player))
                || this.claims.keySet().stream().anyMatch(key -> key.player().equals(player))
                || this.compartments.keySet().stream().anyMatch(key -> key.player().equals(player));
    }
}
