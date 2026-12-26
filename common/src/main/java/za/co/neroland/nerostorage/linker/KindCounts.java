package za.co.neroland.nerostorage.linker;

import java.util.ArrayList;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;

import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

import org.jetbrains.annotations.Nullable;

import za.co.neroland.nerostorage.content.Stacks;

/** How many of each kind of item (item and data) a container holds. Server thread only. */
final class KindCounts {

    /** One kind and its count. */
    static final class Kind {
        final ItemStack template;
        int count;
        /** Free room on the stacks that hold it. */
        int room;

        Kind(ItemStack template, int count, int room) {
            this.template = template;
            this.count = count;
            this.room = room;
        }
    }

    private final Map<Item, List<Kind>> kinds = new IdentityHashMap<>();
    private final List<Kind> order = new ArrayList<>();

    @Nullable
    Kind find(ItemStack stack) {
        List<Kind> same = this.kinds.get(stack.getItem());
        if (same != null) {
            for (Kind kind : same) {
                if (Stacks.same(kind.template, stack)) {
                    return kind;
                }
            }
        }
        return null;
    }

    int count(ItemStack stack) {
        Kind kind = this.find(stack);
        return kind == null ? 0 : kind.count;
    }

    void add(ItemStack stack, int count, int room) {
        Kind kind = this.find(stack);
        if (kind == null) {
            kind = new Kind(stack.copyWithCount(1), 0, 0);
            this.kinds.computeIfAbsent(stack.getItem(), k -> new ArrayList<>()).add(kind);
            this.order.add(kind);
        }
        kind.count += count;
        kind.room += room;
    }

    /** Every kind, in slot order. */
    List<Kind> all() {
        return this.order;
    }
}
