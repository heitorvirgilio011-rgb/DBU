package br.com.dbu.experimental.forge.client;

import com.mojang.blaze3d.platform.NativeImage;
import net.minecraft.util.Mth;

import java.util.Random;

/** Folha de textura das peças em relevo: quatro quadros de 32x32 em cinza, que a cor da peça tinge. Pixels grandes, dois por pixel do Minecraft. */
final class Grain {
    private Grain() {}
    static final int PLAIN = 0, HAIR = 1, FUR = 2, SHELL = 3;
    private static final int Q = 32;
    /** Tons de cada textura, do mais escuro ao mais claro: poucos e chapados, como nas texturas do jogo. */
    private static final int[][] TONES = {{240, 248, 255}, {212, 230, 244, 255}, {176, 210, 236, 255}, {226, 240, 255}};

    static NativeImage paint() {
        NativeImage img = new NativeImage(Q * 2, Q * 2, false);
        for (int m = 0; m < 4; m++) {
            Random r = new Random(41 + m);
            int[] tones = TONES[m], strand = new int[Q];
            for (int y = 0; y < Q; y++) for (int x = 0; x < Q; x++) {
                // Cabelo e pelo correm em fios: cada coluna guarda o tom por alguns pixels. O resto é pintado ponto a ponto.
                int keep = m == HAIR ? 5 : m == FUR ? 2 : 1;
                if (y == 0 || r.nextInt(keep) == 0) strand[x] = tones[r.nextInt(tones.length)];
                img.setPixelRGBA(x + m % 2 * Q, y + m / 2 * Q, 0xFF000000 | strand[x] * 0x010101);
            }
        }
        return img;
    }
    /** Quanto do quadro uma aresta desse tamanho usa: 16 pixels do Minecraft enchem o quadro. */
    static float span(float x, float y, float z) { return Mth.clamp(Math.round(Mth.sqrt(x * x + y * y + z * z) * 2) / (float) Q, 1f / Q, 1); }
    static float u(int m, float u) { return (m % 2 + 0.001f + 0.998f * u) / 2; }
    static float v(int m, float v) { return (m / 2 + 0.001f + 0.998f * v) / 2; }
}
