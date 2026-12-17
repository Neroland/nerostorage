package za.co.neroland.nerostorage.client.pack;

// The worn pack drawn on a player's back, on Minecraft 1.21.2 and newer, where a render layer reads a render state.
// Below 1.21.2 there is no layer; the back slot works the same without it. Added to the player renderer by
// mixin.client.PlayerRendererMixin. Client only.
//? if >=1.21.9 {
import com.mojang.blaze3d.vertex.PoseStack;

import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;

import za.co.neroland.nerostorage.storage.PackTier;

/** Draws the pack a player wears on their back, following the body part. See {@link PackModel}. */
public class PackLayer<M extends HumanoidModel<AvatarRenderState>> extends RenderLayer<AvatarRenderState, M> {

    public PackLayer(RenderLayerParent<AvatarRenderState, M> parent) {
        super(parent);
    }

    @Override
    public void submit(PoseStack poseStack, SubmitNodeCollector collector, int light, AvatarRenderState state,
            float yRot, float xRot) {
        if (state.isInvisible) {
            return;
        }
        PackTier tier = PackModel.wornTier(state.id);
        if (tier == null) {
            return;
        }
        int colour = PackModel.wornColour(state.id);
        poseStack.pushPose();
        this.getParentModel().body.translateAndRotate(poseStack);
        collector.order(0).submitCustomGeometry(poseStack, this.getParentModel().renderType(PackModel.TEXTURE),
                (pose, consumer) -> PackModel.draw(pose, consumer, light, tier, colour));
        poseStack.popPose();
    }
}
//?} else if >=1.21.2 {
/*import com.mojang.blaze3d.vertex.PoseStack;

import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.entity.state.PlayerRenderState;

import za.co.neroland.nerostorage.storage.PackTier;

public class PackLayer<M extends HumanoidModel<PlayerRenderState>> extends RenderLayer<PlayerRenderState, M> {

    public PackLayer(RenderLayerParent<PlayerRenderState, M> parent) {
        super(parent);
    }

    @Override
    public void render(PoseStack poseStack, MultiBufferSource buffers, int light, PlayerRenderState state,
            float yRot, float xRot) {
        if (state.isInvisible) {
            return;
        }
        PackTier tier = PackModel.wornTier(state.id);
        if (tier == null) {
            return;
        }
        int colour = PackModel.wornColour(state.id);
        poseStack.pushPose();
        this.getParentModel().body.translateAndRotate(poseStack);
        PackModel.draw(poseStack.last(), buffers.getBuffer(this.getParentModel().renderType(PackModel.TEXTURE)),
                light, tier, colour);
        poseStack.popPose();
    }
}
*///?}
