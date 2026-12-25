package za.co.neroland.nerostorage.shared;

import java.util.List;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import net.minecraft.core.UUIDUtil;
import net.minecraft.resources.Identifier;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.level.saveddata.SavedDataType;

import za.co.neroland.nerolandcore.data.SavedDataCompat;
import za.co.neroland.nerolandcore.data.SavedDataRecovery;

import za.co.neroland.nerostorage.content.CrateContents;
import za.co.neroland.nerostorage.registry.StorageIds;
import za.co.neroland.nerostorage.storage.SharedRules;

/**
 * The saved-data store of the shared storage blocks, {@code nerostorage:shared_storage}, on the overworld and read
 * through Core's {@link SavedDataRecovery}: see {@link SharedTable}. Erased and exported through
 * {@code data.StorageData}. Server thread only.
 */
public final class SharedStore extends SavedData {

    public static final Identifier ID = StorageIds.id("shared_storage");
    public static final String NAME = ID.toString();
    static final int SCHEMA = 1;

    /** The codecs, in a nested holder: they reach into item stacks, which plain-JVM tests never load. */
    private static final class Codecs {

        static final Codec<SharedTable.Access> ACCESS = RecordCodecBuilder.create(i -> i.group(
                Codec.LONG.fieldOf("id").forGetter(SharedTable.Access::id),
                UUIDUtil.CODEC.fieldOf("owner").forGetter(SharedTable.Access::owner),
                UUIDUtil.CODEC.listOf().optionalFieldOf("helpers", List.of()).forGetter(SharedTable.Access::helpers),
                Codec.LONG.fieldOf("used").forGetter(SharedTable.Access::used))
                .apply(i, SharedTable.Access::new));

        static final Codec<SharedTable.Claim> CLAIM = RecordCodecBuilder.create(i -> i.group(
                Codec.LONG.fieldOf("id").forGetter(SharedTable.Claim::id),
                UUIDUtil.CODEC.fieldOf("player").forGetter(SharedTable.Claim::player),
                Codec.LONG.fieldOf("until").forGetter(SharedTable.Claim::until))
                .apply(i, SharedTable.Claim::new));

        // One unreadable item (a removed mod) never costs the rest of the compartment.
        static final Codec<SharedTable.Compartment> COMPARTMENT = RecordCodecBuilder.create(i -> i.group(
                Codec.LONG.fieldOf("locker").forGetter(SharedTable.Compartment::locker),
                UUIDUtil.CODEC.fieldOf("player").forGetter(SharedTable.Compartment::player),
                CrateContents.lenientList(CrateContents.Entry.CODEC).optionalFieldOf("items", List.of())
                        .forGetter(SharedTable.Compartment::items),
                Codec.INT.listOf().optionalFieldOf("locks", List.of()).forGetter(SharedTable.Compartment::locks),
                Codec.LONG.fieldOf("used").forGetter(SharedTable.Compartment::used))
                .apply(i, SharedTable.Compartment::new));

        static final Codec<SharedStore> STORE = RecordCodecBuilder.create(i -> i.group(
                Codec.INT.optionalFieldOf("schema", SCHEMA).forGetter(s -> SCHEMA),
                Codec.LONG.optionalFieldOf("next_id", 1L).forGetter(s -> s.table.nextId()),
                ACCESS.listOf().optionalFieldOf("blocks", List.of()).forGetter(s -> s.table.accessRows()),
                CLAIM.listOf().optionalFieldOf("kits_taken", List.of()).forGetter(s -> s.table.claims()),
                COMPARTMENT.listOf().optionalFieldOf("compartments", List.of())
                        .forGetter(s -> s.table.compartments()))
                .apply(i, (schema, next, access, claims, compartments) -> new SharedStore(
                        new SharedTable(next, access, claims, compartments))));

        static final SavedDataType<SharedStore> TYPE = SavedDataCompat.type(ID, SharedStore::new, STORE);
    }

    private final SharedTable table;
    private long lastSweep = Long.MIN_VALUE / 2;

    public SharedStore() {
        this(new SharedTable());
    }

    public SharedStore(SharedTable table) {
        this.table = table;
    }

    /** The store, created lazily on the overworld and read through Core's recovery guard. */
    public static SharedStore get(MinecraftServer server) {
        return SavedDataRecovery.get(server.overworld(), Codecs.TYPE, SharedStore::new, NAME);
    }

    /** Refreshes Core's last-known-good backup (after an erasure). */
    public void backupNow(MinecraftServer server) {
        SavedDataRecovery.backupNow(server.overworld(), Codecs.TYPE, this, NAME);
    }

    /** The rows. Call {@link #changed()} after any change. */
    public SharedTable table() {
        return this.table;
    }

    public void changed() {
        this.setDirty();
    }

    /** Whether a sweep is due now; records the time when it is. */
    public boolean claimSweep(long now) {
        if (!SharedRules.sweepDue(this.lastSweep, now)) {
            return false;
        }
        this.lastSweep = now;
        return true;
    }
}
