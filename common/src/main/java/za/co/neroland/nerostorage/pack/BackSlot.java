package za.co.neroland.nerostorage.pack;

import java.util.List;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

import za.co.neroland.nerolandcore.upgrade.HintedSlot;

/**
 * The back slot in the player's inventory menu: takes one field pack once the slot is open. Hovering it empty shows
 * what it is for (Core's slot hint). Hidden in the creative inventory, which has no room for it.
 */
public class BackSlot extends Slot implements HintedSlot {

    private final Player owner;

    public BackSlot(Player owner, int x, int y) {
        //? if >=26.4 {
        super(BackSlots.holder(owner).nerostorage$back(), 0, x, y, Slot.Section.EQUIPMENT);
        //?} else {
        /*super(BackSlots.holder(owner).nerostorage$back(), 0, x, y);
        *///?}
        this.owner = owner;
    }

    public Player owner() {
        return this.owner;
    }

    /** Whether the back slot is still locked for its owner (drawn with a padlock). */
    public boolean locked() {
        return !BackSlots.open(this.owner);
    }

    @Override
    public boolean mayPlace(ItemStack stack) {
        return BackSlots.mayWear(this.owner, stack);
    }

    @Override
    public int getMaxStackSize() {
        return 1;
    }

    @Override
    public boolean isActive() {
        return this.owner instanceof ServerPlayer || !BackSlots.hiddenOnClient();
    }

    @Override
    public List<Component> slotHint() {
        Component title = Component.translatable("nerostorage.back_slot");
        if (this.locked()) {
            return List.of(title, Component.translatable("nerostorage.back_slot.hint.locked")
                    .withStyle(ChatFormatting.GRAY));
        }
        return List.of(title, Component.translatable("nerostorage.back_slot.hint.open").withStyle(ChatFormatting.GRAY));
    }
}
