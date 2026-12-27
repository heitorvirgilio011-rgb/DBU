package br.com.dbu.experimental.forge;

import net.minecraftforge.common.ForgeConfigSpec;

/** serverconfig/dbuexperimental-server.toml de cada mundo; o Forge envia ao cliente na entrada. */
public final class ServerConfig {
    /**
     * Ligadas de fábrica desde a TX97, por decisão do fundador.
     * Chave nova de propósito: os mundos antigos gravaram a anterior desligada e ela continuaria valendo.
     */
    public static final ForgeConfigSpec.BooleanValue FORMS;
    public static final ForgeConfigSpec SPEC;
    static {
        ForgeConfigSpec.Builder b = new ForgeConfigSpec.Builder();
        FORMS = b.comment("Transformacoes. Desligar tira a forma de quem estiver transformado e guarda o que ja foi despertado.").define("transformacoes", true);
        SPEC = b.build();
    }
    private ServerConfig() {}
}
