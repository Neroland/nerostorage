package za.co.neroland.nerostorage.compat.nerotech;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;

import za.co.neroland.nerolandcore.energy.EnergyConversions;

import za.co.neroland.nerostorage.NeroStorageCommon;
import za.co.neroland.nerostorage.platform.Services;
import za.co.neroland.nerostorage.storage.BatteryRules;

/**
 * NeroTech, when it is installed: a Battery Module charges near its wireless chargers. Without it, or after it fails,
 * nothing is offered. Nothing about a player crosses this façade.
 */
public final class NeroTechCompat {

    private static final String MOD_ID = "nerotech";

    private static boolean active;

    private NeroTechCompat() {
    }

    /** Common init step 5. */
    public static void init() {
        if (!Services.PLATFORM.isModLoaded(MOD_ID)) {
            return;
        }
        try {
            active = NeroTechBridge.probe();
        } catch (RuntimeException | LinkageError failure) {
            failed(failure);
        }
    }

    /** Takes up to {@code room} NE from the wireless chargers that reach {@code near}; the caller stores all of it. */
    public static long charge(ServerLevel level, BlockPos near, long room) {
        double ratio = EnergyConversions.neroToForgeRatio();
        long wanted = BatteryRules.wantedFe(room, ratio);
        if (!active || wanted <= 0) {
            return 0L;
        }
        try {
            long offered = Math.min(wanted, NeroTechBridge.offer(level, near, wanted, true));
            long ask = BatteryRules.costFe(BatteryRules.gained(offered, ratio), ratio, offered);
            if (ask <= 0) {
                return 0L;
            }
            return Math.min(room, BatteryRules.gained(NeroTechBridge.offer(level, near, ask, false), ratio));
        } catch (RuntimeException | LinkageError failure) {
            failed(failure);
            return 0L;
        }
    }

    private static void failed(Throwable failure) {
        active = false;
        NeroStorageCommon.LOGGER.warn("[NeroStorage] NeroTech support is off: its API could not be used ({})",
                failure.getClass().getSimpleName());
    }
}
