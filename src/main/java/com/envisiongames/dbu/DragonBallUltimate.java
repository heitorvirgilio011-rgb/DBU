package com.envisiongames.dbu;

import net.minecraftforge.fml.common.Mod;

/**
 * Experimental, isolated DBU bootstrap.
 * Gameplay systems are intentionally not implemented in this bootstrap.
 */
@Mod(DragonBallUltimate.MOD_ID)
public final class DragonBallUltimate {
    public static final String MOD_ID = "dbu";

    public DragonBallUltimate() {
        // Keep bootstrap side-effect free until server-authoritative contracts are approved.
    }
}
