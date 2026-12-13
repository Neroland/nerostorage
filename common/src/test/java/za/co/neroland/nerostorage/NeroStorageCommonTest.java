package za.co.neroland.nerostorage;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

/** The scaffold's smoke test: the mod id every manifest, registry and channel name is built from. */
class NeroStorageCommonTest {

    @Test
    void modIdIsNerostorage() {
        assertEquals("nerostorage", NeroStorageCommon.MOD_ID);
    }
}
