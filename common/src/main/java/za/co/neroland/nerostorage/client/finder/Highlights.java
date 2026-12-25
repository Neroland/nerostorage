package za.co.neroland.nerostorage.client.finder;

import java.util.List;

import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;

import org.jetbrains.annotations.Nullable;

import za.co.neroland.nerostorage.network.StoragePayloads;
import za.co.neroland.nerostorage.storage.FinderRules;

/**
 * The containers this client outlines at the moment: the last answer of an Item Finder or the group of a Bin Linker.
 * Memory only: gone after {@link FinderRules#SHOW_TICKS} or when the player changes world.
 */
public final class Highlights {

    private static final int FOUND = 0xFFFFB03A;
    private static final int GROUP = 0xFF4FD6E8;

    private static List<StoragePayloads.Spot> spots = List.of();
    private static boolean group;
    private static int left;
    @Nullable
    private static ClientLevel level;

    private Highlights() {
    }

    static void show(List<StoragePayloads.Spot> next, boolean isGroup) {
        spots = next;
        group = isGroup;
        level = Minecraft.getInstance().level;
        left = next.isEmpty() ? 0 : FinderRules.SHOW_TICKS;
    }

    static void tick() {
        if (left > 0) {
            left--;
        }
        if (left == 0 || Minecraft.getInstance().level != level) {
            spots = List.of();
            level = null;
            left = 0;
        }
    }

    /** What to outline this frame; empty most of the time. */
    static List<StoragePayloads.Spot> spots() {
        return Minecraft.getInstance().level == level ? spots : List.of();
    }

    /** The outline's colour and present strength as {@code 0xAARRGGBB}. */
    static int colour() {
        int alpha = Math.round(FinderRules.strength(left) * 255);
        return (alpha << 24) | ((group ? GROUP : FOUND) & 0xFFFFFF);
    }
}
