package br.com.dbu.experimental.forge.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.animal.IronGolem;
import net.minecraft.world.entity.monster.Ravager;

import java.util.Set;

import static br.com.dbu.experimental.forge.client.ModelBrush.dark;
import static br.com.dbu.experimental.forge.client.ModelBrush.light;

/** Chefes da saga que são coisa: barco, raiz e sino. O chão é y=0, para cima é negativo e a frente é z negativo, em pixels. */
final class BossShapes {
    private static final Set<String> KNOWN = Set.of("casco_bravo/0", "raiz_surda/0", "badalo_partido/0");
    private static final int GLOW = 0x7FF3E4, FULL_LIGHT = 0xF000F0;
    private BossShapes() {}
    static boolean has(String role) { return KNOWN.contains(role); }

    static void draw(String role, LivingEntity mob, float partial, PoseStack p, MultiBufferSource buffers, int light) {
        float time = mob.tickCount + partial, yaw = Mth.rotLerp(partial, mob.yBodyRotO, mob.yBodyRot);
        float steps = mob.walkAnimation.position(partial), stride = Math.min(1, mob.walkAnimation.speed(partial));
        // Vai de 0 a 1 e volta a 0 quando o monstro ataca.
        float hit = mob instanceof IronGolem g ? g.getAttackAnimationTick() / 10f : mob instanceof Ravager r ? r.getAttackTick() / 10f : 0;
        int overlay = LivingEntityRenderer.getOverlayCoords(mob, 0);
        p.pushPose();
        p.mulPose(Axis.YP.rotationDegrees(180 - yaw));
        if (mob.deathTime > 0) p.mulPose(Axis.ZP.rotationDegrees(Math.min(1, Mth.sqrt((mob.deathTime + partial - 1) / 20f * 1.6f)) * 90));
        p.scale(-1, -1, 1);
        var out = buffers.getBuffer(TraitLayer.type());
        ModelBrush b = new ModelBrush(p, out, light, overlay, time), lit = new ModelBrush(p, out, FULL_LIGHT, overlay, time);
        switch (role) {
            case "casco_bravo/0" -> ship(b, lit, steps, stride, hit);
            case "raiz_surda/0" -> root(b, lit, steps, stride, hit);
            default -> bell(b, lit, stride, hit);
        }
        p.popPose();
        name(mob, p, buffers, light);
    }

    /** Barco sem piloto: a proa é a boca, as lanternas são os olhos e os remos são as pernas. */
    private static void ship(ModelBrush b, ModelBrush lit, float steps, float stride, float hit) {
        int wood = 0x7A5233, edge = 0x4E3322, cloth = 0xCFC2A0;
        float bob = Mth.sin(steps * 0.6f) * 3 * stride;
        for (int s = -1; s <= 1; s += 2) for (int i = 0; i < 3; i++) {
            b.at(s * 13, -20, -10 + i * 10);
            b.rotate(Mth.sin(steps * 0.7f + i * 2.1f + s) * 32 * stride, 0, s * -18);
            b.taper(1.1f, 1.1f, 1.1f, 1.1f, 0, 15, edge); b.taper(1, 2.4f, 1, 3.2f, 15, 21, wood);
            b.end();
        }
        b.at(0, -12, 0);
        b.rotate(bob - hit * 14, 0, 0);
        b.taper(14, 19, 13, 18, -14, -8, wood); b.taper(13, 18, 10, 15, -8, -2, dark(wood, 88)); b.taper(10, 15, 5, 11, -2, 4, dark(wood, 76));
        b.taper(14.6f, 19.6f, 14.6f, 19.6f, -16, -14, edge); b.taper(1.2f, 19, 1, 12, -2, 6, edge);
        // Tábuas soltas no costado.
        for (int s = -1; s <= 1; s += 2) for (int i = 0; i < 4; i++) b.box(s < 0 ? -14.6f : 13.6f, -13 + i % 2 * 4, -15 + i * 8, 1, 2, 6, i % 2 == 0 ? light(wood) : dark(wood, 66));
        // Proa: a parte de cima fica parada e o queixo abre no ataque.
        b.at(0, -13, -18); b.rotate(-72, 0, 0); b.taper(9, 5, 1.2f, 1.4f, -2, 17, wood); b.end();
        b.at(0, -5, -15); b.rotate(-88 + hit * 40 + 6 * Mth.sin(b.time * 0.1f), 0, 0); b.taper(8, 3, 2, 1.2f, -2, 13, dark(wood, 80));
        for (int i = -2; i <= 2; i++) b.spike(i * 2.6f, 3 + Math.abs(i), 2.4f, 0, 90, 0.9f, 0.9f, 4, 0, 0xE8E0CC);
        b.end();
        for (int s = -1; s <= 1; s += 2) { b.box(s * 9 - 2.5f, -21, -20, 5, 6, 4, edge); lit.box(s * 9 - 1.5f, -20, -20.6f, 3, 4, 1, 0xFFB84A); }
        // Mastro quebrado e vela rasgada.
        b.taper(1.6f, 1.6f, 1.2f, 1.2f, -16, -44, edge); b.box(-11, -42, -1, 22, 1.8f, 2, edge);
        for (int i = 0; i < 5; i++) { b.at(-8.6f + i * 4.3f, -40, 0); b.rotate(8 + b.sway(i, 12), 0, 0); b.taper(2.2f, 0.3f, i % 2 == 0 ? 1.8f : 0.6f, 0.3f, 0, 12 + i * 7 % 9, i % 2 == 0 ? cloth : dark(cloth, 86)); b.end(); }
        b.end();
    }

    /** Raiz que bebe Ki: tronco torcido, braços de cipó e nós que brilham. */
    private static void root(ModelBrush b, ModelBrush lit, float steps, float stride, float hit) {
        int bark = 0x4A3426, deep = 0x2E2019;
        for (int i = 0; i < 7; i++) {
            b.at(0, -5, 0); b.rotate(0, i * 51 + 12, 0);
            b.at(0, 0, 5); b.chain(5, 4.2f, 3.2f, 0.5f, 62 + 10 * stride * Mth.sin(steps * 0.7f + i * 1.7f), false, 0, i % 2 == 0 ? bark : dark(bark, 84), deep, 14, 12, -16, -20);
            b.end(); b.end();
        }
        b.at(0, -4, 0);
        for (int i = 0; i < 6; i++) {
            float w = 9.5f - i * 0.9f, y = -i * 6;
            b.at(b.sway(i, 0.6f), 0, 0); b.rotate(0, i * 17 + b.sway(i, 3), 0); b.taper(w - 1, w - 1.6f, w, w - 0.6f, y - 6.4f, y, i % 2 == 0 ? bark : dark(bark, 86)); b.end();
        }
        b.end();
        // Rosto oco na frente do tronco e nós acesos, que pulsam.
        float pulse = 0.7f + 0.3f * Mth.sin(b.time * 0.18f);
        for (int s = -1; s <= 1; s += 2) { b.box(s * 3.4f - 1.9f, -33, -8.8f, 3.8f, 4.6f, 3, deep); lit.box(s * 3.4f - pulse, -31.6f, -9.2f, 2 * pulse, 2 * pulse, 1, GLOW); }
        b.box(-3.6f, -25, -9.2f, 7.2f, 3 + hit * 3, 3, deep);
        for (int i = 0; i < 6; i++) { lit.at(0, -9 - i * 4.6f, 0); lit.rotate(0, i * 97 + 40, 0); lit.box(-pulse, -pulse, 7.6f, 2 * pulse, 2 * pulse, 2.2f, i % 2 == 0 ? GLOW : 0x3FB9AE); lit.end(); }
        for (int s = -1; s <= 1; s += 2) {
            b.at(s * 6, -33, 0); b.rotate(-20 - hit * 95 + s * 24 * stride * Mth.sin(steps * 0.7f), 0, 0);
            b.chain(8, 4, 3, 0.6f, s * -52, true, 0, bark, 0x3FB9AE, s * 14, s * 14, s * 10, s * 6, s * -8, s * -14);
            b.end();
        }
        for (int i = 0; i < 7; i++) b.spike((i - 3) * 1.9f, -38, (i % 2) * 2 - 1, (i - 3) * 17, (i % 3) * 14 - 10, 1.5f, 1.5f, 10 + i * 5 % 7, b.sway(i, 8), i % 2 == 0 ? bark : dark(bark, 78));
    }

    /** Sino rachado que flutua: o badalo pendurado é o que bate. */
    private static void bell(ModelBrush b, ModelBrush lit, float stride, float hit) {
        int bronze = 0xA9762F, old = 0x5E7F63;
        b.at(0, -10 + 1.6f * Mth.sin(b.time * 0.09f), 0);
        b.at(0, -30, 0);
        b.rotate(12 * stride + hit * -34 + 3 * Mth.sin(b.time * 0.07f), 0, 9 * Mth.sin(b.time * 0.11f));
        // Alça e corpo em anéis: cada um começa onde o outro acaba.
        for (int s = -1; s <= 1; s += 2) b.box(s * 3 - 0.9f, -5, -1, 1.8f, 5, 2, dark(bronze, 70));
        b.box(-3.9f, -6.6f, -1, 7.8f, 1.8f, 2, dark(bronze, 70));
        b.taper(4, 4, 7.4f, 7.4f, 0, 3, light(bronze)); b.taper(7.4f, 7.4f, 8.6f, 8.6f, 3, 10, bronze); b.taper(9, 9, 9, 9, 10, 11.6f, old);
        b.taper(8.6f, 8.6f, 10.2f, 10.2f, 11.6f, 18, dark(bronze, 92)); b.taper(10.2f, 10.2f, 13.2f, 13.2f, 18, 23, bronze); b.taper(13.8f, 13.8f, 13.8f, 13.8f, 23, 25, old);
        // A rachadura brilha por dentro, em zigue-zague.
        for (int i = 0; i < 6; i++) { float z = -(i < 2 ? 8.9f : i < 4 ? 10.1f : 13) - 0.4f, x = i % 2 == 0 ? -1.4f : 0.6f; lit.box(x, 5 + i * 3.2f, z, 1.6f, 3.4f, 1, 0xFFD27A); b.box(x + 1.6f, 5 + i * 3.2f, z, 0.6f, 3.4f, 1, 0x3A2612); }
        for (int s = -1; s <= 1; s += 2) { b.box(s * 4.6f - 1.7f, 5, -9.4f, 3.4f, 3, 1.4f, 0x3A2612); lit.box(s * 4.6f - 0.9f, 5.8f, -9.8f, 1.8f, 1.4f, 1, 0xFFD27A); }
        b.at(0, 20, 0); b.rotate(26 * Mth.sin(b.time * 0.13f) - hit * 50, 0, 14 * Mth.cos(b.time * 0.1f));
        b.taper(1, 1, 1, 1, 0, 10, dark(bronze, 60)); b.taper(2, 2, 3.6f, 3.6f, 10, 13, dark(bronze, 80)); b.taper(3.6f, 3.6f, 2, 2, 13, 16, dark(bronze, 66));
        b.end(); b.end(); b.end();
    }

    /** O nome que o Minecraft escreveria se o desenho original não tivesse sido trocado. */
    private static void name(LivingEntity mob, PoseStack p, MultiBufferSource buffers, int light) {
        Minecraft mc = Minecraft.getInstance();
        if (!Minecraft.renderNames() || mc.getEntityRenderDispatcher().distanceToSqr(mob) > 4096) return;
        Component text = mob.getDisplayName();
        p.pushPose();
        p.translate(0, mob.getNameTagOffsetY() + (mob instanceof Ravager ? 0.9f : 0.35f), 0);
        p.mulPose(mc.getEntityRenderDispatcher().cameraOrientation());
        p.scale(-0.025f, -0.025f, 0.025f);
        float x = -mc.font.width(text) / 2f;
        int back = (int) (mc.options.getBackgroundOpacity(0.25f) * 255) << 24;
        mc.font.drawInBatch(text, x, 0, 0x20FFFFFF, false, p.last().pose(), buffers, Font.DisplayMode.SEE_THROUGH, back, light);
        mc.font.drawInBatch(text, x, 0, -1, false, p.last().pose(), buffers, Font.DisplayMode.NORMAL, 0, light);
        p.popPose();
    }
}