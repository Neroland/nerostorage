package za.co.neroland.nerostorage.pack;

import net.minecraft.network.chat.Component;

import za.co.neroland.nerostorage.network.StoragePayloads;

/** The text of each pack module and Drop Box notice, shared by the HUD card and the action-bar fallback. Counts only. */
public final class PackNotices {

    private PackNotices() {
    }

    public static Component title(int kind) {
        return switch (kind) {
            case StoragePayloads.PackNotice.MAGNET_ON, StoragePayloads.PackNotice.MAGNET_OFF ->
                    Component.translatable("notice.nerostorage.magnet");
            case StoragePayloads.PackNotice.PACK_FULL -> Component.translatable("notice.nerostorage.pack_full");
            case StoragePayloads.PackNotice.DROP_BOX -> Component.translatable("notice.nerostorage.drop_box");
            case StoragePayloads.PackNotice.UPLINK_RANGE, StoragePayloads.PackNotice.UPLINK_FULL,
                    StoragePayloads.PackNotice.UPLINK_LOST -> Component.translatable("notice.nerostorage.uplink");
            default -> Component.translatable("notice.nerostorage.voided");
        };
    }

    public static Component body(int kind, int count) {
        return switch (kind) {
            case StoragePayloads.PackNotice.MAGNET_ON -> Component.translatable("notice.nerostorage.magnet.on");
            case StoragePayloads.PackNotice.MAGNET_OFF -> Component.translatable("notice.nerostorage.magnet.off");
            case StoragePayloads.PackNotice.PACK_FULL -> Component.translatable("notice.nerostorage.pack_full.body");
            case StoragePayloads.PackNotice.DROP_BOX ->
                    Component.translatable("notice.nerostorage.drop_box.body", count);
            case StoragePayloads.PackNotice.UPLINK_RANGE -> Component.translatable("notice.nerostorage.uplink.range");
            case StoragePayloads.PackNotice.UPLINK_FULL -> Component.translatable("notice.nerostorage.uplink.full");
            case StoragePayloads.PackNotice.UPLINK_LOST -> Component.translatable("notice.nerostorage.uplink.lost");
            default -> Component.translatable("notice.nerostorage.voided.body", count);
        };
    }
}
