package za.co.neroland.nerostorage.client.pack;

import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

import za.co.neroland.nerolandcore.client.notify.HudNotification;
import za.co.neroland.nerolandcore.client.notify.NeroNotifications;

import za.co.neroland.nerostorage.NeroStorageCommon;
import za.co.neroland.nerostorage.client.finder.ClientFinder;
import za.co.neroland.nerostorage.network.ClientSink;
import za.co.neroland.nerostorage.network.StoragePayloads;
import za.co.neroland.nerostorage.pack.BackSlots;
import za.co.neroland.nerostorage.pack.PackNotices;
import za.co.neroland.nerostorage.registry.ModItems;
import za.co.neroland.nerostorage.shared.SharedSettingsMenu;

/**
 * Where NeroStorage's clientbound payloads land on the client: pack module notices go to Core's shared HUD notification
 * stack (one card per kind, collapsing repeats), back-state bytes onto the players they belong to, and block outlines to
 * {@link ClientFinder}. Client only;
 * installed by {@link PackKeys#init()}.
 */
final class PackClientSink implements ClientSink {

    private static final int AMBER = 0xFFFFA940;
    private static final int VIOLET = 0xFFC478FF;
    private static final int RED = 0xFFE05050;

    @Override
    public void notice(StoragePayloads.PackNotice p) {
        if (p.kind() < 0 || p.kind() >= StoragePayloads.PackNotice.KINDS) {
            return;
        }
        ItemStack icon = switch (p.kind()) {
            case StoragePayloads.PackNotice.MAGNET_ON, StoragePayloads.PackNotice.MAGNET_OFF ->
                    new ItemStack(ModItems.MAGNET_MODULE.get());
            case StoragePayloads.PackNotice.PACK_FULL -> new ItemStack(ModItems.FIELD_PACK.get());
            case StoragePayloads.PackNotice.DROP_BOX -> new ItemStack(ModItems.DROP_BOX.get());
            case StoragePayloads.PackNotice.UPLINK_RANGE, StoragePayloads.PackNotice.UPLINK_FULL,
                    StoragePayloads.PackNotice.UPLINK_LOST -> new ItemStack(ModItems.UPLINK_MODULE.get());
            default -> new ItemStack(ModItems.VOID_FILTER_MODULE.get());
        };
        int accent = switch (p.kind()) {
            case StoragePayloads.PackNotice.PACK_FULL, StoragePayloads.PackNotice.UPLINK_FULL,
                    StoragePayloads.PackNotice.UPLINK_LOST -> RED;
            case StoragePayloads.PackNotice.VOIDED -> VIOLET;
            default -> AMBER;
        };
        NeroNotifications.post(HudNotification.builder(NeroStorageCommon.MOD_ID)
                .title(PackNotices.title(p.kind()))
                .body(PackNotices.body(p.kind(), p.count()))
                .icon(icon)
                .accent(accent)
                .collapseKey("nerostorage:pack_notice_" + p.kind())
                .build());
    }

    @Override
    public void sharedPeople(StoragePayloads.SharedPeople p) {
        Player player = Minecraft.getInstance().player;
        if (player != null && player.containerMenu instanceof SharedSettingsMenu menu
                && menu.containerId == p.containerId()) {
            menu.showPeople(p.helpers(), p.candidates());
        }
    }

    @Override
    public void backState(StoragePayloads.BackState p) {
        ClientLevel level = Minecraft.getInstance().level;
        if (level != null && level.getEntity(p.entityId()) instanceof Player player) {
            BackSlots.applyState(player, p.state(), p.colour());
        }
    }

    @Override
    public void highlight(StoragePayloads.Highlight p) {
        ClientFinder.show(p);
    }

    @Override
    public void useFinder(Player player, InteractionHand hand) {
        ClientFinder.use(player, hand);
    }
}
