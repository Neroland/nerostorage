package za.co.neroland.nerostorage.storage;

import java.util.Locale;

/**
 * The storage screen's search: every word must match. A plain word matches the item's name; {@code @word} matches
 * its mod (registry namespace). Case-insensitive. Client side only: it highlights slots, it moves nothing. Pure Java.
 */
public final class SearchFilter {

    private final String[] words;

    private SearchFilter(String[] words) {
        this.words = words;
    }

    public static SearchFilter of(String query) {
        String q = query == null ? "" : query.trim().toLowerCase(Locale.ROOT);
        return new SearchFilter(q.isEmpty() ? new String[0] : q.split("\\s+"));
    }

    /** True when there is nothing to filter by. */
    public boolean isEmpty() {
        return this.words.length == 0;
    }

    public boolean matches(String name, String namespace) {
        String n = name == null ? "" : name.toLowerCase(Locale.ROOT);
        String ns = namespace == null ? "" : namespace.toLowerCase(Locale.ROOT);
        for (String word : this.words) {
            if (word.startsWith("@")) {
                String mod = word.substring(1);
                if (!mod.isEmpty() && !ns.contains(mod)) {
                    return false;
                }
            } else if (!n.contains(word)) {
                return false;
            }
        }
        return true;
    }
}
