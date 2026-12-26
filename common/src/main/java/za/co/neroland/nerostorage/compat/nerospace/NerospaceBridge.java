package za.co.neroland.nerostorage.compat.nerospace;

import net.minecraft.server.level.ServerPlayer;

import za.co.neroland.nerospace.api.NerospaceSuits;

/**
 * The only class that names a Nerospace type. Loaded only from {@link NerospaceCompat} once Nerospace is known to be
 * there; compiled against its stable public API alone.
 */
final class NerospaceBridge {

    private NerospaceBridge() {
    }

    /** Resolves the API now (all of it answers for no player), so a Nerospace without suit top-up fails at init. */
    static void probe() {
        NerospaceSuits.isSealed(null);
        NerospaceSuits.oxygen(null);
        NerospaceSuits.oxygenCapacity(null);
        NerospaceSuits.addOxygen(null, 0, true);
    }

    static boolean isSealed(ServerPlayer player) {
        return NerospaceSuits.isSealed(player);
    }

    static int oxygen(ServerPlayer player) {
        return NerospaceSuits.oxygen(player);
    }

    static int oxygenCapacity(ServerPlayer player) {
        return NerospaceSuits.oxygenCapacity(player);
    }

    static int addOxygen(ServerPlayer player, int air) {
        return NerospaceSuits.addOxygen(player, air, false);
    }
}
