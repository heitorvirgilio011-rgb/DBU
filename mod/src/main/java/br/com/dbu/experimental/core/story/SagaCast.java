package br.com.dbu.experimental.core.story;

import br.com.dbu.experimental.core.RaceId;
import br.com.dbu.experimental.core.custom.*;

import java.util.Map;

/** Rosto, corpo e roupa do Mestre, do Batedor, de Bento, de Jussa e dos chefes que são gente. Os que são coisa (barco, raiz, sino) não estão aqui. */
public final class SagaCast {
    public record Role(RaceId race, LookCode.Look look) {}
    /** A chave é o chefe mais a posição dele no grupo. */
    public static final String MASTER = "mestre_do_vale/0", SCOUT = "batedor_do_vale/0";
    private static final Map<String, Role> ROLES = Map.of(
        MASTER, role(RaceId.NAMEKUSEIJIN, new Appearance(new Rgb(0x6F9A58), HairStyle.SEIXO, new Rgb(0x2B2433), new Rgb(0x2E3B2A), 108, 96,
            OutfitStyle.MANTO_DO_VALE, new Rgb(0xE6DCC2), new Rgb(0x2F6F73), RaceTrait.ANTENAS_LONGAS, new Rgb(0x6F9A58))),
        SagaTalk.BENTO, role(RaceId.HUMANO, new Appearance(new Rgb(0x9A6B48), HairStyle.TELHADO, new Rgb(0xCFC8BC), new Rgb(0x4B6B57), 96, 108,
            OutfitStyle.AVENTAL_DE_MOSAICO, new Rgb(0xC08A3E), new Rgb(0x2F6F73), RaceTrait.NENHUM, new Rgb(0x2F6F73))),
        SagaTalk.JUSSA, role(RaceId.HUMANO, new Appearance(new Rgb(0x6B442E), HairStyle.RABO_ALTO, new Rgb(0xC0502A), new Rgb(0x7A5A2A), 104, 98,
            OutfitStyle.TRAJE_DE_CANOEIRO, new Rgb(0x2C5F8A), new Rgb(0xE08A3C), RaceTrait.CACHECOL, new Rgb(0xE3C04A))),
        SCOUT, role(RaceId.HUMANO, new Appearance(new Rgb(0xA8744E), HairStyle.ESPETADO_CURTO, new Rgb(0x3A2A22), new Rgb(0x7FA34A), 100, 96,
            OutfitStyle.CAPOTE_DE_NEBLINA, new Rgb(0x35463A), new Rgb(0x8C7B4F), RaceTrait.FAIXA_NA_TESTA, new Rgb(0x9C2F2A))),
        key("orcal_guarda_nivel", 0), role(RaceId.HUMANO, new Appearance(new Rgb(0x8A5A3C), HairStyle.NOS_DE_BARQUEIRO, new Rgb(0xB9B4A8), new Rgb(0x3E6E7A), 113, 120,
            OutfitStyle.COURACA_DE_CASCA, new Rgb(0x4A5F63), new Rgb(0xB8783A), RaceTrait.CACHECOL, new Rgb(0xC2452D))),
        key("aferidores_gemeos", 0), role(RaceId.CLA_FREEZA, new Appearance(new Rgb(0xE9E4EE), HairStyle.SEIXO, new Rgb(0x2B2433), new Rgb(0xC23B3B), 98, 92,
            OutfitStyle.ARMADURA_DE_BATALHA, new Rgb(0x2B2433), new Rgb(0xE0B64A), RaceTrait.CUPULA_LISA, new Rgb(0x7A4FA3))),
        key("aferidores_gemeos", 1), role(RaceId.CLA_FREEZA, new Appearance(new Rgb(0x4B3A5E), HairStyle.SEIXO, new Rgb(0x2B2433), new Rgb(0xE0B64A), 98, 92,
            OutfitStyle.ARMADURA_DE_BATALHA, new Rgb(0xE9E4EE), new Rgb(0x7A4FA3), RaceTrait.CUPULA_LISA, new Rgb(0xE9E4EE))),
        key("sevo_aldra", 0), role(RaceId.HUMANO, new Appearance(new Rgb(0xC99A74), HairStyle.PICOS_SOLTOS, new Rgb(0x1F2A24), new Rgb(0x7FA34A), 106, 100,
            OutfitStyle.CAPA_COM_OMBREIRAS, new Rgb(0x35463A), new Rgb(0x8C7B4F), RaceTrait.FAIXA_NA_TESTA, new Rgb(0x9C2F2A))),
        key("ilvane_torr", 0), role(RaceId.HUMANO, new Appearance(new Rgb(0x6E4630), HairStyle.VEU_DE_CHUVA, new Rgb(0xE6E2DA), new Rgb(0x58C9B9), 112, 92,
            OutfitStyle.CAPOTE_DE_NEBLINA, new Rgb(0x1F3F66), new Rgb(0xE0B64A), RaceTrait.NENHUM, new Rgb(0xE0B64A))));

    private SagaCast() {}
    private static Role role(RaceId race, Appearance a) { return new Role(race, new LookCode.Look(a, AuraConfig.DEFAULT)); }
    public static String key(String boss, int index) { return boss + "/" + index; }
    /** null quando o chefe não é gente. */
    public static Role role(String key) { return ROLES.get(key); }
}