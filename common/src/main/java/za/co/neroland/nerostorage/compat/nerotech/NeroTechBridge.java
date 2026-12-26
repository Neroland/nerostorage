package za.co.neroland.nerostorage.compat.nerotech;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;

import za.co.neroland.nerotech.api.WirelessCharging;

/**
 * The only class that names a NeroTech type. Loaded only from {@link NeroTechCompat} once NeroTech is known to be
 * there; compiled against its public API alone.
 */
final class NeroTechBridge {

    private NeroTechBridge() {
    }

    /** Resolves the API now, so a missing or too old NeroTech fails at init. */
    static boolean probe() {
        return WirelessCharging.class.getName() != null;
    }

    /** Forge Energy taken from the wireless chargers that reach {@code near}. */
    static long offer(ServerLevel level, BlockPos near, long maxFe, boolean simulate) {
        return WirelessCharging.offer(level, near, maxFe, simulate);
    }
}
