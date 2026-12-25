package za.co.neroland.nerostorage.compat.nerospace;

import java.util.function.ToIntFunction;

import net.minecraft.server.level.ServerPlayer;

import za.co.neroland.nerostorage.compat.Siblings;
import za.co.neroland.nerostorage.storage.PackModuleKind;

/**
 * Nerospace, when it is installed: the Oxygen Reservoir Module tops up a worn suit. Without it, or after it fails,
 * every call answers that there is no suit. Nothing about the player is kept or logged.
 */
public final class NerospaceCompat {

    private static boolean active;

    private NerospaceCompat() {
    }

    /** Common init step 5a. */
    public static void init() {
        active = Siblings.start(PackModuleKind.OXYGEN_RESERVOIR.requiredMod(), () -> NerospaceBridge.probe());
    }

    /** Whether suits can be topped up at all. */
    public static boolean active() {
        return active;
    }

    /** Whether the player wears a full, unbreached suit. */
    public static boolean isSealed(ServerPlayer player) {
        return ask(player, p -> NerospaceBridge.isSealed(p) ? 1 : 0) == 1;
    }

    public static int oxygen(ServerPlayer player) {
        return ask(player, p -> NerospaceBridge.oxygen(p));
    }

    public static int oxygenCapacity(ServerPlayer player) {
        return ask(player, p -> NerospaceBridge.oxygenCapacity(p));
    }

    /** Offers {@code air} units to the player's suit; how many it took. */
    public static int addOxygen(ServerPlayer player, int air) {
        return Math.max(0, Math.min(air, ask(player, p -> NerospaceBridge.addOxygen(p, air))));
    }

    private static int ask(ServerPlayer player, ToIntFunction<ServerPlayer> question) {
        if (!active) {
            return 0;
        }
        try {
            return question.applyAsInt(player);
        } catch (RuntimeException | LinkageError failure) {
            active = false;
            Siblings.failed(PackModuleKind.OXYGEN_RESERVOIR.requiredMod(), failure);
            return 0;
        }
    }
}
