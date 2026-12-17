package za.co.neroland.nerostorage.content;

import org.jetbrains.annotations.Nullable;

//? if >=1.20.5 {
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.component.DyedItemColor;
//?}
import net.minecraft.world.item.ItemStack;

import za.co.neroland.nerostorage.item.PackItem;
import za.co.neroland.nerostorage.storage.PackDye;

/**
 * A pack's colour from the Pack Station: vanilla's dyed-colour data on the item (the {@code minecraft:dyed_color}
 * component from 1.20.5, {@code display.color} before), read by the item model's dye tint and the worn render layer.
 */
public final class PackColour {

    private PackColour() {
    }

    /** The dye colour ({@code 0xRRGGBB}), or null when undyed. */
    @Nullable
    public static Integer get(ItemStack stack) {
        //? if >=1.20.5 {
        DyedItemColor dyed = stack.get(DataComponents.DYED_COLOR);
        return dyed == null ? null : dyed.rgb() & 0xFFFFFF;
        //?} else {
        /*net.minecraft.nbt.CompoundTag display = stack.getTagElement("display");
        return display != null && display.contains("color", 99) ? display.getInt("color") & 0xFFFFFF : null;
        *///?}
    }

    /** Sets the colour, or removes it when {@code rgb} is null. */
    public static void set(ItemStack stack, @Nullable Integer rgb) {
        //? if >=1.21.5 {
        if (rgb == null) {
            stack.remove(DataComponents.DYED_COLOR);
        } else {
            stack.set(DataComponents.DYED_COLOR, new DyedItemColor(rgb & 0xFFFFFF));
        }
        //?} else if >=1.20.5 {
        /*if (rgb == null) {
            stack.remove(DataComponents.DYED_COLOR);
        } else {
            stack.set(DataComponents.DYED_COLOR, new DyedItemColor(rgb & 0xFFFFFF, true));
        }
        *///?} else {
        /*if (rgb == null) {
            net.minecraft.nbt.CompoundTag display = stack.getTagElement("display");
            if (display != null) {
                display.remove("color");
            }
        } else {
            stack.getOrCreateTagElement("display").putInt("color", rgb & 0xFFFFFF);
        }
        *///?}
    }

    /** The colour a pack stack shows (its dye, else its tier's colour), {@code 0xRRGGBB}; white for a non-pack. */
    public static int shown(ItemStack stack) {
        if (stack.getItem() instanceof PackItem pack) {
            return PackDye.shown(get(stack), pack.tier());
        }
        return 0xFFFFFF;
    }
}
