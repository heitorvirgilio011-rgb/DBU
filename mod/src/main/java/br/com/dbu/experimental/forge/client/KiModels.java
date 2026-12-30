package br.com.dbu.experimental.forge.client;

import br.com.dbu.experimental.core.combat.ExperimentalNumbers;
import br.com.dbu.experimental.forge.DbuExperimentalMod;
import br.com.dbu.experimental.forge.fight.Fighting;
import br.com.dbu.experimental.forge.net.DbuNet;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RenderLevelStageEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.joml.Matrix4f;

import java.util.ArrayList;
import java.util.List;

/** Modelos de ki em blocos, só com geometria e nas cores da aura de quem usou. O servidor decide acerto e duração; aqui só se desenha. */
@Mod.EventBusSubscriber(modid = DbuExperimentalMod.MODID, value = Dist.CLIENT)
public final class KiModels {
    /** seen é o último aviso: a carga some sozinha quando os avisos param. */
    private record Live(DbuNet.Ki ki, long since, long seen, double reach) {}
    private static final List<Live> LIVE = new ArrayList<>();
    private static final int WHITE = 0xF8FDFF, BLUE = 0x3FA8FF, VIOLET = 0xB24DFF, SIDES = 4, LIMIT = 128;
    private KiModels() {}

    public static void show(DbuNet.Ki k) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null || !Double.isFinite(k.at().lengthSqr() + k.to().lengthSqr()) || k.ticks() < 1 || k.ticks() > 400) return;
        long now = mc.level.getGameTime(), since = now;
        double reach = 0;
        if (k.shape() == DbuNet.KiShape.CARGA) {
            for (Live l : LIVE) if (charge(l, k)) since = l.since;
            LIVE.removeIf(l -> charge(l, k));
        } else {
            // Soltou a técnica: a esfera da carga sai da mão, e o estouro toma o lugar do que ele encerra.
            if (k.shape() != DbuNet.KiShape.ESTOURO) LIVE.removeIf(l -> charge(l, k));
            LIVE.removeIf(l -> l.ki.id() == k.id() && l.ki.player().equals(k.player()));
        }
        if (k.shape() == DbuNet.KiShape.BOLA && mc.player != null) {
            Vec3 end = k.at().add(k.to().scale(k.ticks()));
            reach = mc.level.clip(new ClipContext(k.at(), end, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, mc.player)).getLocation().distanceTo(k.at());
        }
        if (LIVE.size() >= LIMIT) LIVE.remove(0);
        LIVE.add(new Live(k, since, now, reach));
    }
    private static boolean charge(Live l, DbuNet.Ki k) { return l.ki.shape() == DbuNet.KiShape.CARGA && l.ki.player().equals(k.player()); }

    @SubscribeEvent public static void render(RenderLevelStageEvent e) {
        if (e.getStage() != RenderLevelStageEvent.Stage.AFTER_PARTICLES || LIVE.isEmpty()) return;
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null) { LIVE.clear(); return; }
        long now = mc.level.getGameTime();
        // Com lentidão o servidor acerta o relógio um pouco para trás; só um recuo grande é troca de mundo.
        LIVE.removeIf(l -> now < l.seen - 40 || (l.ki.shape() == DbuNet.KiShape.CARGA ? now > l.seen + 4 : now > l.since + l.ki.ticks() + (l.ki.shape() == DbuNet.KiShape.SEMENTE ? 4 : 0)));
        if (LIVE.isEmpty()) return;
        Vec3 camera = e.getCamera().getPosition();
        Matrix4f m = e.getPoseStack().last().pose();
        MultiBufferSource.BufferSource buffers = mc.renderBuffers().bufferSource();
        // Miolos primeiro, com profundidade; brilhos depois, sem gravá-la.
        RenderType core = RenderType.debugQuads();
        VertexConsumer v = buffers.getBuffer(core);
        for (Live l : LIVE) draw(v, m, mc, l, camera, now, e.getPartialTick(), true);
        buffers.endBatch(core);
        v = buffers.getBuffer(AuraFlame.Glow.TYPE);
        for (Live l : LIVE) draw(v, m, mc, l, camera, now, e.getPartialTick(), false);
        buffers.endBatch(AuraFlame.Glow.TYPE);
    }

    private static void draw(VertexConsumer v, Matrix4f m, Minecraft mc, Live l, Vec3 camera, long now, float partial, boolean core) {
        DbuNet.Ki k = l.ki;
        Player p = mc.level.getPlayerByUUID(k.player());
        ClientState.Shown shown = p == null ? null : ClientState.shown(p);
        int first = shown == null ? BLUE : shown.look().aura().primary().value(), second = shown == null ? BLUE : shown.look().aura().secondary().value();
        boolean own = p != null && p == mc.getCameraEntity() && mc.options.getCameraType().isFirstPerson();
        float age = Math.max(0, now - l.since + partial), life = Mth.clamp(age / k.ticks(), 0, 1), t = now % 24000 + partial;
        Vec3 at = k.at().subtract(camera);
        switch (k.shape()) {
            case CARGA -> { if (p != null) charge(v, m, p, k, camera, partial, life, t, own, first, second, core); }
            case BOLA -> ball(v, m, l, at, age, t, own, first, second, core);
            case LANCA -> lance(v, m, at, k.to().subtract(camera), life, t, own, first, second, core);
            case ONDA -> { if (!core) wave(v, m, at, (float) k.to().x, life, first, second); }
            case SEMENTE -> seed(v, m, at, k.to(), life, t, first, second, core);
            case ESTOURO -> burst(v, m, at, (float) k.to().x, life, k.id(), first, second, core);
            case DISCO, ESFERA -> {
                // Anda até a parede; o estouro que o servidor manda tira o modelo antes disso.
                Vec3 c = at.add(k.to().scale(Math.min(age, k.ticks())));
                if (k.shape() == DbuNet.KiShape.ESFERA) giant(v, m, c, (float) ExperimentalNumbers.GENKI_RADIUS, t, false, core);
                else if (!own || age > 1) disc(v, m, c.add(0, own ? -0.3 * Math.max(0, 1 - age / 6) : 0, 0), (float) ExperimentalNumbers.KIENZAN_RADIUS, t, first, second, core);
            }
            case CLARAO -> { if (!core) flash(v, m, at, (float) k.to().x, life, own); }
        }
    }

    /** Esfera que cresce na mão, com casca, dois anéis girando e fios de ki sendo puxados para dentro. */
    private static void charge(VertexConsumer v, Matrix4f m, Player p, DbuNet.Ki k, Vec3 camera, float partial, float grow, float t, boolean own, int first, int second, boolean core) {
        int place = (int) k.to().x;
        boolean both = place == 1;
        Vec3 look = p.getViewVector(partial);
        if (place == 4) {
            float r = (float) ExperimentalNumbers.GENKI_RADIUS * (0.12f + 0.88f * grow);
            // Cresce encostada nas mãos e termina onde o servidor a solta.
            giant(v, m, p.getEyePosition(partial).add(0, Mth.lerp(grow, 0.9f + r, (float) Fighting.GENKI_HEIGHT), 0).subtract(camera), r, t, true, core);
            return;
        }
        if (place == 2) {
            Vec3 hand = p.getPosition(partial).add(Vec3.directionFromRotation(0, Mth.rotLerp(partial, p.yBodyRotO, p.yBodyRot) + 90).scale(0.36)).add(0, 2.35, 0);
            disc(v, m, (own ? p.getEyePosition(partial).add(look.scale(1.6)).add(0, 0.75, 0) : hand).subtract(camera), (float) ExperimentalNumbers.KIENZAN_RADIUS * (0.25f + 0.75f * grow), t, first, second, core);
            return;
        }
        Vec3 c = both ? p.getPosition(partial).add(Vec3.directionFromRotation(0, p.getViewYRot(partial) + 60).scale(0.55)).add(0, 0.95, 0)
            : p.getEyePosition(partial).add(look.scale(own ? 1.1 : 0.75)).add(0, own ? -0.5 : -0.35, 0);
        c = c.subtract(camera);
        int glow = both ? k.to().y > 0 ? VIOLET : BLUE : place == 3 ? 0xFFF0A0 : first, thread = both ? WHITE : second;
        float beat = 1 + 0.08f * Mth.sin(t * 1.3f), r = (0.05f + (both ? 0.17f : 0.11f) * grow) * beat * (own ? 0.6f : 1);
        if (core) { orb(v, m, c, r, WHITE, 245); return; }
        orb(v, m, c, r * 1.5f, glow, 120);
        orb(v, m, c, r * 2.2f, glow, 45);
        orb(v, m, c, r * 0.85f, WHITE, 130);
        for (int i = 0; i < 2; i++) {
            Vec3 a = turn(t * 0.35f + i * 1.7f, 0.5f + i), b = cross(a);
            ring(v, m, c, b, a.cross(b), r * 1.75f, r * 2.05f, thread, 190, glow, 60);
        }
        for (int i = 0; i < 9; i++) {
            float f = 1 - (t * 0.09f + i * 0.37f) % 1;
            Vec3 d = turn(i * 2.4f, Mth.sin(i * 1.9f) * 1.3f), s = cross(d);
            Vec3 in = c.add(d.scale(r * (1.4f + 4 * f))), out = c.add(d.scale(r * (2.2f + 5.4f * f)));
            dart(v, m, in, out, s, r * 0.16f, thread, Math.round(210 * (1 - f)));
        }
    }

    /** Bola com miolo claro, casca, cauda de cometa e dois fios trançados atrás. */
    private static void ball(VertexConsumer v, Matrix4f m, Live l, Vec3 at, float age, float t, boolean own, int first, int second, boolean core) {
        double speed = l.ki.to().length(), gone = Math.min(l.reach, speed * age);
        if (speed < 1e-4) return;
        Vec3 dir = l.ki.to().scale(1 / speed), side = cross(dir), up = side.cross(dir);
        // Sai da altura da mão e encontra a linha real do tiro logo à frente.
        Vec3 c = at.add(dir.scale(gone)).add(0, -0.35 * Math.max(0, 1 - gone / 5), 0);
        if (gone < 0.7 || own && gone < 1.5) return;
        float r = 0.17f * Math.min(1, 0.5f + age * 0.2f) * (1 + 0.1f * Mth.sin(t * 2.1f)), tail = (float) Math.min(gone - 0.5, 2.2);
        Vec3 back = c.subtract(dir.scale(tail));
        if (core) { orb(v, m, c, r, WHITE, 250); tube(v, m, back.lerp(c, 0.5), c, side, up, 0, r * 0.8f, WHITE, 0, WHITE, 220); return; }
        orb(v, m, c, r * 1.6f, first, 125);
        orb(v, m, c, r * 2.5f, first, 45);
        orb(v, m, c, r * 0.85f, WHITE, 130);
        tube(v, m, back, c, side, up, 0.02f, r * 1.6f, second, 0, first, 150);
        helix(v, m, back, c, side, up, r * 1.5f, r * 0.35f, t * 1.4f, second, 170);
    }

    /** Lança reta: haste fina, ponta de losango e água de ki torcida em volta; afina ao apagar. */
    private static void lance(VertexConsumer v, Matrix4f m, Vec3 eye, Vec3 end, float life, float t, boolean own, int first, int second, boolean core) {
        Vec3 span = end.subtract(eye);
        double total = span.length();
        if (total < 1) return;
        Vec3 dir = span.scale(1 / total), side = cross(dir), up = side.cross(dir), from = eye.add(dir.scale(own ? 1.2 : 0.7)).add(0, own ? -0.45 : -0.3, 0);
        float fade = 1 - life * life, thin = 0.35f + 0.65f * fade, r = 0.09f * thin;
        Vec3 neck = end.subtract(dir.scale(Math.min(1.3, total * 0.4))), wide = end.subtract(dir.scale(Math.min(0.95, total * 0.3)));
        if (core) {
            int a = Math.round(245 * fade);
            tube(v, m, from, neck, side, up, r * 0.4f, r, WHITE, a, WHITE, a);
            tube(v, m, neck, wide, side, up, r, r * 3, WHITE, a, WHITE, a);
            tube(v, m, wide, end, side, up, r * 3, 0, WHITE, a, WHITE, a);
            return;
        }
        int a = Math.round(130 * fade);
        tube(v, m, from, neck, side, up, r, r * 2.6f, first, a, first, a);
        tube(v, m, neck, wide, side, up, r * 2.6f, r * 5, first, a, first, a);
        tube(v, m, wide, end, side, up, r * 5, r, first, a, first, a);
        helix(v, m, from, neck, side, up, 0.16f + 0.3f * life, 0.07f * thin, t * 0.8f, second, Math.round((own ? 100 : 200) * fade));
        // Anéis de pressão que abrem ao longo da haste.
        for (double d = 2; d < total - 1.5; d += 4) {
            float w = 0.2f + (0.5f + 0.06f * (float) d) * life;
            ring(v, m, eye.add(dir.scale(d)).add(0, -0.3 * (1 - d / total), 0), side, up, w * 0.8f, w, second, Math.round(150 * fade), first, 0);
        }
    }

    /** O som do sino em forma: três paredes curvas que abrem no chão até o alcance real. */
    private static void wave(VertexConsumer v, Matrix4f m, Vec3 c, float radius, float life, int first, int second) {
        Vec3 x = new Vec3(1, 0, 0), z = new Vec3(0, 0, 1);
        for (int i = 0; i < 3; i++) {
            float f = Mth.clamp(life * 1.35f - i * 0.16f, 0, 1);
            if (f <= 0 || f >= 1) continue;
            float open = 1 - (1 - f) * (1 - f), r = radius * open, h = (1.5f - i * 0.35f) * Mth.sin(Mth.PI * Math.min(1, 0.15f + f * 0.85f));
            int a = Math.round(210 * (1 - f));
            Vec3 low = c.add(0, 0.06 + i * 0.01, 0);
            wall(v, m, low, r, low.add(0, h * 0.55, 0), r * 0.93f, i == 1 ? second : first, a, a / 2);
            wall(v, m, low.add(0, h * 0.55, 0), r * 0.93f, low.add(0, h, 0), r * 0.78f, i == 1 ? second : first, a / 2, 0);
            ring(v, m, low, x, z, r * 0.8f, r, first, 0, WHITE, a);
        }
    }

    /** Cristal de luz sobre um selo que mostra o raio real do estouro; gira mais depressa quando vai abrir. */
    private static void seed(VertexConsumer v, Matrix4f m, Vec3 at, Vec3 face, float life, float t, int first, int second, boolean core) {
        Vec3 up = face.lengthSqr() < 0.5 ? new Vec3(0, 1, 0) : face, x = cross(up), z = x.cross(up);
        float radius = (float) ExperimentalNumbers.SEMENTE_BURST_RADIUS, turn = t * 0.08f + life * life * 9;
        float born = Math.min(1, life * 6), size = (0.2f + 0.16f * life) * born * (1 + 0.12f * life * Mth.sin(t * 2.4f));
        Vec3 c = at.add(up.scale(0.75 + 0.06 * Mth.sin(t * 0.2f))), a = x.scale(Mth.cos(turn)).add(z.scale(Mth.sin(turn))), b = a.cross(up);
        if (core) { crystal(v, m, c, up, a, b, size, WHITE, 245); return; }
        crystal(v, m, c, up, a, b, size * 1.55f, first, 130);
        orb(v, m, c, size * 2.1f, first, 40);
        Vec3 floor = at.add(up.scale(0.04));
        int alpha = Math.round(born * (110 + 100 * life));
        ring(v, m, floor, x, z, radius - 0.14f, radius, first, alpha, second, alpha);
        // O anel de dentro fecha junto com o tempo que falta.
        float left = radius * (1 - life);
        ring(v, m, floor, x, z, Math.max(0, left - 0.3f), left, first, 0, WHITE, alpha);
        for (int i = 0; i < 6; i++) {
            double w = turn * 0.4 + Math.PI * i / 3;
            Vec3 d = x.scale(Math.cos(w)).add(z.scale(Math.sin(w)));
            dart(v, m, floor.add(d.scale(radius * 0.92)), floor.add(d.scale(0.35)), d.cross(up), 0.16f, second, alpha);
        }
    }

    /** Clarão redondo que abre e apaga, com pontas de luz para todo lado e um anel de choque. */
    private static void burst(VertexConsumer v, Matrix4f m, Vec3 c, float size, float life, int id, int first, int second, boolean core) {
        float open = 1 - (1 - life) * (1 - life), fade = 1 - life;
        if (core) { if (life < 0.45f) orb(v, m, c, size * 0.45f * (1 - life * 2.2f) + 0.02f, WHITE, 240); return; }
        orb(v, m, c, size * (0.3f + 0.7f * open), first, Math.round(120 * fade * fade));
        orb(v, m, c, size * (0.2f + 0.45f * open), second, Math.round(120 * fade));
        for (int i = 0; i < 14; i++) {
            Vec3 d = turn(i * 2.4f + id, (float) Math.asin(1 - (i + 0.5f) / 7));
            dart(v, m, c.add(d.scale(size * 0.7 * open)), c.add(d.scale(size * (0.6 + 1.1 * open))), cross(d), size * 0.09f * fade, i % 2 == 0 ? WHITE : second, Math.round(230 * fade));
        }
        Vec3 up = turn(id, 1.2f), x = cross(up);
        ring(v, m, c, x, x.cross(up), size * 1.1f * open, size * 1.35f * open, first, 0, WHITE, Math.round(170 * fade));
    }

    // ---- peças ----

    /** Bola no estilo do jogo: um cubo com uma placa em cada face, em degraus. */
    static void orb(VertexConsumer v, Matrix4f m, Vec3 c, float r, int rgb, int alpha) {
        float in = r * 0.74f, wide = r * 0.5f;
        box(v, m, c, X.scale(in), Y.scale(in), Z.scale(in), rgb, alpha);
        box(v, m, c, X.scale(r), Y.scale(wide), Z.scale(wide), rgb, alpha);
        box(v, m, c, X.scale(wide), Y.scale(r), Z.scale(wide), rgb, alpha);
        box(v, m, c, X.scale(wide), Y.scale(wide), Z.scale(r), rgb, alpha);
    }
    /** Bloco com meio lado em cada eixo. */
    static void box(VertexConsumer v, Matrix4f m, Vec3 c, Vec3 x, Vec3 y, Vec3 z, int rgb, int alpha) {
        face(v, m, c.add(x), y, z, rgb, alpha); face(v, m, c.subtract(x), y, z, rgb, alpha);
        face(v, m, c.add(y), x, z, rgb, alpha); face(v, m, c.subtract(y), x, z, rgb, alpha);
        face(v, m, c.add(z), x, y, rgb, alpha); face(v, m, c.subtract(z), x, y, rgb, alpha);
    }
    private static void face(VertexConsumer v, Matrix4f m, Vec3 c, Vec3 a, Vec3 b, int rgb, int alpha) {
        vertex(v, m, c.subtract(a).subtract(b), rgb, alpha); vertex(v, m, c.add(a).subtract(b), rgb, alpha);
        vertex(v, m, c.add(a).add(b), rgb, alpha); vertex(v, m, c.subtract(a).add(b), rgb, alpha);
    }
    /** Disco deitado em degraus, com dentes de bloco que giram na borda. */
    private static void disc(VertexConsumer v, Matrix4f m, Vec3 c, float r, float t, int first, int second, boolean core) {
        float unit = r / 4.5f;
        if (core) {
            for (int i = -4; i <= 4; i++) box(v, m, c.add(0, 0, i * unit), X.scale(Math.floor(Math.sqrt(20.25 - i * i)) * unit), Y.scale(unit * 0.22), Z.scale(unit * 0.5), Math.abs(i) < 2 ? WHITE : ModelBrush.mix(first, WHITE, 60), 245);
            return;
        }
        for (int i = 0; i < 12; i++) {
            Vec3 d = spin(X, Z, t * 1.1 + Math.PI * i / 6), side = d.cross(Y);
            box(v, m, c.add(d.scale(r * 1.02)), d.scale(unit * 0.8), Y.scale(unit * 0.3), side.scale(unit * 0.55), i % 2 == 0 ? WHITE : second, 215);
        }
        ring(v, m, c, X, Z, r * 0.9f, r * 1.45f, first, 150, first, 0);
    }
    /** Esfera gigante: casca em degraus, blocos girando em volta e fagulhas de energia subindo até ela. */
    private static void giant(VertexConsumer v, Matrix4f m, Vec3 c, float r, float t, boolean gathering, boolean core) {
        float beat = 1 + 0.03f * Mth.sin(t * 0.5f);
        if (core) { orb(v, m, c, r * 0.72f * beat, 0xDDF3FF, 250); return; }
        orb(v, m, c, r * beat, BLUE, 110);
        orb(v, m, c, r * 1.2f * beat, BLUE, 45);
        for (int i = 0; i < 10; i++) {
            Vec3 d = turn(t * 0.07f + i * 2.4f, Mth.sin(i * 1.9f) * 1.1f);
            double half = r * 0.07;
            box(v, m, c.add(d.scale(r * 1.12)), X.scale(half), Y.scale(half), Z.scale(half), WHITE, 210);
        }
        if (gathering) for (int i = 0; i < 16; i++) {
            float f = (t * 0.02f + i * 0.37f) % 1;
            Vec3 d = turn(i * 2.4f, -0.5f + 0.45f * Mth.sin(i * 1.3f));
            double half = 0.05 + 0.05 * (1 - f);
            box(v, m, c.add(d.scale(r + 6 * (1 - f))), X.scale(half), Y.scale(half), Z.scale(half), i % 2 == 0 ? WHITE : BLUE, Math.round(220 * Math.min(1, f * 3)));
        }
    }
    /** Clarão branco que abre e some depressa, com raios de bloco. De dentro ele fica fraco, para não tapar a tela. */
    private static void flash(VertexConsumer v, Matrix4f m, Vec3 c, float reach, float life, boolean own) {
        float open = 1 - (1 - life) * (1 - life), fade = 1 - life;
        int alpha = Math.round((own ? 30 : 190) * fade * fade);
        orb(v, m, c, 0.4f + reach * 0.28f * open, 0xFFF6C8, alpha);
        if (!own) orb(v, m, c, 0.3f + reach * 0.16f * open, WHITE, alpha);
        for (int i = 0; i < 14; i++) {
            Vec3 d = turn(i * 2.4f, (float) Math.asin(1 - (i + 0.5f) / 7)), side = cross(d), up = side.cross(d);
            double from = 0.8 + reach * 0.3 * open, half = reach * 0.16 * open + 0.1, thick = 0.09 * fade + 0.02;
            box(v, m, c.add(d.scale(from + half)), d.scale(half), side.scale(thick), up.scale(thick), i % 2 == 0 ? WHITE : 0xFFE98A, Math.round((own ? 60 : 210) * fade));
        }
    }
    private static final Vec3 X = new Vec3(1, 0, 0), Y = new Vec3(0, 1, 0), Z = new Vec3(0, 0, 1);
    private static void wall(VertexConsumer v, Matrix4f m, Vec3 a, float ra, Vec3 b, float rb, int rgb, int alphaA, int alphaB) {
        tube(v, m, a, b, X, Z, ra, rb, rgb, alphaA, rgb, alphaB);
    }
    /** Anel chato entre dois raios. */
    static void ring(VertexConsumer v, Matrix4f m, Vec3 c, Vec3 side, Vec3 up, float in, float out, int rgbIn, int alphaIn, int rgbOut, int alphaOut) {
        if (out > 2) { blocks(v, m, c, side, up, in, out, rgbIn, alphaIn, rgbOut, alphaOut); return; }
        int n = SIDES;
        for (int i = 0; i < n; i++) {
            Vec3 d0 = around(side, up, i, n), d1 = around(side, up, i + 1, n);
            vertex(v, m, c.add(d0.scale(in)), rgbIn, alphaIn); vertex(v, m, c.add(d0.scale(out)), rgbOut, alphaOut);
            vertex(v, m, c.add(d1.scale(out)), rgbOut, alphaOut); vertex(v, m, c.add(d1.scale(in)), rgbIn, alphaIn);
        }
    }
    /** Anel grande em degraus, como um círculo de blocos: cada quadrado fica na grade, sem lado inclinado. */
    private static void blocks(VertexConsumer v, Matrix4f m, Vec3 c, Vec3 side, Vec3 up, float in, float out, int rgbIn, int alphaIn, int rgbOut, int alphaOut) {
        float cell = Math.max(0.25f, out / 14), mid = Math.max(in, out - cell * 1.5f);
        int reach = (int) Math.ceil(out / cell);
        for (int i = -reach; i < reach; i++) for (int j = -reach; j < reach; j++) {
            double x = (i + 0.5) * cell, y = (j + 0.5) * cell, d = Math.sqrt(x * x + y * y);
            if (d > out || d < Math.min(in, out - cell)) continue;
            float f = out - in < 0.01f ? 1 : Mth.clamp((float) (d - in) / (out - in), 0, 1);
            int alpha = d >= mid ? Math.max(alphaIn, alphaOut) : Math.round(Mth.lerp(f, alphaIn, alphaOut));
            face(v, m, c.add(side.scale(x)).add(up.scale(y)), side.scale(cell / 2), up.scale(cell / 2), f > 0.5f ? rgbOut : rgbIn, alpha);
        }
    }
    private static void tube(VertexConsumer v, Matrix4f m, Vec3 a, Vec3 b, Vec3 side, Vec3 up, float ra, float rb, int rgbA, int alphaA, int rgbB, int alphaB) {
        int n = SIDES;
        for (int i = 0; i < n; i++) {
            Vec3 d0 = around(side, up, i, n), d1 = around(side, up, i + 1, n);
            vertex(v, m, a.add(d0.scale(ra)), rgbA, alphaA); vertex(v, m, b.add(d0.scale(rb)), rgbB, alphaB);
            vertex(v, m, b.add(d1.scale(rb)), rgbB, alphaB); vertex(v, m, a.add(d1.scale(ra)), rgbA, alphaA);
        }
    }
    /** Dois fios torcidos de a até b, transparentes nas pontas. */
    static void helix(VertexConsumer v, Matrix4f m, Vec3 a, Vec3 b, Vec3 side, Vec3 up, float radius, float wide, float turn, int rgb, int alpha) {
        double total = a.distanceTo(b);
        int n = Mth.clamp((int) (total * 4), 6, 140);
        Vec3 half = b.subtract(a).normalize().scale(wide);
        for (int s = 0; s < 2; s++) for (int i = 0; i < n; i++) {
            double f0 = i / (double) n, f1 = (i + 1.0) / n;
            Vec3 p0 = a.lerp(b, f0).add(spin(side, up, f0 * total * 1.6 - turn + s * Math.PI).scale(radius)), p1 = a.lerp(b, f1).add(spin(side, up, f1 * total * 1.6 - turn + s * Math.PI).scale(radius));
            int a0 = Math.round(alpha * (float) Math.min(1, Math.min(f0, 1 - f0) * total * 1.5)), a1 = Math.round(alpha * (float) Math.min(1, Math.min(f1, 1 - f1) * total * 1.5));
            vertex(v, m, p0.subtract(half), rgb, a0); vertex(v, m, p0.add(half), rgb, a0); vertex(v, m, p1.add(half), rgb, a1); vertex(v, m, p1.subtract(half), rgb, a1);
        }
    }
    /** Ponta de luz: larga e forte em a, some em b. Duas lâminas cruzadas, para ter corpo de qualquer lado. */
    private static void dart(VertexConsumer v, Matrix4f m, Vec3 a, Vec3 b, Vec3 side, float wide, int rgb, int alpha) {
        Vec3 other = b.subtract(a).normalize().cross(side);
        for (int i = 0; i < 2; i++) {
            Vec3 w = (i == 0 ? side : other).scale(wide);
            vertex(v, m, a.subtract(w), rgb, alpha); vertex(v, m, a.add(w), rgb, alpha); vertex(v, m, b, rgb, 0); vertex(v, m, b, rgb, 0);
        }
    }
    private static void crystal(VertexConsumer v, Matrix4f m, Vec3 c, Vec3 up, Vec3 a, Vec3 b, float r, int rgb, int alpha) {
        for (int s = -1; s <= 1; s += 2) for (int i = 0; i < 4; i++) {
            Vec3 tip = c.add(up.scale(s * r * 1.8)), p0 = c.add(around(a, b, i, 4).scale(r)), p1 = c.add(around(a, b, i + 1, 4).scale(r));
            // Faces alternadas um pouco mais escuras dão a forma facetada.
            int tone = (i + (s + 1) / 2) % 2 == 0 ? rgb : (rgb >> 1 & 0x7F7F7F) + (rgb >> 2 & 0x3F3F3F);
            vertex(v, m, tip, tone, alpha); vertex(v, m, p0, tone, alpha); vertex(v, m, p1, tone, alpha); vertex(v, m, tip, tone, alpha);
        }
    }
    private static Vec3 cross(Vec3 d) { return (Math.abs(d.y) > 0.99 ? new Vec3(1, 0, 0) : d.cross(new Vec3(0, 1, 0))).normalize(); }
    private static Vec3 turn(float yaw, float pitch) { return new Vec3(Mth.cos(yaw) * Mth.cos(pitch), Mth.sin(pitch), Mth.sin(yaw) * Mth.cos(pitch)); }
    private static Vec3 around(Vec3 side, Vec3 up, int i, int n) { return spin(side, up, Math.PI * 2 * (i + 0.5) / n); }
    private static Vec3 spin(Vec3 side, Vec3 up, double w) { return side.scale(Math.cos(w)).add(up.scale(Math.sin(w))); }
    private static void vertex(VertexConsumer v, Matrix4f m, Vec3 at, int rgb, int alpha) {
        v.vertex(m, (float) at.x, (float) at.y, (float) at.z).color(rgb >> 16 & 255, rgb >> 8 & 255, rgb & 255, Mth.clamp(alpha, 0, 255)).endVertex();
    }
}