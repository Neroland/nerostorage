package za.co.neroland.nerostorage.storage;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import java.util.function.IntPredicate;
import java.util.stream.IntStream;

import org.junit.jupiter.api.Test;

import za.co.neroland.nerostorage.storage.LinkerRules.Group;
import za.co.neroland.nerostorage.storage.LinkerRules.Rank;
import za.co.neroland.nerostorage.storage.LinkerRules.Source;

class LinkerRulesTest {

    /** A row of places: each touches the one before and the one after. */
    private static Group<Integer> row(int cap, IntPredicate member) {
        return LinkerRules.flood(0, cap, i -> List.of(i - 1, i + 1), member::test);
    }

    @Test
    void capGrowsWithRangeModulesWithinBounds() {
        assertEquals(32, LinkerRules.cap(32, 0));
        assertEquals(48, LinkerRules.cap(32, 1));
        assertEquals(64, LinkerRules.cap(32, 2));
        assertEquals(64, LinkerRules.cap(32, 9));
        assertEquals(1, LinkerRules.cap(0, 0));
        assertEquals(LinkerRules.HARD_CAP, LinkerRules.cap(1000, 2));
        assertTrue(LinkerRules.HARD_CAP <= FinderRules.MAX_SPOTS);
    }

    @Test
    void floodStopsAtAGapAndNeverJoinsItself() {
        // 1, 2, 3 join; 4 is a gap; 5 is out of reach.
        Group<Integer> group = row(32, i -> i >= 0 && i != 4 && i <= 5);
        assertEquals(List.of(1, 2, 3), group.members());
        assertFalse(group.cut());
    }

    @Test
    void floodReportsWhatTheCapLeavesOut() {
        Group<Integer> exact = row(3, i -> i >= 1 && i <= 3);
        assertEquals(3, exact.members().size());
        assertFalse(exact.cut());
        Group<Integer> over = row(3, i -> i >= 1 && i <= 4);
        assertEquals(List.of(1, 2, 3), over.members());
        assertTrue(over.cut());
    }

    @Test
    void floodTakesTheNearestFirst() {
        Group<Integer> group = row(4, i -> i != 0 && Math.abs(i) <= 10);
        assertEquals(List.of(-1, 1, -2, 2), group.members());
    }

    @Test
    void aBinIsAlwaysABetterPlaceThanACrate() {
        assertEquals(Rank.BIN_HOLDING, LinkerRules.bin(true, true));
        assertEquals(Rank.BIN_RESERVED, LinkerRules.bin(true, false));
        assertEquals(Rank.NONE, LinkerRules.bin(false, true));
        assertTrue(LinkerRules.bin(true, false).compareTo(LinkerRules.crate(true)) < 0);
        assertTrue(LinkerRules.crate(true).compareTo(LinkerRules.crate(false)) < 0);
    }

    @Test
    void onlyTheLinkerItselfOpensANewSlotInACrate() {
        for (Source source : Source.values()) {
            assertEquals(source == Source.LINKER, source.mayGoTo(Rank.CRATE_ROOM), source.name());
            assertTrue(source.mayGoTo(Rank.BIN_HOLDING), source.name());
            assertTrue(source.mayGoTo(Rank.BIN_RESERVED), source.name());
            assertFalse(source.mayGoTo(Rank.NONE), source.name());
        }
        assertTrue(Source.CRATE_NEW.mayGoTo(Rank.CRATE_HOLDING));
        // Two crates that both hold an item never pass it back and forth.
        assertFalse(Source.CRATE_HELD.mayGoTo(Rank.CRATE_HOLDING));
        assertFalse(Source.BIN_NEW.mayGoTo(Rank.CRATE_HOLDING));
    }

    @Test
    void theLowerOfTwoLinkersWorks() {
        assertTrue(LinkerRules.works(5, List.<Integer>of()));
        assertTrue(LinkerRules.works(5, List.of(6, 9)));
        assertFalse(LinkerRules.works(5, List.of(9, 4)));
        // Exactly one of any set of linkers on one group works, whoever is asked first.
        List<Integer> all = List.of(7, 3, 12);
        long working = IntStream.of(7, 3, 12)
                .filter(self -> LinkerRules.works(self, all.stream().filter(o -> o != self).toList())).count();
        assertEquals(1, working);
    }
}
