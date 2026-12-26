package games.brennan.sablemountfix;

import com.mojang.logging.LogUtils;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.loading.FMLEnvironment;
import org.slf4j.Logger;

/** Entry point. The fix itself is {@link RiddenMountOnSubLevel}, which only runs on a client. */
@Mod(SableMountFix.MOD_ID)
public final class SableMountFix {

    public static final String MOD_ID = "sable_mount_fix";
    private static final Logger LOGGER = LogUtils.getLogger();

    public SableMountFix() {
        LOGGER.info("[SableMountFix] {}", FMLEnvironment.dist.isClient() ? "active" : "nothing to do on a server");
    }
}
