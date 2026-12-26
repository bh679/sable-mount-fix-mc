package games.brennan.sablemountfix;

import net.minecraft.server.network.ServerGamePacketListenerImpl;
import org.junit.jupiter.api.Test;

import java.util.Arrays;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** On a sub-level the server's replay limits go; anywhere else they must stay exactly vanilla's. */
class MountMoveCheckTest {

    @Test
    void offASubLevelVanillasLimitsStay() {
        assertEquals(0.0625, MountMoveCheck.limit(0.0625, false));
        assertEquals(100.0, MountMoveCheck.limit(100.0, false));
    }

    @Test
    void onASubLevelNoDistanceIsTooFar() {
        assertTrue(1.0E12 <= MountMoveCheck.limit(0.0625, true));
    }

    /** Loading the class applies the mixin, which fails if any of its three hooks has no target. */
    @Test
    void theHooksAreInTheServersMountCheck() {
        long hooks = Arrays.stream(ServerGamePacketListenerImpl.class.getDeclaredMethods())
                .filter(method -> method.getName().contains("sablemountfix$"))
                .count();
        assertTrue(hooks >= 3, "expected the three hooks, found " + hooks);
    }
}
