package br.com.dbu.bootstrap;

import com.mojang.logging.LogUtils;
import net.minecraftforge.fml.common.Mod;

/** Mod vazio: serve so para provar que o ambiente compila e carrega no Forge. */
@Mod("dbubootstrap")
public final class DbuBootstrap {
    public DbuBootstrap() { LogUtils.getLogger().info("DBU_BOOTSTRAP carregado"); }
}
