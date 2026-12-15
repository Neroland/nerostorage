package za.co.neroland.nerostorage.mixin.client;

import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

/** Reads a container screen's position (protected fields, the same names on every line). Client only. */
@Mixin(AbstractContainerScreen.class)
public interface AbstractContainerScreenAccessor {

    @Accessor("leftPos")
    int nerostorage$leftPos();

    @Accessor("topPos")
    int nerostorage$topPos();
}
