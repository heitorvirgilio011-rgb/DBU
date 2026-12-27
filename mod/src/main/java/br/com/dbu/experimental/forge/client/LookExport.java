package br.com.dbu.experimental.forge.client;

import br.com.dbu.experimental.core.RaceId;
import br.com.dbu.experimental.core.custom.Appearance;
import br.com.dbu.experimental.core.custom.OutfitStyle;
import br.com.dbu.experimental.core.custom.StarterLooks;
import com.mojang.blaze3d.platform.NativeImage;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

/** Grava as texturas separadas em corpos/ e roupas/. Só o laboratório usa. */
public final class LookExport {
    private LookExport() {}
    public static int write(Path root) throws IOException {
        int n = 0;
        for (RaceId race : RaceId.values()) n += save(root.resolve("corpos/" + race.id() + ".png"), StarterLooks.models(race).get(0).appearance(), race, LookPart.BODY);
        for (RaceId race : RaceId.values()) for (var e : br.com.dbu.experimental.core.custom.EyeStyle.values())
            n += save(root.resolve("olhos/" + race.id() + "-" + e.id() + ".png"), StarterLooks.models(race).get(0).appearance().withEyeStyle(e), race, LookPart.BODY);
        for (OutfitStyle o : OutfitStyle.values()) {
            if (o == OutfitStyle.CORPO_NATURAL) continue;
            Appearance a = dressed(o);
            n += save(root.resolve("roupas/" + o.id() + ".png"), a, RaceId.HUMANO, LookPart.OUTFIT);
        }
        return n;
    }
    /** A roupa nas cores do primeiro modelo que a usa. */
    public static Appearance dressed(OutfitStyle o) {
        for (RaceId r : RaceId.values()) for (var m : StarterLooks.models(r)) if (m.appearance().outfit() == o) return m.appearance();
        Appearance a = StarterLooks.models(RaceId.HUMANO).get(0).appearance();
        return a.withOutfit(o, a.outfitPrimary(), a.outfitSecondary());
    }
    private static int save(Path to, Appearance a, RaceId race, LookPart part) throws IOException {
        Files.createDirectories(to.getParent());
        try (NativeImage img = LookTexture.paint(a, race, "", part)) { img.writeToFile(to); }
        return 1;
    }
}
