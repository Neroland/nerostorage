package za.co.neroland.nerostorage.platform;

import java.util.ServiceLoader;

import za.co.neroland.nerostorage.NeroStorageCommon;

/**
 * Loads loader-specific platform-seam implementations via {@link ServiceLoader}: {@link PlatformInfo} and
 * {@link NetworkPlatform}.
 *
 * <p>Every seam is resolved during class initialisation, which happens the first time
 * {@code NeroStorageCommon.init()} touches this class, <b>never lazily mid-tick</b>: a lazy {@link ServiceLoader}
 * read can throw {@code ServiceConfigurationError} out of gameplay code if the jar has become unreadable.
 */
public final class Services {

    public static final PlatformInfo PLATFORM = load(PlatformInfo.class);
    public static final NetworkPlatform NETWORK = load(NetworkPlatform.class);

    private Services() {
    }

    /** Resolves every seam now, so nothing has to be resolved on a tick path later. */
    public static void init() {
        NeroStorageCommon.LOGGER.debug("[NeroStorage] platform seams resolved ({}, {})", PLATFORM.getPlatformName(),
                NETWORK.getClass().getSimpleName());
    }

    public static <T> T load(Class<T> clazz) {
        final T loaded = ServiceLoader.load(clazz)
                .findFirst()
                .orElseThrow(() -> new NullPointerException(
                        "No implementation found for service " + clazz.getName()));
        NeroStorageCommon.LOGGER.debug("Loaded service {} -> {}", clazz.getSimpleName(), loaded.getClass().getName());
        return loaded;
    }
}
