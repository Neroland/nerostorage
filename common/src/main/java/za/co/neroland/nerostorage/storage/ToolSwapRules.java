package za.co.neroland.nerostorage.storage;

import java.util.List;

/**
 * The Tool Roll's auto-swap, pure: whether a swap may be considered at all, and which tool in the roll is better than
 * the one in hand for the block being broken. A tool is better when it mines the block faster and is the correct
 * tool for it (or the block needs no tool). Unit-tested on a plain JVM.
 */
public final class ToolSwapRules {

    /** Ticks after the player last hit a mob during which no swap happens (combat). */
    public static final int COMBAT_TICKS = 60;
    /** Ticks between two swaps for one player. */
    public static final int SWAP_COOLDOWN = 10;

    private ToolSwapRules() {
    }

    /** Why a swap is or is not considered. */
    public enum Gate {
        OK, SERVER_OFF, PLAYER_OFF, ROLL_OFF, USING_ITEM, IN_COMBAT, COOLDOWN, SPECTATOR
    }

    /**
     * Whether a swap may be considered: the server allows it, the player has not opted out on their client, the roll's
     * auto mode is on, the player is not using an item (eating, drawing a bow, blocking), has not hit a mob in the last
     * {@link #COMBAT_TICKS} ticks and is not on cooldown.
     */
    public static Gate gate(boolean serverOn, boolean playerOn, boolean rollOn, boolean spectator, boolean usingItem,
            long ticksSinceAttack, long ticksSinceSwap) {
        if (!serverOn) {
            return Gate.SERVER_OFF;
        }
        if (!playerOn) {
            return Gate.PLAYER_OFF;
        }
        if (!rollOn) {
            return Gate.ROLL_OFF;
        }
        if (spectator) {
            return Gate.SPECTATOR;
        }
        if (usingItem) {
            return Gate.USING_ITEM;
        }
        if (ticksSinceAttack >= 0 && ticksSinceAttack < COMBAT_TICKS) {
            return Gate.IN_COMBAT;
        }
        if (ticksSinceSwap >= 0 && ticksSinceSwap < SWAP_COOLDOWN) {
            return Gate.COOLDOWN;
        }
        return Gate.OK;
    }

    /** A tool as the swap sees it, for one block. */
    public record Tool(boolean correct, float speed, boolean nearlyBroken) {
    }

    /**
     * The index of the best tool in {@code roll} for a block, or -1 when none beats {@code held}. A candidate must be
     * correct for the block (one of its tools), mine faster than 1 and faster than the held item, and not be one use from breaking. A held correct tool is never
     * swapped for an incorrect one. Ties go to the first slot.
     */
    public static int choose(Tool held, List<Tool> roll, boolean requiresTool) {
        int best = -1;
        float bestSpeed = held.speed();
        boolean heldOk = held.correct() || !requiresTool;
        for (int i = 0; i < roll.size(); i++) {
            Tool t = roll.get(i);
            if (t == null || t.nearlyBroken() || !t.correct() || t.speed() <= 1.0F) {
                continue;
            }
            if (t.speed() > bestSpeed || (!heldOk && best < 0)) {
                best = i;
                bestSpeed = Math.max(t.speed(), bestSpeed);
            }
        }
        return best;
    }

    /** Where the item that was in hand goes after a swap. */
    public enum Displaced {
        /** The hand was empty: nothing to put away. */
        NOTHING,
        /** Back into the roll slot the tool came from. */
        INTO_ROLL,
        /** Into a free inventory slot (the roll refuses it). */
        INTO_INVENTORY,
        /** Nowhere: the swap does not happen. */
        NO_ROOM
    }

    /** Where the held item goes: the roll when it accepts it, else a free inventory slot, else no swap. */
    public static Displaced displaced(boolean handEmpty, boolean rollAccepts, boolean inventoryHasRoom) {
        if (handEmpty) {
            return Displaced.NOTHING;
        }
        if (rollAccepts) {
            return Displaced.INTO_ROLL;
        }
        return inventoryHasRoom ? Displaced.INTO_INVENTORY : Displaced.NO_ROOM;
    }
}
