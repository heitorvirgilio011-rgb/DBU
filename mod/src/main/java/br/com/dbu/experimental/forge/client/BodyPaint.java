package br.com.dbu.experimental.forge.client;

import br.com.dbu.experimental.core.RaceId;
import br.com.dbu.experimental.core.custom.*;
import com.mojang.blaze3d.platform.NativeImage;

import static br.com.dbu.experimental.forge.client.ModelBrush.dark;
import static br.com.dbu.experimental.forge.client.ModelBrush.light;
import static br.com.dbu.experimental.forge.client.ModelBrush.mix;
/** Corpo sem roupa: pele, músculos, marcas da raça e um short liso. natural mostra as placas do Arcosiano e a casca do Bioandroide. */
final class BodyPaint extends LookPaper {
    private static final int SHORTS = 0x2C313A;
    private final boolean natural;
    BodyPaint(NativeImage img, Appearance a, RaceId race, boolean natural) { super(img, a, race); this.natural = natural; }

    @Override void paint() {
        fine(16, 16, 8, 12, 4, this::torso);
        fine(40, 16, 4, 12, 4, this::arm); fine(32, 48, 4, 12, 4, this::arm);
        fine(0, 16, 4, 12, 4, this::leg); fine(16, 48, 4, 12, 4, this::leg);
    }
    private int torso(Face f, int x, int y) {
        if (f == Face.TOP || f == Face.BOTTOM) return skin;
        if (natural) return natural(f, x, y, f == Face.LEFT || f == Face.RIGHT ? 0 : Math.min(x, 15 - x));
        return y >= 20 ? (y == 20 ? light(SHORTS) : SHORTS) : chest(f, x, y);
    }
    private int arm(Face f, int x, int y) {
        if (!natural) return bareArm(f, x, y);
        if (f == Face.TOP || f == Face.BOTTOM) return f == Face.TOP && race == RaceId.CLA_FREEZA ? c1 : skin;
        if (race == RaceId.BIOANDROIDE) return y >= 19 ? mix(skin, 0xF1EBD8, 55) : y == 18 || y == 4 ? c2 : y < 4 ? c1 : skinAt(f, x, y, 24);
        return y == 11 || y == 20 ? c2 : y == 6 ? dark(skin, 80) : skinAt(f, x, y, 24);
    }
    private int leg(Face f, int x, int y) {
        if (f == Face.TOP) return natural ? skin : SHORTS;
        if (f == Face.BOTTOM) return dark(skin, 80);
        int c = skinAt(f, x, y, 24);
        if (natural) return race == RaceId.BIOANDROIDE ? (y >= 19 ? (y == 19 ? c2 : dark(c1, 92)) : c) : y == 7 || y == 20 ? c2 : c;
        if (y < 9) return y == 8 ? dark(SHORTS, 70) : x == 3 && y > 2 ? dark(SHORTS, 86) : SHORTS;
        if (f == Face.FRONT) {
            if (y == 14 && x > 1 && x < 6 || y == 12 && (x == 2 || x == 5)) return dark(c, 84); // joelho
            if (y >= 22 && x % 2 == 1) return dark(c, 78); // dedos
            return y > 9 && y < 12 && (x == 3 || x == 4) || y > 15 && y < 19 && x == 3 ? light(c) : c;
        }
        return f == Face.BACK && (y == 13 || y == 18 && x > 1 && x < 6) ? dark(c, 84) : c;
    }
    /** Peito e barriga marcados, 16x24 pontos. */
    private int chest(Face f, int x, int y) {
        int c = skinAt(f, x, y, 24), m = Math.min(x, 15 - x);
        if (f == Face.BACK) return m == 7 && y > 2 || y == 9 && m >= 2 && m <= 5 ? dark(c, 84) : c;
        if (f != Face.FRONT) return c;
        if (y == 8 && m >= 2 && m <= 6 || y == 7 && (m == 1 || m == 7)) return dark(c, 74);
        if (m == 7 && y > 2) return dark(c, 84);
        if ((y == 12 || y == 16) && m >= 4) return dark(c, 82);
        if (m == 3 && y > 9 && y < 20) return dark(c, 88);
        return y < 7 && m >= 3 && m <= 5 ? light(c) : c;
    }
    /** Braço nu, 8x24 pontos. */
    private int bareArm(Face f, int x, int y) {
        if (f == Face.TOP || f == Face.BOTTOM) return skin;
        if (race == RaceId.NAMEKUSEIJIN) {
            // Placas de músculo com contorno, nos braços.
            boolean edge = (y == 3 || y == 9 || y == 12 || y == 18) && x > 0 && x < 7 || (x == 0 || x == 7) && (y > 3 && y < 9 || y > 12 && y < 18);
            if (edge) return dark(skin, 66);
            if (y > 3 && y < 9 || y > 12 && y < 18) return y % 3 == 1 ? mix(skin, 0xC96A66, 72) : mix(skin, 0xDE8D80, 72);
        }
        if (race == RaceId.MAJIN && f != Face.BACK && (y == 13 || y == 16) && (x == 3 || x == 4)) return dark(skin, 45);
        int c = skinAt(f, x, y, 24);
        return y == 8 && x > 1 && x < 6 || y == 12 && x > 2 ? dark(c, 84) : y > 3 && y < 7 && (x == 3 || x == 4) ? light(c) : c;
    }
    /** Placas do corpo do Arcosiano e casca do Bioandroide. */
    private int natural(Face f, int x, int y, int m) {
        int c = skinAt(f, x, y, 24);
        if (race == RaceId.BIOANDROIDE) {
            if (f == Face.FRONT && y < 15 && m >= 1) return m == 1 || y == 14 ? c2 : y % 5 == 4 ? light(c1) : c1;
            if (f == Face.FRONT && y >= 15) return m >= 4 ? mix(skin, 0xF1EBD8, 55) : c;
            return f == Face.BACK && m >= 5 ? dark(c1, 90) : c;
        }
        if (f == Face.FRONT) {
            if (y >= 2 && y <= 8 && m >= 2) return y == 2 || y == 8 || m == 2 ? dark(c1, 62) : y == 3 && m < 6 ? mix(c1, 0xFFFFFF, 45) : c1;
            if (y >= 11 && y <= 18 && m >= 4) return y == 11 || y == 18 || m == 4 ? dark(c1, 62) : y == 12 ? mix(c1, 0xFFFFFF, 40) : c1;
            return (y == 10 || y == 20) && m >= 1 ? c2 : c;
        }
        return f == Face.BACK && m >= 5 && y < 16 ? (m == 5 ? dark(c1, 62) : c1) : y == 10 || y == 20 ? c2 : c;
    }
}
