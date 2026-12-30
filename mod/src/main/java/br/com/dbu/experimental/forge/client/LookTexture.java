package br.com.dbu.experimental.forge.client;

import br.com.dbu.experimental.core.RaceId;
import br.com.dbu.experimental.core.custom.Appearance;
import br.com.dbu.experimental.core.custom.OutfitStyle;
import br.com.dbu.experimental.core.form.FormCatalog;
import br.com.dbu.experimental.core.form.FormShape;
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
            FacePaint face = new FacePaint(img, a, race);
            face.browless = FormCatalog.find(form).filter(f -> f.look() != null && f.look().shape() == FormShape.SUPER_SAIYAJIN_3).isPresent();
            face.golden = (race == RaceId.SAIYAJIN || race == RaceId.HIBRIDO) && FormCatalog.find(form).filter(f -> f.look() != null && f.look().shape() != FormShape.POTENCIAL_LIBERADO).isPresent();
            face.paint();
            FormShape shape = FormCatalog.find(form).filter(f -> f.look() != null).map(f -> f.look().shape()).orElse(null);
            new InkArt(img, a, race, shape).paint();
            new HairPaint(img, a, race).paint();
        }
        if (outfit != null && outfit != OutfitStyle.CORPO_NATURAL) new OutfitPaint(img, a, race, outfit).paint();
        if (part == LookPart.ALL) new FormPaint(img, a, race, form).paint();
        pixels(img);
        return img;
    }
    /**
     * Deixa o desenho em pixels de Minecraft: dois por pixel do jogo no corpo e na roupa, quatro no rosto, onde moram os olhos.
     * Cada quadrado fica com um dos tons que já tinha, puxando para o escuro, para o traço dos músculos não sumir.
     */
    private static void pixels(NativeImage img) {
        int s = LookPaper.S;
        for (int y = 0; y < 64 * s; y += s / 2) for (int x = 0; x < 64 * s; x += s / 2) {
            boolean face = x >= 8 * s && x < 16 * s && y >= 8 * s && y < 16 * s;
            int n = face ? s / 4 : s / 2;
            for (int b = y; b < y + s / 2; b += n) for (int a = x; a < x + s / 2; a += n) square(img, a, b, n, face ? 0 : (x * 2 / s * 7 + y * 2 / s * 5 + x / s * (y / s)) % 3 * 2);
        }
    }
    private static void square(NativeImage img, int x, int y, int n, int dim) {
        Integer[] seen = new Integer[n * n];
        int solid = 0;
        for (int i = 0; i < n * n; i++) { int c = img.getPixelRGBA(x + i % n, y + i / n); if (c >>> 24 > 127) seen[solid++] = c; }
        int out = 0;
        if (solid * 2 >= n * n) {
            java.util.Arrays.sort(seen, 0, solid, java.util.Comparator.comparingInt(LookTexture::bright));
            int c = seen[solid * 3 / 10];
            // getPixelRGBA devolve azul no alto e vermelho embaixo; escurecer igual nos três não depende da ordem.
            out = 0xFF000000 | ModelBrush.dark(c & 0xFFFFFF, 100 - dim);
        }
        for (int i = 0; i < n * n; i++) img.setPixelRGBA(x + i % n, y + i / n, out);
    }
    private static int bright(int c) { return (c & 255) * 3 + (c >> 8 & 255) * 6 + (c >> 16 & 255); }
}
