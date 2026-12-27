package br.com.dbu.experimental.forge.client;

import br.com.dbu.experimental.core.RaceId;
import br.com.dbu.experimental.core.custom.*;
import com.mojang.blaze3d.platform.NativeImage;

import static br.com.dbu.experimental.forge.client.ModelBrush.dark;
import static br.com.dbu.experimental.forge.client.ModelBrush.light;
import static br.com.dbu.experimental.forge.client.ModelBrush.mix;
/** Couro cabeludo e cabelos rentes. Os penteados em relevo ficam em HairModel. */
final class HairPaint extends LookPaper {
    HairPaint(NativeImage img, Appearance a, RaceId race) { super(img, a, race); }
    @Override void paint() {
        int c = hairColor;
        HairStyle style = hair;
        if (style == HairStyle.SEIXO) return;
        if (style.modeled()) { // o modelo 3D cobre quase tudo; aqui só o couro cabeludo
            fine(0, 0, 8, 8, 8, (f, x, y) -> f == Face.BOTTOM ? -1 : f == Face.TOP || y < (f == Face.FRONT ? 2 : f == Face.BACK ? 13 : 8) ? dark(c, 86) : -1);
            return;
        }
        Paint base = (f, x, y) -> {
            if (f == Face.TOP) return stripe(c, x);
            if (f == Face.BOTTOM) return -1;
            int len = switch (style) {
                case MARE_RASA -> f == Face.FRONT ? (x < 5 ? 2 : 1) : f == Face.BACK ? 5 : 4;
                case TELHADO -> f == Face.FRONT ? 2 : 6;
                case COPA_DE_IPE -> f == Face.FRONT ? 2 + (x % 2) : 6;
                case VEU_DE_CHUVA -> f == Face.FRONT ? (x == 0 || x == 7 ? 8 : 1) : 8;
                default -> f == Face.FRONT ? (x == 3 || x == 4 ? 1 : 2) : f == Face.BACK ? 7 : 4;
            };
            return y < len ? (style == HairStyle.TELHADO && y % 2 == 1 ? dark(c, 72) : stripe(c, x)) : -1;
        };
        // Camada interna pinta o couro cabeludo; a externa dá volume.
        coarse(0, 0, 8, 8, 8, base);
        coarse(32, 0, 8, 8, 8, (f, x, y) -> switch (style) {
            case MARE_RASA -> f == Face.TOP && x > 1 || f == Face.FRONT && y == 0 ? stripe(c, x + 1) : -1;
            case TELHADO -> f == Face.TOP ? stripe(c, x) : f != Face.BOTTOM && y < (f == Face.FRONT ? 2 : 6) && y % 2 == 0 ? c : -1;
            case COPA_DE_IPE -> f == Face.TOP || f != Face.BOTTOM && y < (f == Face.FRONT ? 2 : 6) ? ((x + y) % 3 == 0 ? dark(c, 78) : light(c)) : -1;
            case VEU_DE_CHUVA -> f == Face.BACK || f == Face.LEFT || f == Face.RIGHT || f == Face.TOP ? stripe(c, x) : -1;
            default -> f == Face.BACK && y >= 4 && y < 7 && x != 3 && x != 4 ? (y == 5 ? light(c) : c) : -1;
        });
    }
    private static int stripe(int c, int x) { return x % 2 == 0 ? c : dark(c, 86); }
}
