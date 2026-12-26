package za.co.neroland.nerostorage.linker;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeSet;
import java.util.stream.IntStream;

import com.mojang.serialization.Codec;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.NonNullList;
import net.minecraft.core.SectionPos;
//? if >=1.21.5 {
import net.minecraft.core.component.DataComponentGetter;
//?}
//? if >=1.20.5 {
import net.minecraft.core.component.DataComponentMap;
//?}
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Container;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;

import org.jetbrains.annotations.Nullable;

import za.co.neroland.nerolandcore.protection.ClaimChecks;
import za.co.neroland.nerolandcore.sideconfig.Channel;
import za.co.neroland.nerolandcore.sideconfig.SideConfig;
import za.co.neroland.nerolandcore.sideconfig.SideConfigComponent;
import za.co.neroland.nerolandcore.sideconfig.SideMode;
import za.co.neroland.nerolandcore.sideconfig.SidePreset;
import za.co.neroland.nerolandcore.sideconfig.SlotGroup;
import za.co.neroland.nerolandcore.upgrade.UpgradeContainer;
import za.co.neroland.nerolandcore.upgrade.UpgradeModules;
import za.co.neroland.nerolandcore.upgrade.UpgradeType;

import za.co.neroland.nerostorage.blockentity.BulkBinBlockEntity;
import za.co.neroland.nerostorage.blockentity.FreightCrateBlockEntity;
import za.co.neroland.nerostorage.blockentity.StorageBlockEntity;
import za.co.neroland.nerostorage.config.NeroStorageConfig;
import za.co.neroland.nerostorage.content.CrateContents;
import za.co.neroland.nerostorage.content.Stacks;
import za.co.neroland.nerostorage.content.StorageComponents;
import za.co.neroland.nerostorage.menu.StorageMenu;
import za.co.neroland.nerostorage.registry.ModBlockEntities;
import za.co.neroland.nerostorage.registry.ModBlocks;
import za.co.neroland.nerostorage.storage.LinkerRules;

/**
 * The Bin Linker: joins the crates and bins that touch it, and each other, and files what arrives in any of them
 * ({@link LinkerRules} holds the order).
 *
 * <p><b>Only arrivals move.</b> Every few ticks the linker looks at the containers that changed and compares each with
 * its last look; only what is there now and was not before is filed. What was in a container when it joined, or
 * settled there, stays. A crate someone has open waits until they close it, so nothing leaves from under the cursor.
 * Filing runs in the block entity's own tick, never inside a hopper's or pipe's insert, so a loader transaction that
 * rolls back finds every container as it left it. An item is put into its new place first and exactly that amount is
 * then taken from the old one, in the same tick.
 *
 * <p><b>Land claims.</b> On ground a protection mod protects (Core's {@link ClaimChecks}) a container joins only with
 * the say of a player who may use it there: whoever opens the linker's screen or places the linker, the crate or the
 * bin. The linker remembers the approved block positions, never who approved them, and forgets one as soon as its
 * ground is no longer protected or the linker has moved.
 *
 * <p>The group is memory only and holds loaded chunks only; nothing is ever loaded for it. Saved: the switch, the
 * modules, the linker's own nine slots, side config and the approved positions. No player is ever recorded.
 */
public class BinLinkerBlockEntity extends StorageBlockEntity {

    /** What the linker is doing, in the order the screen numbers them. */
    public enum State { WORKING, OFF, STANDBY, ALONE }

    private static final String ENABLED_KEY = "enabled";
    private static final String INTAKE_KEY = "intake";
    private static final String APPROVED_KEY = "approved";
    private static final String AT_KEY = "at";
    private static final int MAX_APPROVED = 512;
    private static final Codec<List<CrateContents.Entry>> ENTRIES = CrateContents.lenientList(CrateContents.Entry.CODEC);

    private final NonNullList<ItemStack> intake = NonNullList.withSize(LinkerRules.INTAKE_SLOTS, ItemStack.EMPTY);
    private final UpgradeContainer upgrades;
    private final SideConfigComponent sideConfig;
    private final Set<Long> approved = new TreeSet<>();
    private boolean enabled = true;

    // The group: memory only.
    private Map<BlockPos, Member> members = new LinkedHashMap<>();
    private State state = State.ALONE;
    private boolean cut;
    private int leftOut;
    private int bins;
    private boolean registered;
    private long lastScan = Long.MIN_VALUE / 2;
    private volatile boolean stale = true;
    private volatile int[] bounds;

    @SuppressWarnings("this-escape")
    public BinLinkerBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.BIN_LINKER.get(), pos, state);
        this.upgrades = new UpgradeContainer(LinkerRules.MODULE_SLOTS, UpgradeModules.CLASSIFIER, this::modulesChanged);
        SideConfig config = SideConfig.builder()
                .channel(Channel.ITEM)
                .inputGroup(Channel.ITEM, SlotGroup.of(SlotGroup.INPUT,
                        IntStream.range(0, LinkerRules.INTAKE_SLOTS).toArray()))
                .allow(Channel.ITEM, SideMode.OUTPUT, false)
                .allow(Channel.ITEM, SideMode.IO, false)
                .allow(Channel.ITEM, SideMode.PUSH, false)
                .defaultPreset(SidePreset.ALL_INPUT)
                .build();
        this.sideConfig = new SideConfigComponent(config, this).withItems(() -> this);
        this.bounds = new int[] {pos.getX(), pos.getY(), pos.getZ(), pos.getX(), pos.getY(), pos.getZ()};
    }

    public UpgradeContainer upgrades() {
        return this.upgrades;
    }

    @Override
    public SideConfigComponent sideConfig() {
        return this.sideConfig;
    }

    public boolean enabled() {
        return this.enabled;
    }

    public void toggle() {
        this.enabled = !this.enabled;
        this.setChanged();
        this.rescan();
    }

    private void modulesChanged() {
        this.setChanged();
        this.markStale();
    }

    // ============================================================================================
    // The group
    // ============================================================================================

    public State state() {
        return this.state;
    }

    public int memberCount() {
        return this.members.size();
    }

    public int binCount() {
        return this.bins;
    }

    /** Whether the cap left a touching container out. */
    public boolean cut() {
        return this.cut;
    }

    /** Containers left out because nobody who may use them approved them. */
    public int leftOut() {
        return this.leftOut;
    }

    /** Where the joined containers are, nearest first. */
    public List<BlockPos> memberPositions() {
        return List.copyOf(this.members.keySet());
    }

    public int cap() {
        return LinkerRules.cap(NeroStorageConfig.binLinkerMaxMembers(), this.upgrades.count(UpgradeType.RANGE));
    }

    /** Something near the group changed: look again soon. Safe from any thread. */
    void markStale() {
        this.stale = true;
    }

    /** Whether {@code pos} is inside the group's box or right beside it. */
    boolean reachesBeside(BlockPos pos) {
        int[] b = this.bounds;
        return pos.getX() >= b[0] - 1 && pos.getX() <= b[3] + 1 && pos.getY() >= b[1] - 1 && pos.getY() <= b[4] + 1
                && pos.getZ() >= b[2] - 1 && pos.getZ() <= b[5] + 1;
    }

    /** The crate or bin at {@code pos} in a loaded chunk, or null. Never loads a chunk. */
    @Nullable
    private static StorageBlockEntity containerAt(ServerLevel level, BlockPos pos) {
        LevelChunk chunk = level.getChunkSource().getChunkNow(SectionPos.blockToSectionCoord(pos.getX()),
                SectionPos.blockToSectionCoord(pos.getZ()));
        if (chunk != null && chunk.getBlockEntity(pos, LevelChunk.EntityCreationType.CHECK)
                instanceof StorageBlockEntity storage && !storage.isRemoved()
                && (storage instanceof BulkBinBlockEntity || storage instanceof FreightCrateBlockEntity)) {
            return storage;
        }
        return null;
    }

    private static List<BlockPos> neighbours(BlockPos pos) {
        List<BlockPos> out = new ArrayList<>(6);
        for (Direction side : Direction.values()) {
            out.add(pos.relative(side));
        }
        return out;
    }

    private boolean allowed(ServerLevel level, BlockPos pos, @Nullable ServerPlayer approver) {
        if (!ClaimChecks.active()) {
            return true;
        }
        if (!ClaimChecks.isProtected(level, pos)) {
            if (this.approved.remove(pos.asLong())) {
                super.setChanged();
            }
            return true;
        }
        if (this.approved.contains(pos.asLong())) {
            return true;
        }
        if (approver != null && this.approved.size() < MAX_APPROVED && ClaimChecks.mayInteract(approver, level, pos)) {
            this.approved.add(pos.asLong());
            super.setChanged();
            return true;
        }
        return false;
    }

    /** A player opened the screen or placed the linker: every touching container they may use joins. */
    public void approveAll(ServerPlayer player) {
        if (this.level instanceof ServerLevel server) {
            this.scan(server, player);
        }
    }

    /** A player placed one container beside the group. */
    void approve(ServerPlayer player, BlockPos pos) {
        if (this.level instanceof ServerLevel server) {
            this.allowed(server, pos, player);
            this.markStale();
        }
    }

    /** Looks at the group now. */
    private void rescan() {
        if (this.level instanceof ServerLevel server) {
            this.scan(server, null);
        }
    }

    private void scan(ServerLevel server, @Nullable ServerPlayer approver) {
        this.stale = false;
        this.lastScan = server.getGameTime();
        Map<BlockPos, StorageBlockEntity> found = new LinkedHashMap<>();
        int[] refused = {0};
        LinkerRules.Group<BlockPos> group = LinkerRules.flood(this.worldPosition, this.cap(),
                BinLinkerBlockEntity::neighbours, pos -> {
                    StorageBlockEntity be = containerAt(server, pos);
                    if (be == null) {
                        return false;
                    }
                    if (!this.allowed(server, pos, approver)) {
                        refused[0]++;
                        return false;
                    }
                    found.put(pos, be);
                    return true;
                });
        Map<BlockPos, Member> old = this.members;
        Map<BlockPos, Member> next = new LinkedHashMap<>();
        BlockPos at = this.worldPosition;
        int[] box = {at.getX(), at.getY(), at.getZ(), at.getX(), at.getY(), at.getZ()};
        int binsNow = 0;
        for (BlockPos pos : group.members()) {
            StorageBlockEntity be = found.get(pos);
            Member known = old.get(pos);
            Member member = known != null && known.be == be ? known : new Member(be);
            next.put(pos, member);
            binsNow += member.isBin() ? 1 : 0;
            box[0] = Math.min(box[0], pos.getX());
            box[1] = Math.min(box[1], pos.getY());
            box[2] = Math.min(box[2], pos.getZ());
            box[3] = Math.max(box[3], pos.getX());
            box[4] = Math.max(box[4], pos.getY());
            box[5] = Math.max(box[5], pos.getZ());
        }
        boolean changed = !next.keySet().equals(old.keySet());
        State before = this.state;
        for (Member member : old.values()) {
            if (member.be.linker() == this) {
                member.be.setLinker(null);
            }
        }
        List<BinLinkerBlockEntity> beside = changed ? this.overlapping(old.keySet()) : new ArrayList<>();
        this.members = next;
        this.bounds = box;
        this.bins = binsNow;
        this.cut = group.cut();
        this.leftOut = refused[0];
        List<BinLinkerBlockEntity> overlaps = this.overlapping(next.keySet());
        if (!this.enabled) {
            this.state = State.OFF;
        } else if (!LinkerRules.works(at, overlaps.stream().filter(BinLinkerBlockEntity::holdsGroup)
                .map(BinLinkerBlockEntity::getBlockPos).toList())) {
            this.state = State.STANDBY;
        } else {
            this.state = next.isEmpty() ? State.ALONE : State.WORKING;
        }
        if (this.state == State.WORKING) {
            for (Member member : next.values()) {
                member.be.setLinker(this);
            }
        }
        if (changed || before != this.state) {
            beside.addAll(overlaps);
            beside.forEach(BinLinkerBlockEntity::markStale);
        }
    }

    private boolean holdsGroup() {
        return this.state == State.WORKING && !this.isRemoved();
    }

    /** The other loaded linkers that found one of {@code places} too. */
    private List<BinLinkerBlockEntity> overlapping(Set<BlockPos> places) {
        List<BinLinkerBlockEntity> out = new ArrayList<>();
        for (BinLinkerBlockEntity other : LinkerGroups.in(this.level)) {
            if (other != this) {
                for (BlockPos pos : other.members.keySet()) {
                    if (places.contains(pos)) {
                        out.add(other);
                        break;
                    }
                }
            }
        }
        return out;
    }

    /** Leaves the group; touches memory only, because it also runs when the chunk unloads. */
    @Override
    public void setRemoved() {
        super.setRemoved();
        if (this.level != null && !this.level.isClientSide() && this.registered) {
            this.registered = false;
            LinkerGroups.remove(this);
            for (Member member : this.members.values()) {
                if (member.be.linker() == this) {
                    member.be.setLinker(null);
                }
            }
            this.overlapping(this.members.keySet()).forEach(BinLinkerBlockEntity::markStale);
            this.members = new LinkedHashMap<>();
            this.stale = true;
        }
    }

    // ============================================================================================
    // Filing
    // ============================================================================================

    public static void serverTick(Level level, BlockPos pos, BlockState state, BinLinkerBlockEntity linker) {
        if (!(level instanceof ServerLevel server)) {
            return;
        }
        if (!linker.registered) {
            linker.registered = true;
            LinkerGroups.add(linker);
        }
        long now = server.getGameTime();
        if (Math.floorMod(now + pos.asLong(), LinkerRules.PASS_INTERVAL) != 0) {
            return;
        }
        long age = now - linker.lastScan;
        if (age < 0 || age >= LinkerRules.SLOW_RESCAN || (linker.stale && age >= LinkerRules.FAST_RESCAN)) {
            linker.scan(server, null);
        }
        if (linker.state == State.WORKING) {
            linker.pass(server);
        }
        boolean lit = linker.state == State.WORKING;
        if (state.hasProperty(BinLinkerBlock.LIT) && state.getValue(BinLinkerBlock.LIT) != lit) {
            server.setBlock(pos, state.setValue(BinLinkerBlock.LIT, lit), 3);
        }
    }

    private boolean ours(Member member) {
        return !member.be.isRemoved() && member.be.linker() == this;
    }

    private void pass(ServerLevel server) {
        int budget = LinkerRules.ITEMS_PER_PASS;
        for (int slot = 0; slot < this.intake.size() && budget > 0; slot++) {
            ItemStack stack = this.intake.get(slot);
            if (!stack.isEmpty()) {
                int moved = this.route(null, stack.copyWithCount(1), Math.min(budget, stack.getCount()),
                        LinkerRules.Source.LINKER);
                if (moved > 0) {
                    stack.shrink(moved);
                    this.setItem(slot, stack.isEmpty() ? ItemStack.EMPTY : stack);
                    budget -= moved;
                }
            }
        }
        for (Member member : this.members.values()) {
            if (budget <= 0) {
                return;
            }
            if (!this.ours(member)) {
                this.markStale();
            } else if (!member.unchanged() && !(member.be instanceof FreightCrateBlockEntity && open(server, member.be))) {
                budget -= this.file(member, budget);
            }
        }
    }

    /** Whether a player has this crate's screen open: what they put in waits until they close it. */
    private static boolean open(ServerLevel server, StorageBlockEntity crate) {
        for (ServerPlayer player : server.players()) {
            if (player.containerMenu instanceof StorageMenu menu && menu.storage() == crate) {
                return true;
            }
        }
        return false;
    }

    /** Files what arrived in {@code member} since the last look, at most {@code budget} items. Returns the amount. */
    private int file(Member member, int budget) {
        KindCounts now = member.read();
        KindCounts base = member.baseline();
        if (base == null) {
            member.adopt(now, true);
            return 0;
        }
        int used = 0;
        Map<ItemStack, Integer> waiting = new java.util.IdentityHashMap<>();
        for (KindCounts.Kind kind : now.all()) {
            int had = base.count(kind.template);
            int arrived = kind.count - had;
            LinkerRules.Source source = source(member, had);
            if (arrived <= 0 || source == null || !member.letsOut()) {
                continue;
            }
            int offer = Math.min(arrived, budget - used);
            int moved = offer <= 0 ? 0 : this.route(member, kind.template, offer, source);
            used += moved;
            if (moved == offer && moved < arrived) {
                waiting.put(kind.template, had);
            }
        }
        KindCounts after = used > 0 ? member.read() : now;
        for (Map.Entry<ItemStack, Integer> entry : waiting.entrySet()) {
            KindCounts.Kind kind = after.find(entry.getKey());
            if (kind != null) {
                kind.count = entry.getValue();
            }
        }
        member.adopt(after, waiting.isEmpty());
        return used;
    }

    /** Where an arrival in {@code member} may be filed from, or null when it belongs there. */
    @Nullable
    private static LinkerRules.Source source(Member member, int had) {
        if (member.be instanceof BulkBinBlockEntity bin) {
            return had > 0 || bin.locked() ? null : LinkerRules.Source.BIN_NEW;
        }
        return had > 0 ? LinkerRules.Source.CRATE_HELD : LinkerRules.Source.CRATE_NEW;
    }

    /**
     * Files up to {@code amount} of {@code kind}, best place first. With {@code from}, each amount is taken out of it
     * as soon as its new place has it; without, the caller takes the returned amount from where it was.
     */
    private int route(@Nullable Member from, ItemStack kind, int amount, LinkerRules.Source source) {
        int moved = 0;
        for (LinkerRules.Rank rank : LinkerRules.Rank.values()) {
            if (!source.mayGoTo(rank)) {
                break;
            }
            for (Member member : this.members.values()) {
                if (moved >= amount) {
                    return moved;
                }
                if (member == from || !this.ours(member) || member.rank(kind) != rank) {
                    continue;
                }
                int n = member.insert(kind, amount - moved);
                if (n > 0) {
                    if (from != null) {
                        from.remove(kind, n);
                    }
                    moved += n;
                }
            }
        }
        return moved;
    }

    /**
     * A player's hand on the linker, or on a joined bin that has no use for what they hold: files the stack
     * (shrinking it). Returns the amount.
     *
     * @param beside the bin they used, or null for the linker itself
     */
    public int fileHeld(ItemStack stack, @Nullable StorageBlockEntity beside) {
        if (this.state != State.WORKING || stack.isEmpty() || StorageComponents.refusedInStorage(stack)) {
            return 0;
        }
        Member used = beside == null ? null : this.members.get(beside.getBlockPos());
        int moved = 0;
        ItemStack kind = stack.copyWithCount(1);
        LinkerRules.Source source = beside == null ? LinkerRules.Source.LINKER : LinkerRules.Source.HAND;
        for (LinkerRules.Rank rank : LinkerRules.Rank.values()) {
            if (!source.mayGoTo(rank)) {
                break;
            }
            for (Member member : this.members.values()) {
                if (!stack.isEmpty() && member != used && this.ours(member) && member.rank(kind) == rank) {
                    int n = member.insert(kind, stack.getCount());
                    stack.shrink(n);
                    moved += n;
                }
            }
        }
        return moved;
    }

    /** Whether some joined container would take at least one of {@code stack} from the linker. */
    private boolean hasPlace(ItemStack stack) {
        if (this.state != State.WORKING) {
            return false;
        }
        for (Member member : this.members.values()) {
            if (this.ours(member) && LinkerRules.Source.LINKER.mayGoTo(member.rank(stack)) && member.hasRoom(stack)) {
                return true;
            }
        }
        return false;
    }

    // ============================================================================================
    // Container: the linker's own slots (in only)
    // ============================================================================================

    @Override
    public int getContainerSize() {
        return this.intake.size();
    }

    @Override
    public boolean isEmpty() {
        for (ItemStack stack : this.intake) {
            if (!stack.isEmpty()) {
                return false;
            }
        }
        return true;
    }

    @Override
    public ItemStack getItem(int slot) {
        return slot >= 0 && slot < this.intake.size() ? this.intake.get(slot) : ItemStack.EMPTY;
    }

    @Override
    public ItemStack removeItem(int slot, int amount) {
        ItemStack out = ContainerHelper.removeItem(this.intake, slot, amount);
        if (!out.isEmpty()) {
            this.setChanged();
        }
        return out;
    }

    @Override
    public ItemStack removeItemNoUpdate(int slot) {
        return ContainerHelper.takeItem(this.intake, slot);
    }

    @Override
    public void setItem(int slot, ItemStack stack) {
        if (slot >= 0 && slot < this.intake.size()) {
            this.intake.set(slot, stack);
            this.setChanged();
        }
    }

    /** Automation puts in only what has a place to go, one slot per kind, so nothing piles up here. */
    @Override
    public boolean canPlaceItem(int slot, ItemStack stack) {
        if (slot < 0 || slot >= this.intake.size() || StorageComponents.refusedInStorage(stack)) {
            return false;
        }
        for (int i = 0; i < this.intake.size(); i++) {
            if (i != slot && !this.intake.get(i).isEmpty() && Stacks.same(this.intake.get(i), stack)) {
                return false;
            }
        }
        return this.hasPlace(stack);
    }

    @Override
    public boolean stillValid(Player player) {
        return Container.stillValidBlockEntity(this, player);
    }

    @Override
    public void clearContent() {
        this.intake.clear();
        this.setChanged();
    }

    @Override
    public int[] getSlotsForFace(Direction side) {
        return this.sideConfig.itemSlotsForFace(side);
    }

    @Override
    public boolean canPlaceItemThroughFace(int slot, ItemStack stack, @Nullable Direction side) {
        return this.canPlaceItem(slot, stack) && (side == null || this.sideConfig.canInsertItem(slot, side));
    }

    @Override
    public boolean canTakeItemThroughFace(int slot, ItemStack stack, Direction side) {
        return false;
    }

    // ============================================================================================
    // Kept on the item: the nine slots, then the modules
    // ============================================================================================

    private CrateContents contents() {
        List<CrateContents.Entry> entries = new ArrayList<>();
        for (int i = 0; i < this.intake.size(); i++) {
            if (!this.intake.get(i).isEmpty()) {
                entries.add(new CrateContents.Entry(i, this.intake.get(i).copy()));
            }
        }
        for (int i = 0; i < this.upgrades.slots(); i++) {
            if (!this.upgrades.getStack(i).isEmpty()) {
                entries.add(new CrateContents.Entry(LinkerRules.INTAKE_SLOTS + i, this.upgrades.getStack(i).copy()));
            }
        }
        return new CrateContents(entries, List.of());
    }

    private void applyContents(@Nullable CrateContents contents) {
        this.intake.clear();
        for (int i = 0; i < this.upgrades.slots(); i++) {
            this.upgrades.items().set(i, ItemStack.EMPTY);
        }
        if (contents != null) {
            for (CrateContents.Entry entry : contents.items()) {
                int slot = entry.slot();
                if (slot >= 0 && slot < LinkerRules.INTAKE_SLOTS) {
                    this.intake.set(slot, entry.stack().copy());
                } else if (slot >= 0 && slot < LinkerRules.INTAKE_SLOTS + this.upgrades.slots()) {
                    this.upgrades.items().set(slot - LinkerRules.INTAKE_SLOTS, entry.stack().copy());
                }
            }
        }
        this.setChanged();
        this.markStale();
    }

    @Override
    public ItemStack toItem() {
        ItemStack stack = new ItemStack(ModBlocks.BIN_LINKER.get());
        StorageComponents.setCrate(stack, this.contents());
        return stack;
    }

    @Override
    public boolean hasContents() {
        return !this.contents().isEmpty();
    }

    @Override
    public void readItem(ItemStack stack) {
        this.applyContents(StorageComponents.crate(stack));
    }

    //? if >=1.20.5 {
    @Override
    protected void collectImplicitComponents(DataComponentMap.Builder components) {
        super.collectImplicitComponents(components);
        CrateContents contents = this.contents();
        if (!contents.isEmpty()) {
            components.set(za.co.neroland.nerostorage.registry.ModDataComponents.CRATE_CONTENTS.get(), contents);
        }
    }
    //?}

    //? if >=1.21.5 {
    @Override
    protected void applyImplicitComponents(DataComponentGetter components) {
        super.applyImplicitComponents(components);
        this.applyContents(components.get(za.co.neroland.nerostorage.registry.ModDataComponents.CRATE_CONTENTS.get()));
    }
    //?} else if >=1.20.5 {
    /*@Override
    protected void applyImplicitComponents(net.minecraft.world.level.block.entity.BlockEntity.DataComponentInput components) {
        super.applyImplicitComponents(components);
        this.applyContents(components.get(za.co.neroland.nerostorage.registry.ModDataComponents.CRATE_CONTENTS.get()));
    }
    *///?}

    // ============================================================================================
    // Persistence
    // ============================================================================================

    @Override
    protected void writeData(ValueOutput output) {
        output.putBoolean(ENABLED_KEY, this.enabled);
        List<CrateContents.Entry> entries = new ArrayList<>();
        for (int i = 0; i < this.intake.size(); i++) {
            if (!this.intake.get(i).isEmpty()) {
                entries.add(new CrateContents.Entry(i, this.intake.get(i)));
            }
        }
        output.store(INTAKE_KEY, ENTRIES, entries);
        if (!this.approved.isEmpty()) {
            output.store(APPROVED_KEY, Codec.LONG.listOf(), List.copyOf(this.approved));
            output.store(AT_KEY, Codec.LONG, this.worldPosition.asLong());
        }
        this.upgrades.save(output);
        this.sideConfig.save(output);
    }

    @Override
    protected void readData(ValueInput input) {
        this.enabled = input.getBooleanOr(ENABLED_KEY, true);
        this.intake.clear();
        for (CrateContents.Entry entry : input.read(INTAKE_KEY, ENTRIES).orElse(List.of())) {
            if (entry.slot() >= 0 && entry.slot() < this.intake.size()) {
                this.intake.set(entry.slot(), entry.stack());
            }
        }
        this.approved.clear();
        // Carried elsewhere on a dolly: the old approvals say nothing about the new place.
        if (input.read(AT_KEY, Codec.LONG).orElse(Long.MIN_VALUE) == this.worldPosition.asLong()) {
            this.approved.addAll(new HashSet<>(input.read(APPROVED_KEY, Codec.LONG.listOf()).orElse(List.of())));
        }
        this.upgrades.load(input);
        this.sideConfig.load(input);
        this.markStale();
    }
}
