package za.co.neroland.nerostorage.storage;

/**
 * A small token bucket for menu buttons, one per open menu (so it holds no player id and is gone when the menu
 * closes). {@link #CAPACITY} actions at once, refilled at {@link #PER_SECOND} per second of game time. Pure Java.
 */
public final class ClickLimiter {

    public static final int CAPACITY = 10;
    public static final int PER_SECOND = 10;

    private double tokens = CAPACITY;
    private long lastTick = Long.MIN_VALUE;

    /** Spends {@code cost} tokens at game tick {@code tick}; false when the bucket is short (the action is refused). */
    public boolean tryAcquire(long tick, int cost) {
        if (this.lastTick != Long.MIN_VALUE && tick > this.lastTick) {
            this.tokens = Math.min(CAPACITY, this.tokens + (tick - this.lastTick) * (PER_SECOND / 20.0D));
        }
        if (this.lastTick == Long.MIN_VALUE || tick > this.lastTick) {
            this.lastTick = tick;
        }
        if (this.tokens < cost) {
            return false;
        }
        this.tokens -= cost;
        return true;
    }
}
