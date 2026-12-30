package br.com.dbu.experimental.forge.client;

import br.com.dbu.experimental.core.combat.BodyPose;
import br.com.dbu.experimental.core.custom.AuraConfig;
import br.com.dbu.experimental.forge.DbuExperimentalMod;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.PoseStack;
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

/** Aura em volta do corpo (desenho em FormAura), nas cores e na intensidade que o jogador escolheu. */
@Mod.EventBusSubscriber(modid = DbuExperimentalMod.MODID, value = Dist.CLIENT)
public final class AuraFlame {
    private AuraFlame() {}

    /** Não grava profundidade: uma labareda não recorta a outra nem o que vem depois. Mistura comum, porque somar luz some contra o céu claro. */
    static final class Glow extends RenderType {
        private Glow() { super("", DefaultVertexFormat.POSITION_COLOR, VertexFormat.Mode.QUADS, 0, false, false, () -> { }, () -> { }); }
        static final RenderType TYPE = create("dbu_aura", DefaultVertexFormat.POSITION_COLOR, VertexFormat.Mode.QUADS, 4096, false, false,
            CompositeState.builder().setShaderState(POSITION_COLOR_SHADER).setTransparencyState(TRANSLUCENT_TRANSPARENCY).setCullState(NO_CULL)
                .setWriteMaskState(COLOR_WRITE).createCompositeState(false));
    }

    /** Depois das nuvens: antes delas, o céu recortava pedaços da chama. */
    @SubscribeEvent public static void render(RenderLevelStageEvent e) {
        if (e.getStage() != RenderLevelStageEvent.Stage.AFTER_WEATHER || ClientState.auras().isEmpty()) return;
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null) return;
        MultiBufferSource.BufferSource buffers = mc.renderBuffers().bufferSource();
        // Nesta etapa o Minecraft já deixou o giro da câmera na matriz global; somado ao da PoseStack, a aura saía de perto do corpo ao olhar de lado.
        PoseStack global = RenderSystem.getModelViewStack();
        global.pushPose();
        global.setIdentity();
        RenderSystem.applyModelViewMatrix();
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
        global.popPose();
        RenderSystem.applyModelViewMatrix();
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
        float height = p.getBbHeight() * shown.tall(), wide = shown.wide() * (strong ? 1.15f : 1);
        float lie = s == null ? 0 : Mth.clamp(s.lean(partial) / 1.25f, 0, 1), yaw = Mth.lerp(partial, p.yBodyRotO, p.yBodyRot) * Mth.DEG_TO_RAD;
        // Parado a chama sobe; voando rápido ela corre para trás, do rosto para os pés.
        Vec3 along = new Vec3(Mth.sin(yaw) * lie, 1 - lie * 0.85, -Mth.cos(yaw) * lie).normalize();
        Vec3 middle = p.getPosition(partial).add(0, height / 2, 0).subtract(camera), side = along.cross(middle);
        if (side.lengthSqr() < 1e-4) return;
        side = side.normalize();
        Vec3 root = middle.subtract(along.scale(height * 0.56));
        float t = p.tickCount + partial;
        Vec3 feet = p.getPosition(partial).add(0, 0.03, 0).subtract(camera);
        new FormAura(out, m, root, along, side, height, wide, t).draw(shown.form() == null ? null : shown.form().shape(), a, alpha, p.onGround() && lie < 0.1f, feet, middle.normalize().scale(-0.55 * wide));
    }
}
