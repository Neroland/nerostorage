package za.co.neroland.nerostorage.network;

/**
 * Where clientbound payloads land. Common code only sees this interface; the client installs its implementation from
 * its client entry point, so no client class loads on a dedicated server. Until then every payload is ignored. Also
 * where the Item Finder's client-side use goes, for the same reason.
 */
public interface ClientSink {

    ClientSink NONE = new ClientSink() { };

    default void notice(StoragePayloads.PackNotice p) { }

    default void backState(StoragePayloads.BackState p) { }

    default void sharedPeople(StoragePayloads.SharedPeople p) { }
    default void highlight(StoragePayloads.Highlight p) { }

    /** This client's own player used an Item Finder. */
    default void useFinder(net.minecraft.world.entity.player.Player player,
            net.minecraft.world.InteractionHand hand) { }

    /** The installed sink. */
    final class Holder {
        private static volatile ClientSink sink = NONE;

        private Holder() {
        }

        public static ClientSink get() {
            return sink;
        }

        public static void install(ClientSink next) {
            sink = next == null ? NONE : next;
        }
    }
}
