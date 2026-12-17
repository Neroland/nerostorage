package za.co.neroland.nerostorage.network;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.stream.Stream;

import io.netty.buffer.Unpooled;
import net.minecraft.network.FriendlyByteBuf;
import org.junit.jupiter.api.Test;

/**
 * The back-state byte travels in NeroStorage's own payload: no mixin adds synced entity data to a vanilla entity
 * (NeoForge refuses that at startup), and the payload round-trips every byte, negative ones included, with the worn
 * pack's colour.
 */
class BackStateSyncTest {

    private static Path mixinSources() {
        Path dir = Path.of("").toAbsolutePath();
        while (dir != null && !Files.isDirectory(dir.resolve("common/src/main/java"))) {
            dir = dir.getParent();
        }
        if (dir == null) {
            throw new IllegalStateException("repository root not found");
        }
        return dir.resolve("common/src/main/java/za/co/neroland/nerostorage/mixin");
    }

    @Test
    void noMixinDefinesSyncedEntityData() throws IOException {
        List<Path> offenders;
        try (Stream<Path> files = Files.walk(mixinSources())) {
            offenders = files.filter(p -> p.toString().endsWith(".java")).filter(p -> {
                try {
                    String src = Files.readString(p, StandardCharsets.UTF_8);
                    return src.contains("SynchedEntityData.defineId") || src.contains("EntityDataAccessor");
                } catch (IOException e) {
                    throw new IllegalStateException(e);
                }
            }).toList();
        }
        assertTrue(offenders.isEmpty(), "mixins defining synced entity data: " + offenders);
    }

    @Test
    void backStateRoundTrips() {
        for (int b = Byte.MIN_VALUE; b <= Byte.MAX_VALUE; b++) {
            int colour = b == 0 ? 0 : 0xFF000000 | (b * 0x010203 & 0xFFFFFF);
            StoragePayloads.BackState sent = new StoragePayloads.BackState(123456, (byte) b, colour);
            FriendlyByteBuf buf = new FriendlyByteBuf(Unpooled.buffer());
            StoragePayloads.BackState.STREAM_CODEC.encode(buf, sent);
            assertEquals(sent, StoragePayloads.BackState.STREAM_CODEC.decode(buf));
            assertEquals(0, buf.readableBytes());
        }
    }
}
