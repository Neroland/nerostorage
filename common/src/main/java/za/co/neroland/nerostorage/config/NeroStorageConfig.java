package za.co.neroland.nerostorage.config;

import za.co.neroland.nerolandcore.config.ConfigManager;
import za.co.neroland.nerolandcore.config.ConfigSchema;
import za.co.neroland.nerolandcore.config.ConfigValue;

import za.co.neroland.nerostorage.NeroStorageCommon;

/**
 * NeroStorage config schema, built on Neroland Core's config framework (file {@code config/nerostorage.properties},
 * hot-reloadable via {@code /neroland config reload}). Registered once from {@link NeroStorageCommon#init()},
 * before anything else; every other subsystem reads it, including telemetry's opt-out flag.
 *
 * <p><b>POPIA/GDPR:</b> {@code telemetryEnabled} is deliberately <b>not</b> server-authoritative: anonymous
 * crash reporting is a per-client opt-out that a server must never force on or off.
 */
public final class NeroStorageConfig {

    public static final ConfigSchema SCHEMA =
            ConfigSchema.create(NeroStorageCommon.MOD_ID, "NeroStorage configuration.");

    private static final ConfigValue<Boolean> TELEMETRY = SCHEMA.bool(
            "telemetryEnabled", true, false,
            "send anonymous, NeroStorage-only crash reports (Sentry, EU servers) - ON by default. Sends the "
                    + "stack trace, mod/MC/loader/OS/Java versions and your other installed mods' ids "
                    + "and versions; never your IP, username, UUID, position, world data or chat; file paths "
                    + "are scrubbed of your account name. Set false to opt out of all of it (takes effect "
                    + "on restart). See PRIVACY.md");

    private static final ConfigValue<Boolean> BACK_SLOT_REQUIRES_HARNESS = SCHEMA.bool(
            "backSlotRequiresHarness", true, true,
            "the back slot starts locked and a player opens it once by using a Pack Harness (consumed). Set false "
                    + "to give every player an open back slot");

    private static final ConfigValue<Boolean> KEEP_PACK_ON_DEATH = SCHEMA.bool(
            "keepPackOnDeath", false, true,
            "keep the worn pack (with its contents) through death even when keepInventory is off. Off by default: "
                    + "the pack drops as one item with the rest of the inventory");

    private static final ConfigValue<Boolean> MAGNET_ENABLED = SCHEMA.bool(
            "magnetEnabled", true, true,
            "let the Magnet Module pull dropped items towards a player wearing it. Set false to switch every magnet "
                    + "off on this server (the other pack modules keep working)");

    private static final ConfigValue<Integer> MAGNET_MAX_RADIUS = SCHEMA.intRange(
            "magnetMaxRadius", 10, 1, 16, true,
            "the largest Magnet Module radius in blocks, however many Range Modules a pack carries (base 4, +2 per "
                    + "Range Module)");

    private static final ConfigValue<Integer> MAGNET_SCAN_INTERVAL = SCHEMA.intRange(
            "magnetScanInterval", 10, 2, 100, true,
            "ticks between two Magnet Module scans with no Speed Module (each Speed Module takes 2 off, never "
                    + "below 2). Raise it to lighten a busy server");

    private NeroStorageConfig() {
    }

    /** Whether the back slot needs a Pack Harness before it takes a pack (server-authoritative, synced). */
    public static boolean backSlotRequiresHarness() {
        return BACK_SLOT_REQUIRES_HARNESS.get();
    }

    /** Whether a death keeps the worn pack when the inventory drops (server-authoritative). */
    public static boolean keepPackOnDeath() {
        return KEEP_PACK_ON_DEATH.get();
    }

    /** Whether Magnet Modules work on this server (server-authoritative). */
    public static boolean magnetEnabled() {
        return MAGNET_ENABLED.get();
    }

    /** The Magnet Module's largest radius in blocks (server-authoritative). */
    public static int magnetMaxRadius() {
        return MAGNET_MAX_RADIUS.get();
    }

    /** The Magnet Module's base scan interval in ticks (server-authoritative). */
    public static int magnetScanInterval() {
        return MAGNET_SCAN_INTERVAL.get();
    }

    /**
     * Whether anonymous NeroStorage-only crash reporting is on (default true, opt-out). Read once at bootstrap by
     * {@code NeroStorageTelemetry.init()}; changes take effect on restart.
     */
    public static boolean isTelemetryEnabled() {
        return TELEMETRY.get();
    }

    /** Registers the schema with Core's ConfigManager. Called once from common init. */
    public static void init() {
        ConfigManager.register(SCHEMA);
    }
}
