package br.com.dbu.experimental.core.custom;

import br.com.dbu.experimental.core.RaceId;

import java.util.List;
import java.util.Random;

/** Pontos de partida por raça. O jogador pode trocar tudo. */
public final class StarterLooks {
    private StarterLooks() {}

    /** Visual de quem acabou de criar o personagem. */
    public static Customization forRace(RaceId race) { return models(race).get(0); }

    /** Três modelos por raça. O primeiro é contrato: quem nunca salvou a personalização usa ele. */
    public static List<Customization> models(RaceId race) {
        Checks.present(race);
        return switch (race) {
            case SAIYAJIN -> List.of(
                look(0xF0C39A, HairStyle.PICOS_SOLTOS, 0x1C1A20, 0x1C1A20, 102, 106, OutfitStyle.QUIMONO_DE_TREINO, 0xD9702A, 0x2F4F8C, 0xF2D04A, 0xF4F1DE, AuraShape.ANEIS_DE_ECO),
                look(0xE8B98F, HairStyle.CHAMA_ALTA, 0x1C1A20, 0x1C1A20, 97, 104, OutfitStyle.ARMADURA_DE_BATALHA, 0x2F4F8C, 0xE3E0D6, 0x4AA3E8, 0xF4F1DE, AuraShape.ANEIS_DE_ECO, RaceTrait.CAUDA_NA_CINTURA, 0x5B3A1E),
                look(0xCE9668, HairStyle.JUBA_LONGA, 0x1C1A20, 0x5B3A1E, 110, 114, OutfitStyle.ARMADURA_DE_BATALHA, 0x24262E, 0xB07A45, 0x8F6FE0, 0xF4F1DE, AuraShape.FIOS_DE_TEAR, RaceTrait.CAUDA_SOLTA, 0x3A2A22));
            case HUMANO -> List.of(
                look(0xE8B98F, HairStyle.ESPETADO_CURTO, 0x3A2A22, 0x4B6B57, 100, 100, OutfitStyle.QUIMONO_DE_TREINO, 0x2F6F73, 0xE3C78A, 0x4AA3E8, 0xF4F1DE, AuraShape.GOTAS_SUSPENSAS),
                look(0x7A4B2E, HairStyle.RABO_ALTO, 0x1C1A20, 0x5B3A1E, 101, 104, OutfitStyle.COLETE_ABERTO, 0x24262E, 0xC96F2A, 0xE8923A, 0xF4F1DE, AuraShape.FOLHAS_EM_GIRO, RaceTrait.CACHECOL, 0xA83A32),
                look(0xF6D7BE, HairStyle.FRANJA_LATERAL, 0x7A4FA3, 0x3F6FB5, 98, 92, OutfitStyle.QUIMONO_DE_TREINO, 0x2F4F8C, 0xE3E0D6, 0x4AA3E8, 0xF4F1DE, AuraShape.GOTAS_SUSPENSAS, RaceTrait.FAIXA_NA_TESTA, 0xE3E0D6));
            case NAMEKUSEIJIN -> List.of(
                look(0x7DB65E, HairStyle.SEIXO, 0x3A2A22, 0x1C1A20, 112, 102, OutfitStyle.CAPA_COM_OMBREIRAS, 0x5C4A8A, 0xE8E6DE, 0x5FD08A, 0xF4F1DE, AuraShape.FOLHAS_EM_GIRO),
                look(0x6FA35A, HairStyle.SEIXO, 0x3A2A22, 0xB0392E, 108, 108, OutfitStyle.QUIMONO_DE_TREINO, 0x4A3A6E, 0xB0392E, 0x8F6FE0, 0xF4F1DE, AuraShape.FOLHAS_EM_GIRO, RaceTrait.ANTENAS_CURTAS, 0x6FA35A),
                look(0x9CCB7E, HairStyle.SEIXO, 0x3A2A22, 0x1C1A20, 104, 92, OutfitStyle.COLETE_ABERTO, 0xE3E0D6, 0x2F4F8C, 0x4AA3E8, 0x5FD08A, AuraShape.GOTAS_SUSPENSAS, RaceTrait.ANTENAS_LONGAS, 0x86B86A));
            case CLA_FREEZA -> List.of(
                look(0xEDE6EE, HairStyle.SEIXO, 0x4E4A5C, 0xB0392E, 90, 90, OutfitStyle.CORPO_NATURAL, 0x8A4FA8, 0xD98AA6, 0xD96FA8, 0xF4F1DE, AuraShape.POEIRA_DE_MOSAICO),
                look(0xF0EEF5, HairStyle.SEIXO, 0x4E4A5C, 0xB0392E, 96, 94, OutfitStyle.CORPO_NATURAL, 0x7A4FA3, 0xB9A9CC, 0x8F6FE0, 0xD96FA8, AuraShape.ANEIS_DE_ECO, RaceTrait.CUPULA_LISA, 0x7A4FA3),
                look(0x9FB6C9, HairStyle.SEIXO, 0x4E4A5C, 0xB8862F, 108, 112, OutfitStyle.CORPO_NATURAL, 0x2F4F8C, 0x24262E, 0x4AA3E8, 0xF4F1DE, AuraShape.ANEIS_DE_ECO, RaceTrait.CRISTA_DE_PLACAS, 0xF0EEF5));
            case MAJIN -> List.of(
                look(0xF0A6BE, HairStyle.SEIXO, 0x5C4A7A, 0xB0392E, 98, 120, OutfitStyle.COLETE_ABERTO, 0xE8E3D4, 0x3A2A4E, 0xD96FA8, 0xF4F1DE, AuraShape.POEIRA_DE_MOSAICO),
                look(0xE59AB2, HairStyle.SEIXO, 0x5C4A7A, 0xB0392E, 104, 96, OutfitStyle.COLETE_ABERTO, 0xE8E3D4, 0xB8862F, 0xD96FA8, 0xF2D04A, AuraShape.FIOS_DE_TEAR, RaceTrait.PENDAO, 0xE59AB2),
                look(0x9FB5DD, HairStyle.SEIXO, 0x2F5D8C, 0xB0392E, 95, 88, OutfitStyle.QUIMONO_DE_TREINO, 0x24262E, 0xD98AA6, 0x4AA3E8, 0xD96FA8, AuraShape.FIOS_DE_TEAR, RaceTrait.PENDAO_DUPLO, 0x9FB5DD));
            case BIOANDROIDE -> List.of(
                look(0x7FA84F, HairStyle.SEIXO, 0x24262E, 0x7A4FA3, 110, 104, OutfitStyle.CORPO_NATURAL, 0x24262E, 0xD9812F, 0xF2D04A, 0xF4F1DE, AuraShape.ANEIS_DE_ECO),
                look(0x6B9455, HairStyle.SEIXO, 0x3A5C3E, 0xB0392E, 114, 114, OutfitStyle.CORPO_NATURAL, 0x3A2E2A, 0xB5A05A, 0x5FD08A, 0xF2D04A, AuraShape.ANEIS_DE_ECO, RaceTrait.FERRAO, 0x3A5C3E),
                look(0x6E8F96, HairStyle.SEIXO, 0x3A5C3E, 0xB8862F, 103, 95, OutfitStyle.ARMADURA_DE_BATALHA, 0x24262E, 0x8FB0A0, 0xE8923A, 0xD94A3A, AuraShape.POEIRA_DE_MOSAICO, RaceTrait.CRISTA_E_ASAS, 0x2F6F73));
        };
    }

    /** Modelo seguinte ao que está na tela. Visual que não é modelo volta ao primeiro. */
    public static Customization nextModel(RaceId race, Appearance now) {
        List<Customization> all = models(race);
        for (int i = 0; i < all.size(); i++) if (all.get(i).appearance().equals(now)) return all.get((i + 1) % all.size());
        return all.get(0);
    }

    /** Sorteio dentro das cores e dos traços da raça. Só mexe em aparência e aura. */
    public static Customization random(RaceId race, Random r) {
        return Customization.DEFAULT
            .with(new Appearance(pick(RacePalette.skin(race), r), pick(HairStyle.options(race), r), pick(RacePalette.HAIR, r), pick(RacePalette.EYES, r),
                between(Appearance.MIN_HEIGHT, Appearance.MAX_HEIGHT, r), between(Appearance.MIN_BUILD, Appearance.MAX_BUILD, r),
                pick(OutfitStyle.options(race), r), pick(RacePalette.CLOTH, r), pick(RacePalette.CLOTH, r),
                pick(RaceTrait.options(race), r), pick(RacePalette.trait(race), r), pick(List.of(EyeStyle.values()), r)))
            .with(new AuraConfig(pick(RacePalette.LIGHT, r), pick(RacePalette.LIGHT, r), pick(List.of(AuraShape.values()), r), AuraConfig.DEFAULT.intensity()));
    }
    private static int between(int min, int max, Random r) { return min + r.nextInt(max - min + 1); }
    private static <T> T pick(List<T> from, Random r) { return from.get(r.nextInt(from.size())); }

    private static Customization look(int skin, HairStyle hair, int hairColor, int eyes, int height, int build,
            OutfitStyle outfit, int primary, int secondary, int aura, int auraEdge, AuraShape shape) {
        return look(skin, hair, hairColor, eyes, height, build, outfit, primary, secondary, aura, auraEdge, shape, RaceTrait.DA_RACA, RaceTrait.DA_RACA.color().value());
    }
    private static Customization look(int skin, HairStyle hair, int hairColor, int eyes, int height, int build,
            OutfitStyle outfit, int primary, int secondary, int aura, int auraEdge, AuraShape shape, RaceTrait trait, int traitColor) {
        return Customization.DEFAULT
            .with(new Appearance(new Rgb(skin), hair, new Rgb(hairColor), new Rgb(eyes), height, build,
                outfit, new Rgb(primary), new Rgb(secondary), trait, new Rgb(traitColor)))
            .with(new AuraConfig(new Rgb(aura), new Rgb(auraEdge), shape, AuraConfig.DEFAULT.intensity()));
    }
}
