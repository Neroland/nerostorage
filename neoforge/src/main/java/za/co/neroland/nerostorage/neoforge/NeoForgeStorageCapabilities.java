package za.co.neroland.nerostorage.neoforge;

//? if >=1.20.3 {
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
//? if >=1.21.9 {
import net.neoforged.neoforge.transfer.item.VanillaContainerWrapper;
import net.neoforged.neoforge.transfer.item.WorldlyContainerWrapper;
//?} else {
/*import net.neoforged.neoforge.items.wrapper.InvWrapper;
import net.neoforged.neoforge.items.wrapper.SidedInvWrapper;
*///?}

import za.co.neroland.nerostorage.registry.ModBlockEntities;

/**
 * Exposes the Freight Crates, Bulk Bins and the Pack Station on NeoForge's standard item capability, sided by each block's side config
 * (the block entities are {@code WorldlyContainer}s). A null side sees every slot, except on the shared storage
 * blocks: a Drop Box and a Supply Cache show nothing without a side, and a Locker shows nothing at all.
 */
public final class NeoForgeStorageCapabilities {

    private NeoForgeStorageCapabilities() {
    }

    public static void register(IEventBus modEventBus) {
        modEventBus.addListener(NeoForgeStorageCapabilities::onRegisterCapabilities);
    }

    private static void onRegisterCapabilities(RegisterCapabilitiesEvent event) {
        //? if >=1.21.9 {
        event.registerBlockEntity(Capabilities.Item.BLOCK, ModBlockEntities.FREIGHT_CRATE.get(),
                (be, side) -> side != null ? new WorldlyContainerWrapper(be, side) : VanillaContainerWrapper.of(be));
        event.registerBlockEntity(Capabilities.Item.BLOCK, ModBlockEntities.BULK_BIN.get(),
                (be, side) -> side != null ? new WorldlyContainerWrapper(be, side) : VanillaContainerWrapper.of(be));
        event.registerBlockEntity(Capabilities.Item.BLOCK, ModBlockEntities.PACK_STATION.get(),
                (be, side) -> side != null ? new WorldlyContainerWrapper(be, side) : VanillaContainerWrapper.of(be));
        // Without a side every slot would be open, so these two have no handler there; a locker has none at all.
        event.registerBlockEntity(Capabilities.Item.BLOCK, ModBlockEntities.DROP_BOX.get(),
                (be, side) -> side != null ? new WorldlyContainerWrapper(be, side) : null);
        event.registerBlockEntity(Capabilities.Item.BLOCK, ModBlockEntities.SUPPLY_CACHE.get(),
                (be, side) -> side != null ? new WorldlyContainerWrapper(be, side) : null);
        event.registerBlockEntity(Capabilities.Item.BLOCK, ModBlockEntities.BIN_LINKER.get(),
                (be, side) -> side != null ? new WorldlyContainerWrapper(be, side) : VanillaContainerWrapper.of(be));
        //?} else {
        /*event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, ModBlockEntities.FREIGHT_CRATE.get(),
                (be, side) -> side != null ? new SidedInvWrapper(be, side) : new InvWrapper(be));
        event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, ModBlockEntities.BULK_BIN.get(),
                (be, side) -> side != null ? new SidedInvWrapper(be, side) : new InvWrapper(be));
        event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, ModBlockEntities.PACK_STATION.get(),
                (be, side) -> side != null ? new SidedInvWrapper(be, side) : new InvWrapper(be));
        event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, ModBlockEntities.DROP_BOX.get(),
                (be, side) -> side != null ? new SidedInvWrapper(be, side) : null);
        event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, ModBlockEntities.SUPPLY_CACHE.get(),
                (be, side) -> side != null ? new SidedInvWrapper(be, side) : null);
        event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, ModBlockEntities.BIN_LINKER.get(),
                (be, side) -> side != null ? new SidedInvWrapper(be, side) : new InvWrapper(be));
        *///?}
    }
}
//?} else {
/*import java.util.EnumMap;

import org.jetbrains.annotations.Nullable;

import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.WorldlyContainer;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.common.capabilities.Capability;
import net.neoforged.neoforge.common.capabilities.ICapabilityProvider;
import net.neoforged.neoforge.common.util.LazyOptional;
import net.neoforged.neoforge.event.AttachCapabilitiesEvent;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.items.wrapper.InvWrapper;
import net.neoforged.neoforge.items.wrapper.SidedInvWrapper;

import za.co.neroland.nerostorage.NeroStorageCommon;
import za.co.neroland.nerostorage.blockentity.StorageBlockEntity;

public final class NeoForgeStorageCapabilities {

    private static final ResourceLocation KEY = new ResourceLocation(NeroStorageCommon.MOD_ID, "items");

    private NeoForgeStorageCapabilities() {
    }

    public static void register(IEventBus modEventBus) {
        NeoForge.EVENT_BUS.addGenericListener(BlockEntity.class, NeoForgeStorageCapabilities::onAttach);
    }

    private static void onAttach(AttachCapabilitiesEvent<BlockEntity> event) {
        if (event.getObject() instanceof StorageBlockEntity storage) {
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
            if (cap != net.neoforged.neoforge.common.capabilities.Capabilities.ITEM_HANDLER) {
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
*///?}
