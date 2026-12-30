package br.com.dbu.experimental.forge.client;

import br.com.dbu.experimental.core.combat.BodyPose;
import br.com.dbu.experimental.forge.DbuExperimentalMod;
import br.com.dbu.experimental.forge.net.DbuNet;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.commands.Commands;
import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RegisterClientCommandsEvent;
import net.minecraftforge.client.event.RenderLevelStageEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.joml.Matrix4f;

/**
 * Vitrine de modelos que ainda não fazem parte do jogo: só quem digita vê, e nada disso causa dano nem fica salvo.
 * /dbumodelo dragao, /dbumodelo bola e /dbumodelo limpar.
 */
@Mod.EventBusSubscriber(modid = DbuExperimentalMod.MODID, value = Dist.CLIENT)
public final class Showcase {
    private static Vec3 dragon;
    private static boolean ball;
    private static net.minecraft.client.multiplayer.ClientLevel level;
    private Showcase() {}

    @SubscribeEvent public static void commands(RegisterClientCommandsEvent e) {
        e.getDispatcher().register(Commands.literal("dbumodelo")
            .then(Commands.literal("dragao").executes(c -> { dragon(); return 1; }))
            .then(Commands.literal("bola").executes(c -> { ball(); return 1; }))
            .then(Commands.literal("limpar").executes(c -> { clear(); return 1; })));
    }
    /** Dragão dez blocos à frente de quem pediu. */
    public static void dragon() {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null) return;
        Vec3 look = Vec3.directionFromRotation(0, mc.player.getYRot());
        level = mc.level; dragon = mc.player.position().add(look.scale(12));
    }
    /** Bola gigante de ki sobre a cabeça, com os braços erguidos. */
    public static void ball() { Minecraft mc = Minecraft.getInstance(); if (mc.player == null) return; level = mc.level; ball = true; pose(BodyPose.BRACOS_ERGUIDOS); }
    public static void clear() { if (ball) pose(BodyPose.NORMAL); ball = false; dragon = null; }
    private static void pose(BodyPose pose) { var p = Minecraft.getInstance().player; if (p != null) BodyMotion.onPose(new DbuNet.Pose(p.getUUID(), pose, p.getAbilities().flying)); }

    @SubscribeEvent public static void render(RenderLevelStageEvent e) {
        if (e.getStage() != RenderLevelStageEvent.Stage.AFTER_ENTITIES || dragon == null && !ball) return;
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null || mc.level != level || mc.player == null) { dragon = null; ball = false; return; }
        Vec3 camera = e.getCamera().getPosition();
        MultiBufferSource.BufferSource buffers = mc.renderBuffers().bufferSource();
        PoseStack p = e.getPoseStack();
        float time = mc.level.getGameTime() % 24000 + e.getPartialTick();
        if (dragon != null) {
            p.pushPose();
            p.translate(dragon.x - camera.x, dragon.y - camera.y, dragon.z - camera.z);
            int light = LevelRenderer.getLightColor(mc.level, BlockPos.containing(dragon).above(4));
            new DragonModel(new ModelBrush(p, buffers.getBuffer(TraitLayer.type()), light, OverlayTexture.NO_OVERLAY, time), time).draw();
            buffers.endBatch(TraitLayer.type());
            p.popPose();
        }
        if (ball) {
            BodyMotion.hold(mc.player.getUUID(), BodyPose.BRACOS_ERGUIDOS);
            RenderType type = RenderType.debugQuads();
            float r = 2.6f + 0.06f * Mth.sin(time * 0.25f);
            Vec3 c = mc.player.getPosition(e.getPartialTick()).add(0, mc.player.getBbHeight() + 0.3 + r, 0).subtract(camera);
            sphere(buffers.getBuffer(type), p.last().pose(), c, r, 0xFFD24A, 0xE08A00, 0xA85A00);
            buffers.endBatch(type);
        }
    }

    /** Esfera em cubos: claro no meio de quem olha e escuro na borda, em faixas. */
    private static void sphere(VertexConsumer v, Matrix4f m, Vec3 c, float r, int core, int main, int edge) {
        int n = 9;
        float g = r / n;
        Vec3 eye = c.scale(-1).normalize();
        for (int axis = 0; axis < 3; axis++) for (int i = -n; i < n; i++) for (int k = -n; k < n; k++) {
            float a = i + 0.5f, b = k + 0.5f, left = n * n - a * a - b * b;
            if (left <= 0) continue;
            int deep = Math.max(1, Math.round(Mth.sqrt(left)));
            for (int s = -1; s <= 1; s += 2) {
                Vec3 at = turn(axis, a, b, s * deep);
                float face = (float) at.normalize().dot(eye);
                if (face < -0.35f) continue;
                int col = face > 0.93f ? core : face > 0.8f ? ModelBrush.mix(core, main, 55) : face > 0.5f ? main : face > 0.25f ? ModelBrush.mix(main, edge, 50) : edge;
                corner(v, m, c, turn(axis, i, k, s * deep), g, col); corner(v, m, c, turn(axis, i + 1, k, s * deep), g, col);
                corner(v, m, c, turn(axis, i + 1, k + 1, s * deep), g, col); corner(v, m, c, turn(axis, i, k + 1, s * deep), g, col);
            }
        }
    }
    private static Vec3 turn(int axis, float a, float b, float deep) { return axis == 0 ? new Vec3(deep, a, b) : axis == 1 ? new Vec3(a, deep, b) : new Vec3(a, b, deep); }
    private static void corner(VertexConsumer v, Matrix4f m, Vec3 c, Vec3 at, float g, int rgb) {
        v.vertex(m, (float) (c.x + at.x * g), (float) (c.y + at.y * g), (float) (c.z + at.z * g)).color(rgb >> 16 & 255, rgb >> 8 & 255, rgb & 255, 255).endVertex();
    }
}
