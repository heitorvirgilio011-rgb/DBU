package br.com.dbu.experimental.forge.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;

import static br.com.dbu.experimental.forge.client.ModelBrush.dark;
import static br.com.dbu.experimental.forge.client.ModelBrush.mix;

/** Dragão comprido em blocos: o corpo segue uma espiral que ondula; cabeça, bigodes, crina e quatro patas. Desenho próprio, feito por código. */
final class DragonModel {
    private static final int GREEN = 0x3F9E34, BELLY = 0xE8CFA0, STRIPE = 0xB3202A, MANE = 0x1F6A30, HORN = 0x4A3626, CLAW = 0x1D2230, EYE = 0xE02028;
    private static final int PARTS = 46;
    /** Pixels do modelo por bloco do mundo: menor que 16 deixa o dragão maior. */
    private static final float SIZE = 1.9f;
    private final ModelBrush b;
    private final PoseStack p;
    private final float time;
    DragonModel(ModelBrush b, float time) { this.b = b; this.p = b.pose; this.time = time; }

    /** Ponto do corpo em blocos, da cabeça (0) à ponta da cauda (1), com o chão em y 0. */
    private Vec3 path(float s) {
        float turn = s * Mth.TWO_PI * 1.45f + 0.5f, r = 4.6f + 1.2f * Mth.sin(s * 9) - s * 1.1f;
        float wave = 0.35f * Mth.sin(time * 0.06f - s * 11) * Math.min(1, s * 5);
        // O pescoço sobe e avança para o centro; a cauda desce até perto do chão.
        float neck = Math.max(0, 1 - s / 0.16f);
        return new Vec3(Mth.cos(turn) * r * (1 - neck * 0.35f), 7.6f - s * 6.2f + neck * neck * 3.2f + wave + 0.7f * Mth.sin(s * 13), Mth.sin(turn) * r * (1 - neck * 0.35f));
    }

    void draw() {
        for (int i = PARTS - 1; i >= 0; i--) {
            float s = i / (float) PARTS;
            Vec3 a = path(s), c = path((i + 1f) / PARTS);
            place(a.add(c).scale(0.5), a.subtract(c));
            float half = (float) a.distanceTo(c) * 16 / SIZE / 2 + 0.5f, w = width(s);
            segment(i, half, w);
            if (i == 7 || i == 24) for (int side = -1; side <= 1; side += 2) leg(side, w, i);
            p.popPose();
        }
        Vec3 a = path(0), look = a.subtract(path(0.03f));
        place(a, new Vec3(look.x, look.y * 0.25, look.z));
        p.scale(1.45f, 1.45f, 1.45f);
        head();
        p.popPose();
    }
    /** Grossura do corpo: pescoço médio, tronco cheio e cauda que afina. */
    private static float width(float s) { return s < 0.15f ? 4.6f + s * 12 : s < 0.6f ? 6.4f : 6.4f - (s - 0.6f) * 12.5f; }

    /** Põe o eixo local no corpo: z para a frente, y para baixo, como nos outros modelos. */
    private void place(Vec3 at, Vec3 forward) {
        p.pushPose();
        p.translate(at.x, at.y, at.z);
        Vec3 f = forward.normalize();
        p.mulPose(Axis.YP.rotation((float) Math.atan2(f.x, f.z)));
        p.mulPose(Axis.XP.rotation((float) -Math.asin(f.y)));
        p.mulPose(Axis.ZP.rotationDegrees(180));
        p.scale(SIZE, SIZE, SIZE);
    }
    private void segment(int i, float half, float w) {
        int c = i % 2 == 0 ? GREEN : dark(GREEN, 86);
        b.grain = Grain.FUR;
        // Um fio de diferença por gomo evita faces piscando onde dois se cruzam.
        float e = i % 2 * 0.05f;
        b.box(-w - e, -w, -half, 2 * (w + e), w * 1.5f, half * 2, c);
        b.box(-w * 0.72f, -w - 0.7f, -half, w * 1.44f, 0.8f, half * 2, mix(c, 0xB8E05A, 22));
        b.grain = Grain.PLAIN;
        b.box(-w * 0.94f, w * 0.5f - e, -half, w * 1.88f, 0.8f, half * 2, STRIPE);
        b.box(-w * 0.86f, w * 0.5f + 0.6f, -half, w * 1.72f, w * 0.42f + e, half * 2 - 0.5f, i % 2 == 0 ? BELLY : dark(BELLY, 92));
        b.box(-w * 0.86f, w * 0.5f + 0.62f, half - 0.6f, w * 1.72f, w * 0.42f, 0.5f, dark(BELLY, 70));
        b.grain = Grain.FUR;
        // Crista nas costas, alternando altura.
        float tall = (i % 2 == 0 ? 2.8f : 1.9f) * Math.min(1, w / 3.4f);
        b.box(-0.6f, -w - 0.6f - tall, -half * 0.7f, 1.2f, tall, half * 1.3f, MANE);
        if (i == PARTS - 1) for (int k = -1; k <= 1; k++) { b.at(0, -0.5f, -half); b.rotate(0, k * 24, 0); b.box(-0.8f, -1.4f, -6, 1.6f, 2.6f, 6.5f, k == 0 ? MANE : dark(MANE, 85)); b.end(); }
    }
    private void leg(int side, float w, int seed) {
        float swing = 9 * Mth.sin(time * 0.07f + seed + side);
        b.grain = Grain.FUR;
        b.at(side * (w - 0.4f), 0.5f, 0);
        b.rotate(24 + swing, 0, side * -52);
        b.box(-1.9f, -1, -2, 3.8f, 6.5f, 4, GREEN);
        b.at(0, 5.2f, 0); b.rotate(-62, 0, side * 26);
        b.box(-1.5f, 0, -1.5f, 3, 6, 3, dark(GREEN, 88));
        b.at(0, 5.8f, 0); b.rotate(30, 0, 0);
        b.box(-2.1f, -0.4f, -1.6f, 4.2f, 2, 3.4f, GREEN);
        b.grain = Grain.SHELL;
        for (int k = -1; k <= 1; k++) { b.at(k * 1.5f, 1.4f, 0.6f); b.rotate(26, 0, k * -16); b.box(-0.5f, 0, -0.5f, 1, 2.6f, 1, CLAW); b.end(); }
        b.end(); b.end(); b.end();
    }
    private void head() {
        float jaw = 13 + 5 * Mth.sin(time * 0.05f);
        b.grain = Grain.FUR;
        // Crânio, testa e focinho.
        b.box(-4.6f, -5, -4, 9.2f, 7, 8, GREEN); b.box(-3.7f, -6, -3, 7.4f, 1.2f, 6, mix(GREEN, 0xB8E05A, 20));
        b.box(-3.2f, -3, 3.8f, 6.4f, 4.2f, 8.4f, mix(GREEN, 0xB8E05A, 10)); b.box(-3.4f, -4, 9.8f, 6.8f, 2, 2.6f, GREEN);
        b.grain = Grain.PLAIN;
        for (int s = -1; s <= 1; s += 2) {
            b.box(s * 1.7f - 0.6f, -3.6f, 12.2f, 1.2f, 0.9f, 0.4f, 0x14240F); // narina
            b.box(s * 3 - 1.3f, -4.3f, 3.9f, 2.6f, 1.7f, 0.5f, EYE); b.box(s * 3 - 0.4f, -4.2f, 4.2f, 0.8f, 1.5f, 0.4f, 0x200608);
            b.at(s * 3, -5, 4); b.rotate(0, 0, s * 20); b.box(-2.1f, -0.7f, -0.6f, 4.2f, 1.3f, 1.6f, MANE); b.end();
            // Presas de cima.
            b.box(s * 2.5f - 0.4f, 1.1f, 10.6f, 0.8f, 1.8f, 0.8f, 0xF4F0E4); b.box(s * 2.7f - 0.3f, 1.1f, 7.6f, 0.6f, 1.1f, 0.6f, 0xF4F0E4);
        }
        b.at(0, 1.4f, 2.5f); b.rotate(-jaw, 0, 0);
        b.box(-2.7f, 0.3f, 0, 5.4f, 1.7f, 9, BELLY); b.box(-2.2f, 0, 0.6f, 4.4f, 0.4f, 7.8f, STRIPE);
        b.box(-1.1f, -0.5f, 2, 2.2f, 0.6f, 6.4f, 0xD9455A);
        for (int s = -1; s <= 1; s += 2) b.box(s * 2.2f - 0.35f, -0.9f, 7.8f, 0.7f, 1.2f, 0.7f, 0xF4F0E4);
        b.grain = Grain.FUR;
        b.box(-1, 1.8f, 5.4f, 2, 2.6f, 2.2f, MANE);
        b.end();
        // Galhadas, crina e orelhas.
        for (int s = -1; s <= 1; s += 2) {
            b.grain = Grain.SHELL;
            b.at(s * 2.4f, -5.6f, -1.5f); b.rotate(34, 0, s * 16);
            b.box(-0.9f, -6, -0.9f, 1.8f, 6.4f, 1.8f, HORN); b.box(-0.7f, -10, -0.7f, 1.4f, 4.2f, 1.4f, mix(HORN, 0xFFFFFF, 12));
            b.at(0, -5.6f, 0); b.rotate(-46, 0, s * 26); b.box(-0.6f, -4, -0.6f, 1.2f, 4, 1.2f, mix(HORN, 0xFFFFFF, 8)); b.end();
            b.end();
            b.grain = Grain.FUR;
            for (int k = 0; k < 4; k++) { b.at(s * 4.4f, -4 + k * 1.9f, -1.6f); b.rotate(0, s * -(28 + k * 5), 0); b.box(-0.7f, -0.9f, -5.6f + k * 0.5f, 1.4f, 1.8f, 6, k % 2 == 0 ? MANE : dark(MANE, 82)); b.end(); }
            whisker(s);
        }
        for (int k = 0; k < 3; k++) { b.at(0, -5.4f + k * 0.4f, -3.4f - k * 2); b.rotate(-24, 0, 0); b.box(-2.6f + k * 0.5f, -2, -4, 5.2f - k, 2, 4.4f, k % 2 == 0 ? MANE : dark(MANE, 84)); b.end(); }
        b.grain = Grain.PLAIN;
    }
    /** Bigode comprido em gomos finos, que ondula. */
    private void whisker(int s) {
        b.at(s * 3.2f, -1.2f, 11);
        b.rotate(0, s * 64, 0);
        for (int k = 0; k < 5; k++) {
            b.box(-0.28f, -0.28f, 0, 0.56f, 0.56f, 5.2f, mix(GREEN, 0xB8E05A, 14));
            p.translate(0, 0, 5 / 16f);
            b.rotate(11 * Mth.sin(time * 0.08f - k * 0.9f) + (k < 3 ? 9 : -9), s * (k % 2 == 0 ? -20 : 12), 0);
        }
        b.end();
    }
}
