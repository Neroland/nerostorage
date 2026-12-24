package za.co.neroland.nerostorage.link;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;

import za.co.neroland.nerostorage.config.NeroStorageConfig;
import za.co.neroland.nerostorage.content.CrateContents;
import za.co.neroland.nerostorage.content.PackColour;
import za.co.neroland.nerostorage.content.PackModules;
import za.co.neroland.nerostorage.content.StorageComponents;
import za.co.neroland.nerostorage.item.PackItem;
import za.co.neroland.nerostorage.item.PouchItem;
import za.co.neroland.nerostorage.lost.PackRecordTable;
import za.co.neroland.nerostorage.lost.PackRecords;
import za.co.neroland.nerostorage.pack.BackSlots;
import za.co.neroland.nerostorage.pack.PackModuleSet;
import za.co.neroland.nerostorage.storage.PackModuleKind;
import za.co.neroland.nerostorage.storage.PackModuleRules;
import za.co.neroland.nerostorage.storage.PackTier;

/**
 * The running server's side of the link module: reads an online player's back slot and the pack record store when a
 * section is asked for, and keeps nothing. Core's snapshot API hands over only a player id, so the server is remembered
 * between its started and stopping events. Server thread only.
 */
public final class ServerStorageLinkSource implements StorageLinkSource {

    @Nullable
    private static volatile MinecraftServer server;

    /** The server started: the module can answer. */
    public static void started(MinecraftServer started) {
        server = started;
    }

    /** The server is stopping: the module answers "not available" until the next one. */
    public static void stopping(MinecraftServer stopping) {
        if (server == stopping) {
            server = null;
        }
    }

    @Nullable
    private static ServerPlayer player(UUID id) {
        MinecraftServer running = server;
        return running == null ? null : running.getPlayerList().getPlayer(id);
    }

    @Override
    public boolean online(UUID player) {
        return player(player) != null;
    }

    @Override
    @Nullable
    public Back back(UUID id) {
        ServerPlayer player = player(id);
        return player == null ? null : new Back(BackSlots.open(player), worn(BackSlots.worn(player)));
    }

    @Override
    @Nullable
    public List<PackRecordTable.Marker> lostPacks(UUID player) {
        MinecraftServer running = server;
        return running == null ? null : PackRecords.live(running).table().markersOf(player);
    }

    @Override
    public int retentionDays() {
        return NeroStorageConfig.lostPackRetentionDays();
    }

    @Nullable
    private static Worn worn(ItemStack pack) {
        if (!(pack.getItem() instanceof PackItem item)) {
            return null;
        }
        PackTier tier = item.tier();
        List<Line> items = new ArrayList<>();
        List<Pouch> pouches = new ArrayList<>();
        int used = 0;
        for (CrateContents.Entry entry : entries(StorageComponents.pack(pack))) {
            ItemStack stack = entry.stack();
            if (stack.isEmpty()) {
                continue;
            }
            used++;
            if (stack.getItem() instanceof PouchItem pouch) {
                List<Line> inside = lines(entries(StorageComponents.pouch(stack)));
                pouches.add(new Pouch(pouch.kind(), inside.size(), StorageComponents.pouchAuto(stack), inside));
            } else {
                items.add(line(stack));
            }
        }
        PackModules modules = StorageComponents.modules(pack);
        PackModuleSet active = PackModuleSet.of(modules, tier);
        List<Line> fitted = new ArrayList<>();
        for (CrateContents.Entry entry : modules.modules()) {
            if (!entry.stack().isEmpty() && PackModuleRules.active(tier, entry.slot())) {
                fitted.add(line(entry.stack()));
            }
        }
        Magnet magnet = null;
        if (active.has(PackModuleKind.MAGNET)) {
            magnet = !NeroStorageConfig.magnetEnabled() ? Magnet.DISABLED : active.magnetOn() ? Magnet.ON : Magnet.OFF;
        }
        return new Worn(tier, PackColour.shown(pack), used, items, pouches, fitted, magnet);
    }

    private static List<CrateContents.Entry> entries(@Nullable CrateContents contents) {
        return contents == null ? List.of() : contents.items();
    }

    private static List<Line> lines(List<CrateContents.Entry> entries) {
        List<Line> out = new ArrayList<>();
        for (CrateContents.Entry entry : entries) {
            if (!entry.stack().isEmpty()) {
                out.add(line(entry.stack()));
            }
        }
        return out;
    }

    /** The item type's own name: a stack's name can hold player text (an anvil name, a book title, a head's owner). */
    private static Line line(ItemStack stack) {
        return new Line(BuiltInRegistries.ITEM.getKey(stack.getItem()).toString(),
                Component.translatable(stack.getItem().getDescriptionId()).getString(), stack.getCount());
    }
}
