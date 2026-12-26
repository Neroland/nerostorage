package za.co.neroland.nerostorage.forge;

import java.util.EnumMap;

import org.jetbrains.annotations.Nullable;

import net.minecraft.core.Direction;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.capabilities.ICapabilityProvider;
import net.minecraftforge.common.util.LazyOptional;
import net.minecraftforge.event.AttachCapabilitiesEvent;
//? if <1.21.6 {
/*import net.minecraftforge.common.MinecraftForge;
*///?}
import net.minecraftforge.items.IItemHandler;
import net.minecraftforge.items.wrapper.InvWrapper;
import net.minecraftforge.items.wrapper.SidedInvWrapper;

import za.co.neroland.nerostorage.NeroStorageCommon;
import za.co.neroland.nerostorage.blockentity.StorageBlockEntity;

/**
 * Attaches the standard Forge {@code ITEM_HANDLER} to the Freight Crates, Bulk Bins and the Pack Station, sided by each block's side
 * config (the block entities are {@code WorldlyContainer}s). A null side sees every slot, except on the shared storage
 * blocks: a Drop Box and a Supply Cache show nothing without a side, and a Locker shows nothing at all.
 */
public final class ForgeStorageCapabilities {

    private static final Identifier KEY = Identifier.fromNamespaceAndPath(NeroStorageCommon.MOD_ID, "items");

    private ForgeStorageCapabilities() {
    }

    public static void register() {
        //? if >=1.21.6 {
        AttachCapabilitiesEvent.BlockEntities.BUS.addListener(ForgeStorageCapabilities::onAttach);
        //?} else {
        /*MinecraftForge.EVENT_BUS.addGenericListener(BlockEntity.class, ForgeStorageCapabilities::onAttach);
        *///?}
    }

    //? if >=1.21.6 {
    private static void onAttach(AttachCapabilitiesEvent.BlockEntities event) {
    //?} else {
    /*private static void onAttach(AttachCapabilitiesEvent<BlockEntity> event) {
    *///?}
        BlockEntity be = event.getObject();
        if (be instanceof StorageBlockEntity storage) {
            Caps caps = new Caps(storage);
            event.addCapability(KEY, caps);
            event.addListener(caps::invalidate);
        }
    }

    private static final class Caps implements ICapabilityProvider {
        private final StorageBlockEntity container;
        private final LazyOptional<IItemHandler> unsided;
        private final EnumMap<Direction, LazyOptional<IItemHandler>> sided = new EnumMap<>(Direction.class);

        Caps(StorageBlockEntity container) {
            this.container = container;
            this.unsided = LazyOptional.of(() -> new InvWrapper(container));
        }

        @Override
        public <T> LazyOptional<T> getCapability(Capability<T> cap, @Nullable Direction side) {
            if (cap != net.minecraftforge.common.capabilities.ForgeCapabilities.ITEM_HANDLER) {
                return LazyOptional.empty();
            }
            if (side == null) {
                return this.container.isPrivate() ? LazyOptional.empty() : this.unsided.cast();
            }
            return this.sided.computeIfAbsent(side, d -> LazyOptional.of(() -> new SidedInvWrapper(this.container, d)))
                    .cast();
        }

        void invalidate() {
            this.unsided.invalidate();
            this.sided.values().forEach(LazyOptional::invalidate);
        }
    }
}
