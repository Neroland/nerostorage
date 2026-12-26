package za.co.neroland.nerostorage.mixin;

import net.minecraft.world.LockCode;
import net.minecraft.world.level.block.entity.BaseContainerBlockEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

/** Reads a container's vanilla lock, so the Item Finder can leave locked containers out without a sound or message. */
@Mixin(BaseContainerBlockEntity.class)
public interface BaseContainerBlockEntityAccessor {

    @Accessor("lockKey")
    LockCode nerostorage$lockKey();
}
