package za.co.neroland.nerostorage.storage;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class SearchFilterTest {

    @Test
    void emptyMatchesAll() {
        assertTrue(SearchFilter.of("  ").isEmpty());
        assertTrue(SearchFilter.of(null).matches("Stone", "minecraft"));
    }

    @Test
    void wordsAndModFilter() {
        assertTrue(SearchFilter.of("STONE").matches("Cobblestone", "minecraft"));
        assertTrue(SearchFilter.of("nero @core").matches("Nero Alloy Plate", "nerolandcore"));
        assertFalse(SearchFilter.of("nero @minecraft").matches("Nero Alloy Plate", "nerolandcore"));
        assertFalse(SearchFilter.of("plate ingot").matches("Nero Alloy Plate", "nerolandcore"));
        assertTrue(SearchFilter.of("@").matches("Anything", "x"));
    }
}
