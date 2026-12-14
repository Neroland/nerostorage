package za.co.neroland.nerostorage.content;

import java.util.List;
import java.util.Optional;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import net.minecraft.world.item.ItemStack;

/**
 * What a broken Bulk Bin keeps, carried on its item as {@code nerostorage:bin_contents}: the stored item (one, as a
 * template), how many, whether the bin is locked to it, and the modules in its upgrade slots. Items only.
 */
public record BinContents(Optional<ItemStack> template, int count, boolean locked, List<CrateContents.Entry> modules) {

    public static final BinContents EMPTY = new BinContents(Optional.empty(), 0, false, List.of());

    public static final Codec<BinContents> CODEC = RecordCodecBuilder.create(i -> i.group(
            ItemStack.CODEC.optionalFieldOf("item").forGetter(BinContents::template),
            Codec.intRange(0, Integer.MAX_VALUE).optionalFieldOf("count", 0).forGetter(BinContents::count),
            Codec.BOOL.optionalFieldOf("locked", false).forGetter(BinContents::locked),
            CrateContents.lenientList(CrateContents.Entry.CODEC).optionalFieldOf("modules", List.of())
                    .forGetter(BinContents::modules))
            .apply(i, BinContents::new));

    public BinContents {
        modules = List.copyOf(modules);
        template = template.filter(s -> !s.isEmpty()).map(s -> s.copyWithCount(1));
    }

    public boolean isEmpty() {
        return this.count <= 0 && !this.locked && this.modules.isEmpty();
    }

    @Override
    public boolean equals(Object other) {
        if (!(other instanceof BinContents b) || b.count != this.count || b.locked != this.locked
                || !b.modules.equals(this.modules) || b.template.isPresent() != this.template.isPresent()) {
            return false;
        }
        return this.template.isEmpty() || ItemStack.matches(b.template.get(), this.template.get());
    }

    @Override
    public int hashCode() {
        return 31 * this.count + (this.locked ? 1 : 0) + 7 * this.modules.size();
    }
}
