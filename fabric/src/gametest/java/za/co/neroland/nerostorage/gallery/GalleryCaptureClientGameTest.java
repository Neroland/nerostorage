package za.co.neroland.nerostorage.gallery;

import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestSingleplayerContext;
import net.fabricmc.fabric.api.client.gametest.v1.screenshot.TestScreenshotOptions;
import net.fabricmc.loader.api.FabricLoader;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.worldselection.WorldCreationUiState;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;

/**
 * DEV ONLY: captures this mod's gallery images, one 1920x1080 PNG per shot in {@code gallery_shots.json}, in a
 * throwaway creative singleplayer world. Run it with {@code ./gradlew :fabric:26.4:captureGallery}; it lives in the
 * Fabric 26.4 {@code gametest} source set, so none of it is in the release jar. See {@code art/gallery/README.md}.
 *
 * <p>The shot list is data. The player is moved to the fixed {@code origin}, the {@code setup} commands run there
 * (normally the mod's own {@code gallery} command), and for each shot its commands run, the camera is pinned at an
 * absolute pose and the frame is saved. A shot with {@code open} right-clicks that block first, and a shot with
 * {@code useItem} uses the held item, so the frame shows the screen that opens.
 *
 * <p>The player is the gametest's placeholder dev account; the HUD, hand and chat are hidden, no player name is in
 * frame, and nothing about the player is logged.
 */
@SuppressWarnings("UnstableApiUsage")
public final class GalleryCaptureClientGameTest implements FabricClientGameTest {

    private static final String LOG = "[gallery-capture] ";
    private static final int BASE_RENDER_DISTANCE = 5;

    @Override
    public void runTest(ClientGameTestContext context) {
        if (!Boolean.getBoolean("neroland.gallery.capture")) {
            return; // another client game test run of this source set
        }
        JsonObject spec = readSpec();
        String prefix = spec.get("prefix").getAsString();
        int renderDistance = intOr(spec, "renderDistance", 12);
        int settle = intOr(spec, "settleTicks", 60);
        JsonObject origin = spec.getAsJsonObject("origin");
        Vec3 home = vec(origin.getAsJsonArray("pos"));
        float homeYaw = floatOr(origin, "yaw", 0.0F);
        float homePitch = floatOr(origin, "pitch", 0.0F);

        try (TestSingleplayerContext world = context.worldBuilder()
                .adjustSettings(settings -> {
                    settings.setGameMode(WorldCreationUiState.SelectedGameMode.CREATIVE);
                    settings.setAllowCommands(true);
                })
                .create()) {
            world.getConnection().waitForChunksRender();
            context.runOnClient(mc -> {
                mc.options.bobView().set(false);
                if (!mc.gui.hud.isHidden()) {
                    mc.gui.hud.toggle(); // hides the HUD, hand and chat
                }
            });
            world.getServer().runCommand("weather clear");
            world.getServer().runCommand("time set noon");
            world.getServer().runCommand("execute as @a run tp @s " + home.x + " " + home.y + " " + home.z);
            hold(context, home, homeYaw, homePitch, 40);
            waitForChunks(world);
            run(context, world, spec.getAsJsonArray("setup"), home, homeYaw, homePitch);
            hold(context, home, homeYaw, homePitch, 40);

            Path out = outputDir();
            int index = 1;
            for (JsonElement element : spec.getAsJsonArray("shots")) {
                JsonObject shot = element.getAsJsonObject();
                String name = String.format("%s_gallery_%02d_%s", prefix, index++, shot.get("slug").getAsString());
                // Shot commands run with the player back at the origin, so "~" and the facing mean the same every time.
                hold(context, home, homeYaw, homePitch, 5);
                run(context, world, shot.getAsJsonArray("commands"), home, homeYaw, homePitch);

                Vec3 cam = vec(shot.getAsJsonArray("camera"));
                float yaw = floatOr(shot, "yaw", 0.0F);
                float pitch = floatOr(shot, "pitch", 0.0F);
                hold(context, cam, yaw, pitch, 10);
                waitForChunks(world);
                context.runOnClient(mc -> mc.options.renderDistance().set(renderDistance));
                hold(context, cam, yaw, pitch, intOr(shot, "settleTicks", settle));
                if (shot.has("open")) {
                    Vec3 target = vec(shot.getAsJsonArray("open"));
                    BlockPos pos = BlockPos.containing(target);
                    context.runOnClient(mc -> mc.gameMode.useItemOn(mc.player, InteractionHand.MAIN_HAND,
                            new BlockHitResult(Vec3.atCenterOf(pos), Direction.UP, pos, false)));
                    for (int i = 0; i < 40 && !context.computeOnClient(mc -> mc.screen != null); i++) {
                        context.waitTick();
                    }
                    context.waitTicks(intOr(shot, "screenTicks", 20));
                    if (!context.computeOnClient(mc -> mc.screen != null)) {
                        System.out.println(LOG + "no screen opened for " + name);
                    }
                }
                if (shot.has("useItem") && shot.get("useItem").getAsBoolean()) {
                    context.runOnClient(mc -> mc.gameMode.useItem(mc.player, InteractionHand.MAIN_HAND));
                    for (int i = 0; i < 40 && !context.computeOnClient(mc -> mc.screen != null); i++) {
                        context.waitTick();
                    }
                    context.waitTicks(intOr(shot, "screenTicks", 20));
                }
                Path written = context.takeScreenshot(TestScreenshotOptions.of(name)
                        .disableCounterPrefix()
                        .withSize(1920, 1080)
                        .withDestinationDir(out));
                System.out.println(LOG + "wrote " + written.getFileName());
                if (context.computeOnClient(mc -> mc.screen != null)) {
                    context.runOnClient(mc -> {
                        if (mc.player != null) {
                            mc.player.closeContainer();
                        }
                    });
                    context.waitTicks(5);
                }
                context.runOnClient(mc -> mc.options.renderDistance().set(BASE_RENDER_DISTANCE));
            }
        }
    }

    /**
     * Runs a command list with the player held at the origin. {@code "wait <ticks>"} waits; a command that starts with
     * {@code /} is sent by the client player; any other runs on the server as the player, at the player.
     */
    private static void run(ClientGameTestContext context, TestSingleplayerContext world, JsonArray commands,
            Vec3 home, float yaw, float pitch) {
        if (commands == null) {
            return;
        }
        for (JsonElement element : commands) {
            String command = element.getAsString().trim();
            if (command.startsWith("wait ")) {
                hold(context, home, yaw, pitch, Integer.parseInt(command.substring(5).trim()));
            } else if (command.startsWith("/")) {
                String sent = command.substring(1);
                context.runOnClient(mc -> mc.player.connection.sendCommand(sent));
                world.getConnection().waitForServerboundPackets();
                hold(context, home, yaw, pitch, 2);
            } else {
                world.getServer().runCommand("execute as @a at @s run " + command);
                hold(context, home, yaw, pitch, 1);
            }
        }
    }

    /** Keeps the camera (the player) still at {@code at} for {@code ticks} ticks. */
    private static void hold(ClientGameTestContext context, Vec3 at, float yaw, float pitch, int ticks) {
        context.runOnClient(mc -> pin(mc, at, yaw, pitch));
        for (int i = 0; i < ticks; i++) {
            context.waitTick();
            context.runOnClient(mc -> pin(mc, at, yaw, pitch));
        }
    }

    /** Puts the player at {@code at}, flying so gravity cannot move it. */
    private static void pin(Minecraft mc, Vec3 at, float yaw, float pitch) {
        LocalPlayer player = mc.player;
        if (player == null) {
            return;
        }
        player.getAbilities().flying = true;
        player.snapTo(at.x, at.y, at.z, yaw, pitch);
        player.setDeltaMovement(Vec3.ZERO);
    }

    /** Waits for the chunks around the camera to render; a timeout is logged and the run goes on. */
    private static void waitForChunks(TestSingleplayerContext world) {
        try {
            world.getConnection().waitForChunksRender(400); // 20 s
        } catch (AssertionError e) {
            System.out.println(LOG + "chunks did not finish rendering in time; going on");
        }
    }

    private static JsonObject readSpec() {
        try (InputStream in = GalleryCaptureClientGameTest.class.getResourceAsStream("/gallery_shots.json")) {
            if (in == null) {
                throw new AssertionError("gallery_shots.json is missing from the gametest resources");
            }
            try (Reader reader = new InputStreamReader(in, StandardCharsets.UTF_8)) {
                return JsonParser.parseReader(reader).getAsJsonObject();
            }
        } catch (IOException e) {
            throw new AssertionError("gallery_shots.json could not be read", e);
        }
    }

    private static Vec3 vec(JsonArray a) {
        return new Vec3(a.get(0).getAsDouble(), a.get(1).getAsDouble(), a.get(2).getAsDouble());
    }

    private static int intOr(JsonObject o, String key, int fallback) {
        return o.has(key) ? o.get(key).getAsInt() : fallback;
    }

    private static float floatOr(JsonObject o, String key, float fallback) {
        return o.has(key) ? o.get(key).getAsFloat() : fallback;
    }

    private static Path outputDir() {
        String prop = System.getProperty("neroland.gallery.outDir");
        if (prop != null && !prop.isBlank()) {
            return Path.of(prop);
        }
        return FabricLoader.getInstance().getGameDir().resolve("screenshots").resolve("gallery");
    }
}
