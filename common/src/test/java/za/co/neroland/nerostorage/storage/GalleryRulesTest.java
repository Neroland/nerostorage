package za.co.neroland.nerostorage.storage;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Optional;

import org.junit.jupiter.api.Test;

class GalleryRulesTest {

    @Test
    void onlyCreativePlayers() {
        assertEquals(Optional.of("nerostorage.gallery.players_only"), GalleryRules.refusal(false, false));
        assertEquals(Optional.of("nerostorage.gallery.creative_only"), GalleryRules.refusal(true, false));
        assertTrue(GalleryRules.refusal(true, true).isEmpty());
    }

    @Test
    void rowIsCentred() {
        assertEquals(5, GalleryRules.offsetOfFirst(6));
        assertEquals(0, GalleryRules.offsetOfFirst(1));
        assertEquals(0, GalleryRules.offsetOfFirst(0));
    }

    @Test
    void clearIsACube() {
        assertTrue(GalleryRules.withinClear(0, 64, 0, 32, 32, -32));
        assertFalse(GalleryRules.withinClear(0, 64, 0, 33, 64, 0));
    }
}
