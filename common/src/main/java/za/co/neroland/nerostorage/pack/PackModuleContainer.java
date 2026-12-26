package za.co.neroland.nerostorage.pack;

import java.util.ArrayList;
import java.util.List;

import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

import za.co.neroland.nerostorage.content.CrateContents;
import za.co.neroland.nerostorage.content.PackModules;
import za.co.neroland.nerostorage.content.StorageComponents;
import za.co.neroland.nerostorage.item.PackItem;
import za.co.neroland.nerostorage.storage.FilterRules;
import za.co.neroland.nerostorage.storage.PackModuleKind;
import za.co.neroland.nerostorage.storage.PackModuleRules;
import za.co.neroland.nerostorage.storage.PackTier;
import za.co.neroland.nerostorage.storage.VoidRules;

/**
 * An open pack's module tab, server side: the module slots (real items) followed by the nine Pickup Filter and nine
 * Void Filter ghost entries, over the pack stack's {@code nerostorage:pack_modules}. Every change is written straight
 * back to that stack, like {@link PackContainer} does for the contents.
 */
public final class PackModuleContainer extends SimpleContainer {

    private final Player owner;
    private final PackSource source;
    private final ItemStack stack;
    private final PackTier tier;
    private final int modules;
    private boolean magnet = true;
    private boolean pickupDeny;
    private FilterRules.Match pickupMatch = FilterRules.Match.ITEM;
    private FilterRules.Match voidMatch = FilterRules.Match.ITEM;
    private boolean uplink = true;
    private boolean loading;

    private PackModuleContainer(Player owner, PackSource source, ItemStack stack, PackTier tier) {
        super(size(tier));
        this.owner = owner;
        this.source = source;
        this.stack = stack;
        this.tier = tier;
        this.modules = PackModuleRules.slots(tier);
    }

    /** Container size for a tier: its module slots plus both filter lists. */
    public static int size(PackTier tier) {
        return PackModuleRules.slots(tier) + 2 * PackModuleRules.FILTER_SLOTS;
    }

    public static PackModuleContainer open(Player owner, PackSource source, ItemStack stack, PackTier tier) {
        PackModuleContainer container = new PackModuleContainer(owner, source, stack, tier);
        container.loading = true;
        PackModules data = StorageComponents.modules(stack);
        boolean spilled = false;
        for (CrateContents.Entry entry : data.modules()) {
            if (entry.slot() < container.modules && container.getItem(entry.slot()).isEmpty()) {
                container.setItem(entry.slot(), entry.stack().copy());
            } else {
                // Only edited data gets here: never lose a module item.
                source.spill(owner, entry.stack().copy());
                spilled = true;
            }
        }
        load(container, data.pickup(), container.pickupStart());
        load(container, data.voids(), container.voidStart());
        container.magnet = data.magnet();
        container.pickupDeny = data.pickupDeny();
        container.pickupMatch = FilterRules.Match.byOrdinal(data.pickupMatch());
        container.voidMatch = VoidRules.allowedMode(FilterRules.Match.byOrdinal(data.voidMatch()))
                ? FilterRules.Match.byOrdinal(data.voidMatch()) : FilterRules.Match.ITEM;
        container.uplink = data.uplink();
        container.loading = false;
        if (spilled) {
            container.save();
        }
        return container;
    }

    private static void load(PackModuleContainer container, List<CrateContents.Entry> entries, int start) {
        for (CrateContents.Entry entry : entries) {
            if (entry.slot() >= 0 && entry.slot() < PackModuleRules.FILTER_SLOTS) {
                container.setItem(start + entry.slot(), entry.stack().copyWithCount(1));
            }
        }
    }

    public int moduleSlots() {
        return this.modules;
    }

    public int pickupStart() {
        return this.modules;
    }

    public int voidStart() {
        return this.modules + PackModuleRules.FILTER_SLOTS;
    }

    /** The settings word the menu syncs: see {@link #encode}. */
    public int settings() {
        return encode(this.magnet, this.pickupDeny, this.pickupMatch, this.voidMatch, this.uplink);
    }

    /** Bit 0 magnet on, bit 1 deny list, bits 2-3 pickup match, bits 4-5 void match, bit 6 uplink on. */
    public static int encode(boolean magnet, boolean deny, FilterRules.Match pickup, FilterRules.Match voids,
            boolean uplink) {
        return (magnet ? 1 : 0) | (deny ? 2 : 0) | (pickup.ordinal() << 2) | (voids.ordinal() << 4)
                | (uplink ? 64 : 0);
    }

    public void toggleUplink() {
        this.uplink = !this.uplink;
        this.setChanged();
    }

    /** The pack stack this view writes to. */
    public ItemStack stack() {
        return this.stack;
    }

    /** The first module slot holding a kind, or -1. */
    public int find(PackModuleKind kind) {
        for (int i = 0; i < this.modules; i++) {
            if (PackModuleSet.kindOf(this.getItem(i)) == kind) {
                return i;
            }
        }
        return -1;
    }

    public void toggleMagnet() {
        this.magnet = !this.magnet;
        this.setChanged();
    }

    public void togglePickupDeny() {
        this.pickupDeny = !this.pickupDeny;
        this.setChanged();
    }

    public void cyclePickupMatch() {
        this.pickupMatch = this.pickupMatch.next();
        this.setChanged();
    }

    public void cycleVoidMatch() {
        this.voidMatch = VoidRules.nextMode(this.voidMatch);
        this.setChanged();
    }

    /** Sets (one of {@code carried}) or clears a ghost filter entry. */
    public void setGhost(int index, ItemStack carried) {
        if (index < this.pickupStart() || index >= this.getContainerSize()) {
            return;
        }
        this.setItem(index, carried.isEmpty() ? ItemStack.EMPTY : carried.copyWithCount(1));
    }

    @Override
    public int getMaxStackSize() {
        return 1;
    }

    @Override
    public boolean stillValid(Player player) {
        return (this.source.shared() || player == this.owner) && player.isAlive() && this.source.current(player) == this.stack
                && this.stack.getItem() instanceof PackItem pack && pack.tier() == this.tier;
    }

    @Override
    public void setChanged() {
        super.setChanged();
        if (!this.loading) {
            this.save();
        }
    }

    private void save() {
        List<CrateContents.Entry> fitted = new ArrayList<>();
        for (int i = 0; i < this.modules; i++) {
            if (!this.getItem(i).isEmpty()) {
                fitted.add(new CrateContents.Entry(i, this.getItem(i).copy()));
            }
        }
        // The air is not edited here: the module ticker may have changed it while the screen was open.
        int air = StorageComponents.modules(this.stack).air();
        StorageComponents.setModules(this.stack, new PackModules(fitted, ghosts(this.pickupStart()),
                ghosts(this.voidStart()), this.magnet, this.pickupDeny, this.pickupMatch.ordinal(),
                this.voidMatch.ordinal(), this.uplink, air));
        this.source.changed();
        if (!fitted.isEmpty() && this.owner instanceof net.minecraft.server.level.ServerPlayer player) {
            za.co.neroland.nerostorage.progression.StorageMilestones.record(player, za.co.neroland.nerostorage.progression.StorageMilestones.FIRST_MODULE);
        }
    }

    private List<CrateContents.Entry> ghosts(int start) {
        List<CrateContents.Entry> out = new ArrayList<>();
        for (int i = 0; i < PackModuleRules.FILTER_SLOTS; i++) {
            ItemStack ghost = this.getItem(start + i);
            if (!ghost.isEmpty()) {
                out.add(new CrateContents.Entry(i, ghost.copyWithCount(1)));
            }
        }
        return out;
    }
}
