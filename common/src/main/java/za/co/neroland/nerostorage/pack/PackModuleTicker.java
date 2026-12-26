package za.co.neroland.nerostorage.pack;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.stats.Stats;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.AABB;

import za.co.neroland.nerolandcore.oxygen.BreathableAir;

import za.co.neroland.nerostorage.compat.nerospace.NerospaceCompat;
import za.co.neroland.nerostorage.config.NeroStorageConfig;
import za.co.neroland.nerostorage.content.Stacks;
import za.co.neroland.nerostorage.content.StorageComponents;
import za.co.neroland.nerostorage.item.PackItem;
import za.co.neroland.nerostorage.menu.StorageActions;
import za.co.neroland.nerostorage.menu.StorageMenu;
import za.co.neroland.nerostorage.network.StorageNetwork;
import za.co.neroland.nerostorage.network.StoragePayloads;
import za.co.neroland.nerostorage.platform.Services;
import za.co.neroland.nerostorage.storage.FilterRules;
import za.co.neroland.nerostorage.storage.MagnetMath;
import za.co.neroland.nerostorage.storage.OxygenRules;
import za.co.neroland.nerostorage.storage.PackModuleKind;
import za.co.neroland.nerostorage.storage.RefillRules;
import za.co.neroland.nerostorage.storage.VoidRules;

/**
 * What a worn pack's modules do, server side. Modules work only while their pack is in the back slot. The per-tick
 * work ({@code ServerPlayerMixin}) is a reference compare when nothing is fitted; the magnet scans on a staggered
 * interval with a bounded box and an item cap; refill looks at one hotbar slot; the oxygen reservoir looks at the air
 * every two seconds; the compactor runs only after the pack
 * gained items or every ten seconds; the battery runs once a second. Item pick-ups ({@code ItemEntityMixin}) go through
 * the Void Filter, the Pickup Filter, pouches and the Uplink Module, then vanilla.
 */
public final class PackModuleTicker {

    /** Entity tag (and persistent-data key) other mods set to keep magnets away from an item. */
    public static final String PREVENT_REMOTE_MOVEMENT = "PreventRemoteMovement";
    private static final int COMPACT_EVERY = 200;
    private static final int COMPACT_MIN_GAP = 20;
    private static final int VOID_NOTICE_EVERY = 100;
    private static final int FULL_NOTICE_EVERY = 200;

    private PackModuleTicker() {
    }

    private static PackRuntime runtime(Player player) {
        return BackSlots.holder(player).nerostorage$runtime();
    }

    /** The worn pack's modules, or {@link PackModuleSet#NONE}. */
    public static PackModuleSet modules(Player player) {
        ItemStack worn = BackSlots.worn(player);
        if (worn.isEmpty() || !(worn.getItem() instanceof PackItem pack)) {
            return PackModuleSet.NONE;
        }
        return runtime(player).modules(worn, pack.tier());
    }

    /**
     * The worn pack's contents to work on: the open pack menu's own view when the player is looking into the worn
     * pack, else a kept view reloaded whenever the stack changed. Null when nothing is worn.
     */
    public static PackContainer pack(ServerPlayer player) {
        ItemStack worn = BackSlots.worn(player);
        if (worn.isEmpty() || !(worn.getItem() instanceof PackItem item)) {
            return null;
        }
        if (player.containerMenu instanceof StorageMenu menu && menu.storage() instanceof PackContainer open
                && open.stack() == worn) {
            return open;
        }
        PackRuntime runtime = runtime(player);
        PackContainer kept = runtime.pack;
        if (kept == null || kept.stack() != worn || kept.tier() != item.tier() || !kept.fresh()) {
            kept = PackContainer.open(player, PackSource.BACK, worn, item.tier());
            runtime.pack = kept;
        }
        return kept;
    }

    /** Once per server tick per player (after the player's own tick). */
    public static void tick(ServerPlayer player) {
        if (!player.isAlive() || player.isSpectator()) {
            return;
        }
        PackModuleSet set = modules(player);
        PackRuntime runtime = runtime(player);
        if (set == PackModuleSet.NONE) {
            if (runtime.pack != null || runtime.lastSelected >= 0) {
                runtime.clear();
            }
            return;
        }
        ServerLevel level = player.level();
        long now = level.getGameTime();
        if (set.magnetOn() && NeroStorageConfig.magnetEnabled()) {
            magnet(player, level, set, now);
        }
        if (set.has(PackModuleKind.REFILL)) {
            refill(player, runtime);
        } else {
            runtime.lastSelected = -1;
        }
        if (set.has(PackModuleKind.COMPACTOR)
                && ((runtime.compactDirty && now >= runtime.nextCompact) || now % COMPACT_EVERY == player.getId() % COMPACT_EVERY)) {
            runtime.compactDirty = false;
            runtime.nextCompact = now + COMPACT_MIN_GAP;
            PackContainer pack = pack(player);
            if (pack != null) {
                PackCompactor.compact(level, pack);
            }
        }
        if (set.has(PackModuleKind.BATTERY)) {
            PackBattery.tick(player, level, set, now);
        }
        if (set.has(PackModuleKind.OXYGEN_RESERVOIR) && OxygenRules.due(now, player.getId())) {
            oxygen(player, level, set);
        }
        if (runtime.voided > 0 && now >= runtime.nextVoidNotice) {
            notice(player, StoragePayloads.PackNotice.VOIDED, runtime.voided);
            runtime.voided = 0;
            runtime.nextVoidNotice = now + VOID_NOTICE_EVERY;
        }
    }

    /** Fills the reservoir where the air can be breathed, and tops up a sealed suit from it everywhere else. */
    private static void oxygen(ServerPlayer player, ServerLevel level, PackModuleSet set) {
        int capacity = NeroStorageConfig.oxygenReservoirCapacity();
        if (capacity <= 0 || !NerospaceCompat.active()) {
            return;
        }
        int held = set.source().air();
        int left;
        if (!player.isUnderWater()
                && BreathableAir.breathable(level, BlockPos.containing(player.getEyePosition()))) {
            left = OxygenRules.fill(held, capacity);
        } else if (held > 0 && NerospaceCompat.isSealed(player)) {
            int wanted = OxygenRules.topUp(held, NerospaceCompat.oxygen(player), NerospaceCompat.oxygenCapacity(player));
            left = wanted <= 0 ? held : held - NerospaceCompat.addOxygen(player, wanted);
        } else {
            return;
        }
        if (left != held) {
            // The battery may have written its charge earlier in this tick: change the pack's value of now, not the set's.
            ItemStack worn = BackSlots.worn(player);
            StorageComponents.setModules(worn, StorageComponents.modules(worn).withAir(left));
        }
    }

    private static void magnet(ServerPlayer player, ServerLevel level, PackModuleSet set, long now) {
        int speed = set.count(PackModuleKind.SPEED);
        int interval = MagnetMath.interval(NeroStorageConfig.magnetScanInterval(), speed);
        if (!MagnetMath.due(now, interval, player.getId())) {
            return;
        }
        int radius = MagnetMath.radius(set.count(PackModuleKind.RANGE), NeroStorageConfig.magnetMaxRadius());
        AABB box = player.getBoundingBox().inflate(radius);
        List<ItemEntity> found = level.getEntitiesOfClass(ItemEntity.class, box, item -> mayPull(item, player));
        if (found.isEmpty()) {
            return;
        }
        int budget = MagnetMath.itemsPerScan(speed);
        List<ItemEntity> nearest = new ArrayList<>(found);
        nearest.sort(Comparator.comparingDouble(item -> item.distanceToSqr(player)));
        int moved = 0;
        for (ItemEntity item : nearest) {
            if (moved >= budget) {
                break;
            }
            if (!MagnetMath.inReach(item.distanceToSqr(player), radius)) {
                break;
            }
            item.setPos(player.getX(), player.getY(), player.getZ());
            moved++;
        }
    }

    /** Whether the magnet may move an item: alive, no pick-up delay, meant for anyone or this player, not held back. */
    static boolean mayPull(ItemEntity item, ServerPlayer player) {
        if (!item.isAlive() || item.hasPickUpDelay() || item.getItem().isEmpty()) {
            return false;
        }
        if (item instanceof PickupTarget target && !target.nerostorage$meantFor(player.getUUID())) {
            return false;
        }
        Entity owner = item.getOwner();
        if (owner instanceof Player other && other != player) {
            // Thrown or dropped by someone else: theirs to pick up first.
            return false;
        }
        //? if >=26.1 {
        if (item.entityTags().contains(PREVENT_REMOTE_MOVEMENT)) {
        //?} else {
        /*if (item.getTags().contains(PREVENT_REMOTE_MOVEMENT)) {
        *///?}
            return false;
        }
        return !Services.PLATFORM.preventsRemoteMovement(item);
    }

    private static void refill(ServerPlayer player, PackRuntime runtime) {
        Inventory inventory = player.getInventory();
        //? if >=1.21.5 {
        int selected = inventory.getSelectedSlot();
        //?} else {
        /*int selected = inventory.selected;
        *///?}
        ItemStack held = inventory.getItem(selected);
        boolean menuOpen = player.containerMenu != player.inventoryMenu;
        boolean carrying = !player.containerMenu.getCarried().isEmpty();
        if (!runtime.lastTemplate.isEmpty() && RefillRules.ranOut(runtime.lastCount, held.isEmpty(),
                runtime.lastSelected == selected, menuOpen, carrying)) {
            refillFrom(player, inventory, selected, runtime.lastTemplate);
            held = inventory.getItem(selected);
        }
        if (held != runtime.lastHeld || held.getCount() != runtime.lastCount) {
            runtime.lastTemplate = held.isEmpty() ? ItemStack.EMPTY : held.copyWithCount(1);
        }
        runtime.lastHeld = held;
        runtime.lastCount = held.getCount();
        runtime.lastSelected = selected;
    }

    private static void refillFrom(ServerPlayer player, Inventory inventory, int selected, ItemStack template) {
        PackContainer pack = pack(player);
        if (pack == null) {
            return;
        }
        List<RefillRules.Candidate> candidates = new ArrayList<>(pack.getContainerSize());
        for (int slot = 0; slot < pack.getContainerSize(); slot++) {
            ItemStack stack = pack.getItem(slot);
            if (stack.isEmpty()) {
                candidates.add(null);
                continue;
            }
            boolean sameItem = stack.getItem() == template.getItem();
            candidates.add(new RefillRules.Candidate(sameItem && Stacks.same(stack, template), sameItem,
                    stack.isDamageableItem(), stack.getCount(), pack.locks().isLocked(slot)));
        }
        int from = RefillRules.choose(candidates);
        if (from < 0) {
            return;
        }
        ItemStack source = pack.getItem(from);
        ItemStack moved = pack.removeItem(from, Math.min(source.getCount(), source.getMaxStackSize()));
        inventory.setItem(selected, moved);
    }

    /**
     * An item entity touches a player wearing a pack ({@code ItemEntity.playerTouch}, before vanilla). Returns true
     * when the item was dealt with (voided or wholly packed) and vanilla must not run.
     */
    public static boolean onPickup(ItemEntity entity, ServerPlayer player) {
        if (entity.hasPickUpDelay() || !player.isAlive() || player.isSpectator()) {
            return false;
        }
        if (entity instanceof PickupTarget target && !target.nerostorage$meantFor(player.getUUID())) {
            return false;
        }
        ItemStack stack = entity.getItem();
        if (stack.isEmpty()) {
            return false;
        }
        PackModuleSet set = modules(player);
        boolean voids = set.has(PackModuleKind.VOID_FILTER);
        boolean pickup = set.has(PackModuleKind.PICKUP_FILTER);
        boolean storage = StorageComponents.refusedInStorage(stack);
        // PouchRules.ORDER: the Void Filter, then the Pickup Filter, then pouches, then the Uplink Module, then vanilla.
        if (voids || pickup) {
            FilterRules.Key key = Stacks.filterKey(stack);
            PackRuntime runtime = runtime(player);
            if (voids && VoidRules.mayVoid(true, set.voidMatch(), set.voidKeys(), key, storage,
                    Stacks.personal(stack))) {
                runtime.voided += stack.getCount();
                entity.discard();
                return true;
            }
            if (pickup && !storage && FilterRules.routesToPack(set.source().pickupDeny(), set.pickupMatch(),
                    set.pickupKeys(), key)) {
                PackContainer pack = pack(player);
                if (pack != null) {
                    int before = stack.getCount();
                    int moved = StorageActions.insertUnlocked(pack, stack);
                    if (moved > 0) {
                        player.take(entity, moved);
                        player.awardStat(Stats.ITEM_PICKED_UP.get(stack.getItem()), moved);
                        runtime.compactDirty = true;
                    }
                    if (moved < before) {
                        long now = player.level().getGameTime();
                        if (now >= runtime.nextFullNotice) {
                            runtime.nextFullNotice = now + FULL_NOTICE_EVERY;
                            notice(player, StoragePayloads.PackNotice.PACK_FULL, 0);
                        }
                    }
                    if (stack.isEmpty()) {
                        player.onItemPickup(entity);
                        entity.discard();
                        return true;
                    }
                    entity.setItem(stack);
                }
            }
        }
        // Pouches in the inventory or the worn pack, then the Uplink Module; the rest goes the vanilla way.
        if (storage) {
            return false;
        }
        return za.co.neroland.nerostorage.pouch.Pouches.collect(player, entity, stack)
                || (set.has(PackModuleKind.UPLINK) && PackUplink.onPickup(player, entity, stack, set, runtime(player)));
    }

    /** Toggles the worn pack's magnet (Toggle Magnet key or inventory button); false when there is no magnet. */
    public static boolean toggleMagnet(ServerPlayer player) {
        ItemStack worn = BackSlots.worn(player);
        PackModuleSet set = modules(player);
        if (!set.has(PackModuleKind.MAGNET)) {
            za.co.neroland.nerostorage.block.StorageBlock.actionBar(player,
                    net.minecraft.network.chat.Component.translatable("message.nerostorage.magnet.none"));
            return false;
        }
        boolean on = !set.source().magnet();
        StorageComponents.setModules(worn, set.source().withMagnet(on));
        notice(player, on ? StoragePayloads.PackNotice.MAGNET_ON : StoragePayloads.PackNotice.MAGNET_OFF, 0);
        return true;
    }

    /** A HUD notice through Core's notification stack, or the action bar when the client has no NeroStorage channel. */
    public static void notice(ServerPlayer player, int kind, int count) {
        if (StorageNetwork.send(player, new StoragePayloads.PackNotice(kind, count))) {
            return;
        }
        za.co.neroland.nerostorage.block.StorageBlock.actionBar(player, PackNotices.body(kind, count));
    }

    /** Forgets the session state (erasure). */
    public static void forget(Player player) {
        runtime(player).clearAll();
    }
}
