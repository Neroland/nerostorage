package za.co.neroland.nerostorage.progression;

import java.util.List;

import org.jetbrains.annotations.Nullable;

import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;

import za.co.neroland.nerolandcore.progression.ProgressionGates;

import za.co.neroland.nerostorage.NeroStorageCommon;
import za.co.neroland.nerostorage.telemetry.NeroStorageTelemetry;

/**
 * NeroStorage's player-scope <b>record gates</b> ({@code data/nerostorage/neroland_gates/*.json}): milestones a quest
 * pack or a trophy reads with {@code gate_open}. They have no {@code requires}, they are opened only here, and nothing
 * reads them to decide what a player may do.
 *
 * <p>The player id goes only into Core's gate store (Core erases it with the player's data); it is never logged,
 * broadcast or sent to telemetry (a failure reports the exception class and a fixed operation label).
 */
public final class StorageMilestones {

    public static final Identifier FIRST_PACK = gate("first_pack");
    public static final Identifier FIRST_MODULE = gate("first_module");
    public static final Identifier FIRST_UPGRADE = gate("first_upgrade");
    public static final Identifier VOID_PACK = gate("void_pack");
    public static final Identifier FIRST_CAMP = gate("first_camp");
    public static final Identifier FIRST_POUCH = gate("first_pouch");
    public static final Identifier TOOL_ROLL_SWAP = gate("tool_roll_swap");
    public static final Identifier FIRST_DOLLY_MOVE = gate("first_dolly_move");
    public static final Identifier TETHER_SAVED = gate("tether_saved");

    /** Every record gate, in the order the wiki lists them. */
    public static final List<Identifier> ALL = List.of(FIRST_PACK, FIRST_MODULE, FIRST_UPGRADE, VOID_PACK, FIRST_CAMP,
            FIRST_POUCH, TOOL_ROLL_SWAP, FIRST_DOLLY_MOVE, TETHER_SAVED);

    private StorageMilestones() {
    }

    private static Identifier gate(String path) {
        return Identifier.fromNamespaceAndPath(NeroStorageCommon.MOD_ID, path);
    }

    /** Opens {@code gate} for {@code player} if it is not open yet. A failure never reaches gameplay. */
    public static void record(@Nullable ServerPlayer player, Identifier gate) {
        if (player == null) {
            return;
        }
        try {
            if (!ProgressionGates.isOpen(player, gate)) {
                ProgressionGates.open(player, gate);
            }
        } catch (RuntimeException e) {
            NeroStorageTelemetry.captureHandledException(e, "progression", "record_gate");
        }
    }
}
