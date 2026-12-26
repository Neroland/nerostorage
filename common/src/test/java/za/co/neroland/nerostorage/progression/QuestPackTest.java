package za.co.neroland.nerostorage.progression;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;

import net.minecraft.resources.Identifier;

import org.junit.jupiter.api.Test;

import za.co.neroland.nerostorage.testkit.Resources;

/** The "Packed and Ready" chapter keeps NeroQuests' quest-pack contract: own ids, lang keys, XP and items only. */
class QuestPackTest {

    private static final String NS = "nerostorage:";
    private static final String CHAPTER = "packed_and_ready";
    /** Gates a server setting can switch off: no other quest may wait for one. */
    private static final Set<String> OPTIONAL_GATES = Set.of("nerostorage:first_camp", "nerostorage:first_dolly_move",
            "nerostorage:tool_roll_swap");

    private static Path pack() {
        return Resources.data().resolve("neroquests");
    }

    private static List<Path> questFiles() {
        return Resources.jsonFiles(pack().resolve("quests/" + CHAPTER));
    }

    private static String id(Path file) {
        return NS + CHAPTER + "/" + file.getFileName().toString().replace(".json", "");
    }

    @Test
    void chapterListsEveryQuestOnceOnItsOwnSpot() {
        JsonObject chapter = Resources.object(pack().resolve("chapters/" + CHAPTER + ".json"));
        assertFalse(chapter.has("allow_server_scope"));
        assertTrue(Resources.lang().has(chapter.get("title").getAsString()));
        Set<String> listed = new HashSet<>();
        Set<String> spots = new HashSet<>();
        for (JsonElement e : chapter.getAsJsonArray("quests")) {
            JsonObject quest = e.getAsJsonObject();
            assertTrue(listed.add(quest.get("quest").getAsString()), quest.toString());
            assertTrue(spots.add(quest.get("x") + "," + quest.get("y")), "two quests share a spot: " + quest);
        }
        Set<String> files = new HashSet<>();
        for (Path file : questFiles()) {
            files.add(id(file));
        }
        assertEquals(files, listed);
    }

    @Test
    void everyQuestKeepsTheContract() {
        JsonObject lang = Resources.lang();
        Set<String> gates = new HashSet<>();
        for (Identifier gate : StorageMilestones.ALL) {
            gates.add(gate.toString());
        }
        Set<String> quests = new HashSet<>();
        for (Path file : questFiles()) {
            quests.add(id(file));
        }
        for (Path file : questFiles()) {
            String where = id(file);
            JsonObject quest = Resources.object(file);
            for (String field : List.of("title", "description")) {
                assertTrue(lang.has(quest.get(field).getAsString()), where + " " + field);
            }
            assertEquals("player", quest.get("scope").getAsString(), where);
            for (JsonElement need : quest.getAsJsonArray("prerequisites")) {
                assertTrue(quests.contains(need.getAsString()), where + " needs " + need);
                assertFalse(optional(need.getAsString()), where + " waits for a quest a server can switch off");
            }
            assertFalse(quest.getAsJsonArray("objectives").isEmpty(), where);
            for (JsonElement e : quest.getAsJsonArray("objectives")) {
                JsonObject objective = e.getAsJsonObject();
                if (objective.get("type").getAsString().equals("neroquests:gate_open")) {
                    assertTrue(gates.contains(objective.get("gate").getAsString()), where + " " + objective);
                } else {
                    assertEquals("neroquests:craft_item", objective.get("type").getAsString(), where);
                    String item = objective.get("item").getAsString();
                    assertTrue(item.startsWith(NS), where + " " + item);
                    assertTrue(Files.isRegularFile(Resources.data().resolve(
                            "recipe/" + item.substring(NS.length()) + ".json")), "no recipe for " + item);
                }
            }
            for (JsonElement e : quest.getAsJsonArray("rewards")) {
                String type = e.getAsJsonObject().get("type").getAsString();
                assertTrue(Set.of("neroquests:xp", "neroquests:item").contains(type), where + " " + type);
            }
        }
    }

    private static boolean optional(String questId) {
        String path = questId.substring((NS + CHAPTER + "/").length());
        JsonObject quest = Resources.object(pack().resolve("quests/" + CHAPTER + "/" + path + ".json"));
        for (JsonElement e : quest.getAsJsonArray("objectives")) {
            JsonObject objective = e.getAsJsonObject();
            if (objective.has("gate") && OPTIONAL_GATES.contains(objective.get("gate").getAsString())) {
                return true;
            }
        }
        return false;
    }
}
