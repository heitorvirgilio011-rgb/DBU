package br.com.dbu.experimental.forge.client;

import com.mojang.blaze3d.platform.NativeImage;
import net.minecraft.util.Mth;

import static br.com.dbu.experimental.forge.client.ModelBrush.dark;

/** Uma face da textura em que se desenha com traço: linha preta que afina nas pontas e sombra chapada de um lado dela. Medidas em pixels do Minecraft. */
final class InkCanvas {
    private static final int S = LookPaper.S;
    private final NativeImage img;
    private final int u, v, w, h;
    private final boolean flip;
    private final boolean[] ink, shade, glow;
    /** Traço da cor da pele, bem escuro, em vez de preto: no corpo o preto vira rabisco de longe. */
    boolean soft;
    /** Peso do traço: 1 no rosto, mais fino no corpo, que é visto de mais longe. */
    float weight = 1;

    /** flip espelha a face inteira: serve para o braço e a perna esquerdos. */
    InkCanvas(NativeImage img, int u, int v, int w, int h, boolean flip) {
        this.img = img; this.u = u * S; this.v = v * S; this.w = w * S; this.h = h * S; this.flip = flip;
        ink = new boolean[this.w * this.h]; shade = new boolean[this.w * this.h]; glow = new boolean[this.w * this.h];
    }
    private int x(int x) { return u + (flip ? w - 1 - x : x); }
    int get(int x, int y) { int c = img.getPixelRGBA(x(x), v + y); return (c & 255) << 16 | c & 0xFF00 | c >> 16 & 255; }
    private void set(int x, int y, int c) { img.setPixelRGBA(x(x), v + y, 0xFF000000 | (c & 0xFF) << 16 | c & 0xFF00 | c >> 16 & 0xFF); }

    /** Curva suave pelos pontos x,y. side positivo põe a sombra à direita de quem anda pela linha (embaixo, indo da esquerda para a direita). */
    void line(float width, float side, float... p) {
        int n = p.length / 2;
        for (int i = 0; i + 1 < n; i++) {
            float x0 = p[Math.max(0, i - 1) * 2], y0 = p[Math.max(0, i - 1) * 2 + 1], x1 = p[i * 2], y1 = p[i * 2 + 1], x2 = p[i * 2 + 2], y2 = p[i * 2 + 3], x3 = p[Math.min(n - 1, i + 2) * 2], y3 = p[Math.min(n - 1, i + 2) * 2 + 1];
            int steps = Math.max(2, (int) (Mth.sqrt((x2 - x1) * (x2 - x1) + (y2 - y1) * (y2 - y1)) * S * 2));
            for (int k = 0; k <= steps; k++) {
                float t = k / (float) steps, all = (i + t) / (n - 1), end = Mth.sqrt(Math.max(0, Mth.sin(Mth.PI * Mth.clamp(all, 0.02f, 0.98f))));
                float x = spline(x0, x1, x2, x3, t), y = spline(y0, y1, y2, y3, t), dx = slope(x0, x1, x2, x3, t), dy = slope(y0, y1, y2, y3, t), d = Math.max(1e-3f, Mth.sqrt(dx * dx + dy * dy));
                stamp(ink, x, y, weight * width / 2 * (0.4f + 0.6f * end));
                if (side != 0) { float r = Math.abs(side) / 2 * end * Math.min(1, weight + 0.15f), s = Math.signum(side) * r; stamp(shade, x - dy / d * s, y + dx / d * s, r); }
            }
        }
    }
    /** A linha e o espelho dela em relação ao meio da face. */
    void pair(float width, float side, float... p) { line(width, side, p); line(width, -side, mirror(p)); }
    private float[] mirror(float[] p) { float[] q = p.clone(); for (int i = 0; i < q.length; i += 2) q[i] = w / (float) S - q[i]; return q; }
    /** Figura fechada de cor chapada; edge é a grossura do contorno (0 = sem). Pinta na hora, por baixo de toda linha. */
    void fill(int color, float edge, float... p) {
        for (int y = 0; y < h; y++) for (int x = 0; x < w; x++) if (inside((x + 0.5f) / S, (y + 0.5f) / S, p)) set(x, y, color);
        if (edge > 0) for (int i = 0, n = p.length; i < n; i += 2) segment(edge, p[i], p[i + 1], p[(i + 2) % n], p[(i + 3) % n]);
    }
    void fillPair(int color, float edge, float... p) { fill(color, edge, p); fill(color, edge, mirror(p)); }
    void segment(float width, float x0, float y0, float x1, float y1) { for (int k = 0; k <= 24; k++) stamp(ink, x0 + (x1 - x0) * k / 24, y0 + (y1 - y0) * k / 24, weight * width / 2); }
    static float[] oval(float cx, float cy, float rx, float ry) {
        float[] p = new float[40];
        for (int i = 0; i < 20; i++) { p[i * 2] = cx + rx * Mth.cos(Mth.TWO_PI * i / 20); p[i * 2 + 1] = cy + ry * Mth.sin(Mth.TWO_PI * i / 20); }
        return p;
    }
    /** Troca só o que tem a cor from dentro da figura. */
    void tint(int from, int to, float[] p) { for (int y = 0; y < h; y++) for (int x = 0; x < w; x++) if (get(x, y) == from && inside((x + 0.5f) / S, (y + 0.5f) / S, p)) set(x, y, to); }
    /** Contorno preto onde a cor do fundo muda: separa placa, short e pele. */
    void borders() {
        for (int y = 0; y < h; y++) for (int x = 0; x < w; x++) if (x + 1 < w && far(get(x, y), get(x + 1, y)) || y + 1 < h && far(get(x, y), get(x, y + 1))) ink[y * w + x] = true;
    }
    private static boolean far(int a, int b) { return Math.abs((a >> 16 & 255) - (b >> 16 & 255)) + Math.abs((a >> 8 & 255) - (b >> 8 & 255)) + Math.abs((a & 255) - (b & 255)) > 60; }
    /** Mancha de luz ou de sombra de borda dura, em figura fechada e nos dois lados da face. */
    void lightPair(float... p) { mask(glow, p); mask(glow, mirror(p)); }
    void light(float... p) { mask(glow, p); }
    void tone(float... p) { mask(shade, p); }
    void tonePair(float... p) { mask(shade, p); mask(shade, mirror(p)); }
    private void mask(boolean[] to, float[] p) { for (int y = 0; y < h; y++) for (int x = 0; x < w; x++) if (inside((x + 0.5f) / S, (y + 0.5f) / S, p)) to[y * w + x] = true; }
    /** Passa luz, sombra e linha para a textura. */
    void done() {
        for (int y = 0; y < h; y++) for (int x = 0; x < w; x++) {
            int i = y * w + x, c = get(x, y);
            if (ink[i]) set(x, y, soft ? dark(shadow(c), 68) : dark(c, 13)); else if (shade[i]) set(x, y, shadow(c)); else if (glow[i]) set(x, y, ModelBrush.mix(c, 0xFFF6E0, 20));
        }
    }
    /** Sombra quente, como em desenho animado. */
    static int shadow(int c) { return (c >> 16 & 255) * 85 / 100 << 16 | (c >> 8 & 255) * 75 / 100 << 8 | (c & 255) * 75 / 100; }

    private void stamp(boolean[] to, float cx, float cy, float r) {
        float px = cx * S - 0.5f, py = cy * S - 0.5f, q = Math.max(0.5f, r * S);
        for (int y = Math.max(0, Mth.ceil(py - q)); y <= Math.min(h - 1, Mth.floor(py + q)); y++) for (int x = Math.max(0, Mth.ceil(px - q)); x <= Math.min(w - 1, Mth.floor(px + q)); x++)
            if ((x - px) * (x - px) + (y - py) * (y - py) <= q * q) to[y * w + x] = true;
    }
    static boolean inside(float x, float y, float[] p) {
        boolean in = false;
        for (int i = 0, j = p.length - 2; i < p.length; j = i, i += 2)
            if (p[i + 1] > y != p[j + 1] > y && x < (p[j] - p[i]) * (y - p[i + 1]) / (p[j + 1] - p[i + 1]) + p[i]) in = !in;
        return in;
    }
    private static float spline(float a, float b, float c, float d, float t) { return 0.5f * (2 * b + (c - a) * t + (2 * a - 5 * b + 4 * c - d) * t * t + (3 * b - a - 3 * c + d) * t * t * t); }
    private static float slope(float a, float b, float c, float d, float t) { return 0.5f * (c - a + 2 * (2 * a - 5 * b + 4 * c - d) * t + 3 * (3 * b - a - 3 * c + d) * t * t); }
}
