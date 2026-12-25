package za.co.neroland.nerostorage.compat.neropower;

import java.util.function.Consumer;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;

import za.co.neroland.nerostorage.content.BinContents;
import za.co.neroland.nerostorage.content.CrateContents;
import za.co.neroland.nerostorage.content.StorageComponents;
import za.co.neroland.nerostorage.item.PackItem;
import za.co.neroland.nerostorage.item.PouchItem;
import za.co.neroland.nerostorage.item.StorageBlockItem;
import za.co.neroland.nerostorage.pack.BackSlots;
import za.co.neroland.nerostorage.pack.PackModuleSet;
import za.co.neroland.nerostorage.storage.PackModuleKind;

/** What NeroStorage's portable storage hands to a radiation pass. Reads only; keeps nothing. */
final class CarriedContents {

    private CarriedContents() {
    }

    /** Hands on what a pack, pouch, crate or bin item holds; a pack with a Shielded Lining hands on nothing. */
    static void inside(ItemStack stack, Consumer<ItemStack> out) {
        if (stack.getItem() instanceof PackItem pack) {
            CrateContents contents = StorageComponents.pack(stack);
            if (contents != null && !contents.items().isEmpty() && !lined(stack, pack)) {
                each(contents, out);
            }
        } else if (stack.getItem() instanceof PouchItem) {
            each(StorageComponents.pouch(stack), out);
        } else if (stack.getItem() instanceof StorageBlockItem) {
            each(StorageComponents.crate(stack), out);
            BinContents bin = StorageComponents.bin(stack);
            if (bin != null && bin.count() > 0) {
                bin.template().ifPresent(item -> out.accept(item.copyWithCount(bin.count())));
            }
        }
    }

    /** Hands on the pack in the back slot, which is no part of the vanilla inventory. */
    static void worn(ServerPlayer player, Consumer<ItemStack> out) {
        ItemStack worn = BackSlots.worn(player);
        if (!worn.isEmpty()) {
            out.accept(worn);
        }
    }

    private static boolean lined(ItemStack stack, PackItem pack) {
        return PackModuleSet.of(StorageComponents.modules(stack), pack.tier()).has(PackModuleKind.SHIELDED_LINING);
    }

    private static void each(CrateContents contents, Consumer<ItemStack> out) {
        if (contents != null) {
            for (CrateContents.Entry entry : contents.items()) {
                out.accept(entry.stack());
            }
        }
    }
}
