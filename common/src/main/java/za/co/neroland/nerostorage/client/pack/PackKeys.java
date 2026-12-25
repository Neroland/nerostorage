package za.co.neroland.nerostorage.client.pack;

import java.util.List;

import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
//? if >=1.21.9 {
import net.minecraft.resources.Identifier;
//?}

import za.co.neroland.nerostorage.NeroStorageCommon;
import za.co.neroland.nerostorage.pack.BackSlots;

/**
 * The Open Pack key (default B) and the Toggle Magnet key (unbound), under the NeroStorage category, and the client
 * tick that answers them. Each sends a vanilla menu button on the player's own inventory menu; the server checks it
 * and opens the worn pack or switches its magnet.
 * Each loader registers {@link #all()} and calls {@link #tick()} once per client tick. Client only.
 */
public final class PackKeys {

    //? if >=1.21.9 {
    public static final KeyMapping.Category CATEGORY = KeyMapping.Category.register(
            Identifier.fromNamespaceAndPath(NeroStorageCommon.MOD_ID, NeroStorageCommon.MOD_ID));
    //?} else {
    /*public static final String CATEGORY = "key.category.nerostorage.nerostorage";
    *///?}

    public static final KeyMapping OPEN_PACK = new KeyMapping("key.nerostorage.open_pack",
            InputConstants.KEY_B, CATEGORY);

    /**
     * Toggle Magnet: unbound by default. Key codes come from {@link InputConstants} on every line: 26.4 moved to SDL
     * scancodes, where a raw GLFW code names another key and -1 is not "unbound" but an out-of-range index.
     */
    public static final KeyMapping TOGGLE_MAGNET = new KeyMapping("key.nerostorage.toggle_magnet",
            InputConstants.UNKNOWN.getValue(), CATEGORY);

    private static final List<KeyMapping> ALL = List.of(OPEN_PACK, TOGGLE_MAGNET);

    /** Re-sends an off setting this often, in case the server's rate limit dropped a press. */
    private static final int TOOL_SWAP_RESEND = 600;
    private static Object toolSwapSentTo;
    private static boolean toolSwapSent = true;
    private static int toolSwapAge;

    private PackKeys() {
    }

    public static List<KeyMapping> all() {
        return ALL;
    }

    /**
     * Client setup: installs the client sink for pack module notices and back-state bytes from the server.
     */
    public static void init() {
        za.co.neroland.nerostorage.network.ClientSink.Holder.install(new PackClientSink());
    }

    private static net.minecraft.client.gui.screens.Screen screen(Minecraft mc) {
        //? if <26.2 {
        /*return mc.screen;
        *///?} else {
        return mc.gui.screen();
        //?}
    }

    /** Once per client tick. */
    public static void tick() {
        Minecraft mc = Minecraft.getInstance();
        while (OPEN_PACK.consumeClick()) {
            if (mc.player != null && mc.gameMode != null && screen(mc) == null) {
                mc.gameMode.handleInventoryButtonClick(mc.player.inventoryMenu.containerId, BackSlots.BUTTON_OPEN);
            }
        }
        while (TOGGLE_MAGNET.consumeClick()) {
            if (mc.player != null && mc.gameMode != null && screen(mc) == null) {
                mc.gameMode.handleInventoryButtonClick(mc.player.inventoryMenu.containerId, BackSlots.BUTTON_MAGNET);
            }
        }
        toolSwapSetting(mc);
        za.co.neroland.nerostorage.client.finder.ClientFinder.tick();
    }

    /**
     * Tells the server this computer's Tool Roll setting ({@code toolRollAutoSwap}, client-local) when it or the
     * player changed; the server keeps it for the session only. On is the server's default, so a fresh player sends
     * only an off setting.
     */
    private static void toolSwapSetting(Minecraft mc) {
        if (mc.player == null || mc.gameMode == null) {
            toolSwapSentTo = null;
            toolSwapSent = true;
            return;
        }
        boolean wanted = za.co.neroland.nerostorage.config.NeroStorageConfig.toolRollAutoSwap();
        boolean fresh = toolSwapSentTo != mc.player;
        if (fresh && wanted) {
            toolSwapSentTo = mc.player;
            toolSwapSent = true;
            return;
        }
        toolSwapAge++;
        boolean due = fresh || wanted != toolSwapSent || (!wanted && toolSwapAge >= TOOL_SWAP_RESEND);
        if (!due || screen(mc) != null) {
            return;
        }
        mc.gameMode.handleInventoryButtonClick(mc.player.inventoryMenu.containerId,
                wanted ? BackSlots.BUTTON_TOOL_SWAP_ON : BackSlots.BUTTON_TOOL_SWAP_OFF);
        toolSwapSentTo = mc.player;
        toolSwapSent = wanted;
        toolSwapAge = 0;
    }
}
