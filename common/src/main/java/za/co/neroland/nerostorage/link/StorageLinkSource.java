package za.co.neroland.nerostorage.link;

import java.util.List;
import java.util.UUID;

import org.jetbrains.annotations.Nullable;

import za.co.neroland.nerostorage.lost.PackRecordTable;
import za.co.neroland.nerostorage.storage.PackTier;
import za.co.neroland.nerostorage.storage.PouchKind;

/**
 * Where the link module's answers come from: the running server ({@link ServerStorageLinkSource}), or a seeded fake in
 * tests. Plain values only, so the snapshots can be tested without a game.
 */
public interface StorageLinkSource {

    /** An item type and how many of it: its registry id, its ordinary name (never an anvil name) and the count. */
    record Line(String item, String name, int count) {
    }

    /** One pouch in the worn pack; {@code auto} is its collect or swap switch. */
    record Pouch(PouchKind kind, int slotsUsed, boolean auto, List<Line> items) {
    }

    /** The Magnet Module's state; the id is what the section carries. */
    enum Magnet {
        OFF("off"), ON("on"), DISABLED("disabled");

        private final String id;

        Magnet(String id) {
            this.id = id;
        }

        public String id() {
            return this.id;
        }
    }

    /** A worn pack. {@code items} holds one line per stack and leaves the pouches out; {@code magnet} is null without a module. */
    record Worn(PackTier tier, int colour, int slotsUsed, List<Line> items, List<Pouch> pouches, List<Line> modules,
            @Nullable Magnet magnet) {
    }

    /** An online player's back slot. */
    record Back(boolean open, @Nullable Worn worn) {
    }

    /** {@code player}'s back slot, or null when they are not online. */
    @Nullable
    Back back(UUID player);

    /** Whether {@code player} is online. */
    boolean online(UUID player);

    /** {@code player}'s lost-pack markers with expired ones swept, or null when no server is running. */
    @Nullable
    List<PackRecordTable.Marker> lostPacks(UUID player);

    /** Days a marker is kept. */
    int retentionDays();
}
