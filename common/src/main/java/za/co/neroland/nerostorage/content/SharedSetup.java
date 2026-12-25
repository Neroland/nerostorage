package za.co.neroland.nerostorage.content;

import java.util.List;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

/**
 * What a broken Drop Box or Supply Cache remembers beside its contents: the kit a cache hands out, the wait between
 * two kits and whether a hopper below a Drop Box may empty it. The owner is never on the item: whoever places it owns
 * it.
 */
public record SharedSetup(List<CrateContents.Entry> kit, int waitIndex, boolean hopperOut) {

    public static final Codec<SharedSetup> CODEC = RecordCodecBuilder.create(i -> i.group(
            CrateContents.lenientList(CrateContents.Entry.CODEC).optionalFieldOf("kit", List.of())
                    .forGetter(SharedSetup::kit),
            Codec.INT.fieldOf("wait").forGetter(SharedSetup::waitIndex),
            Codec.BOOL.optionalFieldOf("hopper_out", false).forGetter(SharedSetup::hopperOut))
            .apply(i, SharedSetup::new));

    public SharedSetup {
        kit = List.copyOf(kit);
    }
}
