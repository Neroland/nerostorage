package za.co.neroland.nerostorage.pouch;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.stats.Stats;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

import za.co.neroland.nerostorage.content.StorageComponents;
import za.co.neroland.nerostorage.item.PouchItem;
import za.co.neroland.nerostorage.menu.StorageActions;
import za.co.neroland.nerostorage.menu.StorageMenu;
import za.co.neroland.nerostorage.pack.PackContainer;
import za.co.neroland.nerostorage.pack.PackModuleTicker;
import za.co.neroland.nerostorage.storage.PouchKind;
import za.co.neroland.nerostorage.storage.PouchRules;

/**
 * Pouch auto-collect, server side. Called from the pick-up routing after the worn pack's Void and Pickup Filters
 * ({@link PouchRules#ORDER}); looks at the pouches in the player's inventory, then those in the worn pack, at most
 * {@link PouchRules#MAX_POUCHES_PER_PICKUP} per pick-up, and fills each that collects and takes the item.
 */
public final class Pouches {

    private Pouches() {
    }

    /** True when the whole item went into pouches (the entity is gone); otherwise the rest goes the vanilla way. */
    public static boolean collect(ServerPlayer player, ItemEntity entity, ItemStack stack) {
        if (stack.isEmpty()) {
            return false;
        }
        int before = stack.getCount();
        int looked = 0;
        Inventory inventory = player.getInventory();
        for (int i = 0; i < inventory.getContainerSize() && !stack.isEmpty(); i++) {
            ItemStack pouch = inventory.getItem(i);
            if (!(pouch.getItem() instanceof PouchItem item)) {
                continue;
            }
            if (++looked > PouchRules.MAX_POUCHES_PER_PICKUP) {
                break;
            }
            fill(player, pouch, item.kind(), stack, () -> { });
        }
        if (!stack.isEmpty() && looked < PouchRules.MAX_POUCHES_PER_PICKUP) {
            PackContainer pack = PackModuleTicker.pack(player);
            if (pack != null) {
                for (int i = 0; i < pack.getContainerSize() && !stack.isEmpty(); i++) {
                    ItemStack pouch = pack.getItem(i);
                    if (!(pouch.getItem() instanceof PouchItem item)) {
                        continue;
                    }
                    if (++looked > PouchRules.MAX_POUCHES_PER_PICKUP) {
                        break;
                    }
                    fill(player, pouch, item.kind(), stack, pack::setChanged);
                }
            }
        }
        int moved = before - stack.getCount();
        if (moved <= 0) {
            return false;
        }
        player.take(entity, moved);
        player.awardStat(Stats.ITEM_PICKED_UP.get(stack.getItem()), moved);
        if (stack.isEmpty()) {
            player.onItemPickup(entity);
            entity.discard();
            return true;
        }
        entity.setItem(stack);
        return false;
    }

    private static void fill(ServerPlayer player, ItemStack pouch, PouchKind kind, ItemStack stack, Runnable saved) {
        if (!PouchRules.collects(kind, StorageComponents.pouchAuto(pouch)) || !PouchItem.accepts(kind, stack)) {
            return;
        }
        PouchContainer open = openView(player, pouch);
        PouchContainer view = open != null ? open : PouchContainer.detached(player, pouch, kind, saved);
        if (StorageActions.insertUnlocked(view, stack) > 0 && open != null) {
            player.containerMenu.broadcastChanges();
        }
    }

    /** The open pouch menu's own view of {@code pouch}, so a pouch being looked into is never written twice. */
    static PouchContainer openView(Player player, ItemStack pouch) {
        if (player.containerMenu instanceof StorageMenu menu && menu.storage() instanceof PouchContainer open
                && open.stack() == pouch) {
            return open;
        }
        return null;
    }
}
