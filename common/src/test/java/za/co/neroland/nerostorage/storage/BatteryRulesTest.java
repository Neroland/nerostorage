package za.co.neroland.nerostorage.storage;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

import za.co.neroland.nerolandcore.energy.NeroEnergyStorage;

class BatteryRulesTest {

    /** A cell that moves at most {@code rate} per call. */
    private static final class Cell implements NeroEnergyStorage {
        private long amount;
        private final long capacity;
        private final long rate;

        Cell(long amount, long capacity, long rate) {
            this.amount = amount;
            this.capacity = capacity;
            this.rate = rate;
        }

        @Override
        public long getAmount() {
            return this.amount;
        }

        @Override
        public long getCapacity() {
            return this.capacity;
        }

        @Override
        public long insert(long max, boolean simulate) {
            long moved = Math.min(Math.min(max, this.rate), this.capacity - this.amount);
            this.amount += simulate ? 0 : moved;
            return moved;
        }

        @Override
        public long extract(long max, boolean simulate) {
            long moved = Math.min(Math.min(max, this.rate), this.amount);
            this.amount -= simulate ? 0 : moved;
            return moved;
        }
    }

    @Test
    void onePassASecond() {
        int passes = 0;
        for (long now = 1000; now < 1100; now++) {
            passes += BatteryRules.due(now, -7) ? 1 : 0;
        }
        assertEquals(5, passes);
        assertEquals(20_000L, BatteryRules.budget(1_000));
        assertEquals(0L, BatteryRules.budget(-5));
    }

    @Test
    void loweredCapacityKeepsTheCharge() {
        assertEquals(40L, BatteryRules.room(60, 100));
        assertEquals(0L, BatteryRules.room(500, 100));
        assertEquals(0L, BatteryRules.stored(null));
        assertEquals(0L, BatteryRules.stored(-3L));
        assertEquals(500L, BatteryRules.stored(500L));
    }

    @Test
    void conversionNeverMakesEnergy() {
        for (double ratio : new double[] {0.3, 0.5, 1.0, 1.7, 2.5, 4.0, 10.0}) {
            for (long room = 0; room < 400; room += 7) {
                long fe = BatteryRules.wantedFe(room, ratio);
                assertTrue(BatteryRules.gained(fe, ratio) <= room, "never over the room at " + ratio);
                long nero = BatteryRules.gained(fe, ratio);
                long cost = BatteryRules.costFe(nero, ratio, fe);
                assertTrue(cost <= fe);
                assertEquals(nero, BatteryRules.gained(cost, ratio), "the cheaper ask is worth the same at " + ratio);
            }
        }
        assertEquals(0L, BatteryRules.wantedFe(100, 0));
        assertEquals(0L, BatteryRules.gained(100, 0));
        assertEquals(0L, BatteryRules.wantedFe(100, Double.NaN));
    }

    @Test
    void theItemInUseWaits() {
        assertTrue(BatteryRules.mayTopUp(99, 100, false));
        assertFalse(BatteryRules.mayTopUp(100, 100, false));
        assertFalse(BatteryRules.mayTopUp(50, 100, true));
        assertTrue(BatteryRules.mayTopUp(24, 100, true));
    }

    @Test
    void barShowsAnyCharge() {
        assertEquals(0, BatteryRules.bar(0, 100, 13));
        assertEquals(1, BatteryRules.bar(1, 100_000, 13));
        assertEquals(6, BatteryRules.bar(50, 100, 13));
        assertEquals(12, BatteryRules.bar(99, 100, 13));
        assertEquals(13, BatteryRules.bar(900, 100, 13));
        assertEquals(0, BatteryRules.bar(10, 0, 13));
    }

    @Test
    void movesOnlyWhatIsThere() {
        Cell source = new Cell(1_000, 5_000, 100);
        assertEquals(350L, BatteryRules.drain(source, 350));
        assertEquals(650L, source.getAmount());
        assertEquals(650L, BatteryRules.drain(source, 10_000));
        assertEquals(0L, BatteryRules.drain(source, 10_000));
        Cell target = new Cell(4_900, 5_000, 30);
        assertEquals(100L, BatteryRules.fill(target, 1_000));
        assertEquals(0L, BatteryRules.fill(target, 1_000));
        Cell slow = new Cell(0, 1_000_000, 10);
        assertEquals(10L * BatteryRules.MAX_CALLS, BatteryRules.fill(slow, 1_000_000), "bounded calls per pass");
    }

    @Test
    void aWrongAnswerIsClamped() {
        NeroEnergyStorage liar = new NeroEnergyStorage() {
            @Override
            public long getAmount() {
                return 1;
            }

            @Override
            public long getCapacity() {
                return 1;
            }

            @Override
            public long insert(long max, boolean simulate) {
                return -5;
            }

            @Override
            public long extract(long max, boolean simulate) {
                return max * 10;
            }
        };
        assertEquals(0L, BatteryRules.fill(liar, 100));
        assertEquals(100L, BatteryRules.drain(liar, 100));
    }
}
