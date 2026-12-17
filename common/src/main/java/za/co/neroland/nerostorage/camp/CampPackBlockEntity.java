package za.co.neroland.nerostorage.camp;

import java.util.List;

import com.mojang.serialization.Codec;

import net.minecraft.core.BlockPos;
import net.minecraft.world.Containers;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;

import za.co.neroland.nerostorage.content.CrateContents;
import za.co.neroland.nerostorage.item.PackItem;
import za.co.neroland.nerostorage.registry.ModBlockEntities;
import za.co.neroland.nerostorage.station.DockedPack;

/**
 * A pitched camp's pack: holds the very pack stack that was pitched (contents, modules and colour on it) and the id
 * of its camp row in the pack record store, which says who pitched it. No automation reaches it. If the block is
 * removed any other way than packing the camp up (a creative break, a command), the pack drops where it stood.
 */
public class CampPackBlockEntity extends BlockEntity {

    private static final String PACK_KEY = "pack";
    private static final String CAMP_KEY = "camp";
    private static final String GALLERY_KEY = "gallery";
    private static final Codec<List<CrateContents.Entry>> PACK_CODEC =
            CrateContents.lenientList(CrateContents.Entry.CODEC);

    private final DockedPack pack = new DockedPack(this);
    private long camp;
    private boolean gallery;
    private boolean packedUp;

    public CampPackBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.CAMP_PACK.get(), pos, state);
    }

    public DockedPack pack() {
        return this.pack;
    }

    /** The camp row id in the pack record store (0 = none: open to everyone). */
    public long camp() {
        return this.camp;
    }

    public boolean isGallery() {
        return this.gallery;
    }

    /** Fills a newly pitched camp. */
    public void pitch(ItemStack stack, long camp, boolean gallery) {
        this.pack.set(stack.getItem() instanceof PackItem ? stack : ItemStack.EMPTY);
        this.camp = camp;
        this.gallery = gallery;
        this.setChanged();
    }

    /** Takes the pack out for packing up; the removal that follows drops nothing. */
    public ItemStack takeForPackUp() {
        ItemStack out = this.pack.stack();
        this.pack.set(ItemStack.EMPTY);
        this.packedUp = true;
        this.setChanged();
        return out;
    }

    /** Called once, on the server, when the block is really removed: a pack still held drops. */
    public void beforeRemoved() {
        Level level = this.level;
        if (level == null || level.isClientSide() || this.packedUp || this.pack.isEmpty()) {
            return;
        }
        ItemStack out = this.pack.stack();
        this.pack.set(ItemStack.EMPTY);
        this.packedUp = true;
        BlockPos pos = this.worldPosition;
        Containers.dropItemStack(level, pos.getX() + 0.5D, pos.getY() + 0.5D, pos.getZ() + 0.5D, out);
    }

    //? if >=1.21.5 {
    @Override
    public void preRemoveSideEffects(BlockPos pos, BlockState state) {
        this.beforeRemoved();
        super.preRemoveSideEffects(pos, state);
    }
    //?}

    private void write(ValueOutput output) {
        ItemStack held = this.pack.stack();
        if (!held.isEmpty()) {
            output.store(PACK_KEY, PACK_CODEC, List.of(new CrateContents.Entry(0, held.copy())));
        }
        if (this.camp != 0L) {
            output.putLong(CAMP_KEY, this.camp);
        }
        if (this.gallery) {
            output.putBoolean(GALLERY_KEY, true);
        }
    }

    private void read(ValueInput input) {
        ItemStack held = ItemStack.EMPTY;
        for (CrateContents.Entry entry : input.read(PACK_KEY, PACK_CODEC).orElse(List.of())) {
            if (entry.slot() == 0 && entry.stack().getItem() instanceof PackItem) {
                held = entry.stack().copy();
            }
        }
        this.pack.set(held);
        this.camp = input.getLongOr(CAMP_KEY, 0L);
        this.gallery = input.getBooleanOr(GALLERY_KEY, false);
    }

    //? if >=1.21.6 {
    @Override
    protected void saveAdditional(ValueOutput output) {
        super.saveAdditional(output);
    //?} else if >=1.20.5 {
    /*@Override
    protected void saveAdditional(net.minecraft.nbt.CompoundTag tag, net.minecraft.core.HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        ValueOutput output = ValueOutput.of(tag, registries);
    *///?} else {
    /*@Override
    protected void saveAdditional(net.minecraft.nbt.CompoundTag tag) {
        super.saveAdditional(tag);
        ValueOutput output = ValueOutput.of(tag, this.level == null ? net.minecraft.core.RegistryAccess.EMPTY
                : this.level.registryAccess());
    *///?}
        this.write(output);
    }

    //? if >=1.21.6 {
    @Override
    protected void loadAdditional(ValueInput input) {
        super.loadAdditional(input);
    //?} else if >=1.20.5 {
    /*@Override
    protected void loadAdditional(net.minecraft.nbt.CompoundTag tag, net.minecraft.core.HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        ValueInput input = ValueInput.of(tag, registries);
    *///?} else {
    /*@Override
    public void load(net.minecraft.nbt.CompoundTag tag) {
        super.load(tag);
        ValueInput input = ValueInput.of(tag, this.level == null ? net.minecraft.core.RegistryAccess.EMPTY
                : this.level.registryAccess());
    *///?}
        this.read(input);
    }
}
