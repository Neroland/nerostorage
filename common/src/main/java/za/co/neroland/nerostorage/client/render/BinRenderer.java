package za.co.neroland.nerostorage.client.render;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
//? if >=1.21.9 {
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.client.renderer.state.level.CameraRenderState;
//?} else {
/*import za.co.neroland.nerostorage.client.render.compat.BlockEntityRenderState;
import za.co.neroland.nerostorage.client.render.compat.CameraRenderState;
import za.co.neroland.nerostorage.client.render.compat.ItemStackRenderState;
import za.co.neroland.nerostorage.client.render.compat.LegacyBlockEntityRenderer;
import za.co.neroland.nerostorage.client.render.compat.ModelFeatureRenderer;
import za.co.neroland.nerostorage.client.render.compat.SubmitNodeCollector;
*///?}
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Style;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import za.co.neroland.nerostorage.block.StorageBlock;
import za.co.neroland.nerostorage.blockentity.BulkBinBlockEntity;
import za.co.neroland.nerostorage.client.screen.Gui;

/**
 * The Bulk Bin's face: the item it holds and its count (with a padlock mark when locked) on the front. Culled: draws
 * nothing for an empty bin, beyond {@link #RANGE} blocks, behind the first-person view or when the camera is behind
 * the face; the count only within {@link #TEXT_RANGE}. NeoForge also frustum-tests {@link #getRenderBoundingBox}.
 * Client only.
 */
//? if >=1.21.9 {
public class BinRenderer implements BlockEntityRenderer<BulkBinBlockEntity, BinRenderer.State> {
//?} else {
/*public class BinRenderer implements LegacyBlockEntityRenderer<BulkBinBlockEntity, BinRenderer.State> {
*///?}

    public static final int RANGE = 24;
    public static final double TEXT_RANGE = 12.0D;
    private static final int FULL_BRIGHT = 0x00F000F0;
    private static final int COUNT_COLOUR = 0xFFE6E8EB;
    private static final int LOCK_COLOUR = 0xFFE0A030;

    /** Per-frame state. */
    public static class State extends BlockEntityRenderState {
        final ItemStackRenderState item = new ItemStackRenderState();
        boolean ready;
        int turns;
        double distanceSq;
        String count = "";
        boolean locked;
    }

    @Override
    public State createRenderState() {
        return new State();
    }

    @Override
    public int getViewDistance() {
        return RANGE;
    }

    /** NeoForge frustum hook (inert elsewhere, so no {@code @Override}). */
    public AABB getRenderBoundingBox(BulkBinBlockEntity be) {
        return new AABB(be.getBlockPos()).inflate(0.1D);
    }

    @Override
    public boolean shouldRender(BulkBinBlockEntity be, Vec3 camera) {
        if (be.template().isEmpty()) {
            return false;
        }
        BlockPos pos = be.getBlockPos();
        double dx = pos.getX() + 0.5D - camera.x;
        double dy = pos.getY() + 0.5D - camera.y;
        double dz = pos.getZ() + 0.5D - camera.z;
        double sq = dx * dx + dy * dy + dz * dz;
        if (sq > (double) RANGE * RANGE) {
            return false;
        }
        Direction facing = facing(be.getBlockState());
        // The camera must be in front of the face plane.
        double front = -(dx * facing.getStepX() + dz * facing.getStepZ());
        if (front < -0.5D) {
            return false;
        }
        return sq < 9.0D || inView(dx, dy, dz, sq);
    }

    private static boolean inView(double dx, double dy, double dz, double sq) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || !mc.options.getCameraType().isFirstPerson()) {
            return true;
        }
        Vec3 look = mc.player.getViewVector(1.0F);
        return (look.x * dx + look.y * dy + look.z * dz) / Math.sqrt(sq) > -0.5D;
    }

    private static Direction facing(BlockState state) {
        return state.hasProperty(StorageBlock.FACING) ? state.getValue(StorageBlock.FACING) : Direction.NORTH;
    }

    @Override
    public void extractRenderState(BulkBinBlockEntity be, State state, float partialTick, Vec3 camera,
            ModelFeatureRenderer.CrumblingOverlay breaking) {
        //? if >=1.21.9 {
        BlockEntityRenderer.super.extractRenderState(be, state, partialTick, camera, breaking);
        //?}
        state.turns = switch (facing(be.getBlockState())) {
            case EAST -> 1;
            case SOUTH -> 2;
            case WEST -> 3;
            default -> 0;
        };
        BlockPos pos = be.getBlockPos();
        state.distanceSq = camera.distanceToSqr(pos.getX() + 0.5D, pos.getY() + 0.5D, pos.getZ() + 0.5D);
        state.count = Gui.shortCount(be.shownTotal());
        state.locked = be.locked();
        ItemStack template = be.template();
        Level level = be.getLevel();
        state.ready = !template.isEmpty() && level != null;
        if (state.ready) {
            //? if >=1.21.9 {
            Minecraft.getInstance().getItemModelResolver().updateForTopItem(state.item, template,
                    ItemDisplayContext.FIXED, level, null, (int) pos.asLong());
            //?} else {
            /*state.item.update(template, ItemDisplayContext.FIXED, level, (int) pos.asLong());
            *///?}
        }
    }

    @Override
    public void submit(State state, PoseStack pose, SubmitNodeCollector collector, CameraRenderState camera) {
        if (!state.ready) {
            return;
        }
        pose.pushPose();
        // Turn a north-facing layout (front face on z = 0) to the block's facing.
        pose.translate(0.5F, 0.0F, 0.5F);
        rotateY(pose, -90.0F * state.turns);
        pose.translate(-0.5F, 0.0F, -0.5F);

        pose.pushPose();
        pose.translate(0.5F, 0.6F, -0.01F);
        rotateY(pose, 180.0F);
        pose.scale(0.42F, 0.42F, 0.001F);
        state.item.submit(pose, collector, FULL_BRIGHT, OverlayTexture.NO_OVERLAY, 0);
        pose.popPose();

        if (state.distanceSq <= TEXT_RANGE * TEXT_RANGE) {
            String label = state.locked ? state.count + " *" : state.count;
            Font font = Minecraft.getInstance().font;
            int w = font.width(label);
            float scale = 1.0F / 80.0F;
            pose.pushPose();
            pose.translate(0.5F, 0.22F, -0.011F);
            rotateY(pose, 180.0F);
            pose.scale(scale, -scale, scale);
            collector.submitText(pose, -w / 2.0F, -4.0F, FormattedCharSequence.forward(label, Style.EMPTY), false,
                    Font.DisplayMode.POLYGON_OFFSET, FULL_BRIGHT, state.locked ? LOCK_COLOUR : COUNT_COLOUR, 0, 0);
            pose.popPose();
        }
        pose.popPose();
    }

    private static void rotateY(PoseStack pose, float degrees) {
        //? if >=26.3 {
        pose.rotate(Axis.YP.rotationDegrees(degrees));
        //?} else {
        /*pose.mulPose(Axis.YP.rotationDegrees(degrees));
        *///?}
    }
}
