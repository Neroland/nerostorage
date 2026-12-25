package za.co.neroland.nerostorage.compat.nerocreatures;

import za.co.neroland.nerostorage.compat.Siblings;

/**
 * NeroCreatures, when it is installed: any field pack hangs on a saddled mount as its saddlebag, and opens in the usual
 * pack screen. The mount keeps the very item, so its contents exist once.
 */
public final class NeroCreaturesCompat {

    private static final String MOD_ID = "nerocreatures";

    private NeroCreaturesCompat() {
    }

    /** Common init step 5a. */
    public static void init() {
        Siblings.start(MOD_ID, () -> NeroCreaturesBridge.register());
    }
}
