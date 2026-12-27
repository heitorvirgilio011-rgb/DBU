package br.com.dbu.experimental.forge.client;

import br.com.dbu.experimental.core.RaceId;
import br.com.dbu.experimental.core.custom.Appearance;
import br.com.dbu.experimental.core.custom.OutfitStyle;

/** O que desenhar do personagem na tela de personalização. No mundo é sempre ALL. */
public enum LookPart {
    ALL("Tudo"), BODY("Só corpo"), OUTFIT("Só roupa");
    final String label;
    LookPart(String label) { this.label = label; }
    LookPart next() { return values()[(ordinal() + 1) % values().length]; }

    /** Roupa que aparece; null = nenhuma. CORPO_NATURAL são as placas do próprio corpo, não uma roupa. */
    OutfitStyle outfit(Appearance a, RaceId race) {
        OutfitStyle worn = a.shownOutfit(race);
        if (this == BODY) return OutfitStyle.CORPO_NATURAL.fits(race) ? OutfitStyle.CORPO_NATURAL : null;
        return this == OUTFIT && worn == OutfitStyle.CORPO_NATURAL ? null : worn;
    }
}
