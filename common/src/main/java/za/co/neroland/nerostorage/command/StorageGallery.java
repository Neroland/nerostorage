package za.co.neroland.nerostorage.command;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.function.Predicate;

import com.mojang.brigadier.builder.LiteralArgumentBuilder;

import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Display;
import net.minecraft.world.entity.Entity;
//? if <26.2 {
/*import net.minecraft.world.entity.EntityType;
*///?}
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.phys.AABB;

import za.co.neroland.nerolandcore.registry.ModItems;

import za.co.neroland.nerostorage.block.StorageBlock;
import za.co.neroland.nerostorage.blockentity.BulkBinBlockEntity;
import za.co.neroland.nerostorage.blockentity.FreightCrateBlockEntity;
import za.co.neroland.nerostorage.blockentity.StorageBlockEntity;
import za.co.neroland.nerostorage.config.NeroStorageConfig;
import za.co.neroland.nerostorage.content.BinContents;
import za.co.neroland.nerostorage.content.CrateContents;
import za.co.neroland.nerostorage.camp.CampPackBlockEntity;
import za.co.neroland.nerostorage.camp.Camps;
import za.co.neroland.nerostorage.content.PackColour;
import za.co.neroland.nerostorage.content.PackModules;
import za.co.neroland.nerostorage.content.StorageComponents;
import za.co.neroland.nerostorage.linker.BinLinkerBlockEntity;
import za.co.neroland.nerostorage.registry.ModBlocks;
import za.co.neroland.nerostorage.shared.LockerBlock;
import za.co.neroland.nerostorage.shared.LockerBlockEntity;
import za.co.neroland.nerostorage.shared.SharedBlockEntity;
import za.co.neroland.nerostorage.shared.SupplyCacheBlockEntity;
import za.co.neroland.nerostorage.station.PackStationBlockEntity;
import za.co.neroland.nerostorage.storage.GalleryRules;
import za.co.neroland.nerostorage.storage.PackModuleKind;
import za.co.neroland.nerostorage.storage.PackTier;
import za.co.neroland.nerostorage.storage.PouchKind;

/**
 * {@code /nerostorage gallery} and {@code gallery clear}: operators in creative only. The gallery places every
 * NeroStorage block in a row in front of the player, into air only, each filled with sample contents (the crate kits
 * ride in the first crate, a dyed Field Pack sits in the Pack Station's dock), and pitches a camp (a Satchel and its
 * bedroll, with no lock: it belongs to nobody) left of the row. Above the row float item displays of the Pack Harness and the four packs (each pack
 * holding a few sample items); above those float the seven pack modules and a fitted Void Pack (Magnet, Core Range
 * Module and both filters, with sample lists), and above those the four pouches (with sample contents), a Crate Dolly
 * carrying a Freight Crate, the Pack Tether and the Item Finder. Every placed block entity is flagged and every display carries
 * {@link #DISPLAY_TAG}; {@code clear} removes only flagged blocks (the camp with its bedroll) and tagged displays within
 * {@link GalleryRules#CLEAR_RADIUS} blocks, in loaded chunks, and drops nothing. It stores nothing about anyone.
 */
public final class StorageGallery {

    /** The entity tag on every item display the gallery spawns, so {@code clear} removes exactly those. */
    public static final String DISPLAY_TAG = "nerostorage_gallery";
    /** How far above the block row the pack displays float. */
    private static final double DISPLAY_HEIGHT = 2.5;
    /** How far above the block row the module displays float. */
    private static final double MODULE_HEIGHT = 4.0;
    /** How far above the block row the pouch, dolly and tether displays float. */
    private static final double POUCH_HEIGHT = 5.5;

    private StorageGallery() {
    }

    /** Adds {@code gallery} and {@code gallery clear} under the root. */
    public static void register(LiteralArgumentBuilder<CommandSourceStack> root) {
        root.then(Commands.literal("gallery")
                .requires(operators())
                .executes(c -> build(c.getSource()))
                .then(Commands.literal("clear").executes(c -> clear(c.getSource()))));
    }

    /**
     * Operator check (permission level 2). On 26.4 this must be the {@code Commands.hasPermission} check itself:
     * Minecraft 26.4 accepts only permission checks in {@code requires(...)}.
     */
    public static Predicate<CommandSourceStack> operators() {
        //? if >=26.4 {
        return Commands.hasPermission(new net.minecraft.server.permissions.PermissionCheck.Require(
                net.minecraft.server.permissions.Permissions.COMMANDS_GAMEMASTER));
        //?} else if >=1.21.11 {
        /*return Commands.hasPermission(Commands.LEVEL_GAMEMASTERS);
        *///?} else {
        /*return source -> source.hasPermission(Commands.LEVEL_GAMEMASTERS);
        *///?}
    }

    /** The creative player using the gallery, or null after telling the source why not. */
    private static ServerPlayer user(CommandSourceStack source) {
        ServerPlayer player = source.getEntity() instanceof ServerPlayer p ? p : null;
        Optional<String> refusal = GalleryRules.refusal(player != null, player != null && player.isCreative());
        if (refusal.isPresent()) {
            source.sendFailure(Component.translatable(refusal.get()));
            return null;
        }
        return player;
    }

    private static List<Block> blocks() {
        return List.of(ModBlocks.FREIGHT_CRATE.get(), ModBlocks.REINFORCED_FREIGHT_CRATE.get(),
                ModBlocks.HEAVY_FREIGHT_CRATE.get(), ModBlocks.SMALL_BULK_BIN.get(), ModBlocks.BULK_BIN.get(),
                ModBlocks.LARGE_BULK_BIN.get(), ModBlocks.PACK_STATION.get(),
                ModBlocks.LOCKER.get(), ModBlocks.DROP_BOX.get(), ModBlocks.SUPPLY_CACHE.get(),
                ModBlocks.BIN_LINKER.get());
    }

    /** The camp's three cells (pack, bedroll foot and head), one spacing left of the row, running away from the player. */
    private static BlockPos[] campCells(BlockPos rowStart, Direction forward, Direction right) {
        BlockPos pack = rowStart.relative(right.getOpposite(), GalleryRules.SPACING).relative(forward.getOpposite());
        return new BlockPos[] {pack, pack.relative(forward), pack.relative(forward, 2)};
    }

    private static int build(CommandSourceStack source) {
        ServerPlayer player = user(source);
        if (player == null) {
            return 0;
        }
        ServerLevel level = (ServerLevel) player.level();
        Direction forward = player.getDirection();
        Direction right = forward.getClockWise();
        List<Block> blocks = blocks();
        BlockPos start = player.blockPosition().relative(forward, GalleryRules.DISTANCE)
                .relative(right.getOpposite(), GalleryRules.offsetOfFirst(blocks.size()));
        List<BlockPos> places = new ArrayList<>();
        for (int i = 0; i < blocks.size(); i++) {
            BlockPos pos = start.relative(right, i * GalleryRules.SPACING);
            if (!level.isLoaded(pos) || !level.isEmptyBlock(pos)
                    || (blocks.get(i) instanceof LockerBlock && !level.isEmptyBlock(pos.above()))) {
                source.sendFailure(Component.translatable("nerostorage.gallery.no_room"));
                return 0;
            }
            places.add(pos);
        }
        BlockPos[] camp = campCells(start, forward, right);
        for (BlockPos pos : camp) {
            if (!level.isLoaded(pos) || !level.isEmptyBlock(pos)) {
                source.sendFailure(Component.translatable("nerostorage.gallery.no_room"));
                return 0;
            }
        }
        List<ItemStack> shown = displayed();
        BlockPos displayStart = player.blockPosition().relative(forward, GalleryRules.DISTANCE)
                .relative(right.getOpposite(), GalleryRules.offsetOfFirst(shown.size()));
        List<ItemStack> modules = modules();
        BlockPos moduleStart = player.blockPosition().relative(forward, GalleryRules.DISTANCE)
                .relative(right.getOpposite(), GalleryRules.offsetOfFirst(modules.size()));
        List<ItemStack> carried = carried();
        BlockPos carriedStart = player.blockPosition().relative(forward, GalleryRules.DISTANCE)
                .relative(right.getOpposite(), GalleryRules.offsetOfFirst(carried.size()));
        for (int i = 0; i < Math.max(Math.max(shown.size(), modules.size()), carried.size()); i++) {
            if ((i < shown.size() && !level.isLoaded(displayStart.relative(right, i * GalleryRules.SPACING)))
                    || (i < modules.size() && !level.isLoaded(moduleStart.relative(right, i * GalleryRules.SPACING)))
                    || (i < carried.size()
                            && !level.isLoaded(carriedStart.relative(right, i * GalleryRules.SPACING)))) {
                source.sendFailure(Component.translatable("nerostorage.gallery.no_room"));
                return 0;
            }
        }
        Direction face = forward.getOpposite();
        for (int i = 0; i < blocks.size(); i++) {
            BlockPos pos = places.get(i);
            BlockState state = blocks.get(i).defaultBlockState().setValue(StorageBlock.FACING, face);
            level.setBlock(pos, state, Block.UPDATE_ALL);
            BlockEntity be = level.getBlockEntity(pos);
            if (be instanceof FreightCrateBlockEntity crate) {
                crate.applyContents(sampleCrate(i));
                crate.setGallery(true);
            } else if (be instanceof BulkBinBlockEntity bin) {
                bin.applyContents(sampleBin(i - 3));
                bin.setGallery(true);
            } else if (be instanceof PackStationBlockEntity station) {
                ItemStack docked = samplePack(PackTier.FIELD_PACK, 0x3C44AA);
                ItemStack battery = new ItemStack(za.co.neroland.nerostorage.registry.ModItems.BATTERY_MODULE.get());
                StorageComponents.setBatteryCharge(battery, NeroStorageConfig.batteryCapacity() / 2);
                StorageComponents.setModules(docked, new PackModules(List.of(new CrateContents.Entry(0, battery),
                        new CrateContents.Entry(1, new ItemStack(
                                za.co.neroland.nerostorage.registry.ModItems.UPLINK_MODULE.get()))),
                        List.of(), List.of(), true, false, 0, 0, true, 0));
                station.setDocked(docked);
                station.setGallery(true);
            } else if (be instanceof LockerBlockEntity locker) {
                level.setBlock(pos.above(), state.setValue(LockerBlock.HALF, DoubleBlockHalf.UPPER), Block.UPDATE_ALL);
                locker.setGallery(true);
            } else if (be instanceof SharedBlockEntity shared) {
                // Nobody owns it and nobody can open it: a display with a little stock.
                shared.setItem(0, new ItemStack(Items.TORCH, 32));
                shared.setItem(1, new ItemStack(Items.BREAD, 16));
                if (shared instanceof SupplyCacheBlockEntity cache) {
                    cache.setKitItem(0, new ItemStack(Items.TORCH, 8));
                    cache.setKitItem(1, new ItemStack(Items.BREAD, 4));
                }
                shared.setGallery(true);
            } else if (be instanceof BinLinkerBlockEntity linker) {
                linker.setGallery(true);
            }
        }
        // A camp with no lock row (nobody's), flagged so clear removes it.
        Camps.place(level, camp, forward, samplePack(PackTier.SATCHEL, null), 0L, true);
        for (int i = 0; i < shown.size(); i++) {
            spawnDisplay(level, shown.get(i), displayStart.relative(right, i * GalleryRules.SPACING), DISPLAY_HEIGHT,
                    face);
        }
        for (int i = 0; i < modules.size(); i++) {
            spawnDisplay(level, modules.get(i), moduleStart.relative(right, i * GalleryRules.SPACING), MODULE_HEIGHT,
                    face);
        }
        for (int i = 0; i < carried.size(); i++) {
            spawnDisplay(level, carried.get(i), carriedStart.relative(right, i * GalleryRules.SPACING), POUCH_HEIGHT,
                    face);
        }
        int built = blocks.size() + 1 + shown.size() + modules.size() + carried.size();
        source.sendSuccess(() -> Component.translatable("nerostorage.gallery.built", built), false);
        return built;
    }

    private static void spawnDisplay(ServerLevel level, ItemStack stack, BlockPos pos, double height, Direction face) {
        //? if >=26.2 {
        Display.ItemDisplay display = new Display.ItemDisplay(net.minecraft.world.entity.EntityTypes.ITEM_DISPLAY,
                level);
        //?} else {
        /*Display.ItemDisplay display = new Display.ItemDisplay(EntityType.ITEM_DISPLAY, level);
        *///?}
        display.getSlot(0).set(stack);
        display.setPos(pos.getX() + 0.5, pos.getY() + height, pos.getZ() + 0.5);
        display.setYRot(face.toYRot());
        display.addTag(DISPLAY_TAG);
        level.addFreshEntity(display);
    }

    /** The pack modules (the battery half charged), then a Void Pack fitted with a Magnet, a Core Range Module and both filters. */
    public static List<ItemStack> modules() {
        List<ItemStack> shown = new ArrayList<>();
        for (PackModuleKind kind : PackModuleKind.values()) {
            if (!kind.core()) {
                ItemStack module = new ItemStack(za.co.neroland.nerostorage.registry.ModItems.module(kind));
                if (kind == PackModuleKind.BATTERY) {
                    StorageComponents.setBatteryCharge(module, NeroStorageConfig.batteryCapacity() / 2);
                }
                shown.add(module);
            }
        }
        ItemStack pack = new ItemStack(za.co.neroland.nerostorage.registry.ModItems.pack(PackTier.VOID_PACK));
        List<CrateContents.Entry> fitted = List.of(
                new CrateContents.Entry(0, new ItemStack(za.co.neroland.nerostorage.registry.ModItems
                        .module(PackModuleKind.MAGNET))),
                new CrateContents.Entry(1, new ItemStack(za.co.neroland.nerolandcore.registry.ModItems
                        .RANGE_MODULE.get())),
                new CrateContents.Entry(2, new ItemStack(za.co.neroland.nerostorage.registry.ModItems
                        .module(PackModuleKind.PICKUP_FILTER))),
                new CrateContents.Entry(3, new ItemStack(za.co.neroland.nerostorage.registry.ModItems
                        .module(PackModuleKind.VOID_FILTER))));
        List<CrateContents.Entry> pickup = List.of(new CrateContents.Entry(0, new ItemStack(Items.IRON_INGOT)),
                new CrateContents.Entry(1, new ItemStack(Items.GOLD_INGOT)));
        List<CrateContents.Entry> voids = List.of(new CrateContents.Entry(0, new ItemStack(Items.ROTTEN_FLESH)));
        StorageComponents.setModules(pack, new PackModules(fitted, pickup, voids, true, false, 0, 0, true, 0));
        shown.add(pack);
        return shown;
    }

    /** The four pouches with sample contents, a Crate Dolly carrying a Freight Crate, the Pack Tether and the Item Finder. */
    private static List<ItemStack> carried() {
        List<ItemStack> shown = new ArrayList<>();
        shown.add(samplePouch(PouchKind.ORE_POUCH, new ItemStack(Items.RAW_IRON, 24), new ItemStack(Items.COAL_ORE, 6)));
        shown.add(samplePouch(PouchKind.SEED_POUCH, new ItemStack(Items.WHEAT_SEEDS, 32),
                new ItemStack(Items.PUMPKIN_SEEDS, 8)));
        shown.add(samplePouch(PouchKind.TOOL_ROLL, new ItemStack(Items.IRON_PICKAXE), new ItemStack(Items.IRON_SHOVEL)));
        shown.add(samplePouch(PouchKind.CHARGE_POUCH, new ItemStack(Items.ARROW, 64),
                new ItemStack(Items.FIRE_CHARGE, 4)));
        ItemStack dolly = new ItemStack(za.co.neroland.nerostorage.registry.ModItems.CRATE_DOLLY.get());
        net.minecraft.nbt.CompoundTag crate = new net.minecraft.nbt.CompoundTag();
        crate.putString("id", za.co.neroland.nerostorage.registry.StorageIds.id(
                za.co.neroland.nerostorage.registry.StorageIds.FREIGHT_CRATE).toString());
        StorageComponents.setDollyLoad(dolly, new za.co.neroland.nerostorage.content.DollyLoad(
                za.co.neroland.nerostorage.registry.ModBlocks.FREIGHT_CRATE.get().defaultBlockState(), crate));
        shown.add(dolly);
        shown.add(new ItemStack(za.co.neroland.nerostorage.registry.ModItems.PACK_TETHER.get()));
        shown.add(new ItemStack(za.co.neroland.nerostorage.registry.ModItems.ITEM_FINDER.get()));
        return shown;
    }

    private static ItemStack samplePouch(PouchKind kind, ItemStack first, ItemStack second) {
        ItemStack pouch = new ItemStack(za.co.neroland.nerostorage.registry.ModItems.pouch(kind));
        StorageComponents.setPouch(pouch, new CrateContents(List.of(new CrateContents.Entry(0, first),
                new CrateContents.Entry(1, second)), List.of()));
        return pouch;
    }

    /** The Pack Harness and the four packs, each pack holding a few sample items. */
    public static List<ItemStack> displayed() {
        List<ItemStack> shown = new ArrayList<>();
        shown.add(new ItemStack(za.co.neroland.nerostorage.registry.ModItems.PACK_HARNESS.get()));
        for (PackTier tier : PackTier.values()) {
            ItemStack pack = new ItemStack(za.co.neroland.nerostorage.registry.ModItems.pack(tier));
            List<CrateContents.Entry> items = new ArrayList<>();
            items.add(new CrateContents.Entry(0, new ItemStack(Items.TORCH, 16)));
            items.add(new CrateContents.Entry(1, new ItemStack(Items.BREAD, 8)));
            items.add(new CrateContents.Entry(tier.slots() - 1, new ItemStack(Items.COMPASS)));
            StorageComponents.setPack(pack, new CrateContents(items, List.of()));
            shown.add(pack);
        }
        return shown;
    }

    /** A pack holding a few sample items, dyed {@code colour} ({@code null} = undyed). */
    public static ItemStack samplePack(PackTier tier, Integer colour) {
        ItemStack pack = new ItemStack(za.co.neroland.nerostorage.registry.ModItems.pack(tier));
        List<CrateContents.Entry> items = new ArrayList<>();
        items.add(new CrateContents.Entry(0, new ItemStack(Items.TORCH, 16)));
        items.add(new CrateContents.Entry(1, new ItemStack(Items.BREAD, 8)));
        StorageComponents.setPack(pack, new CrateContents(items, List.of()));
        if (colour != null) {
            PackColour.set(pack, colour);
        }
        return pack;
    }

    private static boolean isGalleryDisplay(Entity entity) {
        //? if >=26.1 {
        return entity.entityTags().contains(DISPLAY_TAG);
        //?} else {
        /*return entity.getTags().contains(DISPLAY_TAG);
        *///?}
    }

    private static CrateContents sampleCrate(int index) {
        List<CrateContents.Entry> items = new ArrayList<>();
        List<Integer> locks = new ArrayList<>();
        switch (index) {
            case 0 -> {
                items.add(new CrateContents.Entry(0, new ItemStack(za.co.neroland.nerostorage.registry.ModItems
                        .REINFORCED_CRATE_KIT.get(), 4)));
                items.add(new CrateContents.Entry(1, new ItemStack(za.co.neroland.nerostorage.registry.ModItems
                        .HEAVY_CRATE_KIT.get(), 4)));
                items.add(new CrateContents.Entry(4, new ItemStack(Items.TORCH, 32)));
                items.add(new CrateContents.Entry(9, new ItemStack(Items.BREAD, 16)));
                locks.add(0);
                locks.add(1);
            }
            case 1 -> {
                items.add(new CrateContents.Entry(0, new ItemStack(Items.IRON_INGOT, 64)));
                items.add(new CrateContents.Entry(3, new ItemStack(Items.COPPER_INGOT, 40)));
                items.add(new CrateContents.Entry(7, new ItemStack(Items.IRON_INGOT, 12)));
                items.add(new CrateContents.Entry(20, new ItemStack(Items.GOLD_INGOT, 9)));
                items.add(new CrateContents.Entry(35, new ItemStack(Items.REDSTONE, 64)));
                locks.add(35);
            }
            default -> {
                items.add(new CrateContents.Entry(0, new ItemStack(Items.OAK_LOG, 64)));
                items.add(new CrateContents.Entry(10, new ItemStack(Items.STONE, 64)));
                items.add(new CrateContents.Entry(30, new ItemStack(Items.COBBLESTONE, 64)));
                items.add(new CrateContents.Entry(50, new ItemStack(Items.GLASS, 32)));
                items.add(new CrateContents.Entry(80, new ItemStack(Items.DIAMOND, 3)));
                locks.add(80);
            }
        }
        return new CrateContents(items, locks);
    }

    private static BinContents sampleBin(int index) {
        return switch (index) {
            case 0 -> new BinContents(Optional.of(new ItemStack(Items.WHEAT_SEEDS)), 1500, false, List.of());
            case 1 -> new BinContents(Optional.of(new ItemStack(Items.COBBLESTONE)), 6400, true, List.of());
            default -> new BinContents(Optional.of(new ItemStack(Items.REDSTONE)), 40000, false,
                    List.of(new CrateContents.Entry(0, new ItemStack(ModItems.CAPACITY_MODULE.get(), 2))));
        };
    }

    private static int clear(CommandSourceStack source) {
        ServerPlayer player = user(source);
        if (player == null) {
            return 0;
        }
        ServerLevel level = (ServerLevel) player.level();
        BlockPos centre = player.blockPosition();
        int r = GalleryRules.CLEAR_RADIUS;
        List<StorageBlockEntity> found = new ArrayList<>();
        List<CampPackBlockEntity> camps = new ArrayList<>();
        for (int cx = (centre.getX() - r) >> 4; cx <= (centre.getX() + r) >> 4; cx++) {
            for (int cz = (centre.getZ() - r) >> 4; cz <= (centre.getZ() + r) >> 4; cz++) {
                LevelChunk chunk = level.getChunkSource().getChunkNow(cx, cz);
                if (chunk == null) {
                    continue;
                }
                for (BlockEntity be : chunk.getBlockEntities().values()) {
                    if (be instanceof StorageBlockEntity storage && storage.isGallery()
                            && GalleryRules.withinClear(centre.getX(), centre.getY(), centre.getZ(),
                                    be.getBlockPos().getX(), be.getBlockPos().getY(), be.getBlockPos().getZ())) {
                        found.add(storage);
                    } else if (be instanceof CampPackBlockEntity camp && camp.isGallery()
                            && GalleryRules.withinClear(centre.getX(), centre.getY(), centre.getZ(),
                                    be.getBlockPos().getX(), be.getBlockPos().getY(), be.getBlockPos().getZ())) {
                        camps.add(camp);
                    }
                }
            }
        }
        for (StorageBlockEntity storage : found) {
            storage.suppressDrop();
            storage.clearContent();
            level.setBlock(storage.getBlockPos(), Blocks.AIR.defaultBlockState(), Block.UPDATE_ALL);
        }
        for (CampPackBlockEntity camp : camps) {
            camp.takeForPackUp();
            Camps.removeBedroll(level, camp.getBlockPos(),
                    camp.getBlockState().getValue(StorageBlock.FACING).getOpposite());
            level.setBlock(camp.getBlockPos(), Blocks.AIR.defaultBlockState(), Block.UPDATE_ALL);
        }
        List<Entity> displays = level.getEntities((Entity) null, new AABB(centre).inflate(r),
                StorageGallery::isGalleryDisplay);
        for (Entity display : displays) {
            display.discard();
        }
        int removed = found.size() + camps.size() + displays.size();
        if (removed == 0) {
            source.sendFailure(Component.translatable("nerostorage.gallery.none"));
            return 0;
        }
        source.sendSuccess(() -> Component.translatable("nerostorage.gallery.cleared", removed), false);
        return removed;
    }
}
