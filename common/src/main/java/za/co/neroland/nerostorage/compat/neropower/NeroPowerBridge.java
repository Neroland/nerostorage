package za.co.neroland.nerostorage.compat.neropower;

import za.co.neroland.neropower.api.CarriedRadiation;

/**
 * The only class that names a NeroPower type. Loaded only from {@link NeroPowerCompat} once NeroPower is known to be
 * there; compiled against its public API alone.
 */
final class NeroPowerBridge {

    private NeroPowerBridge() {
    }

    static void register() {
        CarriedRadiation.registerContents(CarriedContents::inside);
        CarriedRadiation.registerCarried(CarriedContents::worn);
    }
}
