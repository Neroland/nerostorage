package za.co.neroland.nerostorage.pack;

import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

/**
 * Where an open pack was opened from: a hand, the back slot, or a block that holds it (a Pack Station dock or a
 * pitched camp). The menu stays open only while that exact stack is still there.
 */
public interface PackSource {

    PackSource MAIN_HAND = new Personal(InteractionHand.MAIN_HAND);
    PackSource OFF_HAND = new Personal(InteractionHand.OFF_HAND);
    PackSource BACK = new PackSource() {
        @Override
        public ItemStack current(Player player) {
            return BackSlots.worn(player);
        }
    };

    static PackSource of(InteractionHand hand) {
        return hand == InteractionHand.MAIN_HAND ? MAIN_HAND : OFF_HAND;
    }

    /** The stack now in this place, as {@code player} sees it (empty when it is gone or out of reach). */
    ItemStack current(Player player);

    /** Whether the pack sits in a player's inventory (a hand), so its slot is fixed while the menu is open. */
    default boolean inInventory() {
        return false;
    }

    /** Whether several players may look at the pack at once (a block): the views are then not tied to one player. */
    default boolean shared() {
        return false;
    }

    /** A stack that no longer fits the pack (edited data only): it is never lost. */
    default void spill(Player opener, ItemStack item) {
        BackSlots.giveOrDrop(opener, item);
    }

    /** Called after the pack's data on the stack changed, so a block holding it saves. */
    default void changed() {
    }

    /** A hand. */
    final class Personal implements PackSource {

        private final InteractionHand hand;

        private Personal(InteractionHand hand) {
            this.hand = hand;
        }

        @Override
        public ItemStack current(Player player) {
            return player.getItemInHand(this.hand);
        }

        @Override
        public boolean inInventory() {
            return true;
        }
    }
}
