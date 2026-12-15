package za.co.neroland.nerostorage.storage;

import java.util.Collection;
import java.util.Objects;
import java.util.Set;

/**
 * How a pack filter compares a picked-up stack with its ghost entries. Every comparison is explicit: an entry matches
 * only the stacks its mode says it does; there is no wildcard. Pure Java: the item layer builds the {@link Key}s.
 */
public final class FilterRules {

    /** How an entry matches. The default, {@link #ITEM}, ignores components (damage, names, contents). */
    public enum Match {
        /** Same item, whatever its components. */
        ITEM,
        /** Same item and same components. */
        COMPONENTS,
        /** Shares a common ({@code c:}) item tag with the entry. */
        TAG,
        /** Comes from the same mod as the entry. */
        MOD;

        public Match next() {
            Match[] all = values();
            return all[(this.ordinal() + 1) % all.length];
        }

        public static Match byOrdinal(int ordinal) {
            Match[] all = values();
            return ordinal >= 0 && ordinal < all.length ? all[ordinal] : ITEM;
        }
    }

    /**
     * A stack as the filter sees it: item id, mod namespace, an opaque components value compared with
     * {@link Objects#equals}, and its common tags.
     */
    public record Key(String item, String mod, Object components, Set<String> tags) {

        public Key {
            tags = tags == null ? Set.of() : tags;
        }
    }

    private FilterRules() {
    }

    /** Whether {@code candidate} matches one entry. */
    public static boolean matches(Match mode, Key entry, Key candidate) {
        if (entry == null || candidate == null) {
            return false;
        }
        return switch (mode) {
            case ITEM -> entry.item().equals(candidate.item());
            case COMPONENTS -> entry.item().equals(candidate.item())
                    && Objects.equals(entry.components(), candidate.components());
            case TAG -> {
                for (String tag : entry.tags()) {
                    if (candidate.tags().contains(tag)) {
                        yield true;
                    }
                }
                yield false;
            }
            case MOD -> entry.mod().equals(candidate.mod());
        };
    }

    /** Whether {@code candidate} matches any entry. */
    public static boolean anyMatch(Match mode, Collection<Key> entries, Key candidate) {
        if (entries != null) {
            for (Key entry : entries) {
                if (matches(mode, entry, candidate)) {
                    return true;
                }
            }
        }
        return false;
    }

    /**
     * Whether the Pickup Filter sends {@code candidate} into the pack. An allow list sends what it matches (an empty
     * allow list sends nothing); a deny list sends everything it does not match (an empty deny list sends all).
     */
    public static boolean routesToPack(boolean deny, Match mode, Collection<Key> entries, Key candidate) {
        boolean hit = anyMatch(mode, entries, candidate);
        return deny ? !hit : hit;
    }
}
