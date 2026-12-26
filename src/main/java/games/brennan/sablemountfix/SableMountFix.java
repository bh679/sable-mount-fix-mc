package games.brennan.sablemountfix;

import com.mojang.logging.LogUtils;
import net.neoforged.fml.common.Mod;
import org.slf4j.Logger;

/** Entry point. The fixes are {@link RiddenMountOnSubLevel} on the client and {@link MountMoveCheck} on the server. */
@Mod(SableMountFix.MOD_ID)
public final class SableMountFix {

    public static final String MOD_ID = "sable_mount_fix";
    private static final Logger LOGGER = LogUtils.getLogger();

    public SableMountFix() {
        LOGGER.info("[SableMountFix] active");
    }
}
