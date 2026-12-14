package za.co.neroland.nerostorage.storage;

import java.util.Collection;

/**
 * Pack module slots: how many each tier has, what may go in one, and where the two filter rows sit in the module tab.
 * Pure Java: unit-tested on a plain JVM.
 */
public final class PackModuleRules {

    /** Ghost slots in each filter list. */
    public static final int FILTER_SLOTS = 9;

    private PackModuleRules() {
    }

    /** Module slots per tier: Satchel 1, Field Pack 2, Expedition Pack 3, Void Pack 4. */
    public static int slots(PackTier tier) {
        return tier == null ? 0 : tier.ordinal() + 1;
    }

    /** The most module slots any pack has. */
    public static int maxSlots() {
        return slots(PackTier.values()[PackTier.values().length - 1]);
    }

    /**
     * Whether {@code kind} may go in a module slot while {@code others} (the kinds in the pack's other module slots,
     * not the target slot) are fitted. {@code null} (not a pack module) never fits; a unique kind fits once.
     */
    public static boolean mayInstall(PackModuleKind kind, Collection<PackModuleKind> others) {
        if (kind == null) {
            return false;
        }
        return !kind.unique() || others == null || !others.contains(kind);
    }

    /** How many of {@code kind} are in {@code fitted}. */
    public static int count(Collection<PackModuleKind> fitted, PackModuleKind kind) {
        int n = 0;
        if (fitted != null) {
            for (PackModuleKind k : fitted) {
                if (k == kind) {
                    n++;
                }
            }
        }
        return n;
    }

    /** Whether a module index read from item data fits the tier (anything beyond is kept but inactive). */
    public static boolean active(PackTier tier, int moduleSlot) {
        return moduleSlot >= 0 && moduleSlot < slots(tier);
    }

    /**
     * The storage row (0-based, in the module tab) that shows a filter list: the Pickup Filter on row 1, the Void
     * Filter on row 2. A Satchel has only two rows, and only one module slot, so its one fitted filter uses row 1.
     */
    public static int filterRow(PackTier tier, boolean voidFilter) {
        if (!voidFilter) {
            return 1;
        }
        return tier.rows() >= 3 ? 2 : 1;
    }
}
