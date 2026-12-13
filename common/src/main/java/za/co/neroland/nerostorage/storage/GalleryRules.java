package za.co.neroland.nerostorage.storage;

import java.util.Optional;

/** The gallery's pure rules: who may use it, the row's layout and the clear radius. */
public final class GalleryRules {

    /** Blocks between the player and the row. */
    public static final int DISTANCE = 3;
    /** One block of air between exhibits. */
    public static final int SPACING = 2;
    /** {@code gallery clear} looks this far (a cube) around the player. */
    public static final int CLEAR_RADIUS = 32;

    private GalleryRules() {
    }

    /** The refusal's lang key, or empty when the source may use the gallery. */
    public static Optional<String> refusal(boolean isPlayer, boolean creative) {
        if (!isPlayer) {
            return Optional.of("nerostorage.gallery.players_only");
        }
        if (!creative) {
            return Optional.of("nerostorage.gallery.creative_only");
        }
        return Optional.empty();
    }

    /** How far left of the player's line the first of {@code count} exhibits sits, so the row is centred. */
    public static int offsetOfFirst(int count) {
        return count <= 0 ? 0 : ((count - 1) * SPACING) / 2;
    }

    public static boolean withinClear(int cx, int cy, int cz, int x, int y, int z) {
        return Math.abs(x - cx) <= CLEAR_RADIUS && Math.abs(y - cy) <= CLEAR_RADIUS && Math.abs(z - cz) <= CLEAR_RADIUS;
    }
}
