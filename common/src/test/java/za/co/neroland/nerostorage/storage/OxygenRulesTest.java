package za.co.neroland.nerostorage.storage;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class OxygenRulesTest {

    @Test
    void onePassPerInterval() {
        int passes = 0;
        for (long tick = 0; tick < OxygenRules.PASS_TICKS; tick++) {
            passes += OxygenRules.due(tick, 7) ? 1 : 0;
        }
        assertEquals(1, passes);
        assertTrue(OxygenRules.due(-7, 7), "a negative sum still has its pass");
    }

    @Test
    void fillsToTheCapacityAndNeverTakesAway() {
        assertEquals(OxygenRules.FILL_PER_PASS, OxygenRules.fill(0, 900));
        assertEquals(900, OxygenRules.fill(890, 900));
        assertEquals(900, OxygenRules.fill(900, 900));
        assertEquals(900, OxygenRules.fill(900, 300), "a lowered server setting keeps the air already held");
    }

    @Test
    void topsUpOnlyAWorthwhileAmount() {
        assertEquals(0, OxygenRules.topUp(500, 900, 900), "a full suit");
        assertEquals(0, OxygenRules.topUp(500, 856, 900), "a suit barely used");
        assertEquals(45, OxygenRules.topUp(500, 855, 900));
        assertEquals(OxygenRules.TOP_UP_PER_PASS, OxygenRules.topUp(500, 0, 900));
        assertEquals(20, OxygenRules.topUp(20, 0, 900), "never more than the reservoir holds");
        assertEquals(0, OxygenRules.topUp(0, 0, 900));
        assertEquals(0, OxygenRules.topUp(500, 0, 0), "no suit");
        assertEquals(0, OxygenRules.topUp(500, 1200, 900), "more air than the tank should hold");
    }
}
