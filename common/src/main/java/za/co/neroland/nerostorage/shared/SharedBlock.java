package za.co.neroland.nerostorage.shared;

import com.mojang.serialization.MapCodec;

import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

import org.jetbrains.annotations.Nullable;

import za.co.neroland.nerolandcore.registry.BlockCodecs;

import za.co.neroland.nerostorage.block.StorageBlock;
import za.co.neroland.nerostorage.menu.MenuOpener;
import za.co.neroland.nerostorage.registry.StorageIds;
import za.co.neroland.nerostorage.storage.SharedRules;

/**
 * A Drop Box or a Supply Cache. Whoever places it owns it: the owner and the players they let in get the whole
 * storage, everyone else a slot to drop items into or a kit to take. Only the owner and those players can break it.
 */
public final class SharedBlock extends StorageBlock {

    /** The two blocks this class is. */
    public enum Kind {
        DROP_BOX(StorageIds.DROP_BOX),
        SUPPLY_CACHE(StorageIds.SUPPLY_CACHE);

        private final String id;

        Kind(String id) {
            this.id = id;
        }

        public String id() {
            return this.id;
        }
    }

    private final Kind kind;
    private final MapCodec<SharedBlock> codec;

    public SharedBlock(Kind kind, Properties properties) {
        super(properties);
        this.kind = kind;
        this.codec = BlockCodecs.simple(p -> new SharedBlock(kind, p));
    }

    public Kind kind() {
        return this.kind;
    }

    // No @Override: 26.3 removed Block.codec().
    protected MapCodec<? extends BaseEntityBlock> codec() {
        return this.codec;
    }

    @Nullable
    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return this.kind == Kind.DROP_BOX ? new DropBoxBlockEntity(pos, state)
                : new SupplyCacheBlockEntity(pos, state);
    }

    @Override
    public void setPlacedBy(Level level, BlockPos pos, BlockState state, @Nullable LivingEntity placer,
            ItemStack stack) {
        super.setPlacedBy(level, pos, state, placer, stack);
        if (placer instanceof ServerPlayer player && level.getBlockEntity(pos) instanceof SharedBlockEntity shared) {
            shared.ownBy(player);
        }
    }

    @Override
    protected Use useEmpty(BlockState state, Level level, BlockPos pos, Player player) {
        if (!(player instanceof ServerPlayer server) || !mayUse(player, level, pos)
                || !(level.getBlockEntity(pos) instanceof SharedBlockEntity shared)) {
            return Use.SUCCESS;
        }
        if (shared.isGallery()) {
            actionBar(player, Component.translatable("nerostorage.shared.gallery"));
            return Use.SUCCESS;
        }
        SharedRules.Role role = shared.role(server);
        if (role == SharedRules.Role.CLAIMS) {
            shared.ownBy(server);
            actionBar(player, Component.translatable("nerostorage.shared.claimed"));
            role = SharedRules.Role.OWNER;
        }
        SharedRecords.touch(server.level().getServer(), shared.sharedId());
        if (role.opensStorage()) {
            MenuOpener.open(server, SharedMenu.storage(shared, role));
        } else if (shared instanceof DropBoxBlockEntity box) {
            MenuOpener.open(server, DropMenu.provider(box));
        } else if (shared instanceof SupplyCacheBlockEntity cache) {
            MenuOpener.open(server, KitMenu.provider(cache));
        }
        return Use.SUCCESS;
    }

    private static boolean mayBreak(BlockGetter level, BlockPos pos, Player player) {
        return !(player instanceof ServerPlayer server)
                || !(level.getBlockEntity(pos) instanceof SharedBlockEntity shared)
                || SharedRules.mayBreak(shared.role(server));
    }

    /** Nobody carries off somebody else's box; the server decides, so the client only sees it not breaking. */
    @Override
    protected float getDestroyProgress(BlockState state, Player player, BlockGetter level, BlockPos pos) {
        return mayBreak(level, pos, player) ? super.getDestroyProgress(state, player, level, pos) : 0.0F;
    }

    @Override
    protected void clicked(BlockState state, Level level, BlockPos pos, Player player) {
        if (!player.isCreative() && !mayBreak(level, pos, player)) {
            actionBar(player, Component.translatable("nerostorage.shared.not_yours"));
        }
    }
}
