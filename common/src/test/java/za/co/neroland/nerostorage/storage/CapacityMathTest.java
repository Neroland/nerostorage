package za.co.neroland.nerostorage.storage;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class CapacityMathTest {

    @Test
    void baseCapacityIsStacksTimesStackSize() {
        assertEquals(32 * 64, CapacityMath.capacity(32, 64, 1.0D));
        assertEquals(128 * 16, CapacityMath.capacity(128, 16, 1.0D));
        assertEquals(512, CapacityMath.capacity(512, 1, 1.0D));
    }

    @Test
    void multiplierScalesAndIsClamped() {
        assertEquals(32 * 64 * 3, CapacityMath.capacity(32, 64, 3.0D));
        assertEquals(32 * 64 * 8, CapacityMath.capacity(32, 64, 50.0D));
        assertEquals(32 * 64, CapacityMath.capacity(32, 64, 0.2D));
        assertEquals(32 * 64, CapacityMath.capacity(32, 64, Double.NaN));
        assertEquals((int) Math.floor(32 * 64 * 1.5D), CapacityMath.capacity(32, 64, 1.5D));
    }

    @Test
    void oddInputsAreClampedAndCapped() {
        assertEquals(64, CapacityMath.capacity(0, 64, 1.0D));
        assertEquals(99, CapacityMath.capacity(1, 500, 1.0D));
        assertEquals(1, CapacityMath.capacity(1, 0, 1.0D));
        assertEquals(CapacityMath.MAX_CAPACITY, CapacityMath.capacity(Integer.MAX_VALUE, 99, 8.0D));
    }

    @Test
    void fitsAfterACapacityDrop() {
        assertTrue(CapacityMath.fits(100, 100));
        assertFalse(CapacityMath.fits(101, 100));
    }
}
