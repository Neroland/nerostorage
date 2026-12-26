package za.co.neroland.nerostorage.storage;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import org.junit.jupiter.api.Test;

import za.co.neroland.nerostorage.storage.PouchRules.Candidate;

class PouchRulesTest {

    @Test
    void kinds() {
        assertEquals(4, PouchKind.values().length);
        for (PouchKind kind : PouchKind.values()) {
            assertEquals(kind, PouchKind.byId(kind.id()));
            assertTrue(kind.tagPath().startsWith("pouch/"));
            assertEquals(kind.rows() * 9, kind.slots());
        }
        assertNull(PouchKind.byId("nope"));
        assertTrue(PouchKind.TOOL_ROLL.swapsTools());
        assertFalse(PouchKind.ORE_POUCH.swapsTools());
    }

    @Test
    void matching() {
        assertTrue(PouchRules.accepts(true, false, false));
        assertFalse(PouchRules.accepts(false, false, false));
        // Never a pouch inside a pouch, never a pack or crate either.
        assertFalse(PouchRules.accepts(true, true, false));
        assertFalse(PouchRules.accepts(true, false, true));
        // A pouch is the one exception to no_nesting in a pack.
        assertTrue(PouchRules.mayGoInPack(true, true));
        assertFalse(PouchRules.mayGoInPack(false, true));
        assertTrue(PouchRules.mayGoInPack(false, false));
    }

    @Test
    void filtersComeFirst() {
        assertEquals(List.of(PouchRules.Route.VOID_FILTER, PouchRules.Route.PICKUP_FILTER, PouchRules.Route.POUCH,
                PouchRules.Route.UPLINK, PouchRules.Route.VANILLA), PouchRules.ORDER);
    }

    @Test
    void choosesFirstCollectingPouchWithRoom() {
        List<Candidate> list = Arrays.asList(
                new Candidate(PouchKind.ORE_POUCH, false, true, true),
                null,
                new Candidate(PouchKind.TOOL_ROLL, true, true, true),
                new Candidate(PouchKind.ORE_POUCH, true, true, false),
                new Candidate(PouchKind.SEED_POUCH, true, false, true),
                new Candidate(PouchKind.ORE_POUCH, true, true, true));
        assertEquals(5, PouchRules.choose(list));
        assertEquals(-1, PouchRules.choose(List.of()));
    }

    @Test
    void budget() {
        List<Candidate> list = new ArrayList<>();
        for (int i = 0; i < PouchRules.MAX_POUCHES_PER_PICKUP; i++) {
            list.add(new Candidate(PouchKind.ORE_POUCH, true, true, false));
        }
        list.add(new Candidate(PouchKind.ORE_POUCH, true, true, true));
        assertEquals(-1, PouchRules.choose(list));
        list.remove(0);
        assertEquals(PouchRules.MAX_POUCHES_PER_PICKUP - 1, PouchRules.choose(list));
    }
}
