package br.com.dbu.experimental.forge.client;

import br.com.dbu.experimental.core.combat.BodyPose;
import br.com.dbu.experimental.core.custom.AuraConfig;
import br.com.dbu.experimental.forge.DbuExperimentalMod;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.blaze3d.vertex.VertexFormat;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RenderLevelStageEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.joml.Matrix4f;

import java.util.UUID;

/** Labareda em volta do corpo, só com geometria e cor, nas cores e na intensidade que o jogador escolheu. */
@Mod.EventBusSubscriber(modid = DbuExperimentalMod.MODID, value = Dist.CLIENT)
public final class AuraFlame {
    private static final int TEETH = 8;
    private AuraFlame() {}

    /** Não grava profundidade: uma labareda não recorta a outra nem o que vem depois. Mistura comum, porque somar luz some contra o céu claro. */
    static final class Glow extends RenderType {
        private Glow() { super("", DefaultVertexFormat.POSITION_COLOR, VertexFormat.Mode.QUADS, 0, false, false, () -> { }, () -> { }); }
        static final RenderType TYPE = create("dbu_aura", DefaultVertexFormat.POSITION_COLOR, VertexFormat.Mode.QUADS, 4096, false, false,
            CompositeState.builder().setShaderState(POSITION_COLOR_SHADER).setTransparencyState(TRANSLUCENT_TRANSPARENCY).setCullState(NO_CULL)
                .setWriteMaskState(COLOR_WRITE).createCompositeState(false));
    }

    @SubscribeEvent public static void render(RenderLevelStageEvent e) {
        if (e.getStage() != RenderLevelStageEvent.Stage.AFTER_PARTICLES || ClientState.auras().isEmpty()) return;
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null) return;
        MultiBufferSource.BufferSource buffers = mc.renderBuffers().bufferSource();
        VertexConsumer out = buffers.getBuffer(Glow.TYPE);
        Vec3 camera = e.getCamera().getPosition();
        for (var aura : ClientState.auras().entrySet()) {
            Player p = mc.level.getPlayerByUUID(aura.getKey());
            ClientState.Shown shown = p == null ? null : ClientState.shown(p);
            // Em primeira pessoa a labareda taparia a luta.
            if (shown == null || p.isInvisible() || p.distanceToSqr(camera) > 96 * 96 || p == mc.getCameraEntity() && mc.options.getCameraType().isFirstPerson()) continue;
            flame(out, e.getPoseStack().last().pose(), p, shown, aura.getKey(), aura.getValue(), camera, e.getPartialTick());
        }
        buffers.endBatch(Glow.TYPE);
    }

    private static void flame(VertexConsumer out, Matrix4f m, Player p, ClientState.Shown shown, UUID id, int left, Vec3 camera, float partial) {
        AuraConfig a = shown.look().aura();
        BodyMotion.State s = BodyMotion.state(id);
        boolean strong = s != null && (s.pose == BodyPose.CONCENTRANDO || s.pose == BodyPose.MAOS_NA_CINTURA || s.pose == BodyPose.DISPARO);
        // Apaga aos poucos no último meio segundo.
        float alpha = a.intensity() / 100f * Math.min(1, (left - partial) / 10f) * (strong ? 1 : 0.7f);
        // Nos últimos 16 blocos antes do corte ela esmaece, em vez de sumir de uma vez.
        alpha *= Mth.clamp((96 - (float) Math.sqrt(p.distanceToSqr(camera))) / 16, 0, 1);
        if (alpha <= 0) return;
        float height = p.getBbHeight() * shown.look().appearance().height() / 100f, wide = shown.look().appearance().build() / 100f * (strong ? 1.15f : 1);
        float lie = s == null ? 0 : Mth.clamp(s.lean(partial) / 1.25f, 0, 1), yaw = Mth.lerp(partial, p.yBodyRotO, p.yBodyRot) * Mth.DEG_TO_RAD;
        // Parado a chama sobe; voando rápido ela corre para trás, do rosto para os pés.
        Vec3 along = new Vec3(Mth.sin(yaw) * lie, 1 - lie * 0.85, -Mth.cos(yaw) * lie).normalize();
        Vec3 middle = p.getPosition(partial).add(0, height / 2, 0).subtract(camera), side = along.cross(middle);
        if (side.lengthSqr() < 1e-4) return;
        side = side.normalize();
        Vec3 root = middle.subtract(along.scale(height * 0.56));
        float t = p.tickCount + partial;
        layer(out, m, root, along, side, height * 1.42f, 0.86f * wide, t, a.primary().value(), alpha * 0.75f);
        layer(out, m, root, along, side, height * 1.22f, 0.62f * wide, t * 1.35f + 40, a.secondary().value(), alpha * 0.6f);
    }

    /** Dois lados de uma gota, transparente no meio para não tapar o corpo, com línguas de fogo na borda. */
    private static void layer(VertexConsumer out, Matrix4f m, Vec3 root, Vec3 along, Vec3 side, float height, float wide, float t, int color, float alpha) {
        int solid = Math.round(Mth.clamp(alpha, 0, 1) * 255);
        for (int s = -1; s <= 1; s += 2) for (int j = 0; j < TEETH; j++) {
            float f0 = j / (float) TEETH, f1 = (j + 1f) / TEETH, w0 = width(f0) * wide, w1 = width(f1) * wide;
            float beat = 0.5f + 0.5f * Mth.sin(t * 0.55f + j * 2.1f + s * 0.9f);
            Vec3 a = at(root, along, side, s * w0, f0 * height), b = at(root, along, side, s * w1, f1 * height);
            Vec3 ia = at(root, along, side, s * w0 * 0.45f, f0 * height), ib = at(root, along, side, s * w1 * 0.45f, f1 * height);
            Vec3 tip = at(root, along, side, s * (w1 + 0.05f + 0.16f * beat * (1 - f1 * 0.7f)), f1 * height + 0.14f + 0.34f * beat);
            int low = Math.round(solid * soft(f0)), high = Math.round(solid * soft(f1));
            vertex(out, m, ia, color, 0); vertex(out, m, a, color, low); vertex(out, m, b, color, high); vertex(out, m, ib, color, 0);
            vertex(out, m, a, color, low); vertex(out, m, tip, color, 0); vertex(out, m, tip, color, 0); vertex(out, m, b, color, high);
        }
    }
    /** Nasce fraca nos pés e afina de cor na ponta, sem borda cortada. */
    private static float soft(float f) { return Math.min(1, 0.15f + f * 3.5f) * Math.min(1, 0.4f + (1 - f) * 2.4f); }
    /** Largura da gota: abre depressa nos pés, é mais larga na cintura e fecha em ponta. */
    private static float width(float f) { return 0.35f * (1 - f) + 0.78f * Mth.sin(Mth.PI * (float) Math.pow(f, 0.75)); }
    private static Vec3 at(Vec3 root, Vec3 along, Vec3 side, float x, float y) { return root.add(side.scale(x)).add(along.scale(y)); }
    private static void vertex(VertexConsumer v, Matrix4f m, Vec3 at, int rgb, int alpha) {
        v.vertex(m, (float) at.x, (float) at.y, (float) at.z).color(rgb >> 16 & 255, rgb >> 8 & 255, rgb & 255, alpha).endVertex();
    }
}