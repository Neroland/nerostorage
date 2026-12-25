package za.co.neroland.nerostorage.colony;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.nio.file.Files;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;

import org.junit.jupiter.api.Test;

import za.co.neroland.nerostorage.testkit.Resources;

/**
 * The Quartermaster's Store blueprints ({@code tools/gen_colony_blueprints.py}) are pure mod buildings: NeroStorage,
 * Core, NeroColonies or air blocks only, craftable materials, and fittings that never move when a level is upgraded.
 */
class ColonyBlueprintsTest {

    private static final int LEVELS = 3;
    private static final Set<String> NAMESPACES = Set.of("nerostorage", "nerolandcore", "nerocolonies");
    /** Never in a colony building: a camp belongs to a player, and upgraded crates have no recipe. */
    private static final Set<String> BANNED = Set.of("nerostorage:camp_pack", "nerostorage:bedroll",
            "nerostorage:reinforced_freight_crate", "nerostorage:heavy_freight_crate");

    private static JsonObject blueprint(int level) {
        return Resources.object(Resources.data().resolve(
                "nerocolonies/blueprints/quartermasters_store_" + level + ".json"));
    }

    private static String block(String state) {
        int bracket = state.indexOf('[');
        return bracket < 0 ? state : state.substring(0, bracket);
    }

    @Test
    void threeLevelsInOneChain() {
        assertEquals(LEVELS, Resources.jsonFiles(Resources.data().resolve("nerocolonies/blueprints")).size());
        JsonObject lang = Resources.lang();
        for (int level = 1; level <= LEVELS; level++) {
            JsonObject b = blueprint(level);
            assertEquals(level, b.get("level").getAsInt());
            assertEquals("storage", b.get("category").getAsString());
            assertTrue(Set.of("settled", "growing").contains(b.get("stage").getAsString()), "never founding");
            assertTrue(lang.has(b.get("name").getAsString()), b.get("name").getAsString());
            assertEquals("nerocolonies:quartermaster", b.getAsJsonArray("unlocks").get(0).getAsString());
            assertEquals(level < LEVELS, b.has("upgrade_to"));
            if (level < LEVELS) {
                assertEquals("nerostorage:quartermasters_store_" + (level + 1), b.get("upgrade_to").getAsString());
            }
        }
    }

    @Test
    void blocksAndMaterialsStayInTheAllowedNamespaces() {
        for (int level = 1; level <= LEVELS; level++) {
            JsonObject b = blueprint(level);
            for (Map.Entry<String, JsonElement> e : b.getAsJsonObject("palette").entrySet()) {
                String block = block(e.getValue().getAsString());
                if (block.equals("minecraft:air")) {
                    continue;
                }
                assertTrue(NAMESPACES.contains(block.substring(0, block.indexOf(':'))), block);
                assertFalse(BANNED.contains(block), block);
                if (block.startsWith("nerostorage:")) {
                    String path = block.substring("nerostorage:".length());
                    assertTrue(Files.isRegularFile(Resources.assets().resolve("blockstates/" + path + ".json")), block);
                }
            }
            JsonArray materials = b.getAsJsonArray("materials");
            assertFalse(materials.isEmpty());
            for (JsonElement m : materials) {
                String item = m.getAsJsonObject().get("item").getAsString();
                assertTrue(NAMESPACES.contains(item.substring(0, item.indexOf(':'))), item);
                if (item.startsWith("nerostorage:")) {
                    String path = item.substring("nerostorage:".length());
                    assertTrue(Files.isRegularFile(Resources.data().resolve("recipe/" + path + ".json")),
                            "no recipe for " + item);
                }
            }
        }
    }

    /** A colony never replaces a block entity on an upgrade, so each fitting keeps its plot cell and state. */
    @Test
    void fittingsKeepTheirPlaceInEveryLaterLevel() {
        JsonArray top = blueprint(LEVELS).getAsJsonArray("layers").get(0).getAsJsonArray();
        int depth = top.size();
        int width = top.get(0).getAsString().length();
        Set<String> below = Set.of();
        for (int level = 1; level <= LEVELS; level++) {
            Set<String> here = fittings(blueprint(level), width, depth);
            assertTrue(here.containsAll(below), "level " + level + " moves a fitting");
            assertTrue(here.size() > below.size(), "level " + level + " adds nothing");
            below = here;
        }
    }

    private static Set<String> fittings(JsonObject blueprint, int plotWidth, int plotDepth) {
        JsonObject palette = blueprint.getAsJsonObject("palette");
        Set<String> out = new HashSet<>();
        List<JsonElement> layers = blueprint.getAsJsonArray("layers").asList();
        for (int y = 0; y < layers.size(); y++) {
            JsonArray rows = layers.get(y).getAsJsonArray();
            for (int z = 0; z < rows.size(); z++) {
                String row = rows.get(z).getAsString();
                for (int x = 0; x < row.length(); x++) {
                    JsonElement state = palette.get(String.valueOf(row.charAt(x)));
                    if (state != null && !state.getAsString().startsWith("nerolandcore:")
                            && !state.getAsString().equals("minecraft:air")) {
                        out.add(state.getAsString() + "@" + (x + (plotWidth - row.length()) / 2) + "," + y + ","
                                + (z + plotDepth - rows.size()));
                    }
                }
            }
        }
        return out;
    }
}
