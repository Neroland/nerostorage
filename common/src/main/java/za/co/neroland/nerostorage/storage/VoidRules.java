package za.co.neroland.nerostorage.storage;

import java.util.Collection;

/**
 * When the Void Filter may delete a picked-up stack. It deletes only what an entry names exactly: item or item and
 * components, never a tag or a whole mod, never an empty list, never a storage item, and in item mode never a stack
 * that carries something of its own (a name, enchantments, contents). Pure Java: unit-tested on a plain JVM.
 */
public final class VoidRules {

    private VoidRules() {
    }

    /** The match modes the Void Filter offers: the two exact ones. */
    public static boolean allowedMode(FilterRules.Match mode) {
        return mode == FilterRules.Match.ITEM || mode == FilterRules.Match.COMPONENTS;
    }

    /** The next Void Filter mode when its button is pressed. */
    public static FilterRules.Match nextMode(FilterRules.Match mode) {
        return mode == FilterRules.Match.ITEM ? FilterRules.Match.COMPONENTS : FilterRules.Match.ITEM;
    }

    /**
     * Whether {@code candidate} is deleted.
     *
     * @param installed   a Void Filter is fitted to the worn pack
     * @param storageItem the stack is a pack, crate, bin or other storage item
     * @param personal    the stack carries a custom name, enchantments or contents
     */
    public static boolean mayVoid(boolean installed, FilterRules.Match mode, Collection<FilterRules.Key> entries,
            FilterRules.Key candidate, boolean storageItem, boolean personal) {
        if (!installed || storageItem || entries == null || entries.isEmpty() || !allowedMode(mode)) {
            return false;
        }
        if (personal && mode != FilterRules.Match.COMPONENTS) {
            return false;
        }
        return FilterRules.anyMatch(mode, entries, candidate);
    }
}
