package br.com.dbu.experimental.core.form;

import br.com.dbu.experimental.core.RaceId;
import br.com.dbu.experimental.core.custom.Appearance;
import br.com.dbu.experimental.core.custom.AuraConfig;
import br.com.dbu.experimental.core.custom.HairStyle;
import br.com.dbu.experimental.core.custom.OutfitStyle;
import br.com.dbu.experimental.core.custom.Rgb;

/**
 * O que a forma muda no visual enquanto dura. Nada é gravado: a aparência escolhida pelo jogador volta ao sair.
 * Cor KEEP mantém a do jogador; skinMix é quanto da cor nova entra na pele (0 a 100); plates pinta as placas do Corpo Natural.
 * muscle engrossa braços e tronco (%). tall e wide são o tamanho em % do normal: só desenho, a caixa de colisão não muda.
 */
public record FormLook(FormShape shape, int hairColor, int eyes, int skin, int skinMix, int trait, int plates, int aura, int auraInner, int muscle, int tall, int wide) {
    public static final int KEEP = -1;

    public Appearance apply(Appearance a, RaceId race) {
        Appearance out = a;
        if (HairStyle.grows(race) && a.hair() != HairStyle.SEIXO)
            out = out.withHair(shape.ownHair() ? HairStyle.CHAMA_ALTA : a.hair(), hairColor == KEEP ? a.hairColor() : new Rgb(hairColor));
        if (eyes != KEEP) out = out.withEyes(new Rgb(eyes));
        if (skin != KEEP) out = out.withSkin(new Rgb(blend(a.skin().value(), skin, skinMix)));
        if (trait != KEEP) out = out.paintTrait(race, new Rgb(trait));
        return plates == KEEP || a.outfit() != OutfitStyle.CORPO_NATURAL ? out : out.withOutfit(a.outfit(), new Rgb(plates), a.outfitSecondary());
    }
    /** Quem desligou a aura continua sem ela. */
    public AuraConfig apply(AuraConfig a) {
        return new AuraConfig(new Rgb(aura), new Rgb(auraInner), a.shape(), a.intensity() == 0 ? 0 : Math.max(75, a.intensity()));
    }
    private static int blend(int a, int b, int pct) {
        int out = 0;
        for (int shift = 0; shift <= 16; shift += 8) out |= ((a >> shift & 255) * (100 - pct) + (b >> shift & 255) * pct) / 100 << shift;
        return out;
    }
}
