package za.co.neroland.nerostorage.finder;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Predicate;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.SectionPos;
//? if >=1.20.5 {
import net.minecraft.core.component.DataComponents;
//?}
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Container;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.ChestBlock;
import net.minecraft.world.level.block.entity.BaseContainerBlockEntity;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.ChestBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.ChestType;
import net.minecraft.world.level.chunk.LevelChunk;

import org.jetbrains.annotations.Nullable;

import za.co.neroland.nerolandcore.protection.ClaimChecks;

import za.co.neroland.nerostorage.blockentity.BulkBinBlockEntity;
import za.co.neroland.nerostorage.blockentity.StorageBlockEntity;
import za.co.neroland.nerostorage.config.NeroStorageConfig;
import za.co.neroland.nerostorage.content.BinContents;
import za.co.neroland.nerostorage.content.CrateContents;
import za.co.neroland.nerostorage.content.Stacks;
import za.co.neroland.nerostorage.content.StorageComponents;
import za.co.neroland.nerostorage.item.ItemFinderItem;
import za.co.neroland.nerostorage.mixin.BaseContainerBlockEntityAccessor;
import za.co.neroland.nerostorage.network.StorageNetwork;
import za.co.neroland.nerostorage.network.StoragePayloads;
import za.co.neroland.nerostorage.storage.FinderRules;
import za.co.neroland.nerostorage.storage.SearchFilter;

/**
 * The Item Finder's search, all on the server. It reads the containers of loaded chunks inside the radius and answers
 * only the player who asked: positions and counts, nothing else, and nothing is kept.
 *
 * <p>Left out: containers this player may not open (spawn protection, land claims and locks through Core's
 * {@link ClaimChecks}, vanilla container locks), and loot containers nobody has opened yet, which are neither filled
 * nor mentioned. Contents are read one level deep: a pack, pouch, crate, bin or shulker box inside a container counts
 * for what it holds. The search text is only compared, never logged or stored.
 */
public final class Finder {

    private Finder() {
    }

    /** A search from {@code player}. Refuses quietly unless they hold a finder that is off its cooldown. */
    public static void search(StoragePayloads.FinderSearch request, ServerPlayer player) {
        InteractionHand hand = finderHand(player);
        if (hand == null || !player.isAlive() || player.isSpectator()
                || !(player.level() instanceof ServerLevel level)) {
            return;
        }
        ItemStack finder = player.getItemInHand(hand);
        //? if >=1.21.2 {
        if (player.getCooldowns().isOnCooldown(finder)) {
            return;
        }
        //?} else {
        /*if (player.getCooldowns().isOnCooldown(finder.getItem())) {
            return;
        }
        *///?}
        Predicate<ItemStack> wanted = request.sample() ? sample(player, hand) : query(request);
        if (wanted == null) {
            return;
        }
        //? if >=1.21.2 {
        player.getCooldowns().addCooldown(finder, FinderRules.COOLDOWN);
        //?} else {
        /*player.getCooldowns().addCooldown(finder.getItem(), FinderRules.COOLDOWN);
        *///?}
        StorageNetwork.send(player, scan(level, player, wanted, NeroStorageConfig.itemFinderRadius()));
    }

    @Nullable
    private static InteractionHand finderHand(ServerPlayer player) {
        for (InteractionHand hand : InteractionHand.values()) {
            if (player.getItemInHand(hand).getItem() instanceof ItemFinderItem) {
                return hand;
            }
        }
        return null;
    }

    /** Matches the item in the hand without the finder: a tool, or anything with its own data, by its item alone. */
    @Nullable
    private static Predicate<ItemStack> sample(ServerPlayer player, InteractionHand finderHand) {
        ItemStack held = player.getItemInHand(
                finderHand == InteractionHand.MAIN_HAND ? InteractionHand.OFF_HAND : InteractionHand.MAIN_HAND);
        if (held.isEmpty()) {
            return null;
        }
        ItemStack sample = held.copyWithCount(1);
        if (!sample.isStackable() || Stacks.personal(sample)) {
            Item item = sample.getItem();
            return stack -> stack.getItem() == item;
        }
        return stack -> Stacks.same(stack, sample);
    }

    /** Matches the named items, and anything whose own given name matches the text. */
    @Nullable
    private static Predicate<ItemStack> query(StoragePayloads.FinderSearch request) {
        Set<Item> items = new HashSet<>();
        for (int id : request.items()) {
            if (id >= 0 && id < BuiltInRegistries.ITEM.size()) {
                items.add(BuiltInRegistries.ITEM.byId(id));
            }
        }
        SearchFilter text = SearchFilter.of(request.text());
        if (items.isEmpty() && text.isEmpty()) {
            return null;
        }
        return stack -> items.contains(stack.getItem())
                || (!text.isEmpty() && named(stack) && text.matches(stack.getHoverName().getString(), Stacks.namespace(stack)));
    }

    private static boolean named(ItemStack stack) {
        //? if >=1.20.5 {
        return stack.has(DataComponents.CUSTOM_NAME);
        //?} else {
        /*return stack.hasCustomHoverName();
        *///?}
    }

    // ============================================================================================
    // The scan
    // ============================================================================================

    private static StoragePayloads.Highlight scan(ServerLevel level, ServerPlayer player,
            Predicate<ItemStack> wanted, int radius) {
        BlockPos at = player.blockPosition();
        Map<BlockPos, StoragePayloads.Spot> found = new LinkedHashMap<>();
        int read = 0;
        for (int cx = SectionPos.blockToSectionCoord(at.getX() - radius);
                cx <= SectionPos.blockToSectionCoord(at.getX() + radius); cx++) {
            for (int cz = SectionPos.blockToSectionCoord(at.getZ() - radius);
                    cz <= SectionPos.blockToSectionCoord(at.getZ() + radius); cz++) {
                LevelChunk chunk = level.getChunkSource().getChunkNow(cx, cz);
                if (chunk == null) {
                    continue;
                }
                for (BlockEntity be : List.copyOf(chunk.getBlockEntities().values())) {
                    BlockPos pos = be.getBlockPos();
                    if (!(be instanceof Container container) || be.isRemoved()
                            || !FinderRules.inside(pos.getX() - at.getX(), pos.getY() - at.getY(),
                                    pos.getZ() - at.getZ(), radius)
                            || read >= FinderRules.MAX_READ || unopenedLoot(be) || !mayOpen(player, level, be)) {
                        continue;
                    }
                    read++;
                    int count = count(container, wanted);
                    if (count > 0) {
                        add(found, be, count);
                    }
                }
            }
        }
        int total = 0;
        for (StoragePayloads.Spot spot : found.values()) {
            total = FinderRules.add(total, spot.count());
        }
        List<StoragePayloads.Spot> nearest = FinderRules.nearest(new ArrayList<>(found.values()),
                spot -> (long) spot.pos().distSqr(at), FinderRules.MAX_SPOTS);
        return new StoragePayloads.Highlight(false, nearest, found.size(), total);
    }

    /** Files a find under its container; the two halves of a double chest are one container. */
    private static void add(Map<BlockPos, StoragePayloads.Spot> found, BlockEntity be, int count) {
        BlockPos pos = be.getBlockPos().immutable();
        Direction side = null;
        BlockState state = be.getBlockState();
        if (be instanceof ChestBlockEntity && state.hasProperty(ChestBlock.TYPE)
                && state.getValue(ChestBlock.TYPE) != ChestType.SINGLE) {
            side = ChestBlock.getConnectedDirection(state);
            BlockPos other = pos.relative(side);
            if (other.compareTo(pos) < 0) {
                pos = other;
                side = side.getOpposite();
            }
        }
        StoragePayloads.Spot before = found.get(pos);
        found.put(pos, new StoragePayloads.Spot(pos, side,
                before == null ? count : FinderRules.add(before.count(), count)));
    }

    /** A loot container nobody has opened yet: reading it would fill it, so it is left alone and not mentioned. */
    private static boolean unopenedLoot(BlockEntity be) {
        //? if >=1.20.4 {
        return be instanceof net.minecraft.world.RandomizableContainer loot && loot.getLootTable() != null;
        //?} else {
        /*return be instanceof za.co.neroland.nerostorage.mixin.RandomizableContainerBlockEntityAccessor loot
                && loot.nerostorage$lootTable() != null;
        *///?}
    }

    private static boolean mayOpen(ServerPlayer player, ServerLevel level, BlockEntity be) {
        // A locker, Drop Box or Supply Cache belongs to players: what is in it is never given away, its owner included.
        if (be instanceof StorageBlockEntity storage && storage.isPrivate()) {
            return false;
        }
        BlockPos pos = be.getBlockPos();
        // The lock is asked directly: canOpen would play the locked sound and message for every locked chest.
        return player.mayInteract(level, pos) && ClaimChecks.mayInteract(player, level, pos)
                && (!(be instanceof BaseContainerBlockEntity)
                        || ((BaseContainerBlockEntityAccessor) be).nerostorage$lockKey()
                                .unlocksWith(player.getMainHandItem()));
    }

    private static int count(Container container, Predicate<ItemStack> wanted) {
        if (container instanceof BulkBinBlockEntity bin) {
            ItemStack kind = bin.template();
            return kind.isEmpty() || bin.total() <= 0 ? 0 : count(kind, bin.total(), wanted);
        }
        int count = 0;
        try {
            int slots = Math.min(container.getContainerSize(), FinderRules.MAX_SLOTS);
            for (int slot = 0; slot < slots; slot++) {
                ItemStack stack = container.getItem(slot);
                if (stack != null && !stack.isEmpty()) {
                    count = FinderRules.add(count, count(stack, stack.getCount(), wanted));
                }
            }
        } catch (RuntimeException e) {
            // Another mod's container that cannot be read this way: it is left out of the answer.
            return 0;
        }
        return count;
    }

    /** {@code amount} of {@code stack}, plus what it holds inside. */
    private static int count(ItemStack stack, int amount, Predicate<ItemStack> wanted) {
        int[] count = {wanted.test(stack) ? amount : 0};
        inside(stack, (inner, n) -> {
            if (wanted.test(inner)) {
                count[0] = FinderRules.add(count[0], n);
            }
        });
        return count[0];
    }

    private interface Inner {
        void take(ItemStack stack, int amount);
    }

    private static void inside(ItemStack stack, Inner out) {
        for (CrateContents contents : new CrateContents[] {StorageComponents.crate(stack),
                StorageComponents.pack(stack), StorageComponents.pouch(stack)}) {
            if (contents != null) {
                contents.items().forEach(entry -> out.take(entry.stack(), entry.stack().getCount()));
            }
        }
        BinContents bin = StorageComponents.bin(stack);
        if (bin != null && bin.template().isPresent() && bin.count() > 0) {
            out.take(bin.template().get(), bin.count());
        }
        //? if >=26.1 {
        net.minecraft.world.item.component.ItemContainerContents held = stack.get(DataComponents.CONTAINER);
        if (held != null) {
            held.nonEmptyItemCopyStream().forEach(inner -> out.take(inner, inner.getCount()));
        }
        //?} else if >=1.20.5 {
        /*net.minecraft.world.item.component.ItemContainerContents held = stack.get(DataComponents.CONTAINER);
        if (held != null) {
            held.nonEmptyItems().forEach(inner -> out.take(inner, inner.getCount()));
        }
        *///?} else {
        /*net.minecraft.nbt.CompoundTag tag = stack.getTagElement("BlockEntityTag");
        if (tag != null && tag.contains("Items", net.minecraft.nbt.Tag.TAG_LIST)) {
            net.minecraft.nbt.ListTag list = tag.getList("Items", net.minecraft.nbt.Tag.TAG_COMPOUND);
            for (int i = 0; i < list.size(); i++) {
                ItemStack inner = ItemStack.of(list.getCompound(i));
                if (!inner.isEmpty()) {
                    out.take(inner, inner.getCount());
                }
            }
        }
        *///?}
    }
}
