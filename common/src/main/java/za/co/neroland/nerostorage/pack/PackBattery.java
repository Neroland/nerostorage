package za.co.neroland.nerostorage.pack;

import org.jetbrains.annotations.Nullable;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Container;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;

import za.co.neroland.nerolandcore.energy.ItemEnergyLookup;
import za.co.neroland.nerolandcore.energy.NeroEnergyStorage;

import za.co.neroland.nerostorage.compat.nerotech.NeroTechCompat;
import za.co.neroland.nerostorage.config.NeroStorageConfig;
import za.co.neroland.nerostorage.content.CrateContents;
import za.co.neroland.nerostorage.content.StorageComponents;
import za.co.neroland.nerostorage.item.BatteryModuleItem;
import za.co.neroland.nerostorage.menu.PackStorageMenu;
import za.co.neroland.nerostorage.registry.ModTags;
import za.co.neroland.nerostorage.station.DockedPack;
import za.co.neroland.nerostorage.storage.BatteryRules;
import za.co.neroland.nerostorage.storage.PackModuleKind;

/**
 * What a fitted Battery Module does, server side, once a second: it takes in energy from carried power cells (the item
 * tag {@code nerostorage:battery_sources}) and from NeroTech wireless chargers in reach, then tops up the other energy
 * items the player carries and wears. A docked pack's battery only takes energy in. The whole pass works on one number
 * and writes the module once at the end, in the same tick, so no energy waits in memory. Sources are never charged and
 * batteries never charge each other, so energy never goes round in a circle.
 */
public final class PackBattery {

    private PackBattery() {
    }

    /** One tick of a worn pack's battery. */
    static void tick(ServerPlayer player, ServerLevel level, PackModuleSet set, long now) {
        if (!BatteryRules.due(now, player.getId())) {
            return;
        }
        CrateContents.Entry entry = set.entry(PackModuleKind.BATTERY);
        ItemStack worn = BackSlots.worn(player);
        if (entry == null || worn.isEmpty()) {
            return;
        }
        long budget = BatteryRules.budget(NeroStorageConfig.batteryTransferPerTick());
        long before = StorageComponents.batteryCharge(entry.stack());
        Inventory inventory = player.getInventory();
        PackContainer pack = PackModuleTicker.pack(player);
        long charge = before + takeIn(level, player.blockPosition(), before, budget, inventory, pack);
        //? if >=26.3 {
        boolean swinging = player.isSwinging();
        //?} else {
        /*boolean swinging = player.swinging;
        *///?}
        ItemStack busy = swinging || player.isUsingItem() ? player.getMainHandItem() : ItemStack.EMPTY;
        long give = Math.min(budget, charge);
        long given = topUp(inventory, give, busy);
        if (pack != null && given < give) {
            given += topUp(pack, give - given, ItemStack.EMPTY);
        }
        charge -= given;
        if (charge != before) {
            store(player, worn, set, entry.slot(), charge);
        }
    }

    /** One tick of a docked pack's battery: power cells inside the pack, and wireless chargers near the station. */
    public static void tickDocked(ServerLevel level, BlockPos pos, DockedPack dock) {
        PackModuleContainer modules = dock.modules();
        int slot = modules == null ? -1 : modules.find(PackModuleKind.BATTERY);
        if (slot < 0) {
            return;
        }
        ItemStack battery = modules.getItem(slot);
        long before = StorageComponents.batteryCharge(battery);
        long gained = takeIn(level, pos, before, BatteryRules.budget(NeroStorageConfig.batteryTransferPerTick()), null,
                dock.view());
        if (gained > 0) {
            StorageComponents.setBatteryCharge(battery, before + gained);
            modules.setChanged();
        }
    }

    private static long takeIn(ServerLevel level, BlockPos near, long stored, long budget,
            @Nullable Container inventory, @Nullable Container pack) {
        long room = Math.min(budget, BatteryRules.room(stored, NeroStorageConfig.batteryCapacity()));
        long gained = 0;
        if (inventory != null && room > 0) {
            gained += drain(inventory, room);
        }
        if (pack != null && room > gained) {
            gained += drain(pack, room - gained);
        }
        if (room > gained) {
            gained += NeroTechCompat.charge(level, near, room - gained);
        }
        return gained;
    }

    private static long drain(Container from, long max) {
        long moved = 0;
        for (int i = 0; i < from.getContainerSize() && moved < max; i++) {
            ItemStack stack = from.getItem(i);
            if (stack.getCount() != 1 || !stack.is(ModTags.BATTERY_SOURCES)
                    || stack.getItem() instanceof BatteryModuleItem) {
                continue;
            }
            NeroEnergyStorage source = ItemEnergyLookup.find(stack);
            if (source != null && source.getAmount() > 0) {
                moved += BatteryRules.drain(source, max - moved);
            }
        }
        if (moved > 0) {
            from.setChanged();
        }
        return moved;
    }

    private static long topUp(Container items, long max, ItemStack busy) {
        long moved = 0;
        for (int i = 0; i < items.getContainerSize() && moved < max; i++) {
            ItemStack stack = items.getItem(i);
            if (stack.getCount() != 1 || stack.getItem() instanceof BatteryModuleItem) {
                continue;
            }
            NeroEnergyStorage target = ItemEnergyLookup.find(stack);
            if (target != null && BatteryRules.mayTopUp(target.getAmount(), target.getCapacity(), stack == busy)
                    && !stack.is(ModTags.BATTERY_SOURCES)) {
                moved += BatteryRules.fill(target, max - moved);
            }
        }
        if (moved > 0) {
            items.setChanged();
        }
        return moved;
    }

    /**
     * Writes the charge to the one owner of the module: the open pack screen's own module items when the player is
     * looking into the worn pack, else the pack's component.
     */
    private static void store(ServerPlayer player, ItemStack worn, PackModuleSet set, int slot, long charge) {
        if (player.containerMenu instanceof PackStorageMenu menu) {
            PackModuleContainer open = menu.moduleView();
            if (open != null && open.stack() == worn) {
                StorageComponents.setBatteryCharge(open.getItem(slot), charge);
                open.setChanged();
                return;
            }
        }
        StorageComponents.setModules(worn, set.source().withCharge(slot, charge));
    }
}
