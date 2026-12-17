package za.co.neroland.nerostorage.content;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.block.state.BlockState;

/**
 * What a Crate Dolly carries, as {@code nerostorage:dolly_load}: the lifted block's state and its block entity's own
 * saved data (contents, name, locks), never a position or a player. The block exists only here while it is carried.
 */
public record DollyLoad(BlockState state, CompoundTag data) {

    public static final Codec<DollyLoad> CODEC = RecordCodecBuilder.create(i -> i.group(
            BlockState.CODEC.fieldOf("state").forGetter(DollyLoad::state),
            CompoundTag.CODEC.fieldOf("data").forGetter(DollyLoad::data)).apply(i, DollyLoad::new));
}
