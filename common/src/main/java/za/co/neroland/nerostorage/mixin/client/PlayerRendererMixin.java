package za.co.neroland.nerostorage.mixin.client;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

//? if >=1.21.2 {
import net.minecraft.client.renderer.entity.RenderLayerParent;
import za.co.neroland.nerostorage.client.pack.PackLayer;
//?}
//? if >=1.21.9 {
import net.minecraft.client.renderer.entity.player.AvatarRenderer;
//?} else {
/*import net.minecraft.client.renderer.entity.player.PlayerRenderer;
*///?}

/**
 * Adds the worn-pack layer to the player renderer when it is built (every resource reload), the same way on every
 * loader. The player renderer is {@code AvatarRenderer} from 1.21.9 and {@code PlayerRenderer} below; below 1.21.2
 * there is no pack layer and the hook does nothing.
 */
//? if >=1.21.9 {
@Mixin(AvatarRenderer.class)
//?} else {
/*@Mixin(PlayerRenderer.class)
*///?}
public abstract class PlayerRendererMixin {

    @SuppressWarnings({"rawtypes", "unchecked"})
    @Inject(method = "<init>", at = @At("TAIL"))
    private void nerostorage$addPackLayer(CallbackInfo ci) {
        //? if >=1.21.2 {
        ((LivingEntityRendererInvoker) (Object) this).nerostorage$addLayer(
                new PackLayer((RenderLayerParent) (Object) this));
        //?}
    }
}
