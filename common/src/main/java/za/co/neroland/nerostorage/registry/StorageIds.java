package za.co.neroland.nerostorage.registry;

import net.minecraft.resources.Identifier;

import za.co.neroland.nerostorage.NeroStorageCommon;

/** Every NeroStorage registry path as a plain string, and the id helper. */
public final class StorageIds {

    public static final String FREIGHT_CRATE = "freight_crate";
    public static final String REINFORCED_FREIGHT_CRATE = "reinforced_freight_crate";
    public static final String HEAVY_FREIGHT_CRATE = "heavy_freight_crate";
    public static final String SMALL_BULK_BIN = "small_bulk_bin";
    public static final String BULK_BIN = "bulk_bin";
    public static final String LARGE_BULK_BIN = "large_bulk_bin";
    public static final String REINFORCED_CRATE_KIT = "reinforced_crate_kit";
    public static final String HEAVY_CRATE_KIT = "heavy_crate_kit";

    public static final String COMPONENT_CRATE_CONTENTS = "crate_contents";
    public static final String COMPONENT_BIN_CONTENTS = "bin_contents";
    public static final String COMPONENT_PACK_CONTENTS = "pack_contents";
    public static final String COMPONENT_PACK_MODULES = "pack_modules";
    public static final String PACK_HARNESS = "pack_harness";
    public static final String PACK_STATION = "pack_station";
    public static final String BIN_LINKER = "bin_linker";
    public static final String ITEM_FINDER = "item_finder";
    public static final String CAMP_PACK = "camp_pack";
    public static final String BEDROLL = "bedroll";
    public static final String COMPONENT_LOST_MARKER = "lost_marker";
    public static final String COMPONENT_POUCH_CONTENTS = "pouch_contents";
    public static final String COMPONENT_POUCH_AUTO = "pouch_auto";
    public static final String COMPONENT_DOLLY_LOAD = "dolly_load";
    public static final String COMPONENT_BATTERY_CHARGE = "battery_charge";
    public static final String COMPONENT_UPLINK_TARGET = "uplink_target";
    public static final String CRATE_DOLLY = "crate_dolly";
    public static final String PACK_TETHER = "pack_tether";

    public static final String LOCKER = "locker";
    public static final String DROP_BOX = "drop_box";
    public static final String SUPPLY_CACHE = "supply_cache";
    public static final String COMPONENT_SHARED_SETUP = "shared_setup";

    private StorageIds() {
    }

    public static Identifier id(String path) {
        return Identifier.fromNamespaceAndPath(NeroStorageCommon.MOD_ID, path);
    }
}
