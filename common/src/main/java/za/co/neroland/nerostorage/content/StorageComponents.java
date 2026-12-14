package za.co.neroland.nerostorage.content;

import org.jetbrains.annotations.Nullable;

import net.minecraft.world.item.ItemStack;

import za.co.neroland.nerostorage.item.PackItem;
import za.co.neroland.nerostorage.item.StorageBlockItem;
import za.co.neroland.nerostorage.registry.ModDataComponents;
import za.co.neroland.nerostorage.registry.ModTags;

/** Reading and writing the contents components on every line (item components from 1.20.5, item NBT before). */
public final class StorageComponents {

    private StorageComponents() {
    }

    @Nullable
    public static CrateContents crate(ItemStack stack) {
        //? if >=1.20.5 {
        return stack.get(ModDataComponents.CRATE_CONTENTS.get());
        //?} else {
        /*return ModDataComponents.CRATE_CONTENTS.read(stack);
        *///?}
    }

    public static void setCrate(ItemStack stack, CrateContents contents) {
        //? if >=1.20.5 {
        if (contents.isEmpty()) {
            stack.remove(ModDataComponents.CRATE_CONTENTS.get());
        } else {
            stack.set(ModDataComponents.CRATE_CONTENTS.get(), contents);
        }
        //?} else {
        /*if (contents.isEmpty()) {
            ModDataComponents.CRATE_CONTENTS.clear(stack);
        } else {
            ModDataComponents.CRATE_CONTENTS.write(stack, contents);
        }
        *///?}
    }

    @Nullable
    public static BinContents bin(ItemStack stack) {
        //? if >=1.20.5 {
        return stack.get(ModDataComponents.BIN_CONTENTS.get());
        //?} else {
        /*return ModDataComponents.BIN_CONTENTS.read(stack);
        *///?}
    }

    public static void setBin(ItemStack stack, BinContents contents) {
        //? if >=1.20.5 {
        if (contents.isEmpty()) {
            stack.remove(ModDataComponents.BIN_CONTENTS.get());
        } else {
            stack.set(ModDataComponents.BIN_CONTENTS.get(), contents);
        }
        //?} else {
        /*if (contents.isEmpty()) {
            ModDataComponents.BIN_CONTENTS.clear(stack);
        } else {
            ModDataComponents.BIN_CONTENTS.write(stack, contents);
        }
        *///?}
    }

    @Nullable
    public static CrateContents pack(ItemStack stack) {
        //? if >=1.20.5 {
        return stack.get(ModDataComponents.PACK_CONTENTS.get());
        //?} else {
        /*return ModDataComponents.PACK_CONTENTS.read(stack);
        *///?}
    }

    public static void setPack(ItemStack stack, CrateContents contents) {
        //? if >=1.20.5 {
        if (contents.isEmpty()) {
            stack.remove(ModDataComponents.PACK_CONTENTS.get());
        } else {
            stack.set(ModDataComponents.PACK_CONTENTS.get(), contents);
        }
        //?} else {
        /*if (contents.isEmpty()) {
            ModDataComponents.PACK_CONTENTS.clear(stack);
        } else {
            ModDataComponents.PACK_CONTENTS.write(stack, contents);
        }
        *///?}
    }

    /** A pack's modules and filters, or {@link PackModules#EMPTY}. */
    public static PackModules modules(ItemStack stack) {
        //? if >=1.20.5 {
        PackModules modules = stack.get(ModDataComponents.PACK_MODULES.get());
        //?} else {
        /*PackModules modules = ModDataComponents.PACK_MODULES.read(stack);
        *///?}
        return modules == null ? PackModules.EMPTY : modules;
    }

    public static void setModules(ItemStack stack, PackModules modules) {
        //? if >=1.20.5 {
        if (modules.isEmpty()) {
            stack.remove(ModDataComponents.PACK_MODULES.get());
        } else {
            stack.set(ModDataComponents.PACK_MODULES.get(), modules);
        }
        //?} else {
        /*if (modules.isEmpty()) {
            ModDataComponents.PACK_MODULES.clear(stack);
        } else {
            ModDataComponents.PACK_MODULES.write(stack, modules);
        }
        *///?}
    }

    /** The lost-pack marker id on a dropped worn pack, or 0. */
    public static long lostMarker(ItemStack stack) {
        //? if >=1.20.5 {
        Long id = stack.get(ModDataComponents.LOST_MARKER.get());
        //?} else {
        /*Long id = ModDataComponents.LOST_MARKER.read(stack);
        *///?}
        return id == null ? 0L : id;
    }

    /** Sets (id above 0) or removes (0) the lost-pack marker id. */
    public static void setLostMarker(ItemStack stack, long id) {
        //? if >=1.20.5 {
        if (id <= 0) {
            stack.remove(ModDataComponents.LOST_MARKER.get());
        } else {
            stack.set(ModDataComponents.LOST_MARKER.get(), id);
        }
        //?} else {
        /*if (id <= 0) {
            ModDataComponents.LOST_MARKER.clear(stack);
        } else {
            ModDataComponents.LOST_MARKER.write(stack, id);
        }
        *///?}
    }

    /**
     * Whether a stack may not go into NeroStorage storage: any field pack, a NeroStorage crate or bin item that
     * carries contents, or anything in {@code nerostorage:no_nesting}. Storage never nests.
     */
    public static boolean refusedInStorage(ItemStack stack) {
        if (stack.isEmpty()) {
            return false;
        }
        if (stack.getItem() instanceof PackItem) {
            return true;
        }
        if (stack.getItem() instanceof StorageBlockItem) {
            CrateContents crate = crate(stack);
            BinContents bin = bin(stack);
            if ((crate != null && !crate.isEmpty()) || (bin != null && !bin.isEmpty())) {
                return true;
            }
        }
        return stack.getItem().builtInRegistryHolder().is(ModTags.NO_NESTING);
    }
}
