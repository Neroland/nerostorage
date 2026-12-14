package za.co.neroland.nerostorage.mixin;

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
 * player's own data next to the vanilla inventory (so it follows relogs and dimension changes), plus the back-state
 * byte (worn tier and unlock flag) every client reads to draw the pack on its wearer. That byte is a plain field kept
 * in step by NeroStorage's own {@code BackState} payload, not synced entity data: NeoForge refuses synced data added to
 * {@code Player} by another mod, and the payload needs no shared accessor id across mods.
 *
 * <p>Targets by line: {@code add/readAdditionalSaveData(ValueOutput/ValueInput)} from 1.21.6, {@code (CompoundTag)}
 * below (wrapped in Core's {@code data.compat} value classes).
 */
@Mixin(Player.class)
abstract class PlayerMixin implements PackHolder {

    @Unique
    private SimpleContainer nerostorage$backSlot;

    @Unique
    private boolean nerostorage$unlocked;

    @Unique
    private PackRuntime nerostorage$runtime;

    @Unique
    private byte nerostorage$backState;

    @Unique
    private int nerostorage$backColour;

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
        return this.nerostorage$backState;
    }

    @Override
    public void nerostorage$setBackSync(byte value) {
        this.nerostorage$backState = value;
    }

    @Override
    public int nerostorage$backColour() {
        return this.nerostorage$backColour;
    }

    @Override
    public void nerostorage$setBackColour(int colour) {
        this.nerostorage$backColour = colour;
    }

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
