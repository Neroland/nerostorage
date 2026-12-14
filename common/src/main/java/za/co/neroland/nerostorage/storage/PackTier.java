package za.co.neroland.nerostorage.storage;

/**
 * The four field pack tiers, smallest first. A tier is a slot count (nine columns), the tier its smithing upgrade
 * makes and the colour the pack shows on a player's back. Pure Java: unit-tested on a plain JVM.
 */
public enum PackTier {

    SATCHEL("satchel", 2, 0x8B5E3C),
    FIELD_PACK("field_pack", 3, 0x3FA7A0),
    EXPEDITION_PACK("expedition_pack", 5, 0x7C8794),
    VOID_PACK("void_pack", 7, 0xC478FF);

    public static final int COLUMNS = 9;

    private final String id;
    private final int rows;
    private final int colour;

    PackTier(String id, int rows, int colour) {
        this.id = id;
        this.rows = rows;
        this.colour = colour;
    }

    /** The item and menu id path. */
    public String id() {
        return this.id;
    }

    public int rows() {
        return this.rows;
    }

    public int slots() {
        return this.rows * COLUMNS;
    }

    /** The body colour drawn on a player's back, {@code 0xRRGGBB}. */
    public int colour() {
        return this.colour;
    }

    /** The trim colour drawn on a player's back: amber on the Void Pack, steel on the rest. */
    public int trim() {
        return this == VOID_PACK ? 0xFFA940 : 0x3A4148;
    }

    /** The tier the smithing upgrade turns this one into, or {@code null} for the top tier. */
    public PackTier next() {
        return switch (this) {
            case SATCHEL -> FIELD_PACK;
            case FIELD_PACK -> EXPEDITION_PACK;
            case EXPEDITION_PACK -> VOID_PACK;
            case VOID_PACK -> null;
        };
    }

    /** 1 to 4 for the tiers, as carried in the player's synced back-slot byte (0 means no pack). */
    public int code() {
        return this.ordinal() + 1;
    }

    /** The tier for a {@link #code()}, or {@code null} for 0 or an unknown value. */
    public static PackTier byCode(int code) {
        PackTier[] all = values();
        return code >= 1 && code <= all.length ? all[code - 1] : null;
    }

    public static PackTier byId(String id) {
        for (PackTier tier : values()) {
            if (tier.id.equals(id)) {
                return tier;
            }
        }
        return null;
    }
}
