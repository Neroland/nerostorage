package za.co.neroland.nerostorage.client.finder;

import java.util.List;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;

//? if <1.21.9 {
/*import net.minecraft.client.renderer.MultiBufferSource;
*///?}
//? if >=1.21.9 {
import net.minecraft.client.renderer.SubmitNodeCollector;
//?}
//? if <1.21.11 {
/*import net.minecraft.client.renderer.RenderType;
*///?}
import net.minecraft.client.renderer.rendertype.RenderTypes;
//? if >=1.21.9 {
import net.minecraft.client.renderer.state.level.LevelRenderState;
//?}
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.resources.Identifier;
import net.minecraft.world.phys.Vec3;

import za.co.neroland.nerostorage.network.StoragePayloads;
import za.co.neroland.nerostorage.registry.StorageIds;

/**
 * Outlines the {@link Highlights} in the world, through blocks: every box edge is a thin bar, drawn with vanilla's
 * see-through text type, the one type that ignores depth on every Minecraft line. Bars get a little wider with
 * distance, so a far container is still easy to see.
 */
public final class HighlightRenderer {

    private static final Identifier WHITE = StorageIds.id("textures/misc/highlight.png");
    private static final int FULL_BRIGHT = 0xF000F0;
    private static final float GROW = 0.01F;

    private HighlightRenderer() {
    }

    //? if >=1.21.9 {
    /** Called from the level renderer each frame (see {@code LevelRendererMixin}). */
    public static void submit(LevelRenderState state, SubmitNodeCollector collector) {
        List<StoragePayloads.Spot> spots = Highlights.spots();
        if (spots.isEmpty() || state.cameraRenderState == null || state.cameraRenderState.pos == null) {
            return;
        }
        Vec3 camera = state.cameraRenderState.pos;
        int colour = Highlights.colour();
        collector.submitCustomGeometry(new PoseStack(), RenderTypes.textSeeThrough(WHITE),
                (pose, consumer) -> draw(spots, colour, camera, pose, consumer));
    }
    //?} else {
    /*// Called from the level renderer each frame (see {@code LevelRendererMixin}).
    public static void render(PoseStack frame, MultiBufferSource buffers, net.minecraft.client.Camera view) {
        List<StoragePayloads.Spot> spots = Highlights.spots();
        if (!spots.isEmpty()) {
            draw(spots, Highlights.colour(), view.getPosition(), frame.last(),
                    buffers.getBuffer(RenderTypes.textSeeThrough(WHITE)));
        }
    }
    *///?}

    private static void draw(List<StoragePayloads.Spot> spots, int colour, Vec3 camera, PoseStack.Pose pose,
            VertexConsumer consumer) {
        for (StoragePayloads.Spot spot : spots) {
            BlockPos pos = spot.pos();
            Direction side = spot.side();
            float x0 = (float) (pos.getX() - camera.x) - GROW;
            float y0 = (float) (pos.getY() - camera.y) - GROW;
            float z0 = (float) (pos.getZ() - camera.z) - GROW;
            float x1 = x0 + 1 + 2 * GROW;
            float y1 = y0 + 1 + 2 * GROW;
            float z1 = z0 + 1 + 2 * GROW;
            if (side != null) {
                x0 += Math.min(0, side.getStepX());
                z0 += Math.min(0, side.getStepZ());
                x1 += Math.max(0, side.getStepX());
                z1 += Math.max(0, side.getStepZ());
            }
            double distance = Math.sqrt(x0 * x0 + y0 * y0 + z0 * z0);
            float w = (float) Math.min(0.08, 0.012 + distance * 0.0022);
            box(new Bars(consumer, pose, colour), x0, y0, z0, x1, y1, z1, w);
        }
    }

    /** The twelve edges, each a bar {@code 2w} thick. */
    private static void box(Bars bars, float x0, float y0, float z0, float x1, float y1, float z1, float w) {
        for (float y : new float[] {y0, y1}) {
            for (float z : new float[] {z0, z1}) {
                bars.cuboid(x0 - w, y - w, z - w, x1 + w, y + w, z + w);
            }
        }
        for (float x : new float[] {x0, x1}) {
            for (float z : new float[] {z0, z1}) {
                bars.cuboid(x - w, y0 + w, z - w, x + w, y1 - w, z + w);
            }
            for (float y : new float[] {y0, y1}) {
                bars.cuboid(x - w, y - w, z0 + w, x + w, y + w, z1 - w);
            }
        }
    }

    /** Emits cuboids, only the faces turned towards the camera (which sits at the origin). */
    private record Bars(VertexConsumer consumer, PoseStack.Pose pose, int colour) {

        void cuboid(float x0, float y0, float z0, float x1, float y1, float z1) {
            if (x0 > 0) {
                this.quad(x0, y0, z0, x0, y0, z1, x0, y1, z1, x0, y1, z0);
            } else if (x1 < 0) {
                this.quad(x1, y0, z1, x1, y0, z0, x1, y1, z0, x1, y1, z1);
            }
            if (y0 > 0) {
                this.quad(x0, y0, z0, x1, y0, z0, x1, y0, z1, x0, y0, z1);
            } else if (y1 < 0) {
                this.quad(x0, y1, z1, x1, y1, z1, x1, y1, z0, x0, y1, z0);
            }
            if (z0 > 0) {
                this.quad(x1, y0, z0, x0, y0, z0, x0, y1, z0, x1, y1, z0);
            } else if (z1 < 0) {
                this.quad(x0, y0, z1, x1, y0, z1, x1, y1, z1, x0, y1, z1);
            }
        }

        private void quad(float ax, float ay, float az, float bx, float by, float bz, float cx, float cy, float cz,
                float dx, float dy, float dz) {
            this.vertex(ax, ay, az, 0, 0);
            this.vertex(bx, by, bz, 1, 0);
            this.vertex(cx, cy, cz, 1, 1);
            this.vertex(dx, dy, dz, 0, 1);
        }

        private void vertex(float x, float y, float z, float u, float v) {
            //? if >=1.21 {
            this.consumer.addVertex(this.pose, x, y, z).setColor(this.colour).setUv(u, v).setLight(FULL_BRIGHT);
            //?} else if >=1.20.5 {
            /*this.consumer.vertex(this.pose, x, y, z).color(this.colour).uv(u, v).uv2(FULL_BRIGHT).endVertex();
            *///?} else {
            /*this.consumer.vertex(this.pose.pose(), x, y, z).color(this.colour).uv(u, v).uv2(FULL_BRIGHT).endVertex();
            *///?}
        }
    }
}
