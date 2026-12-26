package za.co.neroland.nerostorage.content;

import java.util.List;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

/**
 * A pack's modules and filters, carried on the pack item as {@code nerostorage:pack_modules}: the module items in its
 * module slots, the ghost entries of the Pickup and Void Filters, and the module settings. Items and switches only,
 * never a player. A smithing upgrade copies it with the contents.
 *
 * @param modules     the fitted module items, by module slot
 * @param pickup      Pickup Filter ghost entries, by filter slot (one item each)
 * @param voids       Void Filter ghost entries, by filter slot (one item each)
 * @param magnet      whether the Magnet Module is switched on
 * @param pickupDeny  whether the Pickup Filter list is a deny list
 * @param pickupMatch the Pickup Filter's {@link za.co.neroland.nerostorage.storage.FilterRules.Match} ordinal
 * @param voidMatch   the Void Filter's match ordinal (item or components only)
 * @param uplink      whether the Uplink Module sends picked-up items
 * @param air         air units held for the Oxygen Reservoir Module
 */
public record PackModules(List<CrateContents.Entry> modules, List<CrateContents.Entry> pickup,
        List<CrateContents.Entry> voids, boolean magnet, boolean pickupDeny, int pickupMatch, int voidMatch,
        boolean uplink, int air) {

    public static final PackModules EMPTY = new PackModules(List.of(), List.of(), List.of(), true, false, 0, 0, true, 0);

    public static final Codec<PackModules> CODEC = RecordCodecBuilder.create(i -> i.group(
            CrateContents.lenientList(CrateContents.Entry.CODEC).optionalFieldOf("modules", List.of())
                    .forGetter(PackModules::modules),
            CrateContents.lenientList(CrateContents.Entry.CODEC).optionalFieldOf("pickup", List.of())
                    .forGetter(PackModules::pickup),
            CrateContents.lenientList(CrateContents.Entry.CODEC).optionalFieldOf("void", List.of())
                    .forGetter(PackModules::voids),
            Codec.BOOL.optionalFieldOf("magnet", true).forGetter(PackModules::magnet),
            Codec.BOOL.optionalFieldOf("pickup_deny", false).forGetter(PackModules::pickupDeny),
            Codec.intRange(0, 3).optionalFieldOf("pickup_match", 0).forGetter(PackModules::pickupMatch),
            Codec.intRange(0, 3).optionalFieldOf("void_match", 0).forGetter(PackModules::voidMatch),
            Codec.BOOL.optionalFieldOf("uplink", true).forGetter(PackModules::uplink),
            Codec.intRange(0, Integer.MAX_VALUE).optionalFieldOf("air", 0).forGetter(PackModules::air))
            .apply(i, PackModules::new));

    public PackModules {
        modules = List.copyOf(modules);
        pickup = List.copyOf(pickup);
        voids = List.copyOf(voids);
    }

    public boolean isEmpty() {
        return this.modules.isEmpty() && this.pickup.isEmpty() && this.voids.isEmpty() && this.magnet
                && !this.pickupDeny && this.pickupMatch == 0 && this.voidMatch == 0 && this.uplink && this.air == 0;
    }

    public PackModules withMagnet(boolean on) {
        return new PackModules(this.modules, this.pickup, this.voids, on, this.pickupDeny, this.pickupMatch,
                this.voidMatch, this.uplink, this.air);
    }

    public PackModules withAir(int units) {
        return new PackModules(this.modules, this.pickup, this.voids, this.magnet, this.pickupDeny, this.pickupMatch,
                this.voidMatch, this.uplink, Math.max(0, units));
    }

    /** The same pack with the charge of the Battery Module in {@code slot} set to {@code charge}. */
    public PackModules withCharge(int slot, long charge) {
        List<CrateContents.Entry> changed = new java.util.ArrayList<>(this.modules.size());
        for (CrateContents.Entry entry : this.modules) {
            if (entry.slot() == slot) {
                net.minecraft.world.item.ItemStack battery = entry.stack().copy();
                StorageComponents.setBatteryCharge(battery, charge);
                changed.add(new CrateContents.Entry(slot, battery));
            } else {
                changed.add(entry);
            }
        }
        return new PackModules(changed, this.pickup, this.voids, this.magnet, this.pickupDeny, this.pickupMatch,
                this.voidMatch, this.uplink, this.air);
    }
}
