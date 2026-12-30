package br.com.dbu.experimental.forge.client;

import br.com.dbu.experimental.core.combat.BodyPose;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.util.Mth;

import java.util.Map;
import java.util.WeakHashMap;

/**
 * Molas que fazem cauda, antena, pendão e cabelo chegarem atrasados ao movimento do corpo, e as poses da cauda.
 * Só visual e só no cliente: cada jogador calcula a partir do que já vê.
 */
final class Sway {
    /** Jeitos de cauda: a peluda é ágil, a grossa é pesada e a do ferrão é tensa. */
    enum Tail { PELUDA, GROSSA, FERRAO, CINTURA }

    private static final class Spring {
        float x, old, v;
        void to(float target, float pull, float keep) { old = x; v = (v + (target - x) * pull) * keep; x += v; }
        float at(float partial) { return Mth.lerp(partial, old, x); }
    }
    private static final Map<AbstractClientPlayer, Sway> ALL = new WeakHashMap<>();
    /** ahead, turn e rise são velocidade; os outros são o peso de cada pose, de 0 a 1. */
    private final Spring ahead = new Spring(), turn = new Spring(), rise = new Spring(), run = new Spring(), fly = new Spring(), charge = new Spring(), guard = new Spring(), fall = new Spring(), sneak = new Spring();
    private int tick = Integer.MIN_VALUE;
    private float blowAt = -100, partial, time;
    private int step;

    /** Uma vez por quadro. age é o relógio do jogador com a fração do tick. */
    static Sway of(AbstractClientPlayer p, float age) {
        Sway s = ALL.computeIfAbsent(p, k -> new Sway());
        BodyMotion.State m = p instanceof BossActors.Actor a ? a.motion : BodyMotion.state(p.getUUID());
        int gap = p.tickCount - s.tick;
        if (gap != 0) for (int i = gap < 0 || gap > 5 ? 1 : gap; i > 0; i--) s.advance(p, m);
        s.tick = p.tickCount;
        s.partial = Mth.clamp(age - p.tickCount, 0, 1);
        s.time = age + (p.getUUID().hashCode() & 1023);
        s.blowAt = m == null ? 100 : age - m.blowAt; s.step = m == null ? 0 : m.step;
        return s;
    }
    private void advance(AbstractClientPlayer p, BodyMotion.State m) {
        float yaw = p.yBodyRot * Mth.DEG_TO_RAD, dx = (float) (p.getX() - p.xo), dy = (float) (p.getY() - p.yo), dz = (float) (p.getZ() - p.zo);
        float front = Mth.clamp((dz * Mth.cos(yaw) - dx * Mth.sin(yaw)) / 0.28f, -1, 1.8f), spin = Mth.wrapDegrees(p.yBodyRot - p.yBodyRotO);
        boolean air = m != null && m.flying;
        BodyPose pose = m == null ? BodyPose.NORMAL : m.pose;
        ahead.to(front, 0.16f, 0.72f);
        // Giro grande demais é a prévia da tela virando o boneco, não o jogador.
        turn.to(Math.abs(spin) > 60 ? 0 : Mth.clamp(spin / 12, -2, 2), 0.13f, 0.8f);
        rise.to(Mth.clamp(dy / 0.4f, -1.5f, 1.5f), 0.18f, 0.74f);
        run.to(air ? 0 : Mth.clamp(Math.abs(front) * 1.3f, 0, 1), 0.15f, 0.62f);
        fly.to(air ? Mth.clamp(front, 0, 1) : 0, 0.15f, 0.62f);
        charge.to(pose == BodyPose.CONCENTRANDO || pose == BodyPose.MAOS_NA_CINTURA || pose == BodyPose.DISPARO ? 1 : 0, 0.2f, 0.66f);
        guard.to(pose == BodyPose.DEFESA ? 1 : 0, 0.2f, 0.62f);
        fall.to(!air && !p.onGround() && dy < -0.15f ? 1 : 0, 0.13f, 0.62f);
        sneak.to(p.isCrouching() ? 1 : 0, 0.15f, 0.62f);
    }

    /** Para onde o cabelo é empurrado, em pixels, na ponta da mecha. */
    float hairX() { return turn.at(partial) * 1.1f + 0.18f * Mth.sin(time * 0.07f); }
    float hairY() { return Mth.clamp(-rise.at(partial) * 1.5f, -2, 2) - charge.at(partial) * (0.9f + 0.35f * Mth.sin(time * 1.1f)); }
    float hairZ() { return Math.max(-0.4f, ahead.at(partial)) * 1.1f + 0.22f * Mth.sin(time * 0.09f + 1); }
    /** Balanço das antenas e do pendão, em graus: para a frente e para o lado. */
    float nod() { return -ahead.at(partial) * 7 + rise.at(partial) * 11 + 2.5f * Mth.sin(time * 0.08f) + charge.at(partial) * 2.5f * Mth.sin(time * 1.7f); }
    float tilt() { return turn.at(partial) * 9 + 1.8f * Mth.sin(time * 0.06f + 2); }
    /** Pelo arrepiado ao concentrar. */
    float puff() { return 1 + 0.28f * Mth.clamp(charge.at(partial), 0, 1); }

    /*
     * Ângulo da cauda em sete pontos, da raiz à ponta: 0 é para baixo, 90 para trás e 180 para cima.
     */
    private static final float[][] FURRY = {{52, 74, 104, 132, 142, 116, 70}, {66, 84, 94, 96, 92, 96, 108}, {24, 14, 8, 4, 4, 8, 14}, {88, 126, 158, 176, 178, 166, 150}, {50, 58, 62, 66, 78, 96, 110}, {88, 118, 142, 150, 146, 132, 110}, {34, 40, 58, 84, 104, 92, 66}};
    private static final float[][] HEAVY = {{44, 60, 76, 90, 106, 124, 142}, {58, 72, 82, 88, 92, 98, 108}, {24, 14, 8, 5, 5, 8, 12}, {58, 84, 108, 130, 146, 154, 156}, {44, 56, 66, 74, 84, 96, 108}, {74, 98, 116, 124, 124, 116, 106}, {38, 50, 68, 84, 92, 96, 104}};
    private static final float[][] STING = {{46, 66, 90, 112, 120, 112, 96}, {60, 80, 96, 104, 104, 100, 94}, {24, 16, 10, 6, 6, 8, 10}, {66, 92, 118, 142, 160, 174, 186}, {62, 96, 130, 158, 178, 194, 206}, {80, 108, 128, 136, 132, 122, 108}, {40, 54, 78, 104, 118, 112, 98}};
    private static final float[][] BELT = {{-10, -4, 0, 4, 10, 18, 28}, {8, 14, 18, 20, 22, 26, 34}, {4, 4, 4, 4, 4, 6, 8}, {-34, -40, -40, -34, -24, -10, 6}, {-10, -4, 0, 4, 10, 18, 28}, {-40, -52, -50, -40, -26, -10, 6}, {-14, -8, -2, 4, 12, 22, 32}};

    /** Curvas de cada gomo: [0] para trás e [1] para o lado, já como diferença entre um gomo e o seguinte. */
    float[][] curve(Tail kind, int parts) {
        float[][] pose = switch (kind) { case PELUDA -> FURRY; case GROSSA -> HEAVY; case FERRAO -> STING; case CINTURA -> BELT; };
        float[] w = {0, on(run), on(fly), on(charge), on(guard), on(fall), on(sneak)};
        float heavy = kind == Tail.GROSSA ? 1 : 0, spin = turn.at(partial), up = rise.at(partial);
        float pace = kind == Tail.GROSSA ? 0.055f : kind == Tail.FERRAO ? 0.07f : 0.085f, wide = kind == Tail.CINTURA ? 9 : kind == Tail.GROSSA ? 26 : kind == Tail.FERRAO ? 14 : 30;
        float moving = Math.max(w[1], w[2]), calm = 1 - Math.max(w[3], w[4]) * 0.8f;
        // De vez em quando a ponta dá um estalo, para a cauda parada não parecer um pêndulo.
        float beat = Mth.frac(time / 118), flick = beat < 0.16f ? Mth.sin(beat / 0.16f * Mth.TWO_PI) : 0;
        float hit = blowAt >= 0 && blowAt < 9 ? Mth.sin(Mth.PI * Mth.sqrt(blowAt / 9)) : 0;
        float[] back = new float[parts], side = new float[parts];
        float a0 = 0, l0 = 0;
        for (int i = 0; i < parts; i++) {
            float s = parts == 1 ? 1 : i / (float) (parts - 1), a = sample(pose[0], s);
            for (int k = 1; k < w.length; k++) a = Mth.lerp(w[k], a, sample(pose[k], s));
            // Parada: onda lenta em S. Andando ou voando: onda mais rápida que corre da raiz à ponta.
            float slow = Mth.sin(time * pace - s * 3.4f), quick = Mth.sin(time * (0.34f - heavy * 0.1f) - s * 5);
            float l = (Mth.lerp(moving, slow * wide, quick * wide * 0.55f) * calm + flick * s * s * (kind == Tail.CINTURA ? 14 : 38) * (1 - moving) * calm) * (0.15f + s);
            l -= spin * (24 + heavy * 12) * (0.25f + s);
            l += w[4] * (kind == Tail.CINTURA || kind == Tail.FERRAO ? 0 : 95) * s;
            a += 5 * Mth.sin(time * pace * 0.7f - s * 2.6f + 1) * (0.3f + s) * calm - up * 20 * s * (1 - w[2]) + w[3] * 4 * s * Mth.sin(time * 1.9f - s * 6);
            // Golpe: a cauda chicoteia para o lado oposto ao do punho; o ferrão passa por cima do ombro.
            if (kind == Tail.FERRAO) a += hit * 95 * s; else l += hit * (step % 2 == 0 ? 62 : -62) * s;
            back[i] = a - a0; side[i] = l - l0; a0 = a; l0 = l;
        }
        return new float[][]{back, side};
    }
    private float on(Spring s) { return Mth.clamp(s.at(partial), 0, 1); }
    private static float sample(float[] k, float s) { float f = s * (k.length - 1); int i = Math.min(k.length - 2, (int) f); return Mth.lerp(f - i, k[i], k[i + 1]); }
}
