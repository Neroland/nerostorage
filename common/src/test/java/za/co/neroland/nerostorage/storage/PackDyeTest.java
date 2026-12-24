package za.co.neroland.nerostorage.storage;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.Test;

class PackDyeTest {

    private static final List<PackDye.Swatch> CORE = List.of(new PackDye.Swatch("neroland:white", 0xF9FFFE),
            new PackDye.Swatch("neroland:black", 0x1D1D21), new PackDye.Swatch("neroland:nero_alloy", 0x5A6470),
            new PackDye.Swatch("neroland:black", 0x000000));

    @Test
    void paletteIsSortedDedupedAndCapped() {
        List<PackDye.Swatch> palette = PackDye.palette(CORE);
        assertEquals(List.of("neroland:black", "neroland:nero_alloy", "neroland:white"),
                palette.stream().map(PackDye.Swatch::id).toList());
        assertEquals(0x1D1D21, palette.get(0).rgb());
        assertEquals("nerostorage.finish.neroland.nero_alloy", palette.get(1).langKey());
        List<PackDye.Swatch> many = new ArrayList<>();
        for (int i = 0; i < 40; i++) {
            many.add(new PackDye.Swatch("x:" + (char) ('a' + i % 26) + i, i));
        }
        assertEquals(PackDye.MAX_SWATCHES, PackDye.palette(many).size());
        assertEquals(0xFFFFFF, new PackDye.Swatch("a:b", 0xFFFFFFFF).rgb());
    }

    @Test
    void shownColour() {
        assertEquals(PackTier.FIELD_PACK.colour(), PackDye.shown(null, PackTier.FIELD_PACK));
        assertEquals(0x123456, PackDye.shown(0xFF123456, PackTier.FIELD_PACK));
    }

    @Test
    void recolour() {
        List<PackDye.Swatch> palette = PackDye.palette(CORE);
        assertEquals(PackDye.Recolour.NO_PACK, PackDye.recolour(false, 0, palette, true, null));
        assertEquals(PackDye.Recolour.DYE, PackDye.recolour(true, 0, palette, true, null));
        assertEquals(PackDye.Recolour.NO_DYE, PackDye.recolour(true, 0, palette, false, null));
        assertEquals(PackDye.Recolour.UNCHANGED, PackDye.recolour(true, 0, palette, true, 0x1D1D21));
        assertEquals(PackDye.Recolour.BAD_SWATCH, PackDye.recolour(true, 9, palette, true, null));
        assertEquals(PackDye.Recolour.CLEAR, PackDye.recolour(true, -1, palette, false, 0x1D1D21));
        assertEquals(PackDye.Recolour.UNCHANGED, PackDye.recolour(true, -1, palette, false, null));
    }
}
