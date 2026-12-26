package za.co.neroland.nerostorage.compat.nerologistics;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;

import za.co.neroland.nerostorage.NeroStorageCommon;
import za.co.neroland.nerostorage.platform.Services;
import za.co.neroland.nerostorage.storage.UplinkRules;

/**
 * NeroLogistics, when it is installed: the Uplink Module puts picked-up items into one of its item networks. Without
 * it, or after it fails, every call answers that there is no network. Nothing about a player crosses this façade.
 */
public final class NeroLogisticsCompat {

    private static final String MOD_ID = "nerologistics";

    private static boolean active;

    private NeroLogisticsCompat() {
    }

    /** Common init step 5. */
    public static void init() {
        if (!Services.PLATFORM.isModLoaded(MOD_ID)) {
            return;
        }
        try {
            active = NeroLogisticsBridge.probe();
        } catch (RuntimeException | LinkageError failure) {
            failed(failure);
        }
    }

    /** Whether NeroLogistics is installed and usable. */
    public static boolean active() {
        return active;
    }

    /** Whether an item network is reached from {@code pos}; never loads a chunk. */
    public static boolean hasNetwork(ServerLevel level, BlockPos pos) {
        if (!active) {
            return false;
        }
        try {
            return NeroLogisticsBridge.hasNetwork(level, pos);
        } catch (RuntimeException | LinkageError failure) {
            failed(failure);
            return false;
        }
    }

    /**
     * Puts a copy of {@code stack} into the item network reached from {@code pos}. Returns how many the network took;
     * the caller takes exactly that many away.
     */
    public static int insert(ServerLevel level, BlockPos pos, ItemStack stack) {
        if (!active || stack.isEmpty()) {
            return 0;
        }
        try {
            return UplinkRules.accepted(NeroLogisticsBridge.insert(level, pos, stack.copy()), stack.getCount());
        } catch (RuntimeException | LinkageError failure) {
            failed(failure);
            return 0;
        }
    }

    private static void failed(Throwable failure) {
        active = false;
        NeroStorageCommon.LOGGER.warn("[NeroStorage] NeroLogistics support is off: its API could not be used ({})",
                failure.getClass().getSimpleName());
    }
}
