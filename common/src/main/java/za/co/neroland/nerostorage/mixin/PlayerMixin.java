package za.co.neroland.nerostorage.mixin;

import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import za.co.neroland.nerostorage.pack.BackContainer;
import za.co.neroland.nerostorage.pack.BackSlots;
import za.co.neroland.nerostorage.pack.PackHolder;
import za.co.neroland.nerostorage.pack.PackRuntime;

/**
 * Gives every player the back slot ({@link PackHolder}): a one-slot container and the unlock flag, saved with the
 * player's own data next to the vanilla inventory (so it follows relogs and dimension changes), plus one synced byte
 * (worn tier and unlock flag) every client reads to draw the pack on its wearer.
 *
 * <p>Targets by line: {@code defineSynchedData(SynchedEntityData.Builder)} from 1.20.5, {@code defineSynchedData()}
 * below; {@code add/readAdditionalSaveData(ValueOutput/ValueInput)} from 1.21.6, {@code (CompoundTag)} below (wrapped
 * in Core's {@code data.compat} value classes).
 */
@Mixin(Player.class)
abstract class PlayerMixin implements PackHolder {

    @Unique
    private static final EntityDataAccessor<Byte> NEROSTORAGE$BACK =
            SynchedEntityData.defineId(Player.class, EntityDataSerializers.BYTE);

    @Unique
    private SimpleContainer nerostorage$backSlot;

    @Unique
    private boolean nerostorage$unlocked;

    @Unique
    private PackRuntime nerostorage$runtime;

    @Override
    public PackRuntime nerostorage$runtime() {
        if (this.nerostorage$runtime == null) {
            this.nerostorage$runtime = new PackRuntime();
        }
        return this.nerostorage$runtime;
    }

    @Override
    public SimpleContainer nerostorage$back() {
        if (this.nerostorage$backSlot == null) {
            this.nerostorage$backSlot = new BackContainer((Player) (Object) this);
        }
        return this.nerostorage$backSlot;
    }

    @Override
    public boolean nerostorage$backUnlocked() {
        return this.nerostorage$unlocked;
    }

    @Override
    public void nerostorage$setBackUnlocked(boolean unlocked) {
        this.nerostorage$unlocked = unlocked;
    }

    @Override
    public byte nerostorage$backSync() {
        return ((Player) (Object) this).getEntityData().get(NEROSTORAGE$BACK);
    }

    @Override
    public void nerostorage$setBackSync(byte value) {
        ((Player) (Object) this).getEntityData().set(NEROSTORAGE$BACK, value);
    }

    //? if >=1.20.5 {
    @Inject(method = "defineSynchedData", at = @At("TAIL"))
    private void nerostorage$defineBack(SynchedEntityData.Builder builder, CallbackInfo ci) {
        builder.define(NEROSTORAGE$BACK, (byte) 0);
    }
    //?} else {
    /*@Inject(method = "defineSynchedData", at = @At("TAIL"))
    private void nerostorage$defineBack(CallbackInfo ci) {
        ((Player) (Object) this).getEntityData().define(NEROSTORAGE$BACK, (byte) 0);
    }
    *///?}

    //? if >=1.21.6 {
    @Inject(method = "addAdditionalSaveData", at = @At("TAIL"))
    private void nerostorage$saveBack(ValueOutput output, CallbackInfo ci) {
        BackSlots.save(this, output);
    }

    @Inject(method = "readAdditionalSaveData", at = @At("TAIL"))
    private void nerostorage$loadBack(ValueInput input, CallbackInfo ci) {
        BackSlots.load((Player) (Object) this, input);
    }
    //?} else {
    /*@Inject(method = "addAdditionalSaveData", at = @At("TAIL"))
    private void nerostorage$saveBack(net.minecraft.nbt.CompoundTag tag, CallbackInfo ci) {
        BackSlots.save(this, ValueOutput.of(tag, ((Player) (Object) this).level().registryAccess()));
    }

    @Inject(method = "readAdditionalSaveData", at = @At("TAIL"))
    private void nerostorage$loadBack(net.minecraft.nbt.CompoundTag tag, CallbackInfo ci) {
        Player self = (Player) (Object) this;
        BackSlots.load(self, ValueInput.of(tag, self.level().registryAccess()));
    }
    *///?}
}
