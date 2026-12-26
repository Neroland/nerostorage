package za.co.neroland.nerostorage.mixin;

//? if >=1.20.5 {
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.storage.loot.LootTable;
//?} else {
/*import net.minecraft.resources.Identifier;
*///?}
import net.minecraft.world.level.block.entity.RandomizableContainerBlockEntity;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

/** Reads whether a loot container still waits to be opened (lines before 1.20.4 have no public way to ask). */
@Mixin(RandomizableContainerBlockEntity.class)
public interface RandomizableContainerBlockEntityAccessor {

    @Nullable
    @Accessor("lootTable")
    //? if >=1.20.5 {
    ResourceKey<LootTable> nerostorage$lootTable();
    //?} else {
    /*Identifier nerostorage$lootTable();
    *///?}
}
