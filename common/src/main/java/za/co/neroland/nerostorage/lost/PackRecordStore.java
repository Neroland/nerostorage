package za.co.neroland.nerostorage.lost;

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

import za.co.neroland.nerostorage.registry.StorageIds;

/**
 * NeroStorage's one saved-data store, {@code nerostorage:pack_records}, on the overworld and read through Core's
 * {@link SavedDataRecovery}: lost-pack markers and camp locks ({@link PackRecordTable}). Erased and exported through
 * {@code data.StorageData}. Server thread only.
 */
public final class PackRecordStore extends SavedData {

    public static final Identifier ID = StorageIds.id("pack_records");
    public static final String NAME = ID.toString();
    static final int SCHEMA = 1;

    private static final Codec<PackRecordTable.Marker> MARKER = RecordCodecBuilder.create(i -> i.group(
            Codec.LONG.fieldOf("id").forGetter(PackRecordTable.Marker::id),
            UUIDUtil.CODEC.fieldOf("owner").forGetter(PackRecordTable.Marker::owner),
            Codec.STRING.fieldOf("dimension").forGetter(PackRecordTable.Marker::dimension),
            Codec.INT.fieldOf("x").forGetter(PackRecordTable.Marker::x),
            Codec.INT.fieldOf("y").forGetter(PackRecordTable.Marker::y),
            Codec.INT.fieldOf("z").forGetter(PackRecordTable.Marker::z),
            Codec.LONG.fieldOf("created").forGetter(PackRecordTable.Marker::created))
            .apply(i, PackRecordTable.Marker::new));

    private static final Codec<PackRecordTable.Camp> CAMP = RecordCodecBuilder.create(i -> i.group(
            Codec.LONG.fieldOf("id").forGetter(PackRecordTable.Camp::id),
            UUIDUtil.CODEC.fieldOf("owner").forGetter(PackRecordTable.Camp::owner),
            Codec.LONG.fieldOf("created").forGetter(PackRecordTable.Camp::created))
            .apply(i, PackRecordTable.Camp::new));

    public static final Codec<PackRecordStore> CODEC = RecordCodecBuilder.create(i -> i.group(
            Codec.INT.optionalFieldOf("schema", SCHEMA).forGetter(s -> SCHEMA),
            Codec.LONG.optionalFieldOf("next_id", 1L).forGetter(s -> s.table.nextId()),
            MARKER.listOf().optionalFieldOf("lost_packs", List.of()).forGetter(s -> s.table.markers()),
            CAMP.listOf().optionalFieldOf("camps", List.of()).forGetter(s -> s.table.camps()))
            .apply(i, (schema, next, markers, camps) -> new PackRecordStore(new PackRecordTable(markers, camps,
                    next))));

    private final PackRecordTable table;
    private long lastSweep = Long.MIN_VALUE / 2;

    public PackRecordStore() {
        this(new PackRecordTable());
    }

    public PackRecordStore(PackRecordTable table) {
        this.table = table;
    }

    /** The store, created lazily on the overworld and read through Core's recovery guard. */
    public static PackRecordStore get(MinecraftServer server) {
        return SavedDataRecovery.get(server.overworld(), type(), PackRecordStore::new, NAME);
    }

    /** Refreshes Core's last-known-good backup (after an erasure). */
    public void backupNow(MinecraftServer server) {
        SavedDataRecovery.backupNow(server.overworld(), type(), this, NAME);
    }

    /** The saved-data type (in a nested holder so plain-JVM tests never build it). */
    public static SavedDataType<PackRecordStore> type() {
        return Types.TYPE;
    }

    private static final class Types {
        static final SavedDataType<PackRecordStore> TYPE = SavedDataCompat.type(ID, PackRecordStore::new, CODEC);
    }

    /** The rows. Call {@link #changed()} after any change. */
    public PackRecordTable table() {
        return this.table;
    }

    public void changed() {
        this.setDirty();
    }

    /** Whether a sweep is due now; records the time when it is. */
    public boolean claimSweep(long now) {
        if (!za.co.neroland.nerostorage.storage.LostPackRules.sweepDue(this.lastSweep, now)) {
            return false;
        }
        this.lastSweep = now;
        return true;
    }
}
