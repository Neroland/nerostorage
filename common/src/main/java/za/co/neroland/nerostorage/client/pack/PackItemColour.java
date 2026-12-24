package za.co.neroland.nerostorage.client.pack;

import net.minecraft.world.item.ItemStack;

import za.co.neroland.nerostorage.content.PackColour;
import za.co.neroland.nerostorage.item.PackItem;

/**
 * A pack item's tint below Minecraft 1.21.4, where each loader registers an item colour handler: layer 0 (the body)
 * takes the pack's dye colour, or the tier's own colour when it is not dyed; every other layer is untinted. From
 * 1.21.4 the item definitions carry the same rule as a {@code minecraft:dye} tint. Client only.
 */
public final class PackItemColour {

    private PackItemColour() {
    }

    /** The colour ({@code 0xAARRGGBB}) of tint layer {@code tintIndex}, or -1 (white) when it is not tinted. */
    public static int of(ItemStack stack, int tintIndex) {
        if (tintIndex != 0 || !(stack.getItem() instanceof PackItem pack)) {
            return -1;
        }
        Integer dyed = PackColour.get(stack);
        return 0xFF000000 | (dyed != null ? dyed : pack.tier().colour());
    }
}
