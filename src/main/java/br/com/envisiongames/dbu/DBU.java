package br.com.envisiongames.dbu;

import net.minecraftforge.fml.common.Mod;

/** Isolated experimental Forge entrypoint; does not access legacy saves. */
@Mod(DBU.MOD_ID)
public final class DBU {
    public static final String MOD_ID = "dbu";
    public DBU() {
        // Gameplay modules are added only behind tested contracts.
    }
}
