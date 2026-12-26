package za.co.neroland.nerostorage.pack;

import org.jetbrains.annotations.Nullable;

import net.minecraft.core.BlockPos;
import net.minecraft.core.GlobalPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.stats.Stats;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

import za.co.neroland.nerolandcore.protection.ClaimChecks;

import za.co.neroland.nerostorage.block.StorageBlock;
import za.co.neroland.nerostorage.compat.nerologistics.NeroLogisticsCompat;
import za.co.neroland.nerostorage.config.NeroStorageConfig;
import za.co.neroland.nerostorage.content.CrateContents;
import za.co.neroland.nerostorage.content.Stacks;
import za.co.neroland.nerostorage.content.StorageComponents;
import za.co.neroland.nerostorage.network.StoragePayloads;
import za.co.neroland.nerostorage.storage.PackModuleKind;
import za.co.neroland.nerostorage.storage.UplinkRules;
import za.co.neroland.nerostorage.storage.UplinkRules.State;

/**
 * What a fitted Uplink Module does, server side: picked-up items go to the linked NeroLogistics network, and anything
 * it cannot take goes into the inventory as usual. The player's access to the linked block (vanilla's rules and Core's
 * claim checks) is asked when linking and again on every deposit. Never loads a chunk; keeps nothing about a player.
 */
public final class PackUplink {

    private PackUplink() {
    }

    private static boolean mayUse(ServerPlayer player, ServerLevel level, BlockPos pos) {
        return player.mayInteract(level, pos) && ClaimChecks.mayInteract(player, level, pos);
    }

    /** Links a module in hand to the network at {@code pos}, or says why not. */
    public static void link(ServerPlayer player, ServerLevel level, BlockPos pos, ItemStack module) {
        String result;
        if (!NeroLogisticsCompat.active()) {
            result = "no_mod";
        } else if (!NeroStorageConfig.uplinkEnabled()) {
            result = "disabled";
        } else if (!mayUse(player, level, pos)) {
            result = "no_access";
        } else if (!NeroLogisticsCompat.hasNetwork(level, pos)) {
            result = "no_network";
        } else {
            StorageComponents.setUplinkTarget(module, GlobalPos.of(level.dimension(), pos.immutable()));
            result = "linked";
        }
        StorageBlock.actionBar(player, Component.translatable("message.nerostorage.uplink." + result));
    }

    /** What a link does for {@code player} right now. */
    public static State state(ServerPlayer player, @Nullable GlobalPos target, int rangeModules) {
        ServerLevel level = (ServerLevel) player.level();
        boolean same = target != null && target.dimension().equals(level.dimension());
        boolean near = same && UplinkRules.inRange(target.pos().distToCenterSqr(player.position()),
                UplinkRules.range(NeroStorageConfig.uplinkRange(), rangeModules));
        State state = UplinkRules.reach(NeroLogisticsCompat.active(), NeroStorageConfig.uplinkEnabled(),
                target != null, same, near);
        if (state != State.READY) {
            return state;
        }
        BlockPos pos = target.pos();
        if (!level.isLoaded(pos)) {
            return State.UNLOADED;
        }
        if (!mayUse(player, level, pos)) {
            return State.NO_ACCESS;
        }
        return NeroLogisticsCompat.hasNetwork(level, pos) ? State.READY : State.NO_NETWORK;
    }

    private static boolean maySend(ItemStack stack) {
        return UplinkRules.maySend(StorageComponents.refusedInStorage(stack),
                StorageComponents.lostMarker(stack) != 0, Stacks.personal(stack));
    }

    /**
     * Sends a picked-up item to the network. Returns true when all of it went; otherwise the rest stays on the entity
     * and is picked up as usual.
     */
    static boolean onPickup(ServerPlayer player, ItemEntity entity, ItemStack stack, PackModuleSet set,
            PackRuntime runtime) {
        CrateContents.Entry entry = set.entry(PackModuleKind.UPLINK);
        if (entry == null || !set.source().uplink() || !maySend(stack)) {
            return false;
        }
        Item item = stack.getItem();
        long now = player.level().getGameTime();
        if (runtime.uplinkRefused(item, now)) {
            return false;
        }
        GlobalPos target = StorageComponents.uplinkTarget(entry.stack());
        State state = state(player, target, set.count(PackModuleKind.RANGE));
        if (state != State.READY) {
            runtime.refuseUplink(item, now);
            tell(player, runtime, UplinkRules.problem(state), now);
            return false;
        }
        int moved = NeroLogisticsCompat.insert((ServerLevel) player.level(), target.pos(), stack);
        if (moved > 0) {
            runtime.uplinkNotices.sent();
            stack.shrink(moved);
            player.take(entity, moved);
            player.awardStat(Stats.ITEM_PICKED_UP.get(item), moved);
        }
        if (stack.isEmpty()) {
            player.onItemPickup(entity);
            entity.discard();
            return true;
        }
        runtime.refuseUplink(item, now);
        tell(player, runtime, UplinkRules.Problem.FULL, now);
        if (moved > 0) {
            entity.setItem(stack);
        }
        return false;
    }

    private static void tell(ServerPlayer player, PackRuntime runtime, @Nullable UplinkRules.Problem problem,
            long now) {
        if (problem != null && runtime.uplinkNotices.tell(problem, now)) {
            PackModuleTicker.notice(player, kind(problem), 0);
        }
    }

    private static int kind(UplinkRules.Problem problem) {
        return switch (problem) {
            case OUT_OF_RANGE -> StoragePayloads.PackNotice.UPLINK_RANGE;
            case FULL -> StoragePayloads.PackNotice.UPLINK_FULL;
            case LOST -> StoragePayloads.PackNotice.UPLINK_LOST;
        };
    }

    /**
     * The "send contents" button: sends what is in the worn pack's unlocked slots, as far as the network takes it.
     * Named and enchanted items, packs and pouches stay.
     */
    public static void sendContents(ServerPlayer player) {
        PackModuleSet set = PackModuleTicker.modules(player);
        CrateContents.Entry entry = set.entry(PackModuleKind.UPLINK);
        PackContainer pack = PackModuleTicker.pack(player);
        PackRuntime runtime = BackSlots.holder(player).nerostorage$runtime();
        long now = player.level().getGameTime();
        if (entry == null || pack == null || !runtime.maySendContents(now)) {
            return;
        }
        GlobalPos target = StorageComponents.uplinkTarget(entry.stack());
        State state = state(player, target, set.count(PackModuleKind.RANGE));
        if (state != State.READY) {
            StorageBlock.actionBar(player, Component.translatable("screen.nerostorage.uplink.state." + state.key()));
            return;
        }
        int sent = 0;
        boolean left = false;
        for (int slot = 0; slot < pack.getContainerSize(); slot++) {
            ItemStack stack = pack.getItem(slot);
            if (!UplinkRules.maySendSlot(stack.isEmpty(), pack.locks().isLocked(slot), maySend(stack))) {
                continue;
            }
            int moved = NeroLogisticsCompat.insert((ServerLevel) player.level(), target.pos(), stack);
            left |= moved < stack.getCount();
            if (moved > 0) {
                pack.removeItem(slot, moved);
                sent += moved;
            }
        }
        StorageBlock.actionBar(player, Component.translatable(left ? "message.nerostorage.uplink.sent_some"
                : "message.nerostorage.uplink.sent", sent));
    }
}
