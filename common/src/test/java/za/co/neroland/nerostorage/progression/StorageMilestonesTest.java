package za.co.neroland.nerostorage.progression;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashSet;
import java.util.Set;
import java.util.TreeSet;
import java.util.stream.Stream;

import org.junit.jupiter.api.Test;

import net.minecraft.resources.Identifier;

/** The record gates in code, the gate files and the trophies agree; no gate has {@code requires}. */
class StorageMilestonesTest {

    private static Path data() {
        Path dir = Path.of("").toAbsolutePath();
        while (dir != null && !Files.isDirectory(dir.resolve("common/src/main/resources"))) {
            dir = dir.getParent();
        }
        if (dir == null) {
            throw new IllegalStateException("repository root not found");
        }
        return dir.resolve("common/src/main/resources/data/nerostorage");
    }

    @Test
    void gateFilesMatchTheList() throws IOException {
        Set<String> code = new TreeSet<>();
        for (Identifier gate : StorageMilestones.ALL) {
            assertEquals("nerostorage", gate.getNamespace());
            code.add(gate.getPath());
        }
        assertEquals(StorageMilestones.ALL.size(), code.size(), "duplicate gate");
        Set<String> files = new TreeSet<>();
        try (Stream<Path> list = Files.list(data().resolve("neroland_gates"))) {
            for (Path file : list.toList()) {
                String name = file.getFileName().toString();
                files.add(name.substring(0, name.length() - ".json".length()));
                String json = Files.readString(file, StandardCharsets.UTF_8);
                assertTrue(json.contains("\"scope\": \"player\""), name);
                assertFalse(json.contains("requires"), name + " must be a record gate");
            }
        }
        assertEquals(code, files);
    }

    @Test
    void everyGateHasATrophy() throws IOException {
        Set<String> triggered = new HashSet<>();
        try (Stream<Path> list = Files.list(data().resolve("neroland_trophies"))) {
            for (Path file : list.toList()) {
                String json = Files.readString(file, StandardCharsets.UTF_8);
                for (Identifier gate : StorageMilestones.ALL) {
                    if (json.contains("\"gate\": \"" + gate + "\"")) {
                        triggered.add(gate.getPath());
                    }
                }
            }
        }
        for (Identifier gate : StorageMilestones.ALL) {
            assertTrue(triggered.contains(gate.getPath()), "no trophy for " + gate);
        }
    }
}
