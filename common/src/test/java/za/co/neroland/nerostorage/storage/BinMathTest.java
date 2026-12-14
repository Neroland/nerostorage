package za.co.neroland.nerostorage.storage;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class BinMathTest {

    @Test
    void acceptStopsAtCapacity() {
        assertEquals(64, BinMath.accept(0, 100, 64));
        assertEquals(36, BinMath.accept(64, 100, 64));
        assertEquals(0, BinMath.accept(100, 100, 64));
        assertEquals(0, BinMath.accept(150, 100, 64));
        assertEquals(0, BinMath.accept(0, 100, -5));
    }

    @Test
    void takeNeverGoesNegative() {
        assertEquals(64, BinMath.take(200, 64));
        assertEquals(10, BinMath.take(10, 64));
        assertEquals(0, BinMath.take(0, 64));
        assertEquals(0, BinMath.take(10, -1));
    }

    @Test
    void templateRules() {
        assertTrue(BinMath.accepts(false, false));
        assertTrue(BinMath.accepts(true, true));
        assertFalse(BinMath.accepts(true, false));
        assertTrue(BinMath.keepsTemplate(5, false));
        assertTrue(BinMath.keepsTemplate(0, true));
        assertFalse(BinMath.keepsTemplate(0, false));
    }

    @Test
    void stacksAndFill() {
        assertArrayEquals(new int[] {3, 8}, BinMath.stacks(200, 64));
        assertArrayEquals(new int[] {0, 0}, BinMath.stacks(0, 64));
        assertEquals(0.5F, BinMath.fill(50, 100), 1.0E-6F);
        assertEquals(0.0F, BinMath.fill(5, 0), 1.0E-6F);
        assertEquals(1.0F, BinMath.fill(500, 100), 1.0E-6F);
    }

    @Test
    void shortCount() {
        assertEquals("0", BinMath.shortCount(0));
        assertEquals("999", BinMath.shortCount(999));
        assertEquals("1k", BinMath.shortCount(1000));
        assertEquals("1.2k", BinMath.shortCount(1299));
        assertEquals("45k", BinMath.shortCount(45_678));
        assertEquals("1.5M", BinMath.shortCount(1_550_000));
    }
}
