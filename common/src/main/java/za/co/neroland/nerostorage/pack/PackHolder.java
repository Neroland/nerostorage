package za.co.neroland.nerostorage.pack;

import net.minecraft.world.SimpleContainer;

/**
 * What NeroStorage keeps on every player (added to {@code Player} by {@code mixin.PlayerMixin}): the one-slot back
 * container and whether the back slot has been unlocked with a Pack Harness. Both are saved with the player like the
 * vanilla inventory. The back-state byte lets every client draw a worn pack on its wearer.
 */
public interface PackHolder {

    /** The back slot's one-slot container. */
    SimpleContainer nerostorage$back();

    boolean nerostorage$backUnlocked();

    void nerostorage$setBackUnlocked(boolean unlocked);

    /**
     * The back-state byte ({@code PackRules.syncByte}): computed on the server, set on clients from the
     * {@code BackState} payload.
     */
    byte nerostorage$backSync();

    void nerostorage$setBackSync(byte value);

    /**
     * The worn pack's dye colour as {@code 0xFFRRGGBB}, or 0 when it is not dyed: computed on the server with the
     * back-state byte, set on clients from the {@code BackState} payload.
     */
    int nerostorage$backColour();

    void nerostorage$setBackColour(int colour);

    /** The worn pack's module state for this session: memory only, never saved, gone with the player entity. */
    PackRuntime nerostorage$runtime();
}
