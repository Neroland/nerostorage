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

    private static final ConfigValue<Integer> OXYGEN_RESERVOIR_CAPACITY = SCHEMA.intRange(
            "oxygenReservoirCapacity", 900, 0, 9000, true,
            "air units an Oxygen Reservoir Module holds (a plain Nerospace suit holds 900). Set 0 to switch the "
                    + "module off. Only used with Nerospace installed");

    private static final ConfigValue<Integer> BATTERY_CAPACITY = SCHEMA.intRange(
            "batteryCapacity", 500_000, 1_000, 1_000_000_000, true,
            "Nero energy (NE) one Battery Module holds. Lowering it never destroys energy already stored");

    private static final ConfigValue<Integer> BATTERY_TRANSFER_PER_TICK = SCHEMA.intRange(
            "batteryTransferPerTick", 1_000, 1, 10_000_000, true,
            "the most Nero energy (NE) per tick a Battery Module takes in, and the most it gives to carried items");

    private static final ConfigValue<Boolean> UPLINK_ENABLED = SCHEMA.bool(
            "uplinkEnabled", true, true,
            "let the Uplink Module send picked-up items into its linked NeroLogistics network (needs NeroLogistics). "
                    + "Set false to switch every uplink off on this server");

    private static final ConfigValue<Integer> UPLINK_RANGE = SCHEMA.intRange(
            "uplinkRange", 32, 4, 512, true,
            "how far in blocks a player may be from the linked block, in the same dimension and with its chunk loaded "
                    + "(+16 per Range Module in the pack)");

    private static final ConfigValue<Boolean> CAMP_ENABLED = SCHEMA.bool(
            "campEnabled", true, true,
            "let players pitch a camp: sneak and use a pack on the ground (or sneak and press the Open Pack key) to "
                    + "set it down with a bedroll. A bedroll lets you sleep through the night but never sets your "
                    + "spawn point");

    private static final ConfigValue<Integer> CAMP_LOCK_DAYS = SCHEMA.intRange(
            "campLockDays", 30, 1, 90, true,
            "days a camp stays locked to the player who pitched it (and operators). After that, or once that "
                    + "player's data is erased, anyone may open it or pick it up");

    private static final ConfigValue<Integer> LOST_PACK_RETENTION_DAYS = SCHEMA.intRange(
            "lostPackRetentionDays", 7, 1, 30, true,
            "days a lost-pack marker is kept for the player whose worn pack dropped on death. It also goes as soon "
                    + "as the pack is picked up, and when the player's data is erased");
    private static final ConfigValue<Integer> SHARED_STORAGE_RETENTION_DAYS = SCHEMA.intRange(
            "sharedStorageRetentionDays", 365, 0, 3650, true,
            "Days without use after which a player's locker compartment is emptied for good, and a Drop Box or Supply "
                    + "Cache forgets its owner. 0 = never.");

    private static final ConfigValue<Boolean> TOOL_ROLL_SWAP_ENABLED = SCHEMA.bool(
            "toolRollSwapEnabled", true, true,
            "let a Tool Roll swap a better tool into the main hand when a player starts breaking a block. Set false "
                    + "to switch the auto-swap off on this server (Tool Rolls still hold tools)");

    private static final ConfigValue<Boolean> TOOL_ROLL_AUTO_SWAP = SCHEMA.bool(
            "toolRollAutoSwap", true, false,
            "this computer only: let your Tool Rolls swap tools for you. Set false to opt out on every server you "
                    + "join (the server keeps the choice for the session only)");

    private static final ConfigValue<Boolean> PACK_TETHER_ENABLED = SCHEMA.bool(
            "packTetherEnabled", true, true,
            "let a Pack Tether in the inventory or the worn pack keep the worn pack through death (the charm is "
                    + "used up). Set false to make the charm do nothing; keepPackOnDeath still applies");

    private static final ConfigValue<Boolean> DOLLY_ENABLED = SCHEMA.bool(
            "dollyEnabled", true, true,
            "let players lift containers with the Crate Dolly and set them down elsewhere, contents and all");

    private static final ConfigValue<Boolean> DOLLY_ALLOW_ANY_CONTAINER = SCHEMA.bool(
            "dollyAllowAnyContainer", false, true,
            "let the Crate Dolly lift any block that holds items, not only those in the nerostorage:dolly_allowed "
                    + "block tag (NeroStorage storage, chests, barrels, shulker boxes). The "
                    + "nerostorage:dolly_blacklist tag still wins");

    private static final ConfigValue<Integer> BIN_LINKER_MAX_MEMBERS = SCHEMA.intRange(
            "binLinkerMaxMembers", 32, 1, 64, true,
            "how many touching crates and bins one Bin Linker joins without modules (each Range Module adds 16, never "
                    + "above 96)");

    private static final ConfigValue<Integer> ITEM_FINDER_RADIUS = SCHEMA.intRange(
            "itemFinderRadius", 32, 8, 64, true,
            "how far the Item Finder looks, in blocks around the player. It reads loaded chunks only");

    private static final ConfigValue<Boolean> LINK_MODULE_ENABLED = SCHEMA.bool(
            "linkModuleEnabled", true, true,
            "let the NeroLink companion app show players their own worn pack and lost packs (needs the NeroLink mod on "
                    + "the server). Set false to leave NeroStorage out of the app (takes effect on restart)");

    private NeroStorageConfig() {
    }

    /** Whether Tool Rolls may swap tools on this server (server-authoritative). */
    public static boolean toolRollSwapEnabled() {
        return TOOL_ROLL_SWAP_ENABLED.get();
    }

    /** This client's own Tool Roll opt-out (client-local; sent to the server as a menu button). */
    public static boolean toolRollAutoSwap() {
        return TOOL_ROLL_AUTO_SWAP.get();
    }

    /** Whether the Pack Tether works (server-authoritative). */
    public static boolean packTetherEnabled() {
        return PACK_TETHER_ENABLED.get();
    }

    /** Whether the Crate Dolly works (server-authoritative). */
    public static boolean dollyEnabled() {
        return DOLLY_ENABLED.get();
    }

    /** Whether the Crate Dolly lifts any container (server-authoritative). */
    public static boolean dollyAllowAnyContainer() {
        return DOLLY_ALLOW_ANY_CONTAINER.get();
    }

    /** Crates and bins one Bin Linker joins without modules (server-authoritative). */
    public static int binLinkerMaxMembers() {
        return BIN_LINKER_MAX_MEMBERS.get();
    }

    /** The Item Finder's radius in blocks (server-authoritative). */
    public static int itemFinderRadius() {
        return ITEM_FINDER_RADIUS.get();
    }

    /** Whether NeroStorage answers the NeroLink companion app (server-authoritative). */
    public static boolean linkModuleEnabled() {
        return LINK_MODULE_ENABLED.get();
    }

    /** NE one Battery Module holds (server-authoritative). */
    public static long batteryCapacity() {
        return BATTERY_CAPACITY.get();
    }

    /** NE per tick a Battery Module moves each way (server-authoritative). */
    public static long batteryTransferPerTick() {
        return BATTERY_TRANSFER_PER_TICK.get();
    }

    /** Whether Uplink Modules work (server-authoritative). */
    public static boolean uplinkEnabled() {
        return UPLINK_ENABLED.get();
    }

    /** The Uplink Module's base range in blocks (server-authoritative). */
    public static int uplinkRange() {
        return UPLINK_RANGE.get();
    }

    /** Whether camps may be pitched (server-authoritative). */
    public static boolean campEnabled() {
        return CAMP_ENABLED.get();
    }

    /** Days a camp stays locked to its owner (server-authoritative). */
    public static int campLockDays() {
        return CAMP_LOCK_DAYS.get();
    }

    /** Days a lost-pack marker is kept (server-authoritative). */
    public static int lostPackRetentionDays() {
        return LOST_PACK_RETENTION_DAYS.get();
    }

    /** Days without use after which locker compartments and block owners are dropped (server-authoritative). */
    public static int sharedStorageRetentionDays() {
        return SHARED_STORAGE_RETENTION_DAYS.get();
    }

    /** Whether the back slot needs a Pack Harness before it takes a pack (server-authoritative, synced). */
    public static boolean backSlotRequiresHarness() {
        return BACK_SLOT_REQUIRES_HARNESS.get();
    }

    /** Whether a death keeps the worn pack when the inventory drops (server-authoritative). */
    public static boolean keepPackOnDeath() {
        return KEEP_PACK_ON_DEATH.get();
    }

    /** Air units an Oxygen Reservoir Module holds; 0 switches it off (server-authoritative, synced). */
    public static int oxygenReservoirCapacity() {
        return OXYGEN_RESERVOIR_CAPACITY.get();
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
