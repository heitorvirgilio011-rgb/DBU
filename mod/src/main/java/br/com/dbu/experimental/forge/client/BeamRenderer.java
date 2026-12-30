package br.com.dbu.experimental.forge.client;

import br.com.dbu.experimental.core.combat.ExperimentalNumbers;
import br.com.dbu.experimental.forge.DbuExperimentalMod;
import br.com.dbu.experimental.forge.net.DbuNet;
import com.mojang.blaze3d.vertex.VertexConsumer;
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

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/** Desenha o feixe contínuo só com geometria e cor, sem textura. Quem acerta e quanto dura é decisão do servidor. */
@Mod.EventBusSubscriber(modid = DbuExperimentalMod.MODID, value = Dist.CLIENT)
public final class BeamRenderer {
    private record Shown(float length, long since, long until, boolean violet) {}
    /** O que um feixe precisa neste quadro, já em coordenadas da câmera. */
    private record Line(Vec3 hands, Vec3 open, Vec3 neck, Vec3 mid, Vec3 end, Vec3 dir, Vec3 side, Vec3 up,
                        boolean own, boolean wall, float thick, float fade, float near, int halo) {}
    private static final Map<UUID, Shown> BEAMS = new HashMap<>();
    private static final int SIDES = 4, POINTS = 10;
    private static final int CORE = 0xF4FCFF, HALO = 0x3FA8FF;
    private BeamRenderer() {}

    /** Cada pulso do servidor renova o feixe; sem pulso novo ele some sozinho. */
    public static void show(DbuNet.Beam m) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null || !(m.length() > 0) || m.length() > 128) { BEAMS.remove(m.player()); return; }
        long now = mc.level.getGameTime();
        Shown old = BEAMS.get(m.player());
        // O começo só vale para o mesmo disparo: é dele que o feixe engrossa.
        long since = old != null && now <= old.until && old.since <= now ? old.since : now;
        BEAMS.put(m.player(), new Shown(m.length(), since, now + ExperimentalNumbers.KAMEHAMEHA_PULSE_TICKS + 2, m.violet()));
    }

    public static boolean active(UUID player) {
        Shown s = BEAMS.get(player);
        return s != null && Minecraft.getInstance().level != null && Minecraft.getInstance().level.getGameTime() <= s.until;
    }

    @SubscribeEvent public static void render(RenderLevelStageEvent e) {
        if (e.getStage() != RenderLevelStageEvent.Stage.AFTER_PARTICLES || BEAMS.isEmpty()) return;
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null) { BEAMS.clear(); return; }
        long now = mc.level.getGameTime();
        BEAMS.values().removeIf(b -> now > b.until || b.until - now > 100);
        Vec3 camera = e.getCamera().getPosition();
        float pulse = 1 + 0.07f * (float) Math.sin((now + e.getPartialTick()) * 1.7);
        List<Line> lines = new ArrayList<>();
        for (var b : BEAMS.entrySet()) {
            Player p = mc.level.getPlayerByUUID(b.getKey());
            if (p != null) {
                Line l = line(mc, p, b.getValue(), camera, e.getPartialTick(), now);
                if (l != null) lines.add(l);
            }
        }
        if (lines.isEmpty()) return;
        MultiBufferSource.BufferSource buffers = mc.renderBuffers().bufferSource();
        Matrix4f m = e.getPoseStack().last().pose();
        // Todos os miolos primeiro e com profundidade; os halos vêm depois sem gravá-la, para um não recortar o outro nem a aura.
        RenderType solid = RenderType.debugQuads();
        VertexConsumer v = buffers.getBuffer(solid);
        for (Line l : lines) body(v, m, l, 0.06f, 0.26f * pulse, CORE, Math.round(235 * l.fade));
        buffers.endBatch(solid);
        v = buffers.getBuffer(AuraFlame.Glow.TYPE);
        for (Line l : lines) {
            body(v, m, l, 0.12f, 0.55f * pulse, l.halo, Math.round(105 * l.fade));
            if (!l.own) body(v, m, l, 0.16f, 0.8f * pulse, l.halo, Math.round(38 * l.fade));
            body(v, m, l, 0.05f, 0.2f * pulse, CORE, Math.round(120 * l.fade));
            energy(v, m, l, now % 24000 + e.getPartialTick());
            if (l.wall) impact(v, m, l, pulse);
        }
        buffers.endBatch(AuraFlame.Glow.TYPE);
    }

    private static Line line(Minecraft mc, Player p, Shown b, Vec3 camera, float partial, long now) {
        // De dentro o feixe nasce fino para não tapar a mira; de fora ele sai cheio das palmas.
        boolean own = p == mc.getCameraEntity() && mc.options.getCameraType().isFirstPerson();
        Vec3 look = p.getViewVector(partial), eye = p.getEyePosition(partial);
        Vec3 side = Math.abs(look.y) > 0.99 ? new Vec3(1, 0, 0) : look.cross(new Vec3(0, 1, 0)).normalize(), up = side.cross(look).normalize();
        Vec3 end = eye.add(look.scale(b.length)).subtract(camera), hands = eye.add(look.scale(own ? 0.9 : 0.62)).add(up.scale(own ? -0.45 : -0.3)).subtract(camera);
        // Corte pela parte do feixe mais perto da câmera, não por quem dispara.
        Vec3 span = end.subtract(hands);
        double nearest = Mth.clamp(-hands.dot(span) / Math.max(1e-4, span.lengthSqr()), 0, 1);
        if (hands.add(span.scale(nearest)).lengthSqr() > 128 * 128) return null;
        double total = span.length();
        Vec3 dir = total < 1e-4 ? look : span.scale(1 / total);
        Vec3 neck = end.subtract(dir.scale(Math.min(0.9, total * 0.35))), mid = end.subtract(dir.scale(Math.min(0.35, total * 0.15)));
        double reach = neck.distanceTo(hands);
        Vec3 open = hands.lerp(neck, Math.min(1, 2.5 / Math.max(2.5, reach)));
        float age = now - b.since + partial, fade = Mth.clamp((b.until + 1 - now - partial) / 2, 0, 1);
        float thick = Mth.clamp(0.3f + age * 0.25f, 0.3f, 1) * (0.4f + 0.6f * fade);
        // Ponta e brilho encolhem quando a ponta está perto do olho, para não virar uma parede de cor.
        float near = Mth.clamp((float) (end.length() - 2) / 8, 0, 1);
        boolean wall = b.length < ExperimentalNumbers.KAMEHAMEHA_RANGE - 0.25;
        return new Line(hands, open, neck, mid, end, dir, side, up, own, wall, thick, fade, near, b.violet ? 0xB24DFF : HALO);
    }

    /** Dois fios de ki enrolados no feixe e anéis que correm das mãos até a ponta. */
    private static void energy(VertexConsumer v, Matrix4f m, Line l, float t) {
        int alpha = Math.round((l.own ? 90 : 190) * l.fade);
        KiModels.helix(v, m, l.open, l.neck, l.side, l.up, 0.62f * l.thick, 0.11f * l.thick, t * 0.9f, CORE, alpha);
        double reach = l.neck.distanceTo(l.open);
        for (double d = t * 1.6 % 5; d < reach; d += 5)
            KiModels.ring(v, m, l.open.add(l.dir.scale(d)), l.side, l.up, 0.6f * l.thick, 0.98f * l.thick, CORE, alpha, l.halo, 0);
        if (!l.own) KiModels.orb(v, m, l.hands, 0.42f * l.thick, l.halo, Math.round(120 * l.fade));
    }

    /** Palmas arredondadas, corpo, cabeça um pouco mais larga e ponta fechada. */
    private static void body(VertexConsumer v, Matrix4f m, Line l, float start, float radius, int rgb, int alpha) {
        float r = radius * l.thick, r0 = start * (l.own ? 1 : 3) * l.thick, ball = l.own ? r0 : r0 * 1.5f, head = r * (1 + 0.35f * l.near);
        Vec3 back = l.hands.subtract(l.dir.scale(l.own ? 0.12 : 0.3));
        tube(v, m, back, l.hands, l.side, l.up, 0, ball, rgb, alpha);
        if (!l.own) tube(v, m, l.hands, l.hands.add(l.dir.scale(0.35)), l.side, l.up, ball, r0, rgb, alpha);
        tube(v, m, l.hands, l.open, l.side, l.up, r0, r, rgb, alpha);
        tube(v, m, l.open, l.neck, l.side, l.up, r, r, rgb, alpha);
        tube(v, m, l.neck, l.mid, l.side, l.up, r, head, rgb, alpha);
        tube(v, m, l.mid, l.end, l.side, l.up, head, r * 0.85f, rgb, alpha);
        tube(v, m, l.end, l.end.add(l.dir.scale(0.35)), l.side, l.up, r * 0.85f, 0, rgb, alpha);
    }

    /** Estrela que se apaga na borda, só quando o feixe parou antes do alcance (bateu em parede). */
    private static void impact(VertexConsumer v, Matrix4f m, Line l, float pulse) {
        int alpha = Math.round((l.own ? 90 : 170) * l.fade * l.near);
        if (alpha <= 0) return;
        // Um pouco para trás, para a parede não engolir o desenho.
        Vec3 c = l.end.subtract(l.dir.scale(0.3));
        float r = 1.1f * pulse * pulse * l.thick * (0.5f + 0.5f * l.near);
        for (int i = 0; i < POINTS; i++) {
            Vec3 d0 = around(l.side, l.up, i, POINTS), d1 = around(l.side, l.up, i + 1, POINTS);
            vertex(v, m, c, CORE, alpha); vertex(v, m, c.add(d0.scale(r * (i % 2 == 0 ? 1.45f : 0.85f))), l.halo, 0);
            vertex(v, m, c.add(d1.scale(r * (i % 2 == 0 ? 0.85f : 1.45f))), l.halo, 0); vertex(v, m, c, CORE, alpha);
        }
    }

    private static void tube(VertexConsumer v, Matrix4f m, Vec3 a, Vec3 b, Vec3 side, Vec3 up, float ra, float rb, int rgb, int alpha) {
        for (int i = 0; i < SIDES; i++) {
            Vec3 d0 = around(side, up, i, SIDES), d1 = around(side, up, i + 1, SIDES);
            vertex(v, m, a.add(d0.scale(ra)), rgb, alpha); vertex(v, m, b.add(d0.scale(rb)), rgb, alpha);
            vertex(v, m, b.add(d1.scale(rb)), rgb, alpha); vertex(v, m, a.add(d1.scale(ra)), rgb, alpha);
        }
    }
    private static Vec3 around(Vec3 side, Vec3 up, int i, int n) {
        double t = Math.PI * 2 * (i + 0.5) / n;
        return side.scale(Math.cos(t)).add(up.scale(Math.sin(t)));
    }
    private static void vertex(VertexConsumer v, Matrix4f m, Vec3 at, int rgb, int alpha) {
        v.vertex(m, (float) at.x, (float) at.y, (float) at.z).color(rgb >> 16 & 255, rgb >> 8 & 255, rgb & 255, alpha).endVertex();
    }
}
