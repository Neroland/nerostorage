package za.co.neroland.nerostorage.testkit;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.stream.Stream;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

/** Reads the repository's shipped resource files from a plain-JVM test. */
public final class Resources {

    private Resources() {
    }

    private static Path main() {
        Path dir = Path.of("").toAbsolutePath();
        while (dir != null && !Files.isDirectory(dir.resolve("common/src/main/resources"))) {
            dir = dir.getParent();
        }
        if (dir == null) {
            throw new IllegalStateException("repository root not found");
        }
        return dir.resolve("common/src/main/resources");
    }

    public static Path data() {
        return main().resolve("data/nerostorage");
    }

    public static Path assets() {
        return main().resolve("assets/nerostorage");
    }

    public static JsonObject lang() {
        return object(assets().resolve("lang/en_us.json"));
    }

    public static JsonObject object(Path file) {
        try {
            return JsonParser.parseString(Files.readString(file, StandardCharsets.UTF_8)).getAsJsonObject();
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    /** Every {@code .json} file under {@code dir}, sorted. */
    public static List<Path> jsonFiles(Path dir) {
        try (Stream<Path> files = Files.walk(dir)) {
            return files.filter(p -> p.toString().endsWith(".json")).sorted().toList();
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }
}
