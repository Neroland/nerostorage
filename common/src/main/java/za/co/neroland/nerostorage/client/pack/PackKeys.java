package za.co.neroland.nerostorage.client.pack;

import java.util.List;

import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.inventory.CreativeModeInventoryScreen;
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

    private PackKeys() {
    }

    public static List<KeyMapping> all() {
        return ALL;
    }

    /**
     * Client setup: hides the back slot inside the creative inventory, which has no place for it, and installs the
     * client sink for pack module notices and back-state bytes from the server.
     */
    public static void init() {
        za.co.neroland.nerostorage.network.ClientSink.Holder.install(new PackClientSink());
        BackSlots.setHiddenOnClient(() -> screen(Minecraft.getInstance()) instanceof CreativeModeInventoryScreen);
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
    }
}
