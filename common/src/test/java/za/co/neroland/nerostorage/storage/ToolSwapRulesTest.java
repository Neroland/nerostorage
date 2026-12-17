package za.co.neroland.nerostorage.storage;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.Arrays;
import java.util.List;

import org.junit.jupiter.api.Test;

import za.co.neroland.nerostorage.storage.ToolSwapRules.Displaced;
import za.co.neroland.nerostorage.storage.ToolSwapRules.Gate;
import za.co.neroland.nerostorage.storage.ToolSwapRules.Tool;

class ToolSwapRulesTest {

    private static final Tool HAND = new Tool(false, 1.0F, false);

    @Test
    void gateOrder() {
        assertEquals(Gate.OK, ToolSwapRules.gate(true, true, true, false, false, -1, -1));
        assertEquals(Gate.SERVER_OFF, ToolSwapRules.gate(false, false, false, true, true, 0, 0));
        assertEquals(Gate.PLAYER_OFF, ToolSwapRules.gate(true, false, true, false, false, -1, -1));
        assertEquals(Gate.ROLL_OFF, ToolSwapRules.gate(true, true, false, false, false, -1, -1));
        assertEquals(Gate.SPECTATOR, ToolSwapRules.gate(true, true, true, true, false, -1, -1));
        assertEquals(Gate.USING_ITEM, ToolSwapRules.gate(true, true, true, false, true, -1, -1));
        assertEquals(Gate.IN_COMBAT, ToolSwapRules.gate(true, true, true, false, false, 0, -1));
        assertEquals(Gate.IN_COMBAT,
                ToolSwapRules.gate(true, true, true, false, false, ToolSwapRules.COMBAT_TICKS - 1, -1));
        assertEquals(Gate.OK, ToolSwapRules.gate(true, true, true, false, false, ToolSwapRules.COMBAT_TICKS, -1));
        assertEquals(Gate.COOLDOWN, ToolSwapRules.gate(true, true, true, false, false, -1, 3));
        assertEquals(Gate.OK, ToolSwapRules.gate(true, true, true, false, false, -1, ToolSwapRules.SWAP_COOLDOWN));
    }

    @Test
    void picksFastestCorrectTool() {
        List<Tool> roll = Arrays.asList(new Tool(true, 4.0F, false), null, new Tool(true, 8.0F, false),
                new Tool(false, 20.0F, false), new Tool(true, 12.0F, true));
        assertEquals(2, ToolSwapRules.choose(HAND, roll, true));
    }

    @Test
    void keepsAGoodHeldTool() {
        List<Tool> roll = List.of(new Tool(true, 6.0F, false));
        assertEquals(-1, ToolSwapRules.choose(new Tool(true, 8.0F, false), roll, true));
        assertEquals(-1, ToolSwapRules.choose(new Tool(true, 6.0F, false), roll, true));
        assertEquals(0, ToolSwapRules.choose(new Tool(true, 4.0F, false), roll, true));
    }

    @Test
    void anyCorrectToolBeatsAWrongOneWhenTheBlockNeedsIt() {
        // The held item is fast but cannot harvest; a slower correct tool wins.
        List<Tool> roll = List.of(new Tool(true, 2.0F, false));
        assertEquals(0, ToolSwapRules.choose(new Tool(false, 5.0F, false), roll, true));
        // A block that drops by hand keeps the faster held item.
        assertEquals(-1, ToolSwapRules.choose(new Tool(false, 5.0F, false), roll, false));
    }

    @Test
    void ignoresToolsNoFasterThanAHand() {
        assertEquals(-1, ToolSwapRules.choose(HAND, List.of(new Tool(true, 1.0F, false)), false));
        assertEquals(-1, ToolSwapRules.choose(HAND, List.of(), true));
    }

    @Test
    void displacedItem() {
        assertEquals(Displaced.NOTHING, ToolSwapRules.displaced(true, false, false));
        assertEquals(Displaced.INTO_ROLL, ToolSwapRules.displaced(false, true, false));
        assertEquals(Displaced.INTO_INVENTORY, ToolSwapRules.displaced(false, false, true));
        assertEquals(Displaced.NO_ROOM, ToolSwapRules.displaced(false, false, false));
    }
}
