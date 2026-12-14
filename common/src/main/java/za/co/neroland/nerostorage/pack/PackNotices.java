package za.co.neroland.nerostorage.pack;

import net.minecraft.network.chat.Component;

import za.co.neroland.nerostorage.network.StoragePayloads;

/** The text of each pack module notice, shared by the HUD card and the action-bar fallback. Counts only. */
public final class PackNotices {

    private PackNotices() {
    }

    public static Component title(int kind) {
        return switch (kind) {
            case StoragePayloads.PackNotice.MAGNET_ON, StoragePayloads.PackNotice.MAGNET_OFF ->
                    Component.translatable("notice.nerostorage.magnet");
            case StoragePayloads.PackNotice.PACK_FULL -> Component.translatable("notice.nerostorage.pack_full");
            default -> Component.translatable("notice.nerostorage.voided");
        };
    }

    public static Component body(int kind, int count) {
        return switch (kind) {
            case StoragePayloads.PackNotice.MAGNET_ON -> Component.translatable("notice.nerostorage.magnet.on");
            case StoragePayloads.PackNotice.MAGNET_OFF -> Component.translatable("notice.nerostorage.magnet.off");
            case StoragePayloads.PackNotice.PACK_FULL -> Component.translatable("notice.nerostorage.pack_full.body");
            default -> Component.translatable("notice.nerostorage.voided.body", count);
        };
    }
}
