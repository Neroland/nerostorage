package za.co.neroland.nerostorage.storage;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Pack colours at the Pack Station: the swatches come from Neroland Core's shared palette (every registered finish,
 * by id), and a dyed pack keeps the chosen finish's colour in its item data. Pure rules, unit-tested.
 */
public final class PackDye {

    /** At most this many swatches are shown (Core's own palette has 20). */
    public static final int MAX_SWATCHES = 24;

    private PackDye() {
    }

    /** One palette entry: a finish id ({@code namespace:path}) and its {@code 0xRRGGBB} colour. */
    public record Swatch(String id, int rgb) {
        public Swatch {
            rgb &= 0xFFFFFF;
        }

        /** The lang key the station shows for this swatch. */
        public String langKey() {
            return "nerostorage.finish." + this.id.replace(':', '.');
        }
    }

    /** The station's swatches: sorted by id, one per id, at most {@link #MAX_SWATCHES}. */
    public static List<Swatch> palette(List<Swatch> finishes) {
        Map<String, Swatch> byId = new LinkedHashMap<>();
        finishes.stream().sorted(Comparator.comparing(Swatch::id)).forEach(s -> byId.putIfAbsent(s.id(), s));
        List<Swatch> out = new ArrayList<>(byId.values());
        return out.size() > MAX_SWATCHES ? List.copyOf(out.subList(0, MAX_SWATCHES)) : List.copyOf(out);
    }

    /** The colour a pack shows: its dye, or the tier's own colour when undyed. */
    public static int shown(Integer dyed, PackTier tier) {
        return dyed == null ? tier.colour() : dyed & 0xFFFFFF;
    }

    /** What pressing a swatch (or the clear button) at the station does. */
    public enum Recolour {
        /** The pack takes the colour and one dye is used. */
        DYE,
        /** The dye is taken off; nothing is used. */
        CLEAR,
        NO_PACK,
        NO_DYE,
        /** The pack already has that colour (or no colour to clear); nothing is used. */
        UNCHANGED,
        BAD_SWATCH
    }

    /**
     * The outcome of choosing swatch {@code index} (or -1 to clear the colour) with {@code current} the pack's colour
     * (null when undyed).
     */
    public static Recolour recolour(boolean docked, int index, List<Swatch> palette, boolean hasDye, Integer current) {
        if (!docked) {
            return Recolour.NO_PACK;
        }
        if (index < 0) {
            return current == null ? Recolour.UNCHANGED : Recolour.CLEAR;
        }
        if (index >= palette.size()) {
            return Recolour.BAD_SWATCH;
        }
        if (current != null && (current & 0xFFFFFF) == palette.get(index).rgb()) {
            return Recolour.UNCHANGED;
        }
        return hasDye ? Recolour.DYE : Recolour.NO_DYE;
    }
}
