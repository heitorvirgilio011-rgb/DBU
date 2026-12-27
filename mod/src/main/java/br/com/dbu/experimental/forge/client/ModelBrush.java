package br.com.dbu.experimental.forge.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.minecraft.util.Mth;

/** Peças de modelo em geometria e cor, medidas em pixels do Minecraft. Toda peça cresce de y=0 para y positivo (para baixo). */
final class ModelBrush {
    final PoseStack pose;
    final float time;
    private final VertexConsumer out;
    private final int light, overlay;

    ModelBrush(PoseStack pose, VertexConsumer out, int light, int overlay, float time) {
        this.pose = pose; this.out = out; this.light = light; this.overlay = overlay; this.time = time;
    }

    void at(float x, float y, float z) { pose.pushPose(); pose.translate(x / 16, y / 16, z / 16); }
    void end() { pose.popPose(); }
    void rotate(float x, float y, float z) {
        if (z != 0) pose.mulPose(Axis.ZP.rotationDegrees(z));
        if (y != 0) pose.mulPose(Axis.YP.rotationDegrees(y));
        if (x != 0) pose.mulPose(Axis.XP.rotationDegrees(x));
    }
    float sway(int i, float swing) { return swing * Mth.sin(time * 0.08f - i * 0.45f); }

    void box(float x, float y, float z, float w, float h, float d, int c) {
        solid(x, z, x + w, z + d, y, x, z, x + w, z + d, y + h, c, c);
    }
    /** Caixa que vai da cor a, em cima, até a cor b, embaixo. */
    void shade(float x, float y, float z, float w, float h, float d, int a, int b) {
        solid(x, z, x + w, z + d, y, x, z, x + w, z + d, y + h, a, b);
    }
    /** Como taper, mudando da cor a (começo) para a cor b (fim). */
    void blend(float w0, float d0, float w1, float d1, float from, float to, int a, int b) {
        solid(-w0, -d0, w0, d0, from, -w1, -d1, w1, d1, to, a, b);
    }
    /** Tronco de pirâmide centrado no eixo: meia-largura e meia-profundidade no começo e no fim. */
    void taper(float w0, float d0, float w1, float d1, float from, float to, int c) {
        solid(-w0, -d0, w0, d0, from, -w1, -d1, w1, d1, to, c, c);
    }
    private void solid(float ax0, float az0, float ax1, float az1, float ay, float bx0, float bz0, float bx1, float bz1, float by, int c, int e) {
        // Peça medida de baixo para cima (o mastro): troca as pontas, senão as tampas ficam com a luz invertida.
        if (by < ay) { solid(bx0, bz0, bx1, bz1, by, ax0, az0, ax1, az1, ay, e, c); return; }
        float h = by - ay;
        side(c, e, 0, bz0 - az0, -h, ax0, ay, az0, ax1, ay, az0, bx1, by, bz0, bx0, by, bz0);
        side(c, e, 0, az1 - bz1, h, ax1, ay, az1, ax0, ay, az1, bx0, by, bz1, bx1, by, bz1);
        side(c, e, -h, bx0 - ax0, 0, ax0, ay, az1, ax0, ay, az0, bx0, by, bz0, bx0, by, bz1);
        side(c, e, h, ax1 - bx1, 0, ax1, ay, az0, ax1, ay, az1, bx1, by, bz1, bx1, by, bz0);
        quad(c, c, 0, -1, 0, ax0, ay, az1, ax1, ay, az1, ax1, ay, az0, ax0, ay, az0);
        quad(e, e, 0, 1, 0, bx0, by, bz0, bx1, by, bz0, bx1, by, bz1, bx0, by, bz1);
    }
    /** Face lateral: a luz acompanha a inclinação do tronco de pirâmide. */
    private void side(int c, int e, float nx, float ny, float nz, float... v) {
        float n = Math.max(1e-4f, Mth.sqrt(nx * nx + ny * ny + nz * nz));
        quad(c, e, nx / n, ny / n, nz / n, v);
    }

    /**
     * Mecha pontuda. side inclina para os lados (90 = direita do modelo, 180 = para baixo) e back inclina para trás.
     * bend curva a metade final.
     */
    void spike(float x, float y, float z, float side, float back, float w, float d, float length, float bend, int c) {
        at(x, y, z);
        rotate(180 - back, 0, side);
        blend(w, d, w * 0.74f, d * 0.74f, -0.4f, length * 0.48f, dark(c, 74), c);
        pose.translate(0, length * 0.48f / 16, 0);
        rotate(bend, 0, 0);
        blend(w * 0.74f, d * 0.74f, 0.08f, 0.08f, 0, length * 0.52f, c, mix(c, 0xFFFFFF, 10));
        end();
    }

    /**
     * Fila de troncos de pirâmide sem degraus, para caudas, antenas e chifres. Começa para baixo; em start=90 aponta para trás e em 180 para cima
     * (com sideways, o giro é para os lados). bends repete o último valor até o fim.
     */
    void chain(int parts, float length, float from, float to, float start, boolean sideways, float swing, int c, int tip, float... bends) {
        pose.pushPose();
        for (int i = 0; i < parts; i++) {
            float turn = i == 0 ? start : bends[Math.min(i - 1, bends.length - 1)];
            float r0 = Mth.lerp(i / (float) parts, from, to), r1 = Mth.lerp((i + 1) / (float) parts, from, to);
            if (sideways) rotate(0, 0, turn); else rotate(turn, 0, sway(i, swing));
            blend(r0, r0, r1, r1, -r0 * 0.3f, length, along(c, tip, parts, i), along(c, tip, parts, i + 1));
            pose.translate(0, length / 16, 0);
        }
        pose.popPose();
    }

    /** Os dois primeiros cantos ficam na cor a e os dois últimos na cor e. */
    private void quad(int a, int e, float nx, float ny, float nz, float... v) {
        PoseStack.Pose at = pose.last();
        for (int i = 0, c = a; i < 12; i += 3, c = i < 6 ? a : e)
            out.vertex(at.pose(), v[i] / 16, v[i + 1] / 16, v[i + 2] / 16).color(c >> 16 & 255, c >> 8 & 255, c & 255, 255).uv(0.5f, 0.5f)
                .overlayCoords(overlay).uv2(light).normal(at.normal(), nx, ny, nz).endVertex();
    }

    /** Cor no ponto i de uma fila: nasce mais escura no corpo e entra aos poucos na cor da ponta. */
    private static int along(int c, int tip, int parts, float i) {
        float end = (i - (parts - 2.5f)) / 1.5f;
        return end > 0 && tip != c ? mix(c, tip, Math.round(Math.min(1, end) * 100)) : dark(c, Math.round(Math.min(100, 80 + 45 * i / parts)));
    }
    static int dark(int c, int pct) { return (c >> 16 & 255) * pct / 100 << 16 | (c >> 8 & 255) * pct / 100 << 8 | (c & 255) * pct / 100; }
    static int light(int c) { return mix(c, 0xFFFFFF, 25); }
    /** pct de b por cima de a. */
    static int mix(int a, int b, int pct) {
        int r = ((a >> 16 & 255) * (100 - pct) + (b >> 16 & 255) * pct) / 100, g = ((a >> 8 & 255) * (100 - pct) + (b >> 8 & 255) * pct) / 100;
        return r << 16 | g << 8 | ((a & 255) * (100 - pct) + (b & 255) * pct) / 100;
    }
}
