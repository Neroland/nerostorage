package za.co.neroland.nerostorage.client.pack;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;

import net.minecraft.client.Minecraft;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;

import org.jetbrains.annotations.Nullable;

import za.co.neroland.nerostorage.NeroStorageCommon;
import za.co.neroland.nerostorage.pack.BackSlots;
import za.co.neroland.nerostorage.storage.PackTier;

/**
 * The worn pack's model, shared by {@link PackLayer} on every line it is drawn on: one box for the pack body tinted
 * in the pack's dye colour (or the tier's colour) and a flap in the tier's trim colour (amber on the Void Pack), both from one greyscale 64 x 32
 * texture. Coordinates are the player's body part's (y down, +z behind the back). Client only.
 */
public final class PackModel {

    public static final Identifier TEXTURE = Identifier.fromNamespaceAndPath(NeroStorageCommon.MOD_ID,
            "textures/entity/pack.png");

    private static ModelPart pack;
    private static ModelPart flap;

    private PackModel() {
    }

    public static LayerDefinition createLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        root.addOrReplaceChild("pack", CubeListBuilder.create().texOffs(0, 0).addBox(-4.0F, 1.0F, 2.0F, 8, 10, 3),
                PartPose.ZERO);
        root.addOrReplaceChild("flap", CubeListBuilder.create().texOffs(0, 16)
                .addBox(-4.0F, 0.5F, 2.0F, 8, 4, 3, new CubeDeformation(0.3F)), PartPose.ZERO);
        return LayerDefinition.create(mesh, 64, 32);
    }

    private static synchronized void bake() {
        if (pack == null) {
            ModelPart root = createLayer().bakeRoot();
            pack = root.getChild("pack");
            flap = root.getChild("flap");
        }
    }

    /** The tier of the pack worn by the player with this entity id, or null for none (or not a player). */
    @Nullable
    public static PackTier wornTier(int entityId) {
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.level == null) {
            return null;
        }
        Entity entity = minecraft.level.getEntity(entityId);
        return entity instanceof Player player ? BackSlots.wornTier(player) : null;
    }

    /** The dye colour ({@code 0xFFRRGGBB}) of the pack worn by the player with this entity id, or 0 when undyed. */
    public static int wornColour(int entityId) {
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.level == null) {
            return 0;
        }
        Entity entity = minecraft.level.getEntity(entityId);
        return entity instanceof Player player ? BackSlots.wornColour(player) : 0;
    }

    /**
     * Draws the pack into a consumer at a pose already moved onto the player's body part: the body in the dye colour
     * ({@code colour}, 0 = the tier's own colour), the flap in the tier's trim.
     */
    public static void draw(PoseStack.Pose pose, VertexConsumer consumer, int light, PackTier tier, int colour) {
        bake();
        PoseStack stack = new PoseStack();
        stack.last().pose().set(pose.pose());
        stack.last().normal().set(pose.normal());
        render(pack, stack, consumer, light, colour != 0 ? 0xFF000000 | colour : 0xFF000000 | tier.colour());
        render(flap, stack, consumer, light, 0xFF000000 | tier.trim());
    }

    private static void render(ModelPart part, PoseStack stack, VertexConsumer consumer, int light, int colour) {
        //? if >=1.21 {
        part.render(stack, consumer, light, OverlayTexture.NO_OVERLAY, colour);
        //?} else {
        /*part.render(stack, consumer, light, OverlayTexture.NO_OVERLAY, ((colour >>> 16) & 255) / 255.0F,
                ((colour >>> 8) & 255) / 255.0F, (colour & 255) / 255.0F, 1.0F);
        *///?}
    }
}
