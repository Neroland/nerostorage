package za.co.neroland.nerostorage.mixin.client;

import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.layers.RenderLayer;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

/** Reaches {@code LivingEntityRenderer.addLayer} (protected) so the pack layer can join the player renderer. */
@Mixin(LivingEntityRenderer.class)
public interface LivingEntityRendererInvoker {

    @Invoker("addLayer")
    boolean nerostorage$addLayer(RenderLayer<?, ?> layer);
}
