package za.co.neroland.nerostorage.pack;

import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Player;

/** The one-slot container behind a player's back slot: any change updates the synced back-slot byte. */
public final class BackContainer extends SimpleContainer {

    private final Player owner;

    public BackContainer(Player owner) {
        super(1);
        this.owner = owner;
    }

    @Override
    public void setChanged() {
        super.setChanged();
        BackSlots.refresh(this.owner);
    }
}
