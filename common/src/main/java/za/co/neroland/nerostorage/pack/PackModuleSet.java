package za.co.neroland.nerostorage.pack;

import java.util.ArrayList;
import java.util.Collections;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

import org.jetbrains.annotations.Nullable;

import net.minecraft.world.item.ItemStack;

import za.co.neroland.nerolandcore.upgrade.UpgradeModules;
import za.co.neroland.nerolandcore.upgrade.UpgradeType;

import za.co.neroland.nerostorage.content.CrateContents;
import za.co.neroland.nerostorage.content.PackModules;
import za.co.neroland.nerostorage.content.Stacks;
import za.co.neroland.nerostorage.content.StorageComponents;
import za.co.neroland.nerostorage.item.PackModuleItem;
import za.co.neroland.nerostorage.storage.FilterRules;
import za.co.neroland.nerostorage.storage.PackModuleKind;
import za.co.neroland.nerostorage.storage.PackModuleRules;
import za.co.neroland.nerostorage.storage.PackTier;

/**
 * A worn pack's modules as the module ticker and the pickup hook read them: which kinds are active (only the slots the
 * tier has), how many Core Speed and Range Modules, and the two filters' keys. Built once per change of the
 * {@code pack_modules} value and cached by identity, so a tick costs a reference compare.
 */
public final class PackModuleSet {

    public static final PackModuleSet NONE = new PackModuleSet(PackModules.EMPTY, null);

    private final PackModules source;
    private final List<PackModuleKind> kinds;
    private final Map<PackModuleKind, CrateContents.Entry> entries = new EnumMap<>(PackModuleKind.class);
    private final List<FilterRules.Key> pickup;
    private final List<FilterRules.Key> voids;

    private PackModuleSet(PackModules source, @Nullable PackTier tier) {
        this.source = source;
        List<PackModuleKind> fitted = new ArrayList<>();
        if (tier != null) {
            for (CrateContents.Entry entry : source.modules()) {
                PackModuleKind kind = kindOf(entry.stack());
                if (kind != null && PackModuleRules.active(tier, entry.slot())
                        && PackModuleRules.mayInstall(kind, fitted)) {
                    fitted.add(kind);
                    this.entries.putIfAbsent(kind, entry);
                }
            }
        }
        this.kinds = Collections.unmodifiableList(fitted);
        this.pickup = keys(source.pickup());
        this.voids = keys(source.voids());
    }

    public static PackModuleSet of(PackModules modules, @Nullable PackTier tier) {
        return modules == PackModules.EMPTY ? NONE : new PackModuleSet(modules, tier);
    }

    private static List<FilterRules.Key> keys(List<CrateContents.Entry> entries) {
        List<FilterRules.Key> keys = new ArrayList<>();
        for (int i = 0; i < entries.size() && keys.size() < PackModuleRules.FILTER_SLOTS; i++) {
            ItemStack stack = entries.get(i).stack();
            if (!stack.isEmpty()) {
                keys.add(Stacks.filterKey(stack));
            }
        }
        return Collections.unmodifiableList(keys);
    }

    /** The module kind of a stack: one of NeroStorage's seven, Core's Speed or Range Module, or {@code null}. */
    @Nullable
    public static PackModuleKind kindOf(ItemStack stack) {
        if (stack.isEmpty()) {
            return null;
        }
        if (stack.getItem() instanceof PackModuleItem module) {
            return module.kind();
        }
        UpgradeType type = UpgradeModules.typeOf(stack);
        if (type == UpgradeType.SPEED) {
            return PackModuleKind.SPEED;
        }
        if (type == UpgradeType.RANGE) {
            return PackModuleKind.RANGE;
        }
        return null;
    }

    /** The module of a kind fitted to a pack item, or an empty stack; for display only. */
    public static ItemStack fitted(ItemStack pack, PackModuleKind kind) {
        for (CrateContents.Entry entry : StorageComponents.modules(pack).modules()) {
            if (kindOf(entry.stack()) == kind) {
                return entry.stack();
            }
        }
        return ItemStack.EMPTY;
    }

    public PackModules source() {
        return this.source;
    }

    /** The first active module of a kind with its slot, or null. Its stack is shared: never change it. */
    @Nullable
    public CrateContents.Entry entry(PackModuleKind kind) {
        return this.entries.get(kind);
    }

    public boolean has(PackModuleKind kind) {
        return this.kinds.contains(kind);
    }

    public int count(PackModuleKind kind) {
        return PackModuleRules.count(this.kinds, kind);
    }

    public boolean magnetOn() {
        return this.has(PackModuleKind.MAGNET) && this.source.magnet();
    }

    public List<FilterRules.Key> pickupKeys() {
        return this.pickup;
    }

    public List<FilterRules.Key> voidKeys() {
        return this.voids;
    }

    public FilterRules.Match pickupMatch() {
        return FilterRules.Match.byOrdinal(this.source.pickupMatch());
    }

    public FilterRules.Match voidMatch() {
        FilterRules.Match match = FilterRules.Match.byOrdinal(this.source.voidMatch());
        return match == FilterRules.Match.COMPONENTS ? match : FilterRules.Match.ITEM;
    }
}
