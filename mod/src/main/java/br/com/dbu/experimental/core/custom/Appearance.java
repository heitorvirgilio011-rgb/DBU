package br.com.dbu.experimental.core.custom;

import br.com.dbu.experimental.core.RaceId;

/** Aparência. Altura e porte (em %) são só visuais: a caixa de colisão e o alcance não mudam. */
public record Appearance(Rgb skin, HairStyle hair, Rgb hairColor, Rgb eyes, int height, int build,
                         OutfitStyle outfit, Rgb outfitPrimary, Rgb outfitSecondary, RaceTrait trait, Rgb traitColor, EyeStyle eyeStyle) {
    public static final int MIN_HEIGHT = 85, MAX_HEIGHT = 115, MIN_BUILD = 80, MAX_BUILD = 120;
    public static final Appearance DEFAULT = new Appearance(new Rgb(0xB9835A), HairStyle.MARE_RASA,
        new Rgb(0x3A2A22), new Rgb(0x4B6B57), 100, 100,
        OutfitStyle.MANTO_DO_VALE, new Rgb(0x2F6F73), new Rgb(0xE3C78A));

    public Appearance {
        Checks.present(skin, hair, hairColor, eyes, outfit, outfitPrimary, outfitSecondary, trait, traitColor, eyeStyle);
        Checks.range("Altura", height, MIN_HEIGHT, MAX_HEIGHT);
        Checks.range("Porte", build, MIN_BUILD, MAX_BUILD);
    }
    /** Sem traço escolhido: vale o padrão da raça. */
    public Appearance(Rgb skin, HairStyle hair, Rgb hairColor, Rgb eyes, int height, int build, OutfitStyle outfit, Rgb outfitPrimary, Rgb outfitSecondary) {
        this(skin, hair, hairColor, eyes, height, build, outfit, outfitPrimary, outfitSecondary, RaceTrait.DA_RACA, RaceTrait.DA_RACA.color());
    }
    /** Sem estilo de olho escolhido: vale o desenho da raça. */
    public Appearance(Rgb skin, HairStyle hair, Rgb hairColor, Rgb eyes, int height, int build, OutfitStyle outfit, Rgb outfitPrimary, Rgb outfitSecondary, RaceTrait trait, Rgb traitColor) {
        this(skin, hair, hairColor, eyes, height, build, outfit, outfitPrimary, outfitSecondary, trait, traitColor, EyeStyle.DA_RACA);
    }
    public Appearance withEyeStyle(EyeStyle v) { return new Appearance(skin, hair, hairColor, eyes, height, build, outfit, outfitPrimary, outfitSecondary, trait, traitColor, v); }
    public Appearance withSkin(Rgb v) { return new Appearance(v, hair, hairColor, eyes, height, build, outfit, outfitPrimary, outfitSecondary, trait, traitColor, eyeStyle); }
    public Appearance withHair(HairStyle v, Rgb color) { return new Appearance(skin, v, color, eyes, height, build, outfit, outfitPrimary, outfitSecondary, trait, traitColor, eyeStyle); }
    public Appearance withEyes(Rgb v) { return new Appearance(skin, hair, hairColor, v, height, build, outfit, outfitPrimary, outfitSecondary, trait, traitColor, eyeStyle); }
    public Appearance withBody(int newHeight, int newBuild) { return new Appearance(skin, hair, hairColor, eyes, newHeight, newBuild, outfit, outfitPrimary, outfitSecondary, trait, traitColor, eyeStyle); }
    public Appearance withOutfit(OutfitStyle v, Rgb primary, Rgb secondary) { return new Appearance(skin, hair, hairColor, eyes, height, build, v, primary, secondary, trait, traitColor, eyeStyle); }
    public Appearance withTrait(RaceTrait v, Rgb color) { return new Appearance(skin, hair, hairColor, eyes, height, build, outfit, outfitPrimary, outfitSecondary, v, color, eyeStyle); }

    /** Cabelo desenhado de verdade. O escolhido continua salvo e volta se a raça mudar. */
    public HairStyle shownHair(RaceId race) { return HairStyle.grows(race) ? hair : HairStyle.SEIXO; }
    public OutfitStyle shownOutfit(RaceId race) { return outfit.fits(race) ? outfit : OutfitStyle.QUIMONO_DE_TREINO; }

    /** Cor que aparece de verdade: enquanto o traço for o padrão da raça, vale a cor natural dele. */
    public Rgb shownTraitColor(RaceId race) { return trait.resolve(race) == trait ? traitColor : naturalTraitColor(race); }
    /** Antenas e pendão são parte do corpo e seguem a pele; cauda, chifres, asas e panos têm cor própria. */
    public Rgb naturalTraitColor(RaceId race) { return race == RaceId.NAMEKUSEIJIN || race == RaceId.MAJIN ? skin : trait.resolve(race).color(); }
    /** Pintar o traço padrão fixa esse traço, senão a cor escolhida não apareceria. */
    public Appearance paintTrait(RaceId race, Rgb color) { return withTrait(trait.resolve(race), color); }
}
