package za.co.neroland.nerostorage.content;

import java.util.ArrayList;
import java.util.List;

import com.mojang.datafixers.util.Pair;
import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.DynamicOps;
import com.mojang.serialization.ListBuilder;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import net.minecraft.world.item.ItemStack;

/**
 * What a broken Freight Crate keeps, carried on its item as {@code nerostorage:crate_contents}: the occupied slots
 * and the locked slot indices. Items only, no identity. A slot entry that fails to decode (an item a removed mod
 * owned) is skipped rather than failing the whole crate.
 */
public record CrateContents(List<Entry> items, List<Integer> locks) {

    /** One occupied slot. */
    public record Entry(int slot, ItemStack stack) {
        public static final Codec<Entry> CODEC = RecordCodecBuilder.create(i -> i.group(
                Codec.intRange(0, 255).fieldOf("slot").forGetter(Entry::slot),
                ItemStack.CODEC.fieldOf("item").forGetter(Entry::stack)).apply(i, Entry::new));

        @Override
        public boolean equals(Object other) {
            return other instanceof Entry e && e.slot == this.slot && ItemStack.matches(e.stack, this.stack);
        }

        @Override
        public int hashCode() {
            return 31 * this.slot + this.stack.getCount();
        }
    }

    /** A list codec that drops entries it cannot read instead of failing the list. */
    public static <T> Codec<List<T>> lenientList(Codec<T> element) {
        return new Codec<>() {
            @Override
            public <O> DataResult<Pair<List<T>, O>> decode(DynamicOps<O> ops, O input) {
                return ops.getList(input).map(entries -> {
                    List<T> out = new ArrayList<>();
                    entries.accept(entry -> element.parse(ops, entry).result().ifPresent(out::add));
                    return Pair.of(out, ops.empty());
                });
            }

            @Override
            public <O> DataResult<O> encode(List<T> input, DynamicOps<O> ops, O prefix) {
                ListBuilder<O> builder = ops.listBuilder();
                for (T value : input) {
                    element.encodeStart(ops, value).result().ifPresent(builder::add);
                }
                return builder.build(prefix);
            }
        };
    }

    public static final CrateContents EMPTY = new CrateContents(List.of(), List.of());

    public static final Codec<CrateContents> CODEC = RecordCodecBuilder.create(i -> i.group(
            lenientList(Entry.CODEC).optionalFieldOf("items", List.of()).forGetter(CrateContents::items),
            Codec.INT.listOf().optionalFieldOf("locks", List.of()).forGetter(CrateContents::locks))
            .apply(i, CrateContents::new));

    public CrateContents {
        items = List.copyOf(items);
        locks = List.copyOf(locks);
    }

    public boolean isEmpty() {
        return this.items.isEmpty() && this.locks.isEmpty();
    }

    /** Total item count (for the tooltip). */
    public int itemCount() {
        int n = 0;
        for (Entry e : this.items) {
            n += e.stack().getCount();
        }
        return n;
    }
}
