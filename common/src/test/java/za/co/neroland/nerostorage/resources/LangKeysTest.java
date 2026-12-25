package za.co.neroland.nerostorage.resources;

import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.TreeSet;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Stream;

import org.junit.jupiter.api.Test;

/**
 * Every complete lang key written in the sources, and every block, item and screen-button key the code builds, is in
 * {@code en_us.json}; every block state, model and texture the generators promise exists.
 */
class LangKeysTest {

    private static final Pattern LITERAL = Pattern.compile(
            "\"((?:screen|tooltip|block|item|itemGroup)\\.nerostorage[a-z0-9_.]*[a-z0-9_]|nerostorage\\.[a-z0-9_.]*[a-z0-9_])\"");
    private static final Pattern JSON_KEY = Pattern.compile("^\\s*\"([^\"]+)\"\\s*:", Pattern.MULTILINE);
    private static final List<String> BLOCKS = List.of("freight_crate", "reinforced_freight_crate",
            "heavy_freight_crate", "small_bulk_bin", "bulk_bin", "large_bulk_bin", "pack_station",
            "locker", "drop_box", "supply_cache");
    private static final List<String> BUTTONS = List.of("sort.name", "sort.count", "sort.mod", "quick_stack",
            "lock_mode", "modules", "settings");

    private static Path root() {
        Path dir = Path.of("").toAbsolutePath();
        while (dir != null && !Files.isDirectory(dir.resolve("common/src/main/resources"))) {
            dir = dir.getParent();
        }
        if (dir == null) {
            throw new IllegalStateException("repository root not found");
        }
        return dir;
    }

    private static Set<String> langKeys(Path root) throws IOException {
        String json = Files.readString(root.resolve("common/src/main/resources/assets/nerostorage/lang/en_us.json"),
                StandardCharsets.UTF_8);
        Set<String> keys = new HashSet<>();
        Matcher m = JSON_KEY.matcher(json);
        while (m.find()) {
            keys.add(m.group(1));
        }
        return keys;
    }

    @Test
    void everyKeyInTheSourcesIsTranslated() throws IOException {
        Path root = root();
        Set<String> keys = langKeys(root);
        Set<String> missing = new TreeSet<>();
        try (Stream<Path> files = Files.walk(root.resolve("common/src/main/java"))) {
            for (Path file : files.filter(p -> p.toString().endsWith(".java")).toList()) {
                Matcher m = LITERAL.matcher(Files.readString(file, StandardCharsets.UTF_8));
                while (m.find()) {
                    if (!keys.contains(m.group(1))) {
                        missing.add(m.group(1));
                    }
                }
            }
        }
        for (String block : BLOCKS) {
            if (!keys.contains("block.nerostorage." + block)) {
                missing.add("block.nerostorage." + block);
            }
        }
        for (String button : BUTTONS) {
            for (String suffix : List.of("", ".short", ".hint")) {
                String key = "screen.nerostorage." + button + suffix;
                if (!keys.contains(key)) {
                    missing.add(key);
                }
            }
        }
        assertTrue(missing.isEmpty(), "missing lang keys: " + missing);
    }

    @Test
    void everyBlockHasItsAssets() {
        Path assets = root().resolve("common/src/main/resources/assets/nerostorage");
        Set<String> missing = new TreeSet<>();
        for (String block : BLOCKS) {
            for (String path : List.of("blockstates/" + block + ".json", "models/block/" + block + ".json",
                    "models/item/" + block + ".json", "items/" + block + ".json",
                    "textures/block/" + block + "_front.png", "textures/block/" + block + "_side.png",
                    "textures/block/" + block + "_top.png")) {
                if (!Files.isRegularFile(assets.resolve(path))) {
                    missing.add(path);
                }
            }
        }
        assertTrue(missing.isEmpty(), "missing assets: " + missing);
    }
}
