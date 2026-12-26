package za.co.neroland.nerostorage.station;

import com.mojang.serialization.MapCodec;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import org.jetbrains.annotations.Nullable;

import za.co.neroland.nerolandcore.registry.BlockCodecs;
import za.co.neroland.nerostorage.block.StorageBlock;
import za.co.neroland.nerostorage.item.PackItem;
import za.co.neroland.nerostorage.menu.MenuOpener;
import za.co.neroland.nerostorage.pack.PackBattery;
import za.co.neroland.nerostorage.registry.ModBlockEntities;
import za.co.neroland.nerostorage.storage.BatteryRules;

/**
 * The Pack Station: dock a pack to upgrade it, dye it from Neroland Core's palette, fit its modules or open it, and
 * let hoppers and pipes reach its contents. Use it with a pack in hand to dock that pack; use it empty-handed to open
 * the station. Breaking it keeps the docked pack on the station item, like a crate keeps its contents.
 */
public class PackStationBlock extends StorageBlock {

    /** Whether a pack sits in the dock (the top shows it). */
    public static final BooleanProperty DOCKED = BooleanProperty.create("docked");

    private final MapCodec<PackStationBlock> codec;

    @SuppressWarnings("this-escape")
    public PackStationBlock(Properties properties) {
        super(properties);
        this.codec = BlockCodecs.simple(PackStationBlock::new);
        this.registerDefaultState(this.defaultBlockState().setValue(DOCKED, false));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        super.createBlockStateDefinition(builder);
        builder.add(DOCKED);
    }

    // No @Override: 26.3 removed Block.codec().
    protected MapCodec<? extends BaseEntityBlock> codec() {
        return this.codec;
    }

    @Nullable
    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new PackStationBlockEntity(pos, state);
    }

    /** Server only: once a second a docked pack's Battery Module takes in energy. */
    @Nullable
    @Override
    @SuppressWarnings("unchecked")
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state,
            BlockEntityType<T> type) {
        if (level.isClientSide() || type != ModBlockEntities.PACK_STATION.get() || !state.getValue(DOCKED)) {
            return null;
        }
        return (BlockEntityTicker<T>) (BlockEntityTicker<PackStationBlockEntity>) PackStationBlock::serverTick;
    }

    private static void serverTick(Level level, BlockPos pos, BlockState state, PackStationBlockEntity station) {
        if (level instanceof ServerLevel server && BatteryRules.due(level.getGameTime(), pos.hashCode())) {
            PackBattery.tickDocked(server, pos, station.dock());
        }
    }

    @Override
    protected Use useWith(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player) {
        if (!(stack.getItem() instanceof PackItem) || !(level.getBlockEntity(pos) instanceof PackStationBlockEntity station)
                || station.dock().stack().getItem() instanceof PackItem) {
            return Use.PASS;
        }
        if (player instanceof ServerPlayer && mayUse(player, level, pos)) {
            station.setDocked(stack.split(1));
            level.playSound(null, pos, SoundEvents.BUNDLE_INSERT, SoundSource.BLOCKS, 0.8F, 1.0F);
        }
        return Use.SUCCESS;
    }

    @Override
    protected Use useEmpty(BlockState state, Level level, BlockPos pos, Player player) {
        if (player instanceof ServerPlayer server && mayUse(player, level, pos)
                && level.getBlockEntity(pos) instanceof PackStationBlockEntity station) {
            MenuOpener.open(server, PackStationMenu.provider(station));
        }
        return Use.SUCCESS;
    }
}
