package br.com.dbu.experimental.forge.client;

import br.com.dbu.experimental.core.RaceId;
import br.com.dbu.experimental.core.custom.*;
import com.mojang.blaze3d.platform.NativeImage;

import static br.com.dbu.experimental.forge.client.ModelBrush.dark;
import static br.com.dbu.experimental.forge.client.ModelBrush.light;
import static br.com.dbu.experimental.forge.client.ModelBrush.mix;
/** Folha de 512x512 em que cada camada pinta a sua parte: corpo, rosto, cabelo, roupa e forma. Feito por código. */
abstract class LookPaper {
    /** Pontos da textura por pixel do Minecraft. */
    static final int S = 8;
    /** Os desenhos em pontos (ultra, fine e coarse) contam 4 por pixel; InkCanvas usa a resolução toda. */
    private static final int DOT = 4;
    enum Face { FRONT, BACK, LEFT, RIGHT, TOP, BOTTOM }
    /** Retorna a cor RGB do ponto, ou -1 para deixar o que já estava embaixo. y vai de cima para baixo. */
    interface Paint { int at(Face f, int x, int y); }
    final NativeImage img;
    final RaceId race;
    final int skin, eyes, c1, c2, hairColor, trait;
    final HairStyle hair;
    final EyeStyle eyeStyle;
    final RaceTrait kind;

    LookPaper(NativeImage img, Appearance a, RaceId race) {
        this.img = img; this.race = race;
        skin = a.skin().value(); eyes = a.eyes().value(); hairColor = a.hairColor().value();
        c1 = a.outfitPrimary().value(); c2 = a.outfitSecondary().value(); trait = a.shownTraitColor(race).value();
        hair = a.shownHair(race); eyeStyle = a.eyeStyle(); kind = a.trait().resolve(race);
    }
    /** Raças pintadas só com tons de pixel, sem traço de músculo: Namekuseijin, os Majins de corpo nu e o Arcosiano de couraça. */
    final boolean flat() { return race == RaceId.NAMEKUSEIJIN || race == RaceId.CLA_FREEZA || kind == RaceTrait.CORPO_FORTE || kind == RaceTrait.TOPETE_E_ORELHAS || kind == RaceTrait.COURACA_E_CHIFRES; }
    abstract void paint();
    /** Pele com sombra nas bordas e a marca de cada raça. h é a altura da face em pontos. */
    final int skinAt(Face f, int x, int y, int h) {
        int c = f == Face.LEFT || f == Face.RIGHT ? dark(skin, 95) : f == Face.BACK ? dark(skin, 97) : skin;
        if (race == RaceId.BIOANDROIDE && f != Face.TOP && f != Face.BOTTOM && ((x * 7 + y * 5 + f.ordinal() * 3) % 13 == 0 || (x * 3 + y * 11 + f.ordinal()) % 19 == 0)) return dark(skin, 58);
        return y >= h - 2 && f != Face.TOP ? dark(c, 92) : c;
    }
    /** Medidas em pixels do Minecraft; o desenho recebe pontos com o dobro da resolução e a luz entra por cima, ponto a ponto. */
    final void fine(int u, int v, int w, int h, int d, Paint p) {
        boolean body = v >= 16; // a cabeça já tem a sombra dela
        ultra(u, v, w, h, d, (f, x, y) -> {
            int c = p.at(f, x / 2, y / 2);
            if (c < 0 || !body) return c;
            if (f == Face.TOP) return mix(c, 0xFFFFFF, 7);
            if (f == Face.BOTTOM) return dark(c, 72);
            // Cada pixel do Minecraft tem um tom só, com pequena variação entre vizinhos.
            int px = x / DOT, py = y / DOT, wide = f == Face.LEFT || f == Face.RIGHT ? d : w;
            return dark(c, 100 - (px * 7 + py * 5 + px * py) % 3 * 2 - (px == 0 || px == wide - 1 ? 4 : 0));
        });
    }
    /** Um ponto do desenho por ponto da textura. */
    final void ultra(int u, int v, int w, int h, int d, Paint p) {
        face(u + d, v, w, d, Face.TOP, p); face(u + d + w, v, w, d, Face.BOTTOM, p);
        face(u, v + d, d, h, Face.RIGHT, p); face(u + d, v + d, w, h, Face.FRONT, p);
        face(u + d + w, v + d, d, h, Face.LEFT, p); face(u + d + w + d, v + d, w, h, Face.BACK, p);
    }
    final void coarse(int u, int v, int w, int h, int d, Paint p) { fine(u, v, w, h, d, (f, x, y) -> p.at(f, x / 2, y / 2)); }
    final void face(int u, int v, int w, int h, Face f, Paint p) {
        for (int y = 0; y < h * S; y++) for (int x = 0; x < w * S; x++) {
            int rgb = p.at(f, x * DOT / S, y * DOT / S);
            if (rgb >= 0) img.setPixelRGBA(u * S + x, v * S + y, 0xFF000000 | (rgb & 0xFF) << 16 | rgb & 0xFF00 | rgb >> 16 & 0xFF);
        }
    }
}
