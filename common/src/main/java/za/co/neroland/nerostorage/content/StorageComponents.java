package za.co.neroland.nerostorage.content;

import org.jetbrains.annotations.Nullable;

import net.minecraft.core.GlobalPos;
import net.minecraft.world.item.ItemStack;

import za.co.neroland.nerostorage.item.DollyItem;
import za.co.neroland.nerostorage.item.PackItem;
import za.co.neroland.nerostorage.item.PouchItem;
import za.co.neroland.nerostorage.item.StorageBlockItem;
import za.co.neroland.nerostorage.registry.ModDataComponents;
import za.co.neroland.nerostorage.storage.BatteryRules;
import za.co.neroland.nerostorage.registry.ModTags;
import za.co.neroland.nerostorage.storage.PouchRules;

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

    /** A pouch's contents, or null. */
    @Nullable
    public static CrateContents pouch(ItemStack stack) {
        //? if >=1.20.5 {
        return stack.get(ModDataComponents.POUCH_CONTENTS.get());
        //?} else {
        /*return ModDataComponents.POUCH_CONTENTS.read(stack);
        *///?}
    }

    /** Writes the value, or removes it when there is nothing to keep. */
    public static void setPouch(ItemStack stack, @Nullable CrateContents value) {
        //? if >=1.20.5 {
        if (value == null || value.isEmpty()) {
            stack.remove(ModDataComponents.POUCH_CONTENTS.get());
        } else {
            stack.set(ModDataComponents.POUCH_CONTENTS.get(), value);
        }
        //?} else {
        /*if (value == null || value.isEmpty()) {
            ModDataComponents.POUCH_CONTENTS.clear(stack);
        } else {
            ModDataComponents.POUCH_CONTENTS.write(stack, value);
        }
        *///?}
    }

    /** The Nero energy in a Battery Module; 0 when none. */
    public static long batteryCharge(ItemStack stack) {
        //? if >=1.20.5 {
        return BatteryRules.stored(stack.get(ModDataComponents.BATTERY_CHARGE.get()));
        //?} else {
        /*return BatteryRules.stored(ModDataComponents.BATTERY_CHARGE.read(stack));
        *///?}
    }

    /** Writes the charge, or removes it when the battery is empty. */
    public static void setBatteryCharge(ItemStack stack, long charge) {
        //? if >=1.20.5 {
        if (charge <= 0) {
            stack.remove(ModDataComponents.BATTERY_CHARGE.get());
        } else {
            stack.set(ModDataComponents.BATTERY_CHARGE.get(), charge);
        }
        //?} else {
        /*if (charge <= 0) {
            ModDataComponents.BATTERY_CHARGE.clear(stack);
        } else {
            ModDataComponents.BATTERY_CHARGE.write(stack, charge);
        }
        *///?}
    }

    /** The block an Uplink Module is linked to, or null. */
    @Nullable
    public static GlobalPos uplinkTarget(ItemStack stack) {
        //? if >=1.20.5 {
        return stack.get(ModDataComponents.UPLINK_TARGET.get());
        //?} else {
        /*return ModDataComponents.UPLINK_TARGET.read(stack);
        *///?}
    }

    public static void setUplinkTarget(ItemStack stack, GlobalPos target) {
        //? if >=1.20.5 {
        stack.set(ModDataComponents.UPLINK_TARGET.get(), target);
        //?} else {
        /*ModDataComponents.UPLINK_TARGET.write(stack, target);
        *///?}
    }

    /** What a Crate Dolly carries, or null when it is empty. */
    @Nullable
    public static DollyLoad dollyLoad(ItemStack stack) {
        //? if >=1.20.5 {
        return stack.get(ModDataComponents.DOLLY_LOAD.get());
        //?} else {
        /*return ModDataComponents.DOLLY_LOAD.read(stack);
        *///?}
    }

    /** Writes the value, or removes it when there is nothing to keep. */
    public static void setDollyLoad(ItemStack stack, @Nullable DollyLoad value) {
        //? if >=1.20.5 {
        if (value == null) {
            stack.remove(ModDataComponents.DOLLY_LOAD.get());
        } else {
            stack.set(ModDataComponents.DOLLY_LOAD.get(), value);
        }
        //?} else {
        /*if (value == null) {
            ModDataComponents.DOLLY_LOAD.clear(stack);
        } else {
            ModDataComponents.DOLLY_LOAD.write(stack, value);
        }
        *///?}
    }

    /** A Drop Box's or Supply Cache's kept settings, or null. */
    @Nullable
    public static SharedSetup sharedSetup(ItemStack stack) {
        //? if >=1.20.5 {
        return stack.get(ModDataComponents.SHARED_SETUP.get());
        //?} else {
        /*return ModDataComponents.SHARED_SETUP.read(stack);
        *///?}
    }

    /** Writes the value, or removes it when there is nothing to keep. */
    public static void setSharedSetup(ItemStack stack, @Nullable SharedSetup value) {
        //? if >=1.20.5 {
        if (value == null) {
            stack.remove(ModDataComponents.SHARED_SETUP.get());
        } else {
            stack.set(ModDataComponents.SHARED_SETUP.get(), value);
        }
        //?} else {
        /*if (value == null) {
            ModDataComponents.SHARED_SETUP.clear(stack);
        } else {
            ModDataComponents.SHARED_SETUP.write(stack, value);
        }
        *///?}
    }

    /** Whether a pouch's auto-collect (a Tool Roll's auto-swap) is on; on unless switched off. */
    public static boolean pouchAuto(ItemStack stack) {
        //? if >=1.20.5 {
        Boolean value = stack.get(ModDataComponents.POUCH_AUTO.get());
        //?} else {
        /*Boolean value = ModDataComponents.POUCH_AUTO.read(stack);
        *///?}
        return value == null || value;
    }

    public static void setPouchAuto(ItemStack stack, boolean on) {
        //? if >=1.20.5 {
        if (on) {
            stack.remove(ModDataComponents.POUCH_AUTO.get());
        } else {
            stack.set(ModDataComponents.POUCH_AUTO.get(), Boolean.FALSE);
        }
        //?} else {
        /*if (on) {
            ModDataComponents.POUCH_AUTO.clear(stack);
        } else {
            ModDataComponents.POUCH_AUTO.write(stack, Boolean.FALSE);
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
        if (stack.getItem() instanceof PackItem || stack.getItem() instanceof PouchItem) {
            return true;
        }
        if (stack.getItem() instanceof DollyItem && dollyLoad(stack) != null) {
            return true;
        }
        if (stack.getItem() instanceof StorageBlockItem) {
            CrateContents crate = crate(stack);
            BinContents bin = bin(stack);
            if ((crate != null && !crate.isEmpty()) || sharedSetup(stack) != null || (bin != null && !bin.isEmpty())) {
                return true;
            }
        }
        return stack.getItem().builtInRegistryHolder().is(ModTags.NO_NESTING);
    }

    /** Whether a stack may not go into a field pack: like {@link #refusedInStorage}, except that a pouch may. */
    public static boolean refusedInPack(ItemStack stack) {
        return !PouchRules.mayGoInPack(stack.getItem() instanceof PouchItem, refusedInStorage(stack));
    }
}
