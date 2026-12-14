package za.co.neroland.nerostorage.pack;

import java.util.ArrayList;
//? if >=1.21 {
import java.util.Arrays;
//?}
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import net.minecraft.server.level.ServerLevel;
//? if <1.21 {
/*import net.minecraft.world.SimpleContainer;
import net.minecraft.world.inventory.CraftingContainer;
*///?}
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.CraftingRecipe;
//? if >=1.21 {
import net.minecraft.world.item.crafting.CraftingInput;
//?}
import net.minecraft.world.item.crafting.RecipeType;

import za.co.neroland.nerostorage.content.Stacks;
import za.co.neroland.nerostorage.storage.CompactRules;

/**
 * The Compactor Module: turns full sets of a plain item in the worn pack into its storage block with the server's own
 * crafting recipes, only where {@link CompactRules} finds the recipe reversible. Each item's answer is cached (the
 * cache is dropped when the server changes or every ten minutes, so a datapack reload is picked up). A pass works on
 * a snapshot of the pack and puts it back untouched if the results would not fit. Locked slots are never touched.
 */
public final class PackCompactor {

    /** Item kinds compacted per pass, to bound the work. */
    private static final int KINDS_PER_PASS = 4;
    private static final long CACHE_TICKS = 12000;

    private record Plan(int grid, ItemStack result) {
    }

    private static final Plan NONE = new Plan(0, ItemStack.EMPTY);
    private static final Map<Item, Plan> CACHE = new HashMap<>();
    private static Object cacheServer;
    private static long cacheSince;

    private PackCompactor() {
    }

    /** Compacts what it can; true when anything changed. */
    public static boolean compact(ServerLevel level, PackContainer pack) {
        refreshCache(level);
        Map<Item, Integer> totals = new LinkedHashMap<>();
        for (int slot = 0; slot < pack.getContainerSize(); slot++) {
            ItemStack stack = pack.getItem(slot);
            if (!stack.isEmpty() && !pack.locks().isLocked(slot) && Stacks.plain(stack)) {
                totals.merge(stack.getItem(), stack.getCount(), Integer::sum);
            }
        }
        boolean changed = false;
        int done = 0;
        for (Map.Entry<Item, Integer> total : totals.entrySet()) {
            if (done >= KINDS_PER_PASS) {
                break;
            }
            if (total.getValue() < 4) {
                continue;
            }
            Plan plan = CACHE.computeIfAbsent(total.getKey(), item -> probe(level, item));
            int batches = CompactRules.batches(total.getValue(), plan.grid());
            if (batches > 0 && run(pack, total.getKey(), plan, batches)) {
                changed = true;
                done++;
            }
        }
        return changed;
    }

    private static void refreshCache(ServerLevel level) {
        long now = level.getGameTime();
        Object server = level.getServer();
        if (server != cacheServer || now - cacheSince > CACHE_TICKS || now < cacheSince) {
            CACHE.clear();
            cacheServer = server;
            cacheSince = now;
        }
    }

    private static boolean run(PackContainer pack, Item source, Plan plan, int batches) {
        List<ItemStack> snapshot = new ArrayList<>(pack.getContainerSize());
        for (int slot = 0; slot < pack.getContainerSize(); slot++) {
            snapshot.add(pack.getItem(slot).copy());
        }
        int remove = plan.grid() * batches;
        for (int slot = pack.getContainerSize() - 1; slot >= 0 && remove > 0; slot--) {
            ItemStack stack = pack.getItem(slot);
            if (!stack.isEmpty() && stack.getItem() == source && !pack.locks().isLocked(slot) && Stacks.plain(stack)) {
                int take = Math.min(remove, stack.getCount());
                stack.shrink(take);
                remove -= take;
                if (stack.isEmpty()) {
                    pack.setItem(slot, ItemStack.EMPTY);
                }
            }
        }
        ItemStack out = plan.result().copyWithCount(batches);
        while (!out.isEmpty()) {
            ItemStack part = out.split(Math.min(out.getCount(), out.getMaxStackSize()));
            za.co.neroland.nerostorage.menu.StorageActions.insertUnlocked(pack, part);
            if (!part.isEmpty()) {
                // No room for the result: put the pack back exactly as it was.
                for (int slot = 0; slot < snapshot.size(); slot++) {
                    pack.setItem(slot, snapshot.get(slot));
                }
                return false;
            }
        }
        pack.setChanged();
        return true;
    }

    private static Plan probe(ServerLevel level, Item item) {
        ItemStack source = new ItemStack(item);
        CompactRules.Probe nine = probe(level, source, 3);
        CompactRules.Probe four = probe(level, source, 2);
        int grid = CompactRules.choose(nine, four);
        if (grid == 0) {
            return NONE;
        }
        ItemStack result = craft(level, filled(source, grid == 9 ? 3 : 2), grid == 9 ? 3 : 2);
        return result.isEmpty() ? NONE : new Plan(grid, result.copyWithCount(1));
    }

    private static CompactRules.Probe probe(ServerLevel level, ItemStack source, int width) {
        ItemStack result = craft(level, filled(source, width), width);
        if (result.isEmpty()) {
            return null;
        }
        ItemStack back = craft(level, new ItemStack[] {result.copyWithCount(1)}, 1);
        return new CompactRules.Probe(width * width, result.getCount(), result.getItem() == source.getItem(),
                Stacks.plain(result), !back.isEmpty() && back.getItem() == source.getItem() && Stacks.plain(back),
                back.getCount());
    }

    private static ItemStack[] filled(ItemStack source, int width) {
        ItemStack[] grid = new ItemStack[width * width];
        for (int i = 0; i < grid.length; i++) {
            grid[i] = source.copyWithCount(1);
        }
        return grid;
    }

    /** The server's crafting result for a square grid, or empty. */
    private static ItemStack craft(ServerLevel level, ItemStack[] grid, int width) {
        try {
            //? if >=1.21 {
            CraftingInput input = CraftingInput.of(width, width, Arrays.asList(grid));
            //?} else {
            /*CraftingGrid input = new CraftingGrid(grid, width);
            *///?}
            //? if >=1.21.2 {
            Optional<CraftingRecipe> recipe = level.recipeAccess().getRecipeFor(RecipeType.CRAFTING, input, level)
                    .map(holder -> holder.value());
            //?} else if >=1.20.2 {
            /*Optional<CraftingRecipe> recipe = level.getRecipeManager().getRecipeFor(RecipeType.CRAFTING, input, level)
                    .map(holder -> holder.value());
            *///?} else {
            /*Optional<CraftingRecipe> recipe = level.getRecipeManager().getRecipeFor(RecipeType.CRAFTING, input, level);
            *///?}
            if (recipe.isEmpty()) {
                return ItemStack.EMPTY;
            }
            //? if >=26.1 {
            return recipe.get().assemble(input);
            //?} else {
            /*return recipe.get().assemble(input, level.registryAccess());
            *///?}
        } catch (RuntimeException e) {
            // A broken modded recipe must not take the player's tick with it.
            return ItemStack.EMPTY;
        }
    }

    //? if <1.21 {
    /*private static final class CraftingGrid extends SimpleContainer implements CraftingContainer {
        private final int width;

        private CraftingGrid(ItemStack[] grid, int width) {
            super(grid);
            this.width = width;
        }

        //? if <1.20.5 {
        /^@Override
        public List<ItemStack> getItems() {
            List<ItemStack> stacks = new ArrayList<>();
            for (int i = 0; i < getContainerSize(); i++) {
                stacks.add(getItem(i));
            }
            return stacks;
        }
        ^///?}

        @Override
        public int getWidth() {
            return this.width;
        }

        @Override
        public int getHeight() {
            return this.width;
        }
    }
    *///?}
}
