package za.co.neroland.nerostorage.storage;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.junit.jupiter.api.Test;

class StationRulesTest {

    private static Path root() {
        Path dir = Path.of("").toAbsolutePath();
        while (dir != null && !Files.isDirectory(dir.resolve("common/src/main/resources"))) {
            dir = dir.getParent();
        }
        return dir;
    }

    private static String field(String json, String name) {
        Matcher m = Pattern.compile("\"" + name + "\"\\s*:\\s*\"([^\"]+)\"").matcher(json);
        return m.find() ? m.group(1) : null;
    }

    @Test
    void costsMirrorTheSmithingRecipes() throws IOException {
        for (PackTier tier : List.of(PackTier.SATCHEL, PackTier.FIELD_PACK, PackTier.EXPEDITION_PACK)) {
            StationRules.Cost cost = StationRules.cost(tier).orElseThrow();
            assertEquals(tier.next(), cost.to());
            String json = Files.readString(root().resolve(
                    "common/src/main/resources/data/nerostorage/recipe/" + cost.to().id() + ".json"),
                    StandardCharsets.UTF_8);
            assertEquals("nerostorage:" + tier.id(), field(json, "base"));
            assertEquals(cost.template(), field(json, "template"));
            assertEquals(cost.addition(), field(json, "addition"));
        }
        assertTrue(StationRules.cost(PackTier.VOID_PACK).isEmpty());
    }

    @Test
    void ingredientMatching() {
        assertTrue(StationRules.matches("#c:ingots/nero_alloy", "x:y", Set.of("c:ingots/nero_alloy")));
        assertFalse(StationRules.matches("#c:ingots/nero_alloy", "c:ingots/nero_alloy", Set.of()));
        assertTrue(StationRules.matches("minecraft:chest", "minecraft:chest", Set.of()));
        assertFalse(StationRules.matches("minecraft:chest", "minecraft:barrel", Set.of("minecraft:chest")));
    }

    @Test
    void upgradeDecision() {
        assertEquals(StationRules.Upgrade.NO_PACK, StationRules.upgrade(null, true, true));
        assertEquals(StationRules.Upgrade.TOP_TIER, StationRules.upgrade(PackTier.VOID_PACK, true, true));
        assertEquals(StationRules.Upgrade.MISSING_TEMPLATE, StationRules.upgrade(PackTier.SATCHEL, false, true));
        assertEquals(StationRules.Upgrade.MISSING_ADDITION, StationRules.upgrade(PackTier.SATCHEL, true, false));
        assertEquals(StationRules.Upgrade.DONE, StationRules.upgrade(PackTier.FIELD_PACK, true, true));
    }

    @Test
    void materialKeysNameTagsAndItemsApart() {
        assertEquals("screen.nerostorage.station.material.minecraft.leather", StationRules.materialKey("minecraft:leather"));
        assertEquals("screen.nerostorage.station.material.tag.c.ingots.nero_alloy",
                StationRules.materialKey("#c:ingots/nero_alloy"));
    }
}
