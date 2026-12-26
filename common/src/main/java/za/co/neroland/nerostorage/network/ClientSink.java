package za.co.neroland.nerostorage.network;

/**
 * Where clientbound payloads land. Common code only sees this interface; the client installs its implementation from
 * its client entry point, so no client class loads on a dedicated server. Until then every payload is ignored.
 */
public interface ClientSink {

    ClientSink NONE = new ClientSink() { };

    default void notice(StoragePayloads.PackNotice p) { }

    default void backState(StoragePayloads.BackState p) { }

    default void sharedPeople(StoragePayloads.SharedPeople p) { }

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
