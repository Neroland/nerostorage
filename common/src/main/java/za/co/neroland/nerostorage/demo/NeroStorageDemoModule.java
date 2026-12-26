package za.co.neroland.nerostorage.demo;

//? if >=26.3 {
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.Container;
import net.minecraft.world.entity.Display;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.ChestBlock;
import net.minecraft.world.level.block.HopperBlock;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.block.state.BlockState;

import za.co.neroland.nerolandcore.demo.DemoBuildContext;
import za.co.neroland.nerolandcore.demo.DemoFootprint;
import za.co.neroland.nerolandcore.demo.DemoModule;
import za.co.neroland.nerolandcore.demo.DemoRegistry;

import za.co.neroland.nerostorage.NeroStorageCommon;
import za.co.neroland.nerostorage.block.StorageBlock;
import za.co.neroland.nerostorage.blockentity.BulkBinBlockEntity;
import za.co.neroland.nerostorage.blockentity.FreightCrateBlockEntity;
import za.co.neroland.nerostorage.camp.Camps;
import za.co.neroland.nerostorage.command.StorageGallery;
import za.co.neroland.nerostorage.content.BinContents;
import za.co.neroland.nerostorage.content.CrateContents;
import za.co.neroland.nerostorage.registry.ModBlocks;
import za.co.neroland.nerostorage.registry.ModItems;
import za.co.neroland.nerostorage.station.PackStationBlockEntity;
import za.co.neroland.nerostorage.storage.PackTier;

// NeroStorage's exhibit in a Neroland Core Nero Mods Demo world: five stops facing the path through the middle of the
// plot. North: the Freight Crates and a wall of Bulk Bins with a hopper moving items between two of them. South: the
// packs and their modules with a chest to take them from, the Pack Station, and a camp nobody owns (no lock row).
// Fixed offsets only, and nothing about the player is read or stored.
public final class NeroStorageDemoModule implements DemoModule {

    private static final DemoFootprint FOOTPRINT = DemoFootprint.of(27, 21);

    // Behind the hopper: about eleven hours of items at a hopper's pace.
    private static final int FLOW_COUNT = 100_000;

    public static void register() {
        try {
            DemoRegistry.register(new NeroStorageDemoModule());
        } catch (RuntimeException | LinkageError e) {
            NeroStorageCommon.LOGGER.warn("[NeroStorage] demo module not registered: {}",
                    e.getClass().getSimpleName());
        }
    }

    @Override
    public String modId() {
        return NeroStorageCommon.MOD_ID;
    }

    @Override
    public Component displayName() {
        return Component.translatable("demo.nerostorage.name");
    }

    @Override
    public Identifier icon() {
        return Identifier.fromNamespaceAndPath(NeroStorageCommon.MOD_ID, "textures/block/freight_crate_front.png");
    }

    @Override
    public DemoFootprint footprint() {
        return FOOTPRINT;
    }

    @Override
    public List<Component> guide() {
        return List.of(Component.translatable("demo.nerostorage.guide.1"),
                Component.translatable("demo.nerostorage.guide.2"),
                Component.translatable("demo.nerostorage.guide.3"));
    }

    @Override
    public void build(DemoBuildContext ctx) {
        crates(ctx);
        bins(ctx);
        packs(ctx);
        station(ctx);
        camp(ctx);
    }

    // The three tiers in front, one of them badly in need of its Sort button, and a stack of cargo behind.
    private static void crates(DemoBuildContext ctx) {
        floor(ctx, 2, 2, 10, 7, Blocks.DEEPSLATE_TILES);
        Block[] cargo = {ModBlocks.HEAVY_FREIGHT_CRATE.get(), ModBlocks.REINFORCED_FREIGHT_CRATE.get(),
                ModBlocks.FREIGHT_CRATE.get()};
        Item[] goods = {Items.COBBLESTONE, Items.OAK_LOG, Items.IRON_INGOT, Items.WHEAT, Items.COAL, Items.SAND,
                Items.BRICK};
        for (int y = 0; y < cargo.length; y++) {
            for (int x = 3 + y; x <= 9 - y; x++) {
                crate(ctx, x, y + 1, 3, cargo[y], List.of(), stack(goods[x - 3], 64), stack(goods[x - 3], 64),
                        stack(goods[x - 3], 20 + x));
            }
        }
        crate(ctx, 4, 1, 6, ModBlocks.FREIGHT_CRATE.get(), List.of(0, 1),
                stack(ModItems.REINFORCED_CRATE_KIT.get(), 4), stack(ModItems.HEAVY_CRATE_KIT.get(), 4),
                ItemStack.EMPTY, stack(Items.TORCH, 12), stack(Items.BREAD, 9), stack(Items.COAL, 5), ItemStack.EMPTY,
                stack(Items.TORCH, 30), stack(Items.IRON_INGOT, 7), ItemStack.EMPTY, stack(Items.BREAD, 3),
                stack(Items.COAL, 22), stack(Items.APPLE, 6), ItemStack.EMPTY, stack(Items.IRON_INGOT, 18),
                stack(Items.TORCH, 8), stack(Items.APPLE, 2));
        crate(ctx, 6, 1, 6, ModBlocks.REINFORCED_FREIGHT_CRATE.get(), List.of(), stack(Items.IRON_INGOT, 64),
                stack(Items.COPPER_INGOT, 40), ItemStack.EMPTY, stack(Items.GOLD_INGOT, 9), stack(Items.REDSTONE, 64));
        crate(ctx, 8, 1, 6, ModBlocks.HEAVY_FREIGHT_CRATE.get(), List.of(), stack(Items.STONE, 64),
                stack(Items.STONE, 64), stack(Items.GLASS, 32), ItemStack.EMPTY, stack(Items.DIAMOND, 3));
        ctx.set(ctx.at(2, 1, 6), Blocks.LANTERN.defaultBlockState());
        ctx.set(ctx.at(10, 1, 6), Blocks.LANTERN.defaultBlockState());
        sign(ctx, "crates", 6, 5, 4);
    }

    // Five by three bins in a frame, and beside them a full bin that a hopper empties into the one below.
    private static void bins(DemoBuildContext ctx) {
        floor(ctx, 13, 2, 24, 6, Blocks.DEEPSLATE_TILES);
        for (int y = 1; y <= 4; y++) {
            for (int x = 14; x <= 20; x++) {
                ctx.set(ctx.at(x, y, 3), Blocks.POLISHED_DEEPSLATE.defaultBlockState());
            }
            ctx.set(ctx.at(14, y, 4), Blocks.POLISHED_DEEPSLATE.defaultBlockState());
            ctx.set(ctx.at(20, y, 4), Blocks.POLISHED_DEEPSLATE.defaultBlockState());
        }
        Item[][] goods = {
                {Items.COBBLESTONE, Items.IRON_INGOT, Items.OAK_LOG, Items.REDSTONE, Items.COAL},
                {Items.WHEAT, Items.COPPER_INGOT, Items.SAND, Items.GOLD_INGOT, Items.BRICK},
                {Items.DIAMOND, Items.EMERALD, null, Items.AMETHYST_SHARD, Items.APPLE}};
        int[][] counts = {{31_240, 18_400, 9_216, 27_900, 12_032}, {6_400, 7_680, 3_100, 1_024, 5_555},
                {640, 1_200, 0, 1_984, 96}};
        Block[] sizes = {ModBlocks.LARGE_BULK_BIN.get(), ModBlocks.BULK_BIN.get(), ModBlocks.SMALL_BULK_BIN.get()};
        for (int row = 0; row < 3; row++) {
            for (int i = 0; i < 5; i++) {
                bin(ctx, 15 + i, row + 1, 4, sizes[row], goods[row][i], counts[row][i], 0);
            }
            ctx.set(ctx.at(15 + row * 2, 4, 4), Blocks.POLISHED_DEEPSLATE.defaultBlockState());
        }
        ctx.set(ctx.at(16, 4, 4), Blocks.SEA_LANTERN.defaultBlockState());
        ctx.set(ctx.at(18, 4, 4), Blocks.SEA_LANTERN.defaultBlockState());
        for (int y = 1; y <= 4; y++) {
            ctx.set(ctx.at(22, y, 3), Blocks.POLISHED_DEEPSLATE.defaultBlockState());
        }
        bin(ctx, 22, 1, 4, ModBlocks.LARGE_BULK_BIN.get(), Items.LAPIS_LAZULI, 200, 4);
        ctx.set(ctx.at(22, 2, 4), Blocks.HOPPER.defaultBlockState().setValue(HopperBlock.FACING, Direction.DOWN));
        bin(ctx, 22, 3, 4, ModBlocks.LARGE_BULK_BIN.get(), Items.LAPIS_LAZULI, FLOW_COUNT, 4);
        sign(ctx, "bins", 17, 6, 4);
        sign(ctx, "flow", 22, 5, 4);
    }

    // Every pack above, every pack module below, and a chest with one of each to take.
    private static void packs(DemoBuildContext ctx) {
        floor(ctx, 2, 13, 10, 17, Blocks.SMOOTH_QUARTZ);
        backdrop(ctx, 2, 10, 4);
        List<ItemStack> packs = StorageGallery.displayed();
        for (int i = 0; i < packs.size(); i++) {
            display(ctx, packs.get(i), 2 + i * 2, 3.5);
        }
        List<ItemStack> modules = StorageGallery.modules();
        for (int i = 0; i < 7; i++) {
            display(ctx, modules.get(i), 2 + i * 8.0 / 6.0, 1.7);
        }
        BlockPos chest = ctx.at(6, 1, 14);
        ctx.set(chest, Blocks.CHEST.defaultBlockState().setValue(ChestBlock.FACING, Direction.NORTH));
        if (ctx.level().getBlockEntity(chest) instanceof Container container) {
            List<ItemStack> taken = new ArrayList<>(packs);
            taken.addAll(modules.subList(0, 7));
            taken.add(stack(za.co.neroland.nerolandcore.registry.ModItems.RANGE_MODULE.get(), 1));
            taken.add(stack(za.co.neroland.nerolandcore.registry.ModItems.SPEED_MODULE.get(), 1));
            for (int i = 0; i < taken.size(); i++) {
                container.setItem(i < packs.size() ? i : i - packs.size() + 9, taken.get(i).copy());
            }
        }
        sign(ctx, "packs", 6, 6, 16);
    }

    // A dyed Field Pack on the station, with a crate of upgrade materials and dyes beside it.
    private static void station(DemoBuildContext ctx) {
        floor(ctx, 12, 13, 17, 17, Blocks.DEEPSLATE_TILES);
        backdrop(ctx, 12, 17, 3);
        int[] colours = {0xB02E26, 0x80C71F, 0x3AB3DA};
        for (int i = 0; i < colours.length; i++) {
            display(ctx, StorageGallery.samplePack(PackTier.values()[i], colours[i]), 13 + i * 1.5, 2.4);
        }
        BlockPos station = ctx.at(14, 1, 14);
        ctx.set(station, ModBlocks.PACK_STATION.get().defaultBlockState()
                .setValue(StorageBlock.FACING, Direction.NORTH));
        if (ctx.level().getBlockEntity(station) instanceof PackStationBlockEntity be) {
            be.setDocked(StorageGallery.samplePack(PackTier.FIELD_PACK, 0x3C44AA));
        }
        crate(ctx, 15, 1, 14, ModBlocks.FREIGHT_CRATE.get(), Direction.NORTH, List.of(),
                stack(za.co.neroland.nerolandcore.registry.ModItems.NERO_ALLOY_PLATE.get(), 4),
                stack(za.co.neroland.nerolandcore.registry.ModItems.STARSTEEL_INGOT.get(), 4),
                stack(za.co.neroland.nerolandcore.registry.ModItems.VOID_CRYSTAL.get(), 4),
                stack(Items.ENDER_CHEST, 4), stack(Items.DYE.pick(DyeColor.RED), 8),
                stack(Items.DYE.pick(DyeColor.LIME), 8), stack(Items.DYE.pick(DyeColor.YELLOW), 8),
                stack(Items.DYE.pick(DyeColor.PURPLE), 8));
        sign(ctx, "station", 14, 5, 16);
    }

    // Grass, two small trees, a fire, and a pitched Satchel with its bedroll.
    private static void camp(DemoBuildContext ctx) {
        floor(ctx, 19, 13, 25, 19, Blocks.GRASS_BLOCK);
        tree(ctx, 20, 18);
        tree(ctx, 24, 18);
        ctx.set(ctx.at(24, 1, 15), Blocks.CAMPFIRE.defaultBlockState());
        ctx.set(ctx.at(19, 1, 15), Blocks.FERN.defaultBlockState());
        ctx.set(ctx.at(20, 1, 14), Blocks.POPPY.defaultBlockState());
        ctx.set(ctx.at(22, 1, 18), Blocks.FERN.defaultBlockState());
        ctx.set(ctx.at(25, 1, 13), Blocks.SHORT_GRASS.defaultBlockState());
        BlockPos[] cells = {ctx.at(22, 1, 14), ctx.at(22, 1, 15), ctx.at(22, 1, 16)};
        Camps.place(ctx.level(), cells, Direction.SOUTH, StorageGallery.samplePack(PackTier.SATCHEL, null), 0L, false);
        sign(ctx, "camp", 22, 6, 16);
    }

    private static void tree(DemoBuildContext ctx, int x, int z) {
        BlockState leaves = Blocks.SPRUCE_LEAVES.defaultBlockState().setValue(LeavesBlock.PERSISTENT, true);
        for (int dx = -1; dx <= 1; dx++) {
            for (int dz = -1; dz <= 1; dz++) {
                ctx.set(ctx.at(x + dx, 3, z + dz), leaves);
                if (dx == 0 || dz == 0) {
                    ctx.set(ctx.at(x + dx, 4, z + dz), leaves);
                }
            }
        }
        for (int y = 1; y <= 4; y++) {
            ctx.set(ctx.at(x, y, z), Blocks.SPRUCE_LOG.defaultBlockState());
        }
        ctx.set(ctx.at(x, 5, z), leaves);
    }

    private static void backdrop(DemoBuildContext ctx, int x0, int x1, int height) {
        for (int x = x0; x <= x1; x++) {
            for (int y = 1; y <= height; y++) {
                ctx.set(ctx.at(x, y, 17), Blocks.POLISHED_DEEPSLATE.defaultBlockState());
            }
        }
    }

    private static void floor(DemoBuildContext ctx, int x0, int z0, int x1, int z1, Block block) {
        for (int x = x0; x <= x1; x++) {
            for (int z = z0; z <= z1; z++) {
                ctx.set(ctx.at(x, 0, z), block.defaultBlockState());
            }
        }
    }

    private static void crate(DemoBuildContext ctx, int x, int y, int z, Block block, List<Integer> locks,
            ItemStack... items) {
        crate(ctx, x, y, z, block, Direction.SOUTH, locks, items);
    }

    // The items go in slot order; an empty stack leaves its slot empty.
    private static void crate(DemoBuildContext ctx, int x, int y, int z, Block block, Direction facing,
            List<Integer> locks, ItemStack... items) {
        BlockPos pos = ctx.at(x, y, z);
        ctx.set(pos, block.defaultBlockState().setValue(StorageBlock.FACING, facing));
        if (ctx.level().getBlockEntity(pos) instanceof FreightCrateBlockEntity crate) {
            List<CrateContents.Entry> entries = new ArrayList<>();
            for (int i = 0; i < items.length; i++) {
                if (!items[i].isEmpty()) {
                    entries.add(new CrateContents.Entry(i, items[i]));
                }
            }
            crate.applyContents(new CrateContents(entries, locks));
        }
    }

    private static void bin(DemoBuildContext ctx, int x, int y, int z, Block block, Item item, int count,
            int moduleStacks) {
        BlockPos pos = ctx.at(x, y, z);
        ctx.set(pos, block.defaultBlockState().setValue(StorageBlock.FACING, Direction.SOUTH));
        if (item != null && ctx.level().getBlockEntity(pos) instanceof BulkBinBlockEntity bin) {
            List<CrateContents.Entry> modules = new ArrayList<>();
            for (int i = 0; i < moduleStacks; i++) {
                modules.add(new CrateContents.Entry(i,
                        stack(za.co.neroland.nerolandcore.registry.ModItems.CAPACITY_MODULE.get(), 4)));
            }
            bin.applyContents(new BinContents(Optional.of(new ItemStack(item)), count, false, modules));
        }
    }

    // An item standing in front of a south backdrop, its face to the path.
    private static void display(DemoBuildContext ctx, ItemStack stack, double x, double y) {
        ServerLevel level = ctx.level();
        BlockPos origin = ctx.at(0, 0, 16);
        Display.ItemDisplay display = new Display.ItemDisplay(EntityTypes.ITEM_DISPLAY, level);
        display.getSlot(0).set(stack);
        display.setPos(origin.getX() + x + 0.5, origin.getY() + y, origin.getZ() + 0.6);
        display.setYRot(Direction.NORTH.toYRot());
        level.addFreshEntity(display);
    }

    private static ItemStack stack(ItemLike item, int count) {
        return new ItemStack(item, count);
    }

    private static void sign(DemoBuildContext ctx, String stop, int x, int y, int z) {
        ctx.guide(ctx.at(x, y, z), List.of(Component.translatable("demo.nerostorage." + stop + ".title"),
                Component.translatable("demo.nerostorage." + stop + ".try")));
    }
}
//?}
