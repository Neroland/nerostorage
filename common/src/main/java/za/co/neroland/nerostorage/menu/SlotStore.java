package za.co.neroland.nerostorage.menu;

import net.minecraft.world.Container;

import za.co.neroland.nerostorage.storage.SlotLocks;

/**
 * Storage the shared storage screen can drive: a container with slot locks. A Freight Crate and an open field pack
 * are both one, so sorting, quick-stack and locks work the same on both.
 */
public interface SlotStore extends Container {

    SlotLocks locks();

    /** Toggles a slot's lock (menu button). */
    void toggleLock(int slot);
}
