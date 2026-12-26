package za.co.neroland.nerostorage.compat.neropower;

import za.co.neroland.nerostorage.compat.Siblings;
import za.co.neroland.nerostorage.storage.PackModuleKind;

/**
 * NeroPower, when it is installed: radioactive items in packs, pouches, crates and bins irradiate whoever carries them,
 * unless the pack has a Shielded Lining. Without NeroPower nothing is registered.
 */
public final class NeroPowerCompat {

    private NeroPowerCompat() {
    }

    /** Common init step 5a. */
    public static void init() {
        Siblings.start(PackModuleKind.SHIELDED_LINING.requiredMod(), () -> NeroPowerBridge.register());
    }
}
