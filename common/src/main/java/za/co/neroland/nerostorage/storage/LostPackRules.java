package za.co.neroland.nerostorage.storage;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/**
 * The lost-pack marker and camp-lock retention rules. Pure, unit-tested.
 *
 * <p>When a worn pack drops on death a marker is kept for its owner only. It goes when the pack is picked up, when
 * it is older than the retention limit ({@code lostPackRetentionDays}, 1 to 30 days, default 7), and on erasure. A
 * player keeps at most {@link #MAX_MARKERS} markers; a new one replaces the oldest.
 */
public final class LostPackRules {

    public static final int MAX_MARKERS = 8;
    public static final int MIN_DAYS = 1;
    public static final int MAX_DAYS = 30;
    public static final long DAY_MILLIS = 86_400_000L;
    /** The store sweeps expired rows at most this often. */
    public static final long SWEEP_MILLIS = 60_000L;

    private LostPackRules() {
    }

    public static long retentionMillis(int days) {
        return Math.max(MIN_DAYS, Math.min(MAX_DAYS, days)) * DAY_MILLIS;
    }

    /** Whether a row written at {@code created} has expired at {@code now}. A clock set back keeps the row. */
    public static boolean expired(long created, long now, long retentionMillis) {
        return now - created >= retentionMillis;
    }

    public static boolean sweepDue(long lastSweep, long now) {
        return now - lastSweep >= SWEEP_MILLIS || now < lastSweep;
    }

    /** One player's row, for the cap. */
    public record Row(long id, long created) {
    }

    /**
     * The ids to drop so that one more row fits under {@code cap}: the oldest first (lowest id breaks a tie).
     */
    public static List<Long> evictForNew(List<Row> owned, int cap) {
        int excess = owned.size() + 1 - cap;
        if (excess <= 0) {
            return List.of();
        }
        List<Row> sorted = new ArrayList<>(owned);
        sorted.sort(Comparator.comparingLong(Row::created).thenComparingLong(Row::id));
        List<Long> out = new ArrayList<>();
        for (int i = 0; i < excess && i < sorted.size(); i++) {
            out.add(sorted.get(i).id());
        }
        return out;
    }
}
