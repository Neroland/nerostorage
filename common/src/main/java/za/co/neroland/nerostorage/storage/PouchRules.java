package za.co.neroland.nerostorage.storage;

import java.util.List;

/**
 * The pouches' pure rules: what a pouch accepts, where a pouch may sit, which pouch a picked-up item goes to, and the
 * order a pick-up is routed in. Unit-tested on a plain JVM.
 */
public final class PouchRules {

    /** How a picked-up item is routed, first to last. The Void and Pickup Filters keep their precedence. */
    public enum Route {
        VOID_FILTER, PICKUP_FILTER, POUCH, UPLINK, VANILLA
    }

    /** The routing order of a pick-up ({@code ItemEntityMixin}). */
    public static final List<Route> ORDER = List.of(Route.VOID_FILTER, Route.PICKUP_FILTER, Route.POUCH,
            Route.UPLINK, Route.VANILLA);

    /** The most pouches looked at for one pick-up (inventory and worn pack together). */
    public static final int MAX_POUCHES_PER_PICKUP = 8;

    private PouchRules() {
    }

    /**
     * Whether a pouch takes an item: it must be in the pouch's tag, and never a pouch, a pack or other storage
     * ({@code storage} = refused in storage: packs, filled crates and bins, a loaded dolly, {@code nerostorage:no_nesting}).
     */
    public static boolean accepts(boolean inTag, boolean isPouch, boolean storage) {
        return inTag && !isPouch && !storage;
    }

    /**
     * Whether an item may go into a field pack. Packs refuse storage that would nest, with one exception: a pouch
     * (which is in {@code no_nesting}, so crates and bins refuse it) may ride in a pack.
     */
    public static boolean mayGoInPack(boolean isPouch, boolean storage) {
        return isPouch || !storage;
    }

    /** Whether a pouch's auto-collect works: switched on on the pouch, and the pouch is not the Tool Roll. */
    public static boolean collects(PouchKind kind, boolean autoOn) {
        return autoOn && !kind.swapsTools();
    }

    /**
     * Which pouch of {@code candidates} a picked-up item goes to first: the first (inventory before worn pack, hotbar
     * first) that collects and accepts the item and still has room. -1 when none.
     */
    public static int choose(List<Candidate> candidates) {
        int looked = 0;
        for (int i = 0; i < candidates.size(); i++) {
            Candidate c = candidates.get(i);
            if (c == null) {
                continue;
            }
            if (++looked > MAX_POUCHES_PER_PICKUP) {
                return -1;
            }
            if (collects(c.kind(), c.autoOn()) && c.accepts() && c.hasRoom()) {
                return i;
            }
        }
        return -1;
    }

    /** One pouch the player carries, as the pick-up sees it. */
    public record Candidate(PouchKind kind, boolean autoOn, boolean accepts, boolean hasRoom) {
    }
}
