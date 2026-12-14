package za.co.neroland.nerostorage.storage;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

import org.junit.jupiter.api.Test;

class PackModulesTest {

    @Test
    void slotCountsPerTier() {
        assertEquals(1, PackModuleRules.slots(PackTier.SATCHEL));
        assertEquals(2, PackModuleRules.slots(PackTier.FIELD_PACK));
        assertEquals(3, PackModuleRules.slots(PackTier.EXPEDITION_PACK));
        assertEquals(4, PackModuleRules.slots(PackTier.VOID_PACK));
        assertEquals(0, PackModuleRules.slots(null));
        assertEquals(4, PackModuleRules.maxSlots());
        assertTrue(PackModuleRules.active(PackTier.SATCHEL, 0));
        assertFalse(PackModuleRules.active(PackTier.SATCHEL, 1));
        assertEquals(1, PackModuleRules.filterRow(PackTier.SATCHEL, true), "a Satchel shows its one filter on row 1");
        assertEquals(2, PackModuleRules.filterRow(PackTier.FIELD_PACK, true));
        assertEquals(1, PackModuleRules.filterRow(PackTier.VOID_PACK, false));
        for (PackTier tier : PackTier.values()) {
            assertTrue(PackModuleRules.filterRow(tier, true) < tier.rows(), "filter rows stay inside the storage area");
            assertTrue(PackModuleRules.slots(tier) <= PackTier.COLUMNS);
            PackTier next = tier.next();
            if (next != null) {
                assertTrue(PackModuleRules.slots(next) > PackModuleRules.slots(tier), "an upgrade never loses a module");
            }
        }
    }

    @Test
    void uniqueModulesFitOnce() {
        assertTrue(PackModuleRules.mayInstall(PackModuleKind.MAGNET, List.of()));
        assertFalse(PackModuleRules.mayInstall(PackModuleKind.MAGNET, List.of(PackModuleKind.MAGNET)));
        assertTrue(PackModuleRules.mayInstall(PackModuleKind.RANGE, List.of(PackModuleKind.RANGE)));
        assertTrue(PackModuleRules.mayInstall(PackModuleKind.SPEED, List.of(PackModuleKind.SPEED, PackModuleKind.SPEED)));
        assertFalse(PackModuleRules.mayInstall(null, List.of()));
        assertEquals(2, PackModuleRules.count(List.of(PackModuleKind.RANGE, PackModuleKind.MAGNET, PackModuleKind.RANGE),
                PackModuleKind.RANGE));
        for (PackModuleKind kind : PackModuleKind.values()) {
            assertEquals(kind, PackModuleKind.byId(kind.id()));
            assertEquals(kind.core(), !kind.unique());
        }
    }

    @Test
    void magnetRadius() {
        assertEquals(4, MagnetMath.radius(0, 10));
        assertEquals(6, MagnetMath.radius(1, 10));
        assertEquals(10, MagnetMath.radius(3, 10));
        assertEquals(10, MagnetMath.radius(3, 10));
        assertEquals(8, MagnetMath.radius(3, 8), "config cap wins");
        assertEquals(3, MagnetMath.radius(0, 3));
        assertEquals(16, MagnetMath.radius(100, 99), "hard maximum");
        assertEquals(1, MagnetMath.radius(0, 0));
        assertEquals(4, MagnetMath.radius(-3, 10));
        assertTrue(MagnetMath.inReach(16, 4));
        assertFalse(MagnetMath.inReach(16.01, 4));
    }

    @Test
    void magnetRateAndBudget() {
        assertEquals(10, MagnetMath.interval(10, 0));
        assertEquals(6, MagnetMath.interval(10, 2));
        assertEquals(MagnetMath.MIN_INTERVAL, MagnetMath.interval(10, 50));
        assertEquals(MagnetMath.MIN_INTERVAL, MagnetMath.interval(0, 0));
        assertEquals(8, MagnetMath.itemsPerScan(0));
        assertEquals(24, MagnetMath.itemsPerScan(2));
        assertEquals(MagnetMath.MAX_ITEMS, MagnetMath.itemsPerScan(1000));
        // A full Void Pack (four Speed Modules) still moves at most MAX_ITEMS every MIN_INTERVAL ticks.
        int interval = MagnetMath.interval(10, 4);
        int perSecond = MagnetMath.itemsPerScan(4) * (20 / interval);
        assertTrue(perSecond <= MagnetMath.MAX_ITEMS * 10);
    }

    @Test
    void magnetScheduleSpreadsPlayers() {
        int interval = 10;
        int dueCount = 0;
        for (long tick = 0; tick < 100; tick++) {
            if (MagnetMath.due(tick, interval, 3)) {
                dueCount++;
            }
        }
        assertEquals(10, dueCount);
        assertTrue(MagnetMath.due(7, interval, 3));
        assertFalse(MagnetMath.due(7, interval, 4));
        assertTrue(MagnetMath.due(-3, interval, 3), "negative phases still land");
    }

    private static FilterRules.Key key(String item, Object components, String... tags) {
        String mod = item.substring(0, item.indexOf(':'));
        return new FilterRules.Key(item, mod, components, Set.of(tags));
    }

    @Test
    void filterMatching() {
        FilterRules.Key cobble = key("minecraft:cobblestone", "plain", "c:cobblestones");
        FilterRules.Key namedCobble = key("minecraft:cobblestone", "named", "c:cobblestones");
        FilterRules.Key deepslate = key("minecraft:cobbled_deepslate", "plain", "c:cobblestones");
        FilterRules.Key ore = key("nerospace:nerosium_ore", "plain", "c:ores");
        FilterRules.Key other = key("nerospace:xertz_quartz", "plain");
        List<FilterRules.Key> list = List.of(cobble);

        assertTrue(FilterRules.anyMatch(FilterRules.Match.ITEM, list, namedCobble), "item mode ignores components");
        assertFalse(FilterRules.anyMatch(FilterRules.Match.COMPONENTS, list, namedCobble));
        assertTrue(FilterRules.anyMatch(FilterRules.Match.COMPONENTS, list, cobble));
        assertFalse(FilterRules.anyMatch(FilterRules.Match.ITEM, list, deepslate));
        assertTrue(FilterRules.anyMatch(FilterRules.Match.TAG, list, deepslate));
        assertFalse(FilterRules.anyMatch(FilterRules.Match.TAG, list, ore));
        assertTrue(FilterRules.anyMatch(FilterRules.Match.MOD, List.of(ore), other));
        assertFalse(FilterRules.anyMatch(FilterRules.Match.MOD, List.of(ore), cobble));
        assertFalse(FilterRules.anyMatch(FilterRules.Match.TAG, List.of(other), other), "no tags, no tag match");
        assertEquals(FilterRules.Match.COMPONENTS, FilterRules.Match.ITEM.next());
        assertEquals(FilterRules.Match.ITEM, FilterRules.Match.MOD.next());
        assertEquals(FilterRules.Match.ITEM, FilterRules.Match.byOrdinal(42));
    }

    @Test
    void allowAndDenyLists() {
        FilterRules.Key cobble = key("minecraft:cobblestone", "plain");
        FilterRules.Key dirt = key("minecraft:dirt", "plain");
        List<FilterRules.Key> list = List.of(cobble);
        assertTrue(FilterRules.routesToPack(false, FilterRules.Match.ITEM, list, cobble));
        assertFalse(FilterRules.routesToPack(false, FilterRules.Match.ITEM, list, dirt));
        assertFalse(FilterRules.routesToPack(true, FilterRules.Match.ITEM, list, cobble));
        assertTrue(FilterRules.routesToPack(true, FilterRules.Match.ITEM, list, dirt));
        assertFalse(FilterRules.routesToPack(false, FilterRules.Match.ITEM, List.of(), dirt), "empty allow list: none");
        assertTrue(FilterRules.routesToPack(true, FilterRules.Match.ITEM, List.of(), dirt), "empty deny list: all");
    }

    @Test
    void voidSafety() {
        FilterRules.Key cobble = key("minecraft:cobblestone", "plain", "c:cobblestones");
        FilterRules.Key deepslate = key("minecraft:cobbled_deepslate", "plain", "c:cobblestones");
        FilterRules.Key namedCobble = key("minecraft:cobblestone", "named", "c:cobblestones");
        List<FilterRules.Key> list = List.of(cobble);
        assertTrue(VoidRules.mayVoid(true, FilterRules.Match.ITEM, list, cobble, false, false));
        assertFalse(VoidRules.mayVoid(false, FilterRules.Match.ITEM, list, cobble, false, false), "not fitted");
        assertFalse(VoidRules.mayVoid(true, FilterRules.Match.ITEM, List.of(), cobble, false, false), "never a wildcard");
        assertFalse(VoidRules.mayVoid(true, FilterRules.Match.ITEM, null, cobble, false, false));
        assertFalse(VoidRules.mayVoid(true, FilterRules.Match.TAG, list, deepslate, false, false), "never by tag");
        assertFalse(VoidRules.mayVoid(true, FilterRules.Match.MOD, list, cobble, false, false), "never by mod");
        assertFalse(VoidRules.mayVoid(true, FilterRules.Match.ITEM, list, cobble, true, false), "never storage");
        assertFalse(VoidRules.mayVoid(true, FilterRules.Match.ITEM, list, namedCobble, false, true),
                "item mode keeps a named stack");
        assertTrue(VoidRules.mayVoid(true, FilterRules.Match.COMPONENTS, List.of(namedCobble), namedCobble, false, true),
                "an exact entry may name it");
        assertFalse(VoidRules.mayVoid(true, FilterRules.Match.ITEM, list, deepslate, false, false));
        assertEquals(FilterRules.Match.COMPONENTS, VoidRules.nextMode(FilterRules.Match.ITEM));
        assertEquals(FilterRules.Match.ITEM, VoidRules.nextMode(FilterRules.Match.COMPONENTS));
        assertEquals(FilterRules.Match.ITEM, VoidRules.nextMode(FilterRules.Match.TAG));
    }

    @Test
    void refillTrigger() {
        assertTrue(RefillRules.ranOut(1, true, true, false, false));
        assertTrue(RefillRules.ranOut(2, true, true, false, false));
        assertFalse(RefillRules.ranOut(64, true, true, false, false), "a whole stack thrown is not used up");
        assertFalse(RefillRules.ranOut(1, false, true, false, false));
        assertFalse(RefillRules.ranOut(1, true, false, false, false), "changed slot");
        assertFalse(RefillRules.ranOut(1, true, true, true, false), "in a container screen");
        assertFalse(RefillRules.ranOut(1, true, true, false, true), "carrying on the cursor");
        assertFalse(RefillRules.ranOut(0, true, true, false, false));
    }

    @Test
    void refillChoice() {
        List<RefillRules.Candidate> slots = new ArrayList<>();
        slots.add(null);
        slots.add(new RefillRules.Candidate(false, false, false, 64, false));
        slots.add(new RefillRules.Candidate(true, true, false, 10, false));
        slots.add(new RefillRules.Candidate(true, true, false, 40, false));
        slots.add(new RefillRules.Candidate(true, true, false, 64, true));
        assertEquals(3, RefillRules.choose(slots), "most items, never a locked slot");

        List<RefillRules.Candidate> tools = List.of(
                new RefillRules.Candidate(false, true, false, 5, false),
                new RefillRules.Candidate(false, true, true, 1, false));
        assertEquals(1, RefillRules.choose(tools), "a same-kind tool, not a same-item stack with other data");
        assertEquals(-1, RefillRules.choose(List.of(new RefillRules.Candidate(false, true, false, 5, false))));
        assertEquals(-1, RefillRules.choose(List.of()));
    }

    @Test
    void compactionSelection() {
        CompactRules.Probe ingotToBlock = new CompactRules.Probe(9, 1, false, true, true, 9);
        CompactRules.Probe quartzBlock = new CompactRules.Probe(4, 1, false, true, true, 4);
        CompactRules.Probe craftingTable = new CompactRules.Probe(4, 1, false, true, false, 0);
        CompactRules.Probe snowBlock = new CompactRules.Probe(4, 1, false, true, false, 6);
        CompactRules.Probe lossy = new CompactRules.Probe(9, 1, false, true, true, 4);
        CompactRules.Probe twoOut = new CompactRules.Probe(9, 2, false, true, true, 9);
        CompactRules.Probe self = new CompactRules.Probe(9, 1, true, true, true, 9);
        CompactRules.Probe tagged = new CompactRules.Probe(9, 1, false, false, true, 9);

        assertTrue(CompactRules.reversible(ingotToBlock));
        assertTrue(CompactRules.reversible(quartzBlock));
        assertFalse(CompactRules.reversible(craftingTable), "not reversible");
        assertFalse(CompactRules.reversible(snowBlock), "reverse makes something else");
        assertFalse(CompactRules.reversible(lossy), "reverse gives fewer back");
        assertFalse(CompactRules.reversible(twoOut));
        assertFalse(CompactRules.reversible(self));
        assertFalse(CompactRules.reversible(tagged));
        assertFalse(CompactRules.reversible(null));
        assertFalse(CompactRules.reversible(new CompactRules.Probe(8, 1, false, true, true, 8)));

        assertEquals(9, CompactRules.choose(ingotToBlock, quartzBlock), "3x3 first");
        assertEquals(4, CompactRules.choose(null, quartzBlock));
        assertEquals(4, CompactRules.choose(lossy, quartzBlock));
        assertEquals(0, CompactRules.choose(null, craftingTable));

        assertEquals(0, CompactRules.batches(8, 9));
        assertEquals(1, CompactRules.batches(17, 9));
        assertEquals(7, CompactRules.batches(63, 9));
        assertEquals(CompactRules.MAX_BATCHES, CompactRules.batches(100000, 4));
        assertEquals(0, CompactRules.batches(10, 0));
    }
}
