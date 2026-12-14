package za.co.neroland.nerostorage.lost;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import za.co.neroland.nerostorage.storage.CampRules;
import za.co.neroland.nerostorage.storage.LostPackRules;

/**
 * The rows of NeroStorage's one player-keyed store, as plain Java so every rule is unit-tested: lost-pack markers
 * (owner, dimension, block position, time) and camp locks (owner, time). Nothing else about a player is kept.
 */
public final class PackRecordTable {

    /** A worn pack dropped on its owner's death, where it fell. */
    public record Marker(long id, UUID owner, String dimension, int x, int y, int z, long created) {
    }

    /** A pitched camp's lock: the camp block keeps only {@code id}; the owner lives here, so erasure reaches it. */
    public record Camp(long id, UUID owner, long created) {
    }

    private final List<Marker> markers = new ArrayList<>();
    private final List<Camp> camps = new ArrayList<>();
    private long nextId = 1;

    public PackRecordTable() {
    }

    public PackRecordTable(List<Marker> markers, List<Camp> camps, long nextId) {
        this.markers.addAll(markers);
        this.camps.addAll(camps);
        long max = 0;
        for (Marker m : markers) {
            max = Math.max(max, m.id());
        }
        for (Camp c : camps) {
            max = Math.max(max, c.id());
        }
        this.nextId = Math.max(nextId, max + 1);
    }

    public List<Marker> markers() {
        return List.copyOf(this.markers);
    }

    public List<Camp> camps() {
        return List.copyOf(this.camps);
    }

    public long nextId() {
        return this.nextId;
    }

    /** Records a marker, dropping the owner's oldest beyond {@link LostPackRules#MAX_MARKERS}. Returns its id. */
    public long addMarker(UUID owner, String dimension, int x, int y, int z, long now) {
        List<LostPackRules.Row> owned = new ArrayList<>();
        for (Marker m : this.markers) {
            if (m.owner().equals(owner)) {
                owned.add(new LostPackRules.Row(m.id(), m.created()));
            }
        }
        List<Long> evict = LostPackRules.evictForNew(owned, LostPackRules.MAX_MARKERS);
        this.markers.removeIf(m -> evict.contains(m.id()));
        long id = this.nextId++;
        this.markers.add(new Marker(id, owner, dimension, x, y, z, now));
        return id;
    }

    public Optional<Marker> marker(long id) {
        return this.markers.stream().filter(m -> m.id() == id).findFirst();
    }

    public boolean removeMarker(long id) {
        return this.markers.removeIf(m -> m.id() == id);
    }

    /** The owner's own markers in one dimension (the map layer's whole answer). */
    public List<Marker> markersOf(UUID owner, String dimension) {
        return this.markers.stream().filter(m -> m.owner().equals(owner) && m.dimension().equals(dimension))
                .toList();
    }

    public List<Marker> markersOf(UUID owner) {
        return this.markers.stream().filter(m -> m.owner().equals(owner)).toList();
    }

    public long addCamp(UUID owner, long now) {
        long id = this.nextId++;
        this.camps.add(new Camp(id, owner, now));
        return id;
    }

    public Optional<Camp> camp(long id) {
        return this.camps.stream().filter(c -> c.id() == id).findFirst();
    }

    public boolean removeCamp(long id) {
        return this.camps.removeIf(c -> c.id() == id);
    }

    public int campsOf(UUID owner) {
        return (int) this.camps.stream().filter(c -> c.owner().equals(owner)).count();
    }

    /** Drops expired markers and lapsed camp locks; true when anything went. */
    public boolean sweep(long now, int markerDays, int campLockDays) {
        long markerMillis = LostPackRules.retentionMillis(markerDays);
        long campMillis = CampRules.lockMillis(campLockDays);
        boolean a = this.markers.removeIf(m -> LostPackRules.expired(m.created(), now, markerMillis));
        boolean b = this.camps.removeIf(c -> LostPackRules.expired(c.created(), now, campMillis));
        return a || b;
    }

    /** Erasure: every marker and camp lock of {@code owner} goes (their camps stay, open to anyone). */
    public boolean erase(UUID owner) {
        boolean a = this.markers.removeIf(m -> m.owner().equals(owner));
        boolean b = this.camps.removeIf(c -> c.owner().equals(owner));
        return a || b;
    }

    public boolean mentions(UUID owner) {
        return this.markers.stream().anyMatch(m -> m.owner().equals(owner))
                || this.camps.stream().anyMatch(c -> c.owner().equals(owner));
    }
}
