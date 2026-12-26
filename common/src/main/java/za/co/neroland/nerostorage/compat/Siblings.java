package za.co.neroland.nerostorage.compat;

import za.co.neroland.nerostorage.NeroStorageCommon;
import za.co.neroland.nerostorage.platform.Services;

/** What every optional sibling integration shares: start it only when the mod is there, and never let it fail loudly. */
public final class Siblings {

    private Siblings() {
    }

    /** Runs {@code start} when {@code modId} is installed; whether it ran without failing. */
    public static boolean start(String modId, Runnable start) {
        if (!Services.PLATFORM.isModLoaded(modId)) {
            return false;
        }
        try {
            start.run();
            return true;
        } catch (RuntimeException | LinkageError failure) {
            failed(modId, failure);
            return false;
        }
    }

    /** Logs that an integration is off: the mod id and the kind of failure, nothing else. */
    public static void failed(String modId, Throwable failure) {
        NeroStorageCommon.LOGGER.warn("[NeroStorage] {} support is off: its API could not be used ({})", modId,
                failure.getClass().getSimpleName());
    }
}
