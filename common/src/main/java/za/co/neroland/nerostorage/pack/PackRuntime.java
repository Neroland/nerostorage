package za.co.neroland.nerostorage.pack;

import net.minecraft.world.item.ItemStack;

import za.co.neroland.nerostorage.content.PackModules;
import za.co.neroland.nerostorage.content.StorageComponents;
import za.co.neroland.nerostorage.storage.PackTier;

/**
 * One player's pack module state for the session, kept on the player entity (memory only, never saved, gone with the
 * entity): the cached module set and pack view, what the selected hotbar slot held last tick (for the Refill Module),
 * whether the Compactor has work, and the notice throttles. It holds item stacks and counters only.
 */
public final class PackRuntime {

    private PackModules modulesRef;
    private PackTier tierRef;
    private PackModuleSet set = PackModuleSet.NONE;

    PackContainer pack;

    ItemStack lastHeld = ItemStack.EMPTY;
    ItemStack lastTemplate = ItemStack.EMPTY;
    int lastCount;
    int lastSelected = -1;

    boolean compactDirty;
    long nextCompact;

    int voided;
    long nextVoidNotice;
    long nextFullNotice;

    /** Uplink: notice throttle, items the network just refused (by item, for a second), and the button cooldown. */
    za.co.neroland.nerostorage.storage.UplinkRules.Notices uplinkNotices =
            new za.co.neroland.nerostorage.storage.UplinkRules.Notices();
    private final java.util.Map<net.minecraft.world.item.Item, Long> uplinkRefused = new java.util.HashMap<>();
    private long nextSend;

    /** Whether the network refused this item within the last second. */
    boolean uplinkRefused(net.minecraft.world.item.Item item, long now) {
        Long until = this.uplinkRefused.get(item);
        return until != null && now < until;
    }

    void refuseUplink(net.minecraft.world.item.Item item, long now) {
        if (this.uplinkRefused.size() >= 64) {
            this.uplinkRefused.values().removeIf(until -> now >= until);
        }
        this.uplinkRefused.put(item, now + za.co.neroland.nerostorage.storage.UplinkRules.RETRY_TICKS);
    }

    /** One "send contents" a second. */
    boolean maySendContents(long now) {
        if (now < this.nextSend) {
            return false;
        }
        this.nextSend = now + za.co.neroland.nerostorage.storage.UplinkRules.RETRY_TICKS;
        return true;
    }

    /**
     * The player's own client asked for no Tool Roll auto-swap (client-local setting, sent as an inventory-menu button;
     * session only). Not cleared with the module state.
     */
    private boolean toolSwapOff;
    /** Game time of the last Tool Roll swap, for the cooldown; session only. */
    private long lastToolSwap = Long.MIN_VALUE;

    public boolean toolSwapOff() {
        return this.toolSwapOff;
    }

    public void setToolSwapOff(boolean off) {
        this.toolSwapOff = off;
    }

    /** Ticks since the last Tool Roll swap, or -1 when none this session. */
    public long ticksSinceToolSwap(long now) {
        return this.lastToolSwap == Long.MIN_VALUE ? -1L : Math.max(0L, now - this.lastToolSwap);
    }

    public void markToolSwap(long now) {
        this.lastToolSwap = now;
    }

    /** Forgets the Tool Roll state too (erasure). */
    void clearAll() {
        this.clear();
        this.toolSwapOff = false;
        this.lastToolSwap = Long.MIN_VALUE;
    }

    /** The worn pack's modules, rebuilt only when its {@code pack_modules} value or tier changed. */
    PackModuleSet modules(ItemStack worn, PackTier tier) {
        PackModules current = StorageComponents.modules(worn);
        if (current != this.modulesRef || tier != this.tierRef) {
            this.modulesRef = current;
            this.tierRef = tier;
            this.set = PackModuleSet.of(current, tier);
        }
        return this.set;
    }

    /** Forgets everything (erasure, or the pack came off). */
    void clear() {
        this.modulesRef = null;
        this.tierRef = null;
        this.set = PackModuleSet.NONE;
        this.pack = null;
        this.lastHeld = ItemStack.EMPTY;
        this.lastTemplate = ItemStack.EMPTY;
        this.lastCount = 0;
        this.lastSelected = -1;
        this.compactDirty = false;
        this.voided = 0;
        this.uplinkNotices = new za.co.neroland.nerostorage.storage.UplinkRules.Notices();
        this.uplinkRefused.clear();
        this.nextSend = 0;
    }
}
