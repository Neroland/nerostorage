package za.co.neroland.nerostorage.pouch;

import java.util.ArrayList;
import java.util.List;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;

import za.co.neroland.nerostorage.config.NeroStorageConfig;
import za.co.neroland.nerostorage.content.StorageComponents;
import za.co.neroland.nerostorage.item.PouchItem;
import za.co.neroland.nerostorage.pack.BackSlots;
import za.co.neroland.nerostorage.pack.PackContainer;
import za.co.neroland.nerostorage.pack.PackModuleTicker;
import za.co.neroland.nerostorage.pack.PackRuntime;
import za.co.neroland.nerostorage.progression.StorageMilestones;
import za.co.neroland.nerostorage.storage.ToolSwapRules;

/**
 * The Tool Roll's auto-swap, server side: when the player starts breaking a block, a correct and faster tool from a
 * Tool Roll in the inventory or the worn pack goes into the main hand, and the item it replaces goes back into the
 * roll when the roll takes it (else into the inventory; with no room nothing swaps). Gated by the server setting, the
 * player's own client setting, the roll's switch, item use, recent combat and a cooldown ({@link ToolSwapRules}).
 */
public final class ToolRolls {

    private ToolRolls() {
    }

    /** One tool in a roll: the view it lives in and its slot. */
    private record Found(PouchContainer roll, int slot) {
    }

    /** Called before vanilla handles a start-breaking action at {@code pos}. */
    public static void onStartBreaking(ServerPlayer player, BlockPos pos) {
        if (!NeroStorageConfig.toolRollSwapEnabled()) {
            return;
        }
        BlockState state = player.level().getBlockState(pos);
        if (state.isAir()) {
            return;
        }
        PackRuntime runtime = BackSlots.holder(player).nerostorage$runtime();
        long now = player.level().getGameTime();
        List<PouchContainer> rolls = rolls(player);
        int attackStamp = player.getLastHurtMobTimestamp();
        long sinceAttack = attackStamp <= 0 ? -1L : Math.max(0, player.tickCount - attackStamp);
        ToolSwapRules.Gate gate = ToolSwapRules.gate(true, !runtime.toolSwapOff(), !rolls.isEmpty(),
                player.isSpectator() || player.isCreative(), player.isUsingItem(), sinceAttack, runtime.ticksSinceToolSwap(now));
        if (gate != ToolSwapRules.Gate.OK) {
            return;
        }
        Inventory inventory = player.getInventory();
        //? if >=1.21.5 {
        int selected = inventory.getSelectedSlot();
        //?} else {
        /*int selected = inventory.selected;
        *///?}
        ItemStack held = inventory.getItem(selected);
        List<Found> found = new ArrayList<>();
        List<ToolSwapRules.Tool> tools = new ArrayList<>();
        for (PouchContainer roll : rolls) {
            for (int slot = 0; slot < roll.getContainerSize(); slot++) {
                ItemStack tool = roll.getItem(slot);
                if (tool.isEmpty()) {
                    continue;
                }
                found.add(new Found(roll, slot));
                tools.add(describe(tool, state));
            }
        }
        int best = ToolSwapRules.choose(describe(held, state), tools, state.requiresCorrectToolForDrops());
        if (best < 0) {
            return;
        }
        Found pick = found.get(best);
        ItemStack tool = pick.roll().getItem(pick.slot());
        boolean rollTakes = !held.isEmpty() && pick.roll().canPlaceItem(pick.slot(), held);
        boolean room = inventory.getFreeSlot() >= 0;
        ToolSwapRules.Displaced displaced = ToolSwapRules.displaced(held.isEmpty(), rollTakes, room);
        if (displaced == ToolSwapRules.Displaced.NO_ROOM) {
            return;
        }
        pick.roll().setItem(pick.slot(), displaced == ToolSwapRules.Displaced.INTO_ROLL ? held : ItemStack.EMPTY);
        inventory.setItem(selected, tool);
        if (displaced == ToolSwapRules.Displaced.INTO_INVENTORY) {
            BackSlots.giveOrDrop(player, held);
        }
        pick.roll().setChanged();
        if (Pouches.openView(player, pick.roll().stack()) == pick.roll()) {
            player.containerMenu.broadcastChanges();
        }
        runtime.markToolSwap(now);
        StorageMilestones.record(player, StorageMilestones.TOOL_ROLL_SWAP);
    }

    private static ToolSwapRules.Tool describe(ItemStack stack, BlockState state) {
        if (stack.isEmpty()) {
            return new ToolSwapRules.Tool(false, 1.0F, false);
        }
        boolean nearlyBroken = stack.isDamageableItem() && stack.getMaxDamage() - stack.getDamageValue() <= 1;
        return new ToolSwapRules.Tool(stack.isCorrectToolForDrops(state), stack.getDestroySpeed(state), nearlyBroken);
    }

    /** Every Tool Roll with its swap on, in the inventory first, then in the worn pack. */
    private static List<PouchContainer> rolls(ServerPlayer player) {
        List<PouchContainer> out = new ArrayList<>();
        Inventory inventory = player.getInventory();
        for (int i = 0; i < inventory.getContainerSize(); i++) {
            add(player, inventory.getItem(i), () -> { }, out);
        }
        PackContainer pack = PackModuleTicker.pack(player);
        if (pack != null) {
            for (int i = 0; i < pack.getContainerSize(); i++) {
                add(player, pack.getItem(i), pack::setChanged, out);
            }
        }
        return out;
    }

    private static void add(ServerPlayer player, ItemStack stack, Runnable saved, List<PouchContainer> out) {
        if (stack.getItem() instanceof PouchItem pouch && pouch.kind().swapsTools()
                && StorageComponents.pouchAuto(stack)) {
            PouchContainer open = Pouches.openView(player, stack);
            out.add(open != null ? open : PouchContainer.detached(player, stack, pouch.kind(), saved));
        }
    }
}
