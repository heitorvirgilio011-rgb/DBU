package br.com.dbu.experimental.forge.client;

import br.com.dbu.experimental.core.RaceId;
import br.com.dbu.experimental.core.custom.*;
import com.mojang.blaze3d.platform.NativeImage;

import static br.com.dbu.experimental.forge.client.ModelBrush.dark;
import static br.com.dbu.experimental.forge.client.ModelBrush.light;
import static br.com.dbu.experimental.forge.client.ModelBrush.mix;
/** Só a roupa. Onde a pele aparece fica transparente, então serve sobre qualquer corpo. */
final class OutfitPaint extends LookPaper {
    private static final int SKIN = -1;
    private final OutfitStyle outfit;
    OutfitPaint(NativeImage img, Appearance a, RaceId race, OutfitStyle outfit) { super(img, a, race); this.outfit = outfit; }
    @Override void paint() { if (outfit.code() <= 5) oldOutfit(); else newOutfit(); }

    // ---- Roupas de luta ----
    private void newOutfit() {
        fine(16, 16, 8, 12, 4, this::torso);
        fine(40, 16, 4, 12, 4, this::arm); fine(32, 48, 4, 12, 4, this::arm);
        fine(0, 16, 4, 12, 4, this::leg); fine(16, 48, 4, 12, 4, this::leg);
    }
    private boolean bare() { return outfit == OutfitStyle.CALCA_E_BRACELETES || outfit == OutfitStyle.OMBREIRAS_DE_GOMOS; }
    private static final int GOLD = 0xE0A02E;
    private static int fold(int c, int x, int y) { return Math.floorMod(x - y / 4, 7) == 0 && y % 10 > 2 ? dark(c, 88) : c; }
    private int torso(Face f, int x, int y) {
        if (f == Face.TOP || f == Face.BOTTOM) return outfit == OutfitStyle.COLETE_ABERTO || bare() ? SKIN : c1;
        boolean flank = f == Face.LEFT || f == Face.RIGHT;
        int m = flank ? 0 : Math.min(x, 15 - x), side = flank ? 92 : 100;
        return switch (outfit) {
            case ARMADURA_DE_BATALHA -> {
                if (y >= 18) yield y >= 20 && m >= 5 && f == Face.FRONT ? dark(c2, 88) : dark(c1, y == 18 ? 70 : side);
                if (y >= 10) yield f == Face.FRONT && m >= 3 || flank ? (y % 3 == 0 ? dark(c2, 62) : dark(c2, 82)) : y == 10 ? dark(c2, 66) : dark(c2, 95);
                yield y < 2 && m >= 5 ? c1 : m == 7 && y > 3 ? dark(c2, 84) : dark(c2, side);
            }
            case ARMADURA_COM_BORDA -> y < 14 ? dark(c1, side) : y < 16 ? OutfitModel.TRIM : y < 21 ? (y == 16 ? dark(OutfitModel.CLOTH, 72) : OutfitModel.CLOTH) : c2;
            case CALCA_E_BRACELETES -> y < 16 ? SKIN : y < 20 ? (f == Face.FRONT && m >= 5 || y == 16 || y == 19 ? GOLD : c2) : fold(dark(c1, side), x, y);
            case OMBREIRAS_DE_GOMOS -> y < 17 ? SKIN : f == Face.FRONT && m >= 5 ? (y % 3 == 0 ? dark(c2, 72) : c2) : y == 17 ? dark(c2, 84) : c1;
            case COLETE_ABERTO -> {
                if (y >= 21) yield fold(dark(c1, side), x, y);
                if (y >= 18) yield y == 18 ? light(c2) : c2;
                if (flank) yield y < 15 ? dark(c2, 92) : SKIN;
                if (f == Face.BACK) yield y < 15 ? (y == 14 ? dark(c2, 70) : c2) : SKIN;
                int open = y > 10 ? 2 : 3;
                yield m <= open && y < 15 ? (m == open ? dark(c2, 68) : c2) : SKIN;
            }
            default -> { // quimono, com ou sem capa
                if (y >= 17 && y <= 19) yield y == 18 ? c2 : dark(c2, 84);
                if (f == Face.FRONT && y > 19 && (x == 6 || x == 7 && y < 23)) yield dark(c2, 90); // ponta da faixa
                if (f == Face.FRONT && y < 11) {
                    int half = (11 - y) * 5 / 8, d = 7 - m;
                    if (d < half - 1) yield y < 3 ? SKIN : c2;
                    if (d <= half) yield dark(c1, 64);
                }
                if (f == Face.BACK && y < 2) yield dark(c1, 70);
                yield fold(dark(c1, side), x, y);
            }
        };
    }
    private int arm(Face f, int x, int y) {
        boolean cap = f == Face.TOP || f == Face.BOTTOM;
        return switch (outfit) {
            case ARMADURA_DE_BATALHA -> f == Face.BOTTOM ? c2 : !cap && y >= 14 ? (y == 14 || y == 17 ? dark(c2, 70) : c2) : fold(dark(c1, f == Face.FRONT ? 100 : 92), x, y);
            case ARMADURA_COM_BORDA -> !cap && y >= 13 && y <= 20 ? (y == 13 || y == 20 ? OutfitModel.TRIM : c1) : SKIN;
            case CALCA_E_BRACELETES -> !cap && y >= 13 && y <= 20 ? (y == 13 || y == 20 ? GOLD : c2) : SKIN;
            case OMBREIRAS_DE_GOMOS -> !cap && y >= 14 && y <= 20 ? (y % 3 == 2 ? dark(c2, 70) : c2) : SKIN;
            case COLETE_ABERTO -> !cap && y >= 16 && y <= 20 ? (y == 16 || y == 20 ? dark(c2, 72) : c2) : SKIN;
            default -> {
                if (f == Face.TOP) yield c1;
                if (!cap && y < 7 + x % 2) yield y == 6 + x % 2 ? dark(c1, 66) : fold(c1, x, y);
                yield !cap && y >= 16 && y <= 20 ? (y == 16 || y == 20 ? dark(c2, 72) : c2) : SKIN;
            }
        };
    }
    private int leg(Face f, int x, int y) {
        if (f == Face.TOP) return c1;
        boolean sole = f == Face.BOTTOM;
        return switch (outfit) {
            case ARMADURA_DE_BATALHA -> sole ? dark(c2, 60) : y >= 15 ? (y == 15 ? dark(c2, 66) : y >= 21 && f == Face.FRONT ? dark(c2, 76) : c2) : fold(dark(c1, f == Face.FRONT ? 100 : 92), x, y);
            case ARMADURA_COM_BORDA -> sole || y >= 20 ? dark(c1, 70) : fold(f == Face.FRONT ? c2 : dark(c2, 92), x, y);
            case OMBREIRAS_DE_GOMOS -> sole ? dark(c2, 50) : y < 7 ? c1 : y >= 16 ? (y % 3 == 0 ? dark(c2, 72) : c2) : SKIN;
            case COLETE_ABERTO, CALCA_E_BRACELETES -> sole || y >= 21 ? dark(c2, 62) : y >= 19 ? c2 : fold(x % 3 == 0 ? dark(c1, 92) : c1, x, y);
            default -> sole || y >= 23 ? dark(c2, 45) : y >= 17 ? (y == 17 || f == Face.FRONT && x >= 3 && x <= 4 ? light(c2) : dark(c2, 78)) : fold(f == Face.FRONT ? c1 : dark(c1, 92), x, y);
        };
    }

    // ---- Roupas do Vale, no traço de 1 ponto por pixel ----

    private void oldOutfit() {
        coarse(16, 16, 8, 12, 4, (f, x, y) -> oldTorso(outfit, f, x, y, c1, c2));
        coarse(16, 32, 8, 12, 4, (f, x, y) -> jacket(outfit, f, x, y, c1, c2));
        fine(40, 16, 4, 12, 4, this::oldArm); fine(32, 48, 4, 12, 4, this::oldArm);
        Paint leg = (f, x, y) -> f == Face.BOTTOM || y >= 10 ? dark(c2, 55)
            : outfit == OutfitStyle.TRAJE_DE_CANOEIRO && y >= 7 ? (y % 2 == 0 ? c2 : dark(c2, 80)) : dark(c1, 72);
        coarse(0, 16, 4, 12, 4, leg); coarse(16, 48, 4, 12, 4, leg);
        if (outfit != OutfitStyle.CAPOTE_DE_NEBLINA && outfit != OutfitStyle.AVENTAL_DE_MOSAICO) return;
        Paint skirt = (f, x, y) -> {
            if (f == Face.TOP || f == Face.BOTTOM) return -1;
            if (outfit == OutfitStyle.AVENTAL_DE_MOSAICO) return f == Face.FRONT && y < 7 ? tile(x, y, c1, c2) : -1;
            return y < 5 + (x * 3 + f.ordinal()) % 4 ? (y == 0 ? c2 : c1) : -1;
        };
        coarse(0, 32, 4, 12, 4, skirt); coarse(0, 48, 4, 12, 4, skirt);
    }
    private int oldArm(Face f, int x, int y) { return sleeve(outfit, f, y / 2, c1, c2); }
    private static int oldTorso(OutfitStyle o, Face f, int x, int y, int c1, int c2) {
        if (f == Face.TOP || f == Face.BOTTOM) return dark(c1, 85);
        if (y == 9) return dark(c2, 80);
        return switch (o) {
            case MANTO_DO_VALE -> f == Face.FRONT && Math.abs(x - y) <= 1 || f == Face.BACK && Math.abs(7 - x - y) <= 1 ? c2 : c1;
            case TRAJE_DE_CANOEIRO -> x % 3 == 0 ? dark(c1, 78) : c1;
            case COURACA_DE_CASCA -> (x + y * 3) % 5 == 0 ? dark(c1, 65) : c1;
            case AVENTAL_DE_MOSAICO -> f == Face.FRONT ? tile(x, y, c1, c2) : c1;
            default -> f == Face.FRONT && (x == 3 || x == 4) ? c2 : c1;
        };
    }
    private static int jacket(OutfitStyle o, Face f, int x, int y, int c1, int c2) {
        if (f == Face.TOP || f == Face.BOTTOM) return -1;
        return switch (o) {
            case COURACA_DE_CASCA -> y < 8 && (y + x / 3) % 4 != 3 ? ((y + x / 3) % 4 == 0 ? c2 : dark(c1, 88)) : -1;
            case TRAJE_DE_CANOEIRO -> y < 7 && !(f == Face.FRONT && (x == 3 || x == 4)) ? (y == 6 ? c2 : dark(c1, 92)) : -1;
            case CAPOTE_DE_NEBLINA -> y < 2 ? c2 : -1;
            case MANTO_DO_VALE -> y == 9 || y == 8 ? c2 : -1;
            default -> -1;
        };
    }
    /** -1 = pele à mostra. */
    private static int sleeve(OutfitStyle o, Face f, int y, int c1, int c2) {
        if (f == Face.TOP) return c1;
        if (f == Face.BOTTOM) return -1;
        int end = switch (o) { case CAPOTE_DE_NEBLINA -> 10; case MANTO_DO_VALE -> 6; case COURACA_DE_CASCA -> 4; case AVENTAL_DE_MOSAICO -> 5; default -> 1; };
        if (y < end) return y == end - 1 ? c2 : c1;
        return y == 9 && o != OutfitStyle.CAPOTE_DE_NEBLINA ? dark(c2, 85) : -1;
    }
    private static int tile(int x, int y, int c1, int c2) {
        if (x % 3 == 2 || y % 3 == 2) return dark(c1, 60);
        return (x / 3 + y / 3) % 2 == 0 ? c2 : c1;
    }
}
