package com.envisiongames.dbu;

import com.mojang.logging.LogUtils;
import net.minecraftforge.fml.common.Mod;
import org.slf4j.Logger;

/**
 * Experimental, isolated DBU bootstrap.
 * Gameplay systems are intentionally not implemented in this bootstrap.
 */
@Mod(DragonBallUltimate.MOD_ID)
public final class DragonBallUltimate {
    public static final String MOD_ID = "dbu";
    private static final Logger LOGGER = LogUtils.getLogger();

    public DragonBallUltimate() {
        LOGGER.info("DBU_BOOTSTRAP_LOADED modId={} version=0.1.0-alpha", MOD_ID);
    }
}
