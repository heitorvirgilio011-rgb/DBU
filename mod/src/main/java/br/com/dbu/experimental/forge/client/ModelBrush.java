package br.com.dbu.experimental.forge.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.util.Mth;
import org.joml.Matrix3f;
import org.joml.Matrix4f;
import org.joml.Vector3f;


/** Peças de modelo em geometria e cor, medidas em pixels do Minecraft. Toda peça cresce de y=0 para y positivo (para baixo). */
final class ModelBrush {
    final PoseStack pose;
    final float time;
    private final VertexConsumer out;
    private final int light, overlay;

    ModelBrush(PoseStack pose, VertexConsumer out, int light, int overlay, float time) {
        this.pose = pose; this.out = out; this.light = light; this.overlay = overlay; this.time = time;
    }

    /** Quadro da textura de Grain usado pelas próximas peças. */
    int grain = Grain.PLAIN;
    /** Empurrão do vento e do movimento na ponta das mechas, em pixels da cabeça. */
    float windX, windY, windZ;
    /** Molas do personagem; null em busto e chefe, que ficam sem balanço. */
    Sway sway;
    private Vector3f up;
    /** Liga o balanço do corpo e o vento do cabelo. */
    void moving(Sway s) { sway = s; windX = s.hairX(); windY = s.hairY(); windZ = s.hairZ(); }
    float nod() { return sway == null ? 0 : sway.nod(); }
    float tilt() { return sway == null ? 0 : sway.tilt(); }
    /** Mesmo pincel, aceso: não escurece à noite e a sombra fica leve. Para cabelo e peças que emitem luz. */
    ModelBrush lit() {
        ModelBrush b = new ModelBrush(pose, out, LightTexture.FULL_BRIGHT, overlay, time);
        b.sway = sway; b.grain = grain; b.windX = windX; b.windY = windY; b.windZ = windZ;
        b.up = pose.last().normal().transform(new Vector3f(0, -1, 0));
        return b;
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
     * Mecha em blocos. side inclina para os lados (90 = direita do modelo, 180 = para baixo) e back inclina para trás.
     * bend curva a metade final.
     */
    void spike(float x, float y, float z, float side, float back, float w, float d, float length, float bend, int c) {
        at(x, y, z);
        rotate(180 - back, 0, side);
        // Três blocos em degraus, cada um menor e um pouco mais claro.
        float third = length / 3;
        taper(w, d, w, d, -0.6f, third, dark(c, 88));
        pose.translate(0, third / 16, 0);
        rotate(bend / 2, 0, 0);
        taper(w * 0.84f, d * 0.84f, w * 0.84f, d * 0.84f, -0.4f, third, c);
        pose.translate(0, third / 16, 0);
        rotate(bend / 2, 0, 0);
        taper(w * 0.58f, d * 0.58f, w * 0.58f, d * 0.58f, -0.4f, third, mix(c, 0xFFFFFF, 7));
        end();
    }

    /** Mecha de cabelo em blocos: cada degrau é menor que o anterior, dobra um pouco e cede ao vento. */
    void lock(float x, float y, float z, float side, float back, float w, float d, float length, float bend, int c) { lock(x, y, z, side, back, w, d, length, bend, c, 0, 0.46f); }
    /** arc: curva para fora, no lado em que a mecha nasce. thin: quanto afina da raiz à ponta. */
    void lock(float x, float y, float z, float side, float back, float w, float d, float length, float bend, int c, float arc, float thin) {
        Matrix4f at = new Matrix4f().translate(x, y, z).rotateZ(side * Mth.DEG_TO_RAD).rotateX((180 - back) * Mth.DEG_TO_RAD);
        int n = Mth.clamp(Math.round(length / 3.3f), 2, 7);
        float step = length / n;
        for (int i = 0; i < n; i++) {
            float s = i / (n - 1f), push = s * s * Math.min(1, length / 9), k = 1.28f - thin * s;
            if (i > 0) at.translate(0, step, 0).rotateZ(-Math.signum(side) * arc / n * Mth.DEG_TO_RAD).rotateX(bend / n * Mth.DEG_TO_RAD);
            int tone = s < 0.34f ? dark(c, 87 + Math.round(s * 36)) : mix(c, 0xFFFFFF, Math.round((s - 0.34f) * 24));
            cube(new Matrix4f().translation(windX * push, windY * push, windZ * push).mul(at), w * k, Math.max(0.35f, d * k), i == 0 ? -0.8f : -0.45f, step, tone);
        }
    }
    /**
     * Mecha em blocos da raiz até a ponta: degraus que afinam e terminam em bico. tx, ty e tz são a ponta medida da raiz; bx, by e bz curvam o meio.
     * A face larga (w) fica virada para fora da cabeça. late: perto de 1 afina desde a raiz, maior segura a grossura até o fim.
     */
    void strand(float x, float y, float z, float tx, float ty, float tz, float w, float d, float bx, float by, float bz, float late, int c) {
        float long_ = Mth.sqrt(tx * tx + ty * ty + tz * tz);
        int n = Mth.clamp(Math.round(long_ / 2.3f), 3, 10);
        float cx = tx / 2 + bx, cy = ty / 2 + by, cz = tz / 2 + bz, loose = Math.min(1.7f, long_ / 9);
        Vector3f way = new Vector3f(tx, ty, tz).normalize(), face = new Vector3f(x, 0, z);
        if (face.lengthSquared() < 1 || Math.abs(face.normalize().dot(way)) > 0.8f) face.set(0, 0, 1);
        if (Math.abs(face.dot(way)) > 0.8f) face.set(0, 1, 0);
        Vector3f across = way.cross(face, new Vector3f()).normalize(), from = new Vector3f(x, y, z), to = new Vector3f();
        for (int i = 0; i < n; i++) {
            float u = (i + 1f) / n, s = u * (1.4f - 0.4f * u), r = 1 - s, push = s * s * loose, mid = i / (n - 1f);
            to.set(x + 2 * r * s * cx + s * s * tx + windX * push, y + 2 * r * s * cy + s * s * ty + windY * push, z + 2 * r * s * cz + s * s * tz + windZ * push);
            to.sub(from, way);
            float step = way.length();
            if (step < 0.05f) continue;
            way.div(step);
            // O lado largo acompanha a curva sem torcer.
            across.sub(new Vector3f(way).mul(across.dot(way))).normalize();
            face.set(across).cross(way);
            // Degraus mais curtos e ainda grossos perto da ponta: bico de bloco, e não uma antena.
            float k = 1.12f - 0.8f * (float) Math.pow(mid, late);
            int tone = mid < 0.34f ? dark(c, 84 + Math.round(mid * 47)) : mix(c, 0xFFFFFF, Math.round((mid - 0.34f) * 26));
            cube(new Matrix4f().set(new Matrix3f(across, way, face)).setTranslation(from), Math.max(0.45f, w * k), Math.max(0.42f, d * k), i == 0 ? -0.8f : -0.4f, step, tone);
            from.set(to);
        }
    }
    /** Bloco reto no eixo de at, de y0 a y1, com meia-largura w e meia-profundidade d. É a peça de tudo que curva. */
    private void cube(Matrix4f at, float w, float d, float y0, float y1, int c) {
        pose.pushPose();
        Vector3f t = at.getTranslation(new Vector3f());
        pose.last().pose().mul(new Matrix4f(at).setTranslation(t.div(16)));
        pose.last().normal().mul(new Matrix3f(at));
        solid(-w, -d, w, d, y0, -w, -d, w, d, y1, c, c);
        pose.popPose();
    }

    /** Peça em andares: em cada altura y há uma meia-largura w e meia-profundidade d. Andares baixos demais se juntam em um só. */
    void loft(int c, int top, float... ywd) {
        int rows = ywd.length / 3;
        for (int i = 0; i + 1 < rows; ) {
            int j = i + 1;
            while (j + 1 < rows && Math.abs(ywd[j * 3] - ywd[i * 3]) < 0.95f) j++;
            // Sobra fina na ponta entra no andar de baixo, para não virar uma lasca.
            if (j + 1 < rows && Math.abs(ywd[rows * 3 - 3] - ywd[j * 3]) < 0.5f) j = rows - 1;
            float w = 0, d = 0;
            for (int k = i; k <= j; k++) { w = Math.max(w, ywd[k * 3 + 1]); d = Math.max(d, ywd[k * 3 + 2]); }
            if (i > 0) { w = (w + ywd[i * 3 + 1] + ywd[j * 3 + 1]) / 3; d = (d + ywd[i * 3 + 2] + ywd[j * 3 + 2]) / 3; }
            solid(-w, -d, w, d, ywd[i * 3], -w, -d, w, d, ywd[j * 3], mix(c, top, 100 * i / (rows - 1)), mix(c, top, 100 * i / (rows - 1)));
            i = j;
        }
    }
    /** Orelha em três degraus: nasce em y 0 e cresce para baixo, curvando para trás. */
    void leaf(float w, float d, float length, float bend, int c, int tip) {
        Matrix4f at = new Matrix4f();
        for (int i = 0; i < 3; i++) {
            if (i > 0) at.translate(0, length / 3, 0).rotateX(bend / 3 * Mth.DEG_TO_RAD);
            cube(at, w * (1 - i * 0.32f), d * (1 - i * 0.12f), i == 0 ? 0 : -0.15f, length / 3, mix(c, tip, i * 50));
        }
    }
    interface Along { float at(float s); }
    /**
     * Cauda, antena, chifre e tentáculo: fila de blocos. back e side dizem quanto cada gomo gira em relação ao anterior; radius é a grossura
     * de 0 (raiz) a 1. Filas compridas juntam dois gomos por bloco, para o bloco aparecer. end desenha algo preso na ponta (pode ser null).
     */
    void tube(float length, float[] back, float[] side, Along radius, int c, int tip, Runnable end) { tube(length, back, side, radius, c, tip, null, end); }
    /** Enfeite de cada bloco da fila: s vai de 0 (raiz) a 1, r é a meia-grossura, y vai de 0 a length no eixo do bloco. */
    interface Dress { void draw(int i, float s, float r, float length, int c); }
    void tube(float length, float[] back, float[] side, Along radius, int c, int tip, Dress dress, Runnable end) {
        int parts = back.length, join = parts >= 6 ? 2 : 1;
        Matrix4f at = new Matrix4f();
        for (int i = 0; i < parts; i += join) {
            int last = Math.min(parts, i + join);
            float turn = 0, lean = 0;
            for (int k = i; k < last; k++) { turn += back[k]; lean += side[k]; }
            at.rotateZ(lean * Mth.DEG_TO_RAD).rotateX(turn * Mth.DEG_TO_RAD);
            float long_ = length * (last - i), r = Math.max(0.3f, Math.round(radius.at((i + last) / 2f / parts) * 8) / 8f);
            // Entra um pouco no bloco de trás, senão a dobra abre um vão; a diferença mínima de grossura evita faces piscando.
            cube(at, r + (i / join % 2) * 0.03f, r + (i / join % 2) * 0.03f, i == 0 ? -r * 0.4f : -r * 0.55f, long_, along(c, tip, parts, (i + last) / 2f));
            if (dress != null) { float mid = (i + last) / 2f; int k = i / join; along(at, () -> dress.draw(k, mid / parts, r, long_, along(c, tip, parts, mid))); }
            at.translate(0, long_, 0);
        }
        if (end != null) along(at, end);
    }
    private void along(Matrix4f at, Runnable draw) {
        pose.pushPose();
        Vector3f t = at.getTranslation(new Vector3f());
        pose.last().pose().mul(new Matrix4f(at).setTranslation(t.div(16)));
        pose.last().normal().mul(new Matrix3f(at));
        draw.run();
        pose.popPose();
    }

    /**
     * Tubo de grossura e curva fixas, para caudas, antenas e chifres. Começa para baixo; em start=90 aponta para trás e em 180 para cima
     * (com sideways, o giro é para os lados). bends repete o último valor até o fim.
     */
    void chain(int parts, float length, float from, float to, float start, boolean sideways, float swing, int c, int tip, float... bends) {
        float[] turn = new float[parts], other = new float[parts];
        for (int i = 0; i < parts; i++) { turn[i] = i == 0 ? start : bends[Math.min(i - 1, bends.length - 1)]; other[i] = sideways ? 0 : sway(i, swing); }
        tube(length, sideways ? other : turn, sideways ? turn : other, s -> Mth.lerp(s, from, to), c, tip, null);
    }

    /** Pendão macio: como chain, mas ondula e chega atrasado ao movimento da cabeça. */
    void tendril(int parts, float length, float from, float to, float start, int c, int tip, float... bends) {
        float[] turn = new float[parts], other = new float[parts];
        for (int i = 0; i < parts; i++) {
            turn[i] = (i == 0 ? start : bends[Math.min(i - 1, bends.length - 1)]) + nod() * 2.2f / parts + 1.6f * Mth.sin(time * 0.1f - i * 0.6f);
            other[i] = tilt() * 2.2f / parts + 1.4f * Mth.sin(time * 0.075f - i * 0.5f);
        }
        tube(length, turn, other, s -> Mth.lerp(s * s, from, to), c, tip, null);
    }

    /** Os dois primeiros cantos ficam na cor a e os dois últimos na cor e. */
    private void quad(int a, int e, float nx, float ny, float nz, float... v) {
        PoseStack.Pose at = pose.last();
        Vector3f n = at.normal().transform(new Vector3f(nx, ny, nz));
        if (up != null) n.mul(0.55f).add(up.x * 0.6f, up.y * 0.6f, up.z * 0.6f).normalize();
        // Textura no tamanho da face, dois pontos por pixel, para o quadriculado ficar igual em peça grande e pequena.
        float across = Grain.span(v[3] - v[0], v[4] - v[1], v[5] - v[2]), down = Grain.span(v[9] - v[0], v[10] - v[1], v[11] - v[2]);
        for (int i = 0, c = a; i < 12; i += 3, c = i < 6 ? a : e)
            out.vertex(at.pose(), v[i] / 16, v[i + 1] / 16, v[i + 2] / 16).color(c >> 16 & 255, c >> 8 & 255, c & 255, 255).uv(Grain.u(grain, i == 0 || i == 9 ? 0 : across), Grain.v(grain, i < 6 ? 0 : down))
                .overlayCoords(overlay).uv2(light).normal(n.x, n.y, n.z).endVertex();
    }

    /** Cor no ponto i de uma fila: nasce mais escura no corpo e entra aos poucos na cor da ponta. */
    private static int along(int c, int tip, int parts, float i) {
        float end = (i - parts * 0.72f) / (parts * 0.24f);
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
