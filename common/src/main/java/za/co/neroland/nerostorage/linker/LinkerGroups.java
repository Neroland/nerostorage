package za.co.neroland.nerostorage.linker;

import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.Level;

import za.co.neroland.nerolandcore.protection.ClaimChecks;

/**
 * The Bin Linkers that are loaded, per level, so a change beside a group can mark its linker for a new scan. Memory
 * only: a linker joins on its first tick and leaves when its block entity goes. The notes may come from any thread
 * and never touch the world.
 */
public final class LinkerGroups {

    private static final Map<Level, List<BinLinkerBlockEntity>> LOADED = new ConcurrentHashMap<>();

    private LinkerGroups() {
    }

    static void add(BinLinkerBlockEntity linker) {
        List<BinLinkerBlockEntity> list =
                LOADED.computeIfAbsent(linker.getLevel(), level -> new CopyOnWriteArrayList<>());
        if (!list.contains(linker)) {
            list.add(linker);
        }
    }

    static void remove(BinLinkerBlockEntity linker) {
        List<BinLinkerBlockEntity> list = linker.getLevel() == null ? null : LOADED.get(linker.getLevel());
        if (list != null) {
            list.remove(linker);
        }
    }

    static List<BinLinkerBlockEntity> in(Level level) {
        return LOADED.getOrDefault(level, List.of());
    }

    /** A crate or bin appeared or went at {@code pos}: linkers whose group reaches beside it look again. */
    public static void changed(Level level, BlockPos pos) {
        for (BinLinkerBlockEntity linker : in(level)) {
            if (linker.reachesBeside(pos)) {
                linker.markStale();
            }
        }
    }

    /**
     * A player placed a crate, bin or linker at {@code pos}. On protected ground a container joins a group only with
     * the say of someone who may use it there; placing it beside a linker they may also use is that say.
     */
    public static void placed(ServerPlayer player, ServerLevel level, BlockPos pos) {
        if (level.getBlockEntity(pos) instanceof BinLinkerBlockEntity linker) {
            linker.approveAll(player);
            return;
        }
        for (BinLinkerBlockEntity linker : in(level)) {
            if (linker.reachesBeside(pos) && ClaimChecks.mayInteract(player, level, linker.getBlockPos())) {
                linker.approve(player, pos);
            }
        }
    }

    /** The server is stopping: forget every level. */
    public static void clear() {
        LOADED.clear();
    }
}
