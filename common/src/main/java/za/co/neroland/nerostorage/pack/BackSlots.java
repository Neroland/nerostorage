package za.co.neroland.nerostorage.pack;

import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;

import za.co.neroland.nerostorage.block.StorageBlock;
import za.co.neroland.nerostorage.config.NeroStorageConfig;
import za.co.neroland.nerostorage.item.PackItem;
import za.co.neroland.nerostorage.menu.PackMenu;
import za.co.neroland.nerostorage.menu.MenuOpener;
import za.co.neroland.nerostorage.network.StorageNetwork;
import za.co.neroland.nerostorage.network.StoragePayloads;
import za.co.neroland.nerostorage.storage.PackRules;
import za.co.neroland.nerostorage.storage.PackTier;
import za.co.neroland.nerostorage.storage.TetherRules;

/**
 * The back slot: one pack worn on a player's back, saved with the player like the vanilla inventory. Every decision
 * is made on the server; the client draws what the inventory menu and the back-state byte tell it.
 *
 * <p>The back-state byte reaches clients in the {@code BackState} payload: to the wearer from its own tick whenever the
 * byte or the player's level changed since the last send ({@code ServerPlayerMixin}), to every other player in the
 * level when it changes ({@link #refresh}), and to a player who starts seeing the wearer ({@code ServerEntityMixin}).
 */
public final class BackSlots {

    /** The inventory menu button the open-pack key sends (fits the old byte-sized button id). */
    public static final int BUTTON_OPEN = 99;
    /** The inventory menu button the Toggle Magnet key sends. */
    public static final int BUTTON_MAGNET = 98;
    /** Inventory-menu buttons carrying this client's Tool Roll setting: 97 = auto-swap off, 96 = on. */
    public static final int BUTTON_TOOL_SWAP_OFF = 97;
    public static final int BUTTON_TOOL_SWAP_ON = 96;
    /** Where the back slot sits in the inventory screen: above the offhand slot. */
    public static final int SLOT_X = 77;
    public static final int SLOT_Y = 44;
    /** Where it sits in the creative inventory tab: right of the armour, mirroring the offhand slot on the left. */
    public static final int CREATIVE_X = 127;
    public static final int CREATIVE_Y = 20;

    static final String KEY_PACK = "nerostorage:back_pack";
    static final String KEY_UNLOCKED = "nerostorage:back_slot_unlocked";

    private BackSlots() {
    }

    public static PackHolder holder(Player player) {
        return (PackHolder) player;
    }

    /** The worn pack, or empty. */
    public static ItemStack worn(Player player) {
        return holder(player).nerostorage$back().getItem(0);
    }

    /** The worn pack's tier from the back-state byte: works for every player a client can see. Null when none. */
    public static PackTier wornTier(Player player) {
        return PackTier.byCode(PackRules.tierCodeOf(holder(player).nerostorage$backSync()));
    }

    /** Whether the back slot has been unlocked: the saved flag on the server, the back-state byte on a client. */
    public static boolean unlocked(Player player) {
        PackHolder holder = holder(player);
        return player instanceof ServerPlayer ? holder.nerostorage$backUnlocked()
                : PackRules.unlockedOf(holder.nerostorage$backSync());
    }

    /** Whether the back slot takes a pack for this player now. */
    public static boolean open(Player player) {
        return PackRules.backSlotOpen(NeroStorageConfig.backSlotRequiresHarness(), unlocked(player));
    }

    public static boolean mayWear(Player player, ItemStack stack) {
        return PackRules.mayWear(stack.getItem() instanceof PackItem, NeroStorageConfig.backSlotRequiresHarness(),
                unlocked(player));
    }

    /**
     * Recomputes the back-state byte (server only) and, when it changed, sends it to every other player in the
     * wearer's level. The wearer's own client gets it from its own tick ({@code ServerPlayerMixin}).
     */
    public static void refresh(Player player) {
        if (!(player instanceof ServerPlayer wearer)) {
            return;
        }
        PackHolder holder = holder(player);
        ItemStack worn = holder.nerostorage$back().getItem(0);
        int code = worn.getItem() instanceof PackItem pack ? pack.tier().code() : 0;
        byte next = PackRules.syncByte(code, holder.nerostorage$backUnlocked());
        Integer dyed = code == 0 ? null : za.co.neroland.nerostorage.content.PackColour.get(worn);
        int colour = dyed == null ? 0 : 0xFF000000 | dyed;
        if (holder.nerostorage$backSync() != next || holder.nerostorage$backColour() != colour) {
            holder.nerostorage$setBackSync(next);
            holder.nerostorage$setBackColour(colour);
            if (code != 0 && wearer.level().getServer() != null) {
                za.co.neroland.nerostorage.progression.StorageMilestones.record(wearer,
                        za.co.neroland.nerostorage.progression.StorageMilestones.FIRST_PACK);
                if (worn.getItem() instanceof PackItem pack && pack.tier() == PackTier.VOID_PACK) {
                    za.co.neroland.nerostorage.progression.StorageMilestones.record(wearer,
                            za.co.neroland.nerostorage.progression.StorageMilestones.VOID_PACK);
                }
            }
            if (wearer.level() instanceof ServerLevel level) {
                for (ServerPlayer viewer : level.players()) {
                    if (viewer != wearer) {
                        sendState(wearer, viewer);
                    }
                }
            }
        }
    }

    /** Sends the wearer's back-state byte to one client. False when that client has no NeroStorage channel. */
    public static boolean sendState(Player wearer, ServerPlayer viewer) {
        return StorageNetwork.send(viewer,
                new StoragePayloads.BackState(wearer.getId(), holder(wearer).nerostorage$backSync(),
                        holder(wearer).nerostorage$backColour()));
    }

    /** A player started seeing another player: sends the wearer's byte unless it is the default a new entity has. */
    public static void onStartSeeing(Player wearer, ServerPlayer viewer) {
        if (holder(wearer).nerostorage$backSync() != 0) {
            sendState(wearer, viewer);
        }
    }

    /** Client: applies a received back-state byte and pack colour to a player this client has. */
    public static void applyState(Player player, byte state, int colour) {
        holder(player).nerostorage$setBackSync(state);
        holder(player).nerostorage$setBackColour(colour);
    }

    /** The worn pack's dye colour ({@code 0xFFRRGGBB}), or 0 when it is not dyed: works for every player a client can see. */
    public static int wornColour(Player player) {
        return holder(player).nerostorage$backColour();
    }

    // ============================================================================================
    // Actions (server)
    // ============================================================================================

    /** Sneak-use with a pack in hand: puts it on the player's back when the slot is open and empty. */
    public static boolean tryWear(ServerPlayer player, ItemStack inHand) {
        if (!(inHand.getItem() instanceof PackItem)) {
            return false;
        }
        if (!open(player)) {
            StorageBlock.actionBar(player, Component.translatable("nerostorage.back_slot.locked"));
            return false;
        }
        if (!worn(player).isEmpty()) {
            StorageBlock.actionBar(player, Component.translatable("nerostorage.back_slot.occupied"));
            return false;
        }
        holder(player).nerostorage$back().setItem(0, inHand.split(1));
        player.level().playSound(null, player.getX(), player.getY(), player.getZ(), SoundEvents.BUNDLE_INSERT,
                SoundSource.PLAYERS, 0.8F, 1.0F);
        StorageBlock.actionBar(player, Component.translatable("nerostorage.back_slot.worn"));
        return true;
    }

    /**
     * A creative-mode client set the back slot (the creative inventory tab sends every slot it changes by menu index,
     * and vanilla only accepts the vanilla slots). Applies it when the player can build instantly, the index is the
     * back slot and the stack may go there; otherwise resends the slot so the client shows the truth. Server thread.
     */
    public static void setFromCreative(ServerPlayer player, int slotIndex, ItemStack stack) {
        net.minecraft.world.inventory.InventoryMenu menu = player.inventoryMenu;
        if (!(menu.getSlot(slotIndex) instanceof BackSlot slot)) {
            return;
        }
        boolean fits = stack.isEmpty() || (stack.getCount() == 1 && slot.mayPlace(stack));
        if (player.getAbilities().instabuild && fits) {
            slot.set(stack.copy());
            menu.setRemoteSlot(slotIndex, stack);
        }
        menu.broadcastChanges();
        if (!fits) {
            menu.sendAllDataToRemote();
        }
    }

    /** Whether menu index {@code slotIndex} of the player's inventory menu is the back slot. */
    public static boolean isBackSlot(Player player, int slotIndex) {
        return slotIndex >= 0 && slotIndex < player.inventoryMenu.slots.size()
                && player.inventoryMenu.getSlot(slotIndex) instanceof BackSlot;
    }

    /** The open-pack key: opens the worn pack (while sneaking: pitches a camp with it). */
    public static void openWorn(ServerPlayer player) {
        ItemStack worn = worn(player);
        if (!(worn.getItem() instanceof PackItem pack)) {
            StorageBlock.actionBar(player, Component.translatable("nerostorage.back_slot.empty"));
            return;
        }
        if (player.isShiftKeyDown()) {
            // Sneak + Open Pack: pitch a camp with the worn pack.
            za.co.neroland.nerostorage.camp.Camps.pitch(player, worn, () -> {
                holder(player).nerostorage$back().removeItemNoUpdate(0);
                refresh(player);
            });
            return;
        }
        MenuOpener.open(player, PackMenu.provider(player, PackSource.BACK, worn, pack.tier()));
    }

    /** A Pack Harness used: unlocks the back slot. Returns whether the harness is used up. */
    public static boolean useHarness(ServerPlayer player) {
        PackHolder holder = holder(player);
        PackRules.HarnessUse use = PackRules.useHarness(NeroStorageConfig.backSlotRequiresHarness(),
                holder.nerostorage$backUnlocked());
        switch (use) {
            case UNLOCK -> {
                holder.nerostorage$setBackUnlocked(true);
                refresh(player);
                player.level().playSound(null, player.getX(), player.getY(), player.getZ(),
                        SoundEvents.BUNDLE_INSERT, SoundSource.PLAYERS, 1.0F, 0.8F);
                StorageBlock.actionBar(player, Component.translatable("nerostorage.harness.unlocked"));
                return true;
            }
            case ALREADY_OPEN -> StorageBlock.actionBar(player, Component.translatable("nerostorage.harness.already"));
            case NOT_NEEDED -> StorageBlock.actionBar(player, Component.translatable("nerostorage.harness.not_needed"));
        }
        return false;
    }

    // ============================================================================================
    // Death, respawn, save (called from the mixins)
    // ============================================================================================

    /**
     * Called after the vanilla inventory dropped on death (so only when keepInventory is off): drops the worn pack as
     * one item, contents inside, unless the server keeps packs.
     */
    public static void dropOnDeath(Player player) {
        ItemStack worn = worn(player);
        if (!PackRules.dropsOnDeath(false, NeroStorageConfig.keepPackOnDeath(), !worn.isEmpty())) {
            return;
        }
        ItemStack stack = holder(player).nerostorage$back().removeItemNoUpdate(0);
        refresh(player);
        ItemEntity dropped = drop(player, stack);
        if (dropped != null && player instanceof ServerPlayer owner) {
            // The owner-only lost-pack marker (never logged).
            za.co.neroland.nerostorage.lost.PackRecords.onDeathDrop(owner, dropped);
        }
    }

    /**
     * Called as the inventory starts to drop on death (keepInventory off): decides whether the worn pack stays
     * ({@link TetherRules}) and, when a Pack Tether keeps it, uses one up (from the inventory first, else from the worn
     * pack). True when the pack stays on the back; {@link #dropOnDeath} is then skipped and the respawn copies it over.
     */
    public static boolean tetherOnDeath(Player player) {
        ItemStack worn = worn(player);
        int inventorySlot = -1;
        Inventory inventory = player.getInventory();
        for (int i = 0; i < inventory.getContainerSize(); i++) {
            if (inventory.getItem(i).getItem() instanceof za.co.neroland.nerostorage.item.PackTetherItem) {
                inventorySlot = i;
                break;
            }
        }
        PackContainer pack = null;
        int packSlot = -1;
        if (inventorySlot < 0 && player instanceof ServerPlayer server) {
            pack = PackModuleTicker.pack(server);
        }
        if (pack != null) {
            for (int i = 0; i < pack.getContainerSize(); i++) {
                if (pack.getItem(i).getItem() instanceof za.co.neroland.nerostorage.item.PackTetherItem) {
                    packSlot = i;
                    break;
                }
            }
        }
        TetherRules.Outcome outcome = TetherRules.onDeath(!worn.isEmpty(), NeroStorageConfig.keepPackOnDeath(),
                NeroStorageConfig.packTetherEnabled(), inventorySlot >= 0, packSlot >= 0);
        if (outcome == TetherRules.Outcome.KEPT_BY_INVENTORY_TETHER) {
            inventory.getItem(inventorySlot).shrink(1);
        } else if (outcome == TetherRules.Outcome.KEPT_BY_PACK_TETHER && pack != null) {
            pack.getItem(packSlot).shrink(1);
            pack.setChanged();
        }
        if ((outcome == TetherRules.Outcome.KEPT_BY_INVENTORY_TETHER
                || outcome == TetherRules.Outcome.KEPT_BY_PACK_TETHER) && player instanceof ServerPlayer server) {
            za.co.neroland.nerostorage.progression.StorageMilestones.record(server,
                    za.co.neroland.nerostorage.progression.StorageMilestones.TETHER_SAVED);
        }
        return TetherRules.keeps(outcome);
    }

    /** Puts a stack into the player's inventory, dropping whatever does not fit at their feet. */
    public static void giveOrDrop(Player player, ItemStack stack) {
        if (player.getInventory().add(stack) || stack.isEmpty()) {
            return;
        }
        drop(player, stack);
    }

    @org.jetbrains.annotations.Nullable
    private static ItemEntity drop(Player player, ItemStack stack) {
        //? if >=26.3 {
        ItemEntity drop = player.createItemStackToDrop(stack, true, false);
        if (drop != null) {
            player.level().addFreshEntity(drop);
        }
        return drop;
        //?} else {
        /*return player.drop(stack, true, false);
        *///?}
    }

    /**
     * A respawn (or the End exit) copies the unlock flag and moves the worn pack to the new player. A pack that
     * dropped on death is already gone; one the server keeps comes along.
     */
    public static void restore(Player from, Player to) {
        PackHolder old = holder(from);
        PackHolder next = holder(to);
        next.nerostorage$setBackUnlocked(old.nerostorage$backUnlocked());
        ItemStack worn = old.nerostorage$back().removeItemNoUpdate(0);
        next.nerostorage$back().setItem(0, worn);
        refresh(to);
    }

    public static void save(PackHolder holder, ValueOutput output) {
        ItemStack worn = holder.nerostorage$back().getItem(0);
        if (!worn.isEmpty()) {
            output.store(KEY_PACK, ItemStack.CODEC, worn);
        }
        if (holder.nerostorage$backUnlocked()) {
            output.putBoolean(KEY_UNLOCKED, true);
        }
    }

    public static void load(Player player, ValueInput input) {
        PackHolder holder = holder(player);
        holder.nerostorage$setBackUnlocked(input.getBooleanOr(KEY_UNLOCKED, false));
        holder.nerostorage$back().setItem(0, input.read(KEY_PACK, ItemStack.CODEC).orElse(ItemStack.EMPTY));
        refresh(player);
    }

    /** Erasure: closes the back slot again (the worn pack is items, which erasure leaves like any inventory). */
    public static void forgetUnlock(ServerPlayer player) {
        holder(player).nerostorage$setBackUnlocked(false);
        refresh(player);
    }
}
