package za.co.neroland.nerostorage.storage;

import java.util.Collection;
import java.util.Optional;

/**
 * The Pack Station's tier upgrade: the same materials as the smithing recipes (template, then addition), taken from
 * the station's two material slots while the pack stays docked with its contents and modules. Pure rules.
 */
public final class StationRules {

    private StationRules() {
    }

    /** What upgrading to {@code to} costs: one of each, written as a recipe ingredient ({@code #tag} or an item id). */
    public record Cost(PackTier to, String template, String addition) {
    }

    /** The cost of the next tier above {@code from}, or empty for the top tier. Mirrors the smithing recipes. */
    public static Optional<Cost> cost(PackTier from) {
        return switch (from) {
            case SATCHEL -> Optional.of(new Cost(PackTier.FIELD_PACK, "#c:ingots/nero_alloy", "minecraft:chest"));
            case FIELD_PACK -> Optional.of(new Cost(PackTier.EXPEDITION_PACK, "#c:plates/nero_alloy",
                    "#c:ingots/starsteel"));
            case EXPEDITION_PACK -> Optional.of(new Cost(PackTier.VOID_PACK, "#c:gems/void_crystal",
                    "minecraft:ender_chest"));
            case VOID_PACK -> Optional.empty();
        };
    }

    /** Whether an item with {@code itemId} and the given tag ids satisfies {@code ingredient}. */
    public static boolean matches(String ingredient, String itemId, Collection<String> tags) {
        if (ingredient.startsWith("#")) {
            return tags.contains(ingredient.substring(1));
        }
        return ingredient.equals(itemId);
    }

    /** What the upgrade button does. */
    public enum Upgrade {
        DONE,
        NO_PACK,
        TOP_TIER,
        MISSING_TEMPLATE,
        MISSING_ADDITION
    }

    public static Upgrade upgrade(PackTier docked, boolean templateOk, boolean additionOk) {
        if (docked == null) {
            return Upgrade.NO_PACK;
        }
        if (cost(docked).isEmpty()) {
            return Upgrade.TOP_TIER;
        }
        if (!templateOk) {
            return Upgrade.MISSING_TEMPLATE;
        }
        return additionOk ? Upgrade.DONE : Upgrade.MISSING_ADDITION;
    }

    /** The lang key naming an upgrade material ({@code #c:ingots/nero_alloy} to {@code ...material.tag.c.ingots.nero_alloy}). */
    public static String materialKey(String ingredient) {
        String id = ingredient.startsWith("#") ? "tag." + ingredient.substring(1) : ingredient;
        return "screen.nerostorage.station.material." + id.replace(':', '.').replace('/', '.');
    }
}
