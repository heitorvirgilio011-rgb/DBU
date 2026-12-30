package br.com.dbu.experimental.forge.client;

import br.com.dbu.experimental.core.custom.AuraConfig;
import br.com.dbu.experimental.core.form.FormShape;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;

import static br.com.dbu.experimental.forge.client.ModelBrush.mix;

/** Aura em pixels: uma chama desenhada numa grade de quadrados, com brilho no chão, centelhas e raios. Tudo em geometria e cor. */
final class FormAura {
    private final VertexConsumer out;
    private final Matrix4f m;
    private final Vec3 root, along, side;
    private final float height, wide, time;

    /** root fica nos pés; along é para onde o fogo corre (para cima, ou para trás em voo rápido). */
    FormAura(VertexConsumer out, Matrix4f m, Vec3 root, Vec3 along, Vec3 side, float height, float wide, float time) {
        this.out = out; this.m = m; this.root = root; this.along = along; this.side = side; this.height = height; this.wide = wide; this.time = time;
    }

    /** shape null: aura comum, sem forma. */
    void draw(FormShape shape, AuraConfig a, float alpha, boolean standing, Vec3 feet, Vec3 toCamera) {
        int tier = shape == null ? 0 : shape.ordinal() % 3 + 1, main = a.primary().value(), core = mix(main, 0xFFFFFF, 66), deep = ModelBrush.dark(main, 82);
        float r = wide * (0.86f + tier * 0.06f), tall = height * (1.5f + tier * 0.1f);
        if (standing) ground(feet, main, alpha, Math.max(1, tier));
        fire(r, tall, deep, main, core, alpha);
        sparks(4 + tier * 3, a.secondary().value(), main, alpha);
        // Na frente: véu leve que tinge o corpo, línguas baixas nos pés e poucos riscos subindo.
        FormAura front = new FormAura(out, m, root.add(toCamera), along, side, height, wide, time);
        front.licks(7 + tier, r, main, core, alpha * 0.5f);
        front.streaks(5 + tier, core, alpha * 0.4f);
        if (shape != null && shape.lightning()) front.bolts(shape == FormShape.SUPER_SAIYAJIN_3 ? 5 : 4, alpha);
    }
    /** Meia-largura da chama na altura f: estreita nos pés, cheia no quadril e fechando em ponta acima da cabeça. */
    private static float flame(float f) {
        if (f < 0.3f) { float t = f / 0.3f; return 0.6f + 0.4f * t * (2 - t); }
        float t = Math.min(1, (f - 0.3f) / 0.7f);
        return Math.max(0, 1 - (float) Math.pow(t, 1.9f)) * (1 - 0.12f * t);
    }
    /** Lado do quadrado: um pixel e meio do Minecraft. */
    private static final float CELL = 1.5f / 16;
    /**
     * A chama inteira, linha por linha. A borda é um serrote que sobe: cada dente abre para fora e termina de repente, como língua de fogo.
     * O tempo anda de dois em dois ticks, para o fogo pular de quadro em quadro como nas texturas animadas do jogo.
     */
    private void fire(float r, float tall, int deep, int main, int core, float alpha) {
        float t = Mth.floor(time / 2) * 2;
        int rows = Mth.ceil(tall * 1.12f / CELL), half = Mth.ceil((r + wide * 0.5f) / CELL) + 1;
        for (int row = 0; row < rows; row++) {
            float f = (row + 0.5f) / rows * 1.12f, axis = wide * 0.1f * f * f * Mth.sin(t * 0.16f - f * 4), from = row * CELL - 0.05f * height;
            int start = -half, tone = 0;
            for (int col = -half; col <= half; col++) {
                int now = col == half ? 0 : band((col + 0.5f) * CELL - axis, f, r, t);
                if (now == tone) continue;
                // Quadrados vizinhos da mesma cor viram uma tira só.
                if (tone > 0) {
                    int c = tone == 1 ? deep : tone == 3 ? mix(main, core, 45) : main;
                    int a = alpha(alpha * (tone == 1 ? 1.15f : tone == 2 ? 1 : tone == 3 ? 0.85f : 0.62f) * Mth.clamp((1.15f - f) * 5, 0.55f, 1));
                    quad(start * CELL, from, c, a, col * CELL, from, c, a, col * CELL, from + CELL, c, a, start * CELL, from + CELL, c, a);
                }
                start = col; tone = now;
            }
        }
    }
    /** 0 fora da chama; 1 borda escura, 2 cor da aura, 3 clara, 4 miolo na cor da aura, mais transparente. */
    private int band(float x, float f, float r, float t) {
        int s = x < 0 ? 0 : 1;
        float flow = f * 6.5f - t * 0.075f + s * 0.47f, tooth = Mth.frac(flow), size = 0.5f + 0.5f * noise(Mth.floor(flow) * 7 + s * 31);
        float edge = flame(Math.min(1, f)) * r + wide * 0.3f * size * tooth * tooth * (f > 1 ? Math.max(0, 1 - (f - 1) * 9) : Math.min(1, 0.35f + f * 2));
        float d = (edge - Math.abs(x)) / wide;
        // As faixas de dentro têm o próprio tremor, senão a chama parece um contorno repetido.
        float wave = 0.05f * Mth.sin(f * 17 - t * 0.35f + s * 2);
        return d <= 0 ? 0 : d < 0.1f ? 1 : d < 0.25f + wave ? 2 : d < 0.42f + wave * 1.6f ? 3 : 4;
    }
    /** Colunas curtas de fogo que sobem na frente dos pés. */
    private void licks(int count, float r, int c, int core, float alpha) {
        int wideCells = Mth.floor(r * 0.8f / CELL);
        for (int col = -wideCells; col < wideCells; col++) {
            float turn = time * (0.05f + 0.03f * noise(col + 210)) + noise(col + 230), life = Mth.frac(turn);
            int tall = Math.round((1 + 3.4f * noise(Mth.floor(turn) * 23 + col * 7)) * Mth.sin(Mth.PI * life) * count / 8f);
            for (int k = 0; k < tall; k++) cell(col, k, k == tall - 1 ? core : c, alpha * (0.75f - 0.12f * k));
        }
    }
    /** Um quadrado da grade; a linha 0 fica no chão. */
    private void cell(int col, int row, int c, float a) {
        int v = alpha(a); float x = col * CELL, y = row * CELL - 0.05f * height;
        quad(x, y, c, v, x + CELL, y, c, v, x + CELL, y + CELL, c, v, x, y + CELL, c, v);
    }
    /** Riscos finos que sobem na frente do corpo. */
    private void streaks(int count, int c, float alpha) {
        for (int i = 0; i < count; i++) {
            float turn = time * (0.05f + 0.03f * noise(i + 700)) + noise(i + 720), life = Mth.frac(turn), q = noise(Mth.floor(turn) * 29 + i * 5);
            float x = (q - 0.5f) * 1.3f * wide, y = height * (-0.02f + life * 1.05f), len = height * (0.08f + 0.12f * noise(i + 740)), w = 0.022f;
            int v = alpha(alpha * Mth.sin(Mth.PI * life));
            quad(x - w, y, c, v, x + w, y, c, v, x + w, y + len, c, v, x - w, y + len, c, v);
        }
    }

    /** Clarão no chão em quadrados, com um anel que se abre. */
    private void ground(Vec3 feet, int color, float alpha, int tier) {
        float pulse = Mth.frac(Mth.floor(time / 2) * 2 * 0.032f), r = wide * (0.85f + tier * 0.12f), ring = r * (0.4f + pulse * 1.1f), g = 2f / 16;
        int n = Mth.ceil(r * 1.6f / g);
        for (int i = -n; i < n; i++) for (int k = -n; k < n; k++) {
            float d = Mth.sqrt((i + 0.5f) * (i + 0.5f) + (k + 0.5f) * (k + 0.5f)) * g;
            float a = Math.max(d < r ? Mth.ceil((1 - d / r) * 4) / 4f * 0.42f : 0, Math.abs(d - ring) < g * 0.6f ? 0.5f * (1 - pulse) : 0);
            if (a <= 0) continue;
            int v = alpha(alpha * a);
            put(feet.add(i * g, 0, k * g), color, v); put(feet.add(i * g, 0, (k + 1) * g), color, v);
            put(feet.add((i + 1) * g, 0, (k + 1) * g), color, v); put(feet.add((i + 1) * g, 0, k * g), color, v);
        }
    }
    /** Quadradinhos que sobem por fora do corpo. */
    private void sparks(int count, int core, int glow, float alpha) {
        for (int i = 0; i < count; i++) {
            float turn = time * (0.018f + 0.014f * noise(i + 90)) + noise(i + 50), life = Mth.frac(turn), q = noise(Mth.floor(turn) * 19 + i * 3);
            float x = (q < 0.5f ? -1 : 1) * wide * (0.42f + 0.5f * noise(i + Mth.floor(turn) * 7)) + 0.05f * Mth.sin(time * 0.2f + i), y = height * (0.05f + life * 1.3f);
            float v = Mth.sin(Mth.PI * life) * alpha, w = 0.016f + 0.018f * noise(i + 130);
            square(x, y, w * 2.2f, glow, v * 0.4f); square(x, y, w, core, v);
        }
    }
    private void square(float x, float y, float w, int c, float a) { int v = alpha(a); quad(x - w, y - w, c, v, x + w, y - w, c, v, x + w, y + w, c, v, x - w, y + w, c, v); }

    /** Raios que mudam de lugar a cada dois ticks e às vezes se abrem em dois. */
    private void bolts(int count, float alpha) {
        java.util.Random r = new java.util.Random(Mth.floor(time / 2) * 7919L);
        for (int k = 0; k < count; k++) {
            if (r.nextInt(3) == 0) continue; // pisca
            bolt(r, (r.nextFloat() - 0.5f) * 1.5f * wide, height * (0.1f + r.nextFloat() * 0.8f), r.nextFloat() * Mth.TWO_PI, 7, 0.03f, alpha, true);
        }
    }
    private void bolt(java.util.Random r, float x, float y, float turn, int parts, float thick, float alpha, boolean fork) {
        for (int i = 0; i < parts; i++) {
            float bend = turn + (r.nextFloat() - 0.5f) * 2, step = 0.09f + r.nextFloat() * 0.1f, nx = x + Mth.cos(bend) * step, ny = y + Mth.sin(bend) * step, w = thick * (1 - i / (parts + 1f));
            strip(x, y, nx, ny, w, alpha);
            if (fork && i == 3 && r.nextBoolean()) bolt(r, nx, ny, turn + (r.nextBoolean() ? 1 : -1), 4, thick * 0.7f, alpha, false);
            x = nx; y = ny;
        }
    }
    /** Trecho do raio em escada: quadrados encaixados numa grade fina, miolo branco e borda azul. */
    private void strip(float x0, float y0, float x1, float y1, float w, float a) {
        float g = 0.045f;
        int n = Math.max(1, Mth.ceil(Math.max(Math.abs(x1 - x0), Math.abs(y1 - y0)) / g));
        for (int i = 0; i < n; i++) {
            float x = Mth.floor(Mth.lerp(i / (float) n, x0, x1) / g) * g, y = Mth.floor(Mth.lerp(i / (float) n, y0, y1) / g) * g;
            square(x, y, g * (w > 0.02f ? 1.3f : 0.9f), 0x5FB4FF, a * 0.4f); square(x, y, g * 0.55f, 0xFFFFFF, a * 1.3f);
        }
    }

    private static int alpha(float a) { return Math.round(Mth.clamp(a, 0, 1) * 255); }
    private static float noise(int i) { return Mth.frac(Mth.sin(i * 12.9898f) * 4375.85f); }
    private void quad(float ax, float ay, int ac, int aa, float bx, float by, int bc, int ba, float cx, float cy, int cc, int ca, float dx, float dy, int dc, int da) {
        flat(ax, ay, ac, aa); flat(bx, by, bc, ba); flat(cx, cy, cc, ca); flat(dx, dy, dc, da);
    }
    private void flat(float x, float y, int c, int a) { put(root.add(side.scale(x)).add(along.scale(y)), c, a); }
    private void put(Vec3 at, int rgb, int a) { out.vertex(m, (float) at.x, (float) at.y, (float) at.z).color(rgb >> 16 & 255, rgb >> 8 & 255, rgb & 255, a).endVertex(); }
}
