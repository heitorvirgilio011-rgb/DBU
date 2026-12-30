package br.com.dbu.experimental.core.custom;

import br.com.dbu.experimental.core.RaceId;

import java.util.Arrays;
import java.util.List;

/** Cores sugeridas na tela, sempre oito por linha. São atalhos: os controles de vermelho, verde e azul aceitam qualquer cor. */
public final class RacePalette {
    public static final int SIZE = 8;
    public static final List<Rgb> HAIR = of(0x1C1A20, 0x3A2A22, 0x5B3A1E, 0xA8762B, 0xD9B45A, 0xB0392E, 0x2F5D8C, 0xE1E1E8);
    public static final List<Rgb> EYES = of(0x1C1A20, 0x5B3A1E, 0x4B6B57, 0x2F6F73, 0x3F6FB5, 0xB8862F, 0xB0392E, 0x7A4FA3);
    public static final List<Rgb> CLOTH = of(0x24262E, 0xE3E0D6, 0x2F6F73, 0x2F4F8C, 0xA83A32, 0xC96F2A, 0xE3C78A, 0x5C4A7A);
    public static final List<Rgb> LIGHT = of(0xF4F1DE, 0xF2D04A, 0xE8923A, 0xD94A3A, 0xD96FA8, 0x8F6FE0, 0x4AA3E8, 0x5FD08A);
    private RacePalette() {}

    public static List<Rgb> skin(RaceId race) {
        Checks.present(race);
        return switch (race) {
            case SAIYAJIN, HIBRIDO, HUMANO -> of(0xF6D7BE, 0xE8B98F, 0xCE9668, 0xB9835A, 0x9A6240, 0x7A4B2E, 0x5A3722, 0x3E2618);
            case NAMEKUSEIJIN -> of(0xA9CF8A, 0x86B86A, 0x6FA35A, 0x558A4C, 0x3F6E42, 0x8FB0A0, 0xB7B36A, 0x8C7A5B);
            case CLA_FREEZA -> of(0xF0EEF5, 0xD9D3E3, 0xB9A9CC, 0x8E7BA8, 0x9FB6C9, 0xC98F8F, 0x4E4A5C, 0x6E5148);
            case MAJIN -> of(0xF2B8C8, 0xE59AB2, 0xD98AA6, 0xC06A8C, 0xB79AD0, 0x9FB5DD, 0x9A9AA3, 0xC08A5A);
            case BIOANDROIDE -> of(0x8DB36A, 0x6B9455, 0x4F7A4A, 0x3A5C3E, 0x6E8F96, 0xB5A05A, 0x9A6A4F, 0x7C5A48);
        };
    }
    /** Cauda tem cor de pelo, faixa tem cor de pano; nas outras raças o traço combina com a pele. */
    public static List<Rgb> trait(RaceId race) { return race == RaceId.SAIYAJIN || race == RaceId.HIBRIDO ? HAIR : race == RaceId.HUMANO ? CLOTH : skin(race); }

    private static List<Rgb> of(int... colors) { return Arrays.stream(colors).mapToObj(Rgb::new).toList(); }
}
