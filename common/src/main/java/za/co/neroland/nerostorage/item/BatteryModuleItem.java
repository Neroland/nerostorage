package za.co.neroland.nerostorage.item;

import java.util.function.Consumer;

import org.jetbrains.annotations.Nullable;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;

import za.co.neroland.nerolandcore.energy.ItemEnergyLookup;
import za.co.neroland.nerolandcore.energy.NeroEnergyStorage;

import za.co.neroland.nerostorage.config.NeroStorageConfig;
import za.co.neroland.nerostorage.content.StorageComponents;
import za.co.neroland.nerostorage.storage.BatteryRules;
import za.co.neroland.nerostorage.storage.PackModuleKind;

/**
 * The Battery Module: a pack module that holds Nero energy on the item itself. What it does while its pack is worn or
 * docked is in {@code pack.PackBattery}; loose, any Nero charger fills it through Core's {@link ItemEnergyLookup}.
 */
public class BatteryModuleItem extends PackModuleItem {

    private static final int BAR_COLOUR = 0x3FB6C8;

    public BatteryModuleItem(Properties properties) {
        super(PackModuleKind.BATTERY, properties);
    }

    /** Registers the module with Core's item energy lookup (common init step 5). */
    public static void registerEnergy() {
        ItemEnergyLookup.register(BatteryModuleItem::energy);
    }

    /** The module's energy view, over the item's own component; the charger decides its own rate. */
    @Nullable
    private static NeroEnergyStorage energy(ItemStack stack) {
        return stack.getItem() instanceof BatteryModuleItem && stack.getCount() == 1 ? new View(stack) : null;
    }

    @Override
    public boolean isBarVisible(ItemStack stack) {
        return true;
    }

    @Override
    public int getBarWidth(ItemStack stack) {
        return BatteryRules.bar(StorageComponents.batteryCharge(stack), NeroStorageConfig.batteryCapacity(),
                BatteryRules.BAR_WIDTH);
    }

    @Override
    public int getBarColor(ItemStack stack) {
        return BAR_COLOUR;
    }

    @Override
    protected void details(ItemStack stack, Consumer<Component> out) {
        out.accept(Component.translatable("tooltip.nerostorage.battery_module.charge",
                String.format(java.util.Locale.ROOT, "%,d", StorageComponents.batteryCharge(stack)),
                String.format(java.util.Locale.ROOT, "%,d", NeroStorageConfig.batteryCapacity()))
                .withStyle(ChatFormatting.AQUA));
    }

    private record View(ItemStack stack) implements NeroEnergyStorage {

        @Override
        public long getAmount() {
            return StorageComponents.batteryCharge(this.stack);
        }

        @Override
        public long getCapacity() {
            return NeroStorageConfig.batteryCapacity();
        }

        @Override
        public long insert(long maxAmount, boolean simulate) {
            long stored = this.getAmount();
            long moved = Math.max(0L, Math.min(maxAmount, BatteryRules.room(stored, this.getCapacity())));
            if (moved > 0 && !simulate) {
                StorageComponents.setBatteryCharge(this.stack, stored + moved);
            }
            return moved;
        }

        @Override
        public long extract(long maxAmount, boolean simulate) {
            long stored = this.getAmount();
            long moved = Math.max(0L, Math.min(maxAmount, stored));
            if (moved > 0 && !simulate) {
                StorageComponents.setBatteryCharge(this.stack, stored - moved);
            }
            return moved;
        }
    }
}
