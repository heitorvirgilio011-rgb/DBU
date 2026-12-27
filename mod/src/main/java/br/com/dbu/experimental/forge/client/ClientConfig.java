package br.com.dbu.experimental.forge.client;

import net.minecraftforge.common.ForgeConfigSpec;

/** config/dbuexperimental-client.toml */
public final class ClientConfig {
    /** Ligado de fábrica por decisão do fundador em 24/12/2026. Nome novo de propósito: o antigo visualGeradoPorCodigo ficou gravado como false em quem já jogou. */
    public static final ForgeConfigSpec.BooleanValue GENERATED_SKIN;
    public static final ForgeConfigSpec SPEC;
    static {
        ForgeConfigSpec.Builder b = new ForgeConfigSpec.Builder();
        GENERATED_SKIN = b.comment("Desenha pele, cabelo e roupa por codigo. Desligado, usa a skin do Minecraft.").define("visualDaRaca", true);
        SPEC = b.build();
    }
    private ClientConfig() {}
}
