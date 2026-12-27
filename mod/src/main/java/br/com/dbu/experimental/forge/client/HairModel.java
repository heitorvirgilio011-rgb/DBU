package br.com.dbu.experimental.forge.client;

import br.com.dbu.experimental.core.custom.HairStyle;

import static br.com.dbu.experimental.forge.client.ModelBrush.dark;
import static br.com.dbu.experimental.forge.client.ModelBrush.mix;

/** Cabelos 3D presos à cabeça: y vai de -8 (topo) a 0 (pescoço), z negativo é o rosto e x negativo é a direita do personagem. */
final class HairModel {
    private HairModel() {}
    /** x, y, z, lado, para trás, meia-largura, meia-profundidade, comprimento, curva. */
    private static final float[][] LOOSE = {
        {-2.6f, -7.6f, 0, -60, 8, 2.2f, 2.2f, 7.6f, -8}, {2.6f, -7.6f, 0, 56, 8, 2.1f, 2.2f, 7, -8},
        {-3.2f, -6, 1, -88, 12, 1.8f, 2, 6.2f, -10}, {3.2f, -6, 1, 84, 12, 1.8f, 2, 6.4f, -10},
        {-1.4f, -8, 0.6f, -26, 10, 2.1f, 2.2f, 7, 6}, {1.6f, -8, 0.6f, 22, 14, 2.1f, 2.2f, 8, 6},
        {0, -7.4f, 3, 4, 50, 2.6f, 1.9f, 6.6f, 6}, {-2.4f, -5.6f, 3.2f, -48, 78, 1.9f, 1.7f, 5.6f, 0}, {2.4f, -5.6f, 3.2f, 48, 78, 1.9f, 1.7f, 5.6f, 0},
        {0, -3.6f, 3.6f, 0, 118, 2.6f, 1.4f, 4.6f, 0},
        {-3, -7.8f, -4, 192, 6, 1.1f, 0.6f, 4.2f, 0}, {-1.1f, -7.9f, -4.2f, 176, 6, 1.1f, 0.6f, 3.4f, 0}, {1, -7.9f, -4.2f, 170, 6, 1.1f, 0.6f, 4, 0}, {3, -7.8f, -4, 164, 6, 1.1f, 0.6f, 3.6f, 0}};
    private static final float[][] FLAME = {
        {0, -7.8f, 0.2f, 0, 4, 2.6f, 2.5f, 11.5f, -4}, {-2.2f, -7.6f, 0.2f, -11, 4, 2.1f, 2.4f, 9.6f, -3}, {2.2f, -7.6f, 0.2f, 11, 4, 2.1f, 2.4f, 9.6f, -3},
        {-3.4f, -6.6f, 0.4f, -20, 6, 1.5f, 2.2f, 7.6f, 0}, {3.4f, -6.6f, 0.4f, 20, 6, 1.5f, 2.2f, 7.6f, 0},
        {0, -7.6f, -2.8f, 0, -4, 1.8f, 1.4f, 8.6f, 10}, {-2, -7.6f, -2.8f, -9, -3, 1.6f, 1.4f, 7.2f, 8}, {2, -7.6f, -2.8f, 9, -3, 1.6f, 1.4f, 7.2f, 8},
        {0, -7, 3, 0, 20, 2.6f, 1.7f, 8.4f, -8}, {-2.6f, -6, 3, -16, 24, 1.8f, 1.6f, 7, -8}, {2.6f, -6, 3, 16, 24, 1.8f, 1.6f, 7, -8},
        {0, -8, -4.2f, 180, 4, 1.5f, 0.5f, 2.6f, 0}};
    private static final float[][] MANE = {
        {-2, -7.8f, -0.6f, -34, 34, 2, 2.2f, 6.4f, 18}, {2, -7.8f, -0.6f, 34, 34, 2, 2.2f, 6.4f, 18}, {0, -8, -1, 0, 30, 2.2f, 2.2f, 6.8f, 20},
        {-3.2f, -5.8f, 1.4f, -72, 40, 1.7f, 2, 6.2f, 14}, {3.2f, -5.8f, 1.4f, 72, 40, 1.7f, 2, 6.2f, 14},
        {0, -6.4f, 3.2f, 0, 100, 3, 2.2f, 9, 34}, {-2.6f, -5, 3, -24, 120, 2.3f, 2, 12, 22}, {2.6f, -5, 3, 24, 120, 2.3f, 2, 12, 22},
        {0, -4, 3.4f, 0, 140, 2.8f, 2, 16, 18}, {-2.6f, -2.6f, 3.2f, -12, 144, 2.1f, 1.8f, 14, 18}, {2.6f, -2.6f, 3.2f, 12, 144, 2.1f, 1.8f, 14, 18},
        {-3.7f, -7.4f, -3.8f, 186, 2, 0.8f, 0.8f, 6.6f, 0}, {3.7f, -7.4f, -3.8f, 174, 2, 0.8f, 0.8f, 6.6f, 0}, {-1.6f, -7.9f, -4.2f, 196, 6, 1, 0.5f, 3.6f, 0}, {1.4f, -7.9f, -4.2f, 164, 6, 1, 0.5f, 3, 0}};
    private static final float[][] SHORT = {
        {-2.7f, -7.9f, -2.8f, -14, -20, 1.6f, 1.6f, 3.6f, 0}, {0, -8, -2.8f, 0, -22, 1.6f, 1.6f, 4.2f, 0}, {2.7f, -7.9f, -2.8f, 14, -20, 1.6f, 1.6f, 3.6f, 0},
        {-2.8f, -8, 0, -22, 4, 1.6f, 1.7f, 3.8f, 0}, {0, -8.1f, 0, 0, 4, 1.7f, 1.7f, 4.2f, 0}, {2.8f, -8, 0, 22, 4, 1.6f, 1.7f, 3.8f, 0},
        {-2.7f, -7.7f, 2.8f, -18, 34, 1.6f, 1.6f, 3.6f, 0}, {0, -7.8f, 2.8f, 0, 34, 1.6f, 1.6f, 3.8f, 0}, {2.7f, -7.7f, 2.8f, 18, 34, 1.6f, 1.6f, 3.6f, 0},
        {-3.9f, -6.4f, 0.6f, -62, 14, 1, 1.8f, 2.6f, 0}, {3.9f, -6.4f, 0.6f, 62, 14, 1, 1.8f, 2.6f, 0}, {0, -5.4f, 3.8f, 0, 84, 2.8f, 1.2f, 2.4f, 0}};
    private static final float[][] SWEPT = {
        {-3.3f, -7.9f, -4.1f, 188, 4, 1.1f, 0.6f, 4.4f, 0}, {-1.5f, -8, -4.2f, 206, 5, 1.2f, 0.6f, 5, 0}, {0.4f, -8, -4.3f, 214, 5, 1.2f, 0.6f, 5, 0}, {3.4f, -7.9f, -4.1f, 174, 4, 0.9f, 0.6f, 5.4f, 0}};
    private static final float[][] TIED = {
        {-3.4f, -7.9f, -4.1f, 184, 4, 0.8f, 0.6f, 6, 0}, {3.4f, -7.9f, -4.1f, 176, 4, 0.8f, 0.6f, 6, 0}, {-1.2f, -8, -4.2f, 190, 6, 0.9f, 0.5f, 3, 0}, {1.2f, -8, -4.2f, 168, 6, 0.9f, 0.5f, 3.4f, 0}};

    static void draw(ModelBrush b, HairStyle style, int c) {
        switch (style) {
            case PICOS_SOLTOS -> { cap(b, c, -3.6f, -1.6f); spikes(b, LOOSE, c); }
            case CHAMA_ALTA -> { cap(b, c, -4, -2.4f); spikes(b, FLAME, c); }
            case JUBA_LONGA -> { cap(b, c, -2.6f, 0); spikes(b, MANE, c); }
            case ESPETADO_CURTO -> { cap(b, c, -4.4f, -2.6f); spikes(b, SHORT, c); }
            case FRANJA_LATERAL -> {
                cap(b, c, -0.6f, 0.6f);
                // As laterais descem pela frente da orelha e abrem na ponta.
                for (int s = -1; s <= 1; s += 2) { b.at(s * 4.2f, -7.6f, -1.6f); b.rotate(0, 0, s * -4); b.blend(0.6f, 2, 0.8f, 1.7f, 0, 7.6f, dark(c, 80), mix(c, 0xFFFFFF, 12)); b.end(); }
                spikes(b, SWEPT, c);
            }
            case RABO_ALTO -> {
                cap(b, c, -3.4f, -1.8f); spikes(b, TIED, c);
                b.at(0, -7.8f, 3);
                b.rotate(142, 0, 0);
                b.taper(1.2f, 1.2f, 1, 1, -0.4f, 1.6f, dark(c, 55));
                b.pose.translate(0, 1.4f / 16, 0);
                b.chain(5, 2.6f, 1.2f, 1.7f, -20, false, 3, c, c, -40, -36, -18, -8);
                b.end();
                // Refaz o caminho até o fim do rabo para fechar em ponta.
                b.at(0, -7.8f, 3);
                b.rotate(142, 0, 0);
                b.pose.translate(0, 1.4f / 16, 0);
                float[] turn = {-20, -40, -36, -18, -8};
                for (int i = 0; i < 5; i++) { b.rotate(turn[i], 0, b.sway(i, 3)); b.pose.translate(0, 2.6f / 16, 0); }
                b.blend(1.7f, 1.7f, 0.1f, 0.1f, -0.2f, 5, c, mix(c, 0xFFFFFF, 10));
                b.end();
            }
            default -> { }
        }
    }

    /** Touca que cobre o couro cabeludo; side e back dizem até onde os lados e a nuca descem. */
    private static void cap(ModelBrush b, int c, float side, float back) {
        b.box(-4.6f, -8.7f, -4.6f, 9.2f, 1, 9.2f, c);
        b.box(-3.7f, -9.3f, -3.6f, 7.4f, 0.7f, 7.4f, shine(c));
        b.box(-4.6f, -7.8f, -4.6f, 9.2f, 0.9f, 0.9f, c);
        for (int s = -1; s <= 1; s += 2) {
            b.box(s < 0 ? -4.6f : 3.8f, -7.8f, -4.2f, 0.8f, 2.6f, 2.2f, c);
            b.shade(s < 0 ? -4.6f : 3.8f, -7.8f, -2, 0.8f, side + 7.8f, 6.5f, c, dark(c, 76));
        }
        b.shade(-4.6f, -7.8f, 3.8f, 9.2f, back + 7.8f, 0.8f, dark(c, 94), dark(c, 72));
    }
    private static int shine(int c) { return mix(c, 0xFFFFFF, 9); }
    /** Cobre o cabelo da skin comum, deixando o rosto, nas raças sem cabelo. */
    static void bald(ModelBrush b, int skin) {
        b.box(-4.6f, -8.6f, -4.6f, 9.2f, 1.9f, 9.2f, skin);
        for (int s = -1; s <= 1; s += 2) b.box(s < 0 ? -4.6f : 3.8f, -6.8f, -4.2f, 0.8f, 6.8f, 8.8f, dark(skin, 95));
        b.box(-4.6f, -6.8f, 3.8f, 9.2f, 6.8f, 0.8f, dark(skin, 97));
    }
    private static void spikes(ModelBrush b, float[][] all, int c) {
        for (int i = 0; i < all.length; i++) {
            float[] v = all[i];
            b.spike(v[0], v[1], v[2], v[3], v[4], v[5], v[6], v[7], v[8], i % 3 == 0 ? c : i % 3 == 1 ? shine(c) : dark(c, 90));
        }
    }
}
