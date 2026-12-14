package za.co.neroland.nerostorage.block;

import com.mojang.serialization.MapCodec;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

import org.jetbrains.annotations.Nullable;

import za.co.neroland.nerolandcore.registry.BlockCodecs;

import za.co.neroland.nerostorage.blockentity.FreightCrateBlockEntity;
import za.co.neroland.nerostorage.menu.MenuOpener;
import za.co.neroland.nerostorage.menu.StorageMenu;
import za.co.neroland.nerostorage.storage.CrateTier;

/** A Freight Crate: use it to open the storage screen. Three tiers; a kit upgrades one in place. */
public class FreightCrateBlock extends StorageBlock {

    private final CrateTier tier;
    private final MapCodec<FreightCrateBlock> codec;

    public FreightCrateBlock(CrateTier tier, Properties properties) {
        super(properties);
        this.tier = tier;
        this.codec = BlockCodecs.simple(p -> new FreightCrateBlock(tier, p));
    }

    public CrateTier tier() {
        return this.tier;
    }

    // No @Override: 26.3 removed Block.codec().
    protected MapCodec<? extends BaseEntityBlock> codec() {
        return this.codec;
    }

    @Nullable
    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new FreightCrateBlockEntity(pos, state);
    }

    @Override
    protected Use useEmpty(BlockState state, Level level, BlockPos pos, Player player) {
        if (player instanceof ServerPlayer server && mayUse(player, level, pos)
                && level.getBlockEntity(pos) instanceof FreightCrateBlockEntity crate) {
            MenuOpener.open(server, StorageMenu.provider(crate));
        }
        return Use.SUCCESS;
    }
}
