package za.co.neroland.nerostorage.station;

import org.jetbrains.annotations.Nullable;

import net.minecraft.core.BlockPos;
import net.minecraft.world.Container;
import net.minecraft.world.Containers;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;

import za.co.neroland.nerostorage.item.PackItem;
import za.co.neroland.nerostorage.menu.PackStorageMenu;
import za.co.neroland.nerostorage.pack.PackContainer;
import za.co.neroland.nerostorage.pack.PackModuleContainer;
import za.co.neroland.nerostorage.pack.PackSource;
import za.co.neroland.nerostorage.storage.PackTier;

/**
 * A pack held by a block (the Pack Station's dock or a pitched camp). One shared view of its contents and one of its
 * modules serve every player and automation, so there is never a second copy: all of them write straight to the one
 * stack. A view is valid while the block stands and the player is within reach.
 */
public final class DockedPack implements PackSource {

    private final BlockEntity holder;
    private ItemStack stack = ItemStack.EMPTY;
    @Nullable
    private PackContainer view;
    @Nullable
    private PackModuleContainer modules;

    public DockedPack(BlockEntity holder) {
        this.holder = holder;
    }

    public ItemStack stack() {
        return this.stack;
    }

    @Nullable
    public PackTier tier() {
        return this.stack.getItem() instanceof PackItem pack ? pack.tier() : null;
    }

    public boolean isEmpty() {
        return this.tier() == null;
    }

    /** Replaces the held pack (the open views close: their stack is gone). */
    public void set(ItemStack stack) {
        this.stack = stack;
        this.view = null;
        this.modules = null;
    }

    /** The shared contents view, or null when no pack is held. */
    @Nullable
    public PackContainer view() {
        PackTier tier = this.tier();
        if (tier == null) {
            return null;
        }
        if (this.view == null || this.view.stack() != this.stack) {
            this.view = PackContainer.open(null, this, this.stack, tier);
        }
        return this.view;
    }

    /** The shared module view, or null when no pack is held. */
    @Nullable
    public PackModuleContainer modules() {
        PackTier tier = this.tier();
        if (tier == null) {
            return null;
        }
        if (this.modules == null) {
            this.modules = PackModuleContainer.open(null, this, this.stack, tier);
        }
        return this.modules;
    }

    /** The pack's own storage screen (contents and Modules tab), or null when no pack is held. */
    @Nullable
    public MenuProvider menu() {
        PackTier tier = this.tier();
        if (tier == null) {
            return null;
        }
        ItemStack held = this.stack;
        return new SimpleMenuProvider((id, inventory, player) -> {
            PackContainer pack = this.view();
            PackModuleContainer fitted = this.modules();
            if (pack == null || fitted == null || this.stack != held) {
                return null;
            }
            return PackStorageMenu.server(tier, id, inventory, pack, fitted);
        }, this.stack.getHoverName());
    }

    @Override
    public ItemStack current(Player player) {
        if (this.holder.isRemoved() || this.holder.getLevel() == null
                || !Container.stillValidBlockEntity(this.holder, player)) {
            return ItemStack.EMPTY;
        }
        return this.stack;
    }

    @Override
    public boolean shared() {
        return true;
    }

    @Override
    public void spill(@Nullable Player opener, ItemStack item) {
        Level level = this.holder.getLevel();
        if (level == null) {
            return;
        }
        BlockPos pos = this.holder.getBlockPos();
        Containers.dropItemStack(level, pos.getX() + 0.5D, pos.getY() + 1.0D, pos.getZ() + 0.5D, item);
    }

    @Override
    public void changed() {
        this.holder.setChanged();
    }
}
