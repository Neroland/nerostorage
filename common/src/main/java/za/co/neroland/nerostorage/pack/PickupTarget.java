package za.co.neroland.nerostorage.pack;

import java.util.UUID;

/**
 * Added to {@code ItemEntity} by {@code mixin.ItemEntityMixin}: whether a player may pick the item up given its
 * vanilla target (an item meant for one player, such as a trade or a returned throw, is left alone).
 */
public interface PickupTarget {

    boolean nerostorage$meantFor(UUID player);
}
