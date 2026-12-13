package za.co.neroland.nerostorage.storage;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class ClickLimiterTest {

    @Test
    void burstThenRefill() {
        ClickLimiter limiter = new ClickLimiter();
        for (int i = 0; i < ClickLimiter.CAPACITY; i++) {
            assertTrue(limiter.tryAcquire(100, 1));
        }
        assertFalse(limiter.tryAcquire(100, 1));
        assertTrue(limiter.tryAcquire(102, 1));
        assertFalse(limiter.tryAcquire(102, 1));
        assertTrue(limiter.tryAcquire(200, 5));
    }

    @Test
    void timeGoingBackwardsGivesNothing() {
        ClickLimiter limiter = new ClickLimiter();
        assertTrue(limiter.tryAcquire(500, 10));
        assertFalse(limiter.tryAcquire(10, 1));
    }
}
