package za.co.neroland.nerostorage.link;

import java.util.UUID;

import com.google.gson.JsonObject;

import za.co.neroland.nerolandcore.link.LinkEvent;
import za.co.neroland.nerolandcore.link.NeroLinkRegistry;
import za.co.neroland.nerostorage.config.NeroStorageConfig;
import za.co.neroland.nerostorage.telemetry.NeroStorageTelemetry;

/**
 * The link module's one event, {@code lost_packs}, for a marker's owner only: a pack was lost, or a lost pack was picked
 * up. The payload is the change and how many markers the owner has left: no place, item, name or id, and nothing about
 * who picked the pack up. A failure to publish never reaches gameplay.
 */
public final class StorageLinkEvents {

    public static final String TOPIC_LOST_PACKS = "lost_packs";

    /** What happened to a lost pack. */
    public enum Change {
        LOST("lost"), RECOVERED("recovered");

        private final String id;

        Change(String id) {
            this.id = id;
        }
    }

    private StorageLinkEvents() {
    }

    static JsonObject payload(Change change, int count) {
        JsonObject out = new JsonObject();
        out.addProperty("change", change.id);
        out.addProperty("count", count);
        return out;
    }

    /** Tells {@code owner}'s companion clients about {@code change}; {@code count} is the markers they have left. */
    public static void publish(UUID owner, Change change, int count) {
        try {
            if (NeroStorageConfig.linkModuleEnabled()) {
                NeroLinkRegistry.eventBus().publish(LinkEvent.forPlayer(StorageLinkModule.MODULE_ID, TOPIC_LOST_PACKS,
                        owner, payload(change, count)));
            }
        } catch (RuntimeException | LinkageError e) {
            NeroStorageTelemetry.captureHandledException(e, "link-module", "publish");
        }
    }
}
