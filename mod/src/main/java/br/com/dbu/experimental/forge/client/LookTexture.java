package br.com.dbu.experimental.forge.client;

import br.com.dbu.experimental.core.RaceId;
import br.com.dbu.experimental.core.custom.Appearance;
import br.com.dbu.experimental.core.custom.OutfitStyle;
import com.mojang.blaze3d.platform.NativeImage;

/** Junta as camadas na ordem: corpo, rosto, cabelo, roupa e forma. Cada uma mora no próprio arquivo. */
final class LookTexture {
    private LookTexture() {}

    static NativeImage paint(Appearance a, RaceId chosen, String form, LookPart part) {
        RaceId race = chosen == null ? RaceId.HUMANO : chosen;
        NativeImage img = new NativeImage(64 * LookPaper.S, 64 * LookPaper.S, true);
        OutfitStyle outfit = part.outfit(a, race);
        if (part != LookPart.OUTFIT) {
            new BodyPaint(img, a, race, outfit == OutfitStyle.CORPO_NATURAL).paint();
            new FacePaint(img, a, race).paint();
            new HairPaint(img, a, race).paint();
        }
        if (outfit != null && outfit != OutfitStyle.CORPO_NATURAL) new OutfitPaint(img, a, race, outfit).paint();
        if (part == LookPart.ALL) new FormPaint(img, a, race, form).paint();
        return img;
    }
}
