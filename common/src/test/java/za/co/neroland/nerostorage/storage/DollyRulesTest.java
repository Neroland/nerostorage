package za.co.neroland.nerostorage.storage;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

import za.co.neroland.nerostorage.storage.DollyRules.Lift;
import za.co.neroland.nerostorage.storage.DollyRules.Place;

class DollyRulesTest {

    private static Lift lift(boolean enabled, boolean loaded, boolean be, boolean black, boolean twoPart,
            boolean unbreakable, boolean allowed, boolean any, boolean container, boolean interact, boolean locked) {
        return DollyRules.lift(enabled, loaded, be, black, twoPart, unbreakable, allowed, any, container, interact,
                locked);
    }

    @Test
    void liftOrder() {
        assertEquals(Lift.OK, lift(true, false, true, false, false, false, true, false, true, true, false));
        assertEquals(Lift.DISABLED, lift(false, true, false, true, true, true, false, false, false, false, true));
        assertEquals(Lift.ALREADY_LOADED, lift(true, true, true, false, false, false, true, false, true, true, false));
        assertEquals(Lift.NO_BLOCK_ENTITY,
                lift(true, false, false, false, false, false, true, false, true, true, false));
        // The never-lift tag wins over the allow-list and the any-container switch.
        assertEquals(Lift.NEVER_LIFT, lift(true, false, true, true, false, false, true, true, true, true, false));
        assertEquals(Lift.TWO_PART, lift(true, false, true, false, true, false, true, false, true, true, false));
        assertEquals(Lift.UNBREAKABLE, lift(true, false, true, false, false, true, true, false, true, true, false));
        assertEquals(Lift.PROTECTED, lift(true, false, true, false, false, false, true, false, true, false, false));
        assertEquals(Lift.LOCKED, lift(true, false, true, false, false, false, true, false, true, true, true));
    }

    @Test
    void allowList() {
        assertEquals(Lift.NOT_ALLOWED, lift(true, false, true, false, false, false, false, false, true, true, false));
        assertEquals(Lift.OK, lift(true, false, true, false, false, false, false, true, true, true, false));
        // The any-container switch never lets a non-container through.
        assertEquals(Lift.NOT_ALLOWED, lift(true, false, true, false, false, false, false, true, false, true, false));
    }

    @Test
    void placeOrder() {
        assertEquals(Place.OK, DollyRules.place(true, true, true, true, true, true));
        assertEquals(Place.DISABLED, DollyRules.place(false, true, true, true, true, true));
        assertEquals(Place.NOT_LOADED, DollyRules.place(true, false, true, true, true, true));
        assertEquals(Place.NO_ROOM, DollyRules.place(true, true, false, true, true, true));
        assertEquals(Place.NO_ROOM, DollyRules.place(true, true, true, false, true, true));
        assertEquals(Place.CANNOT_SURVIVE, DollyRules.place(true, true, true, true, false, true));
        assertEquals(Place.PROTECTED, DollyRules.place(true, true, true, true, true, false));
    }

    @Test
    void messages() {
        assertEquals("nerostorage.dolly.lift.never_lift", DollyRules.message(Lift.NEVER_LIFT));
        assertEquals("nerostorage.dolly.place.no_room", DollyRules.message(Place.NO_ROOM));
    }
}
