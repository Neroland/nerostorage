package za.co.neroland.nerostorage.pack;

import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

/** Where an open pack was opened from. The menu stays open only while that exact stack is still there. */
public enum PackSource {

    MAIN_HAND,
    OFF_HAND,
    BACK;

    public static PackSource of(InteractionHand hand) {
        return hand == InteractionHand.MAIN_HAND ? MAIN_HAND : OFF_HAND;
    }

    /** The stack now in this place. */
    public ItemStack current(Player player) {
        return switch (this) {
            case MAIN_HAND -> player.getItemInHand(InteractionHand.MAIN_HAND);
            case OFF_HAND -> player.getItemInHand(InteractionHand.OFF_HAND);
            case BACK -> BackSlots.worn(player);
        };
    }
}
