package br.com.dbu.experimental.forge.client;

import br.com.dbu.experimental.core.combat.BodyPose;
import br.com.dbu.experimental.core.combat.ExperimentalNumbers;
import br.com.dbu.experimental.forge.DbuExperimentalMod;
import br.com.dbu.experimental.forge.net.DbuNet;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.logging.LogUtils;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.player.PlayerRenderer;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.util.ObfuscationReflectionHelper;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/** Move o corpo conforme a pose que o servidor mandou. Armadura, item na mão, cabelo e cauda seguem as mesmas articulações. */
public final class BodyMotion {
    /** BLOW é a menor espera entre dois golpes do combo: o braço volta antes do próximo acerto. */
    private static final float BLEND = 4, BLOW = 7, FULL_SPEED = 0.5f, FULL_LEAN = 1.25f;
    /** Acima disto o corpo entende um pico de velocidade como esquiva. Correr inclina, esquiva estica. */
    private static final float DASH_SPEED = 0.42f, RUN_LEAN = 0.22f, DASH_LEAN = 0.6f;
    /** Atraso do braço em relação à perna no passo, em radianos de fase. */
    private static final float ARM_LAG = 0.38f;
    static final class State {
        BodyPose pose = BodyPose.NORMAL, before = BodyPose.NORMAL;
        boolean flying;
        int step;
        float poseAt = -100, blowAt = -100;
        /** Voo de 0 a 1 e inclinação em radianos, suavizados por tick; o valor anterior serve para o quadro intermediário. */
        float fly, flyBefore, lean, leanBefore;
        /** Corrida, esquiva, agachar e curva do voo, também suavizados entre ticks. */
        float run, runBefore, dash, dashBefore, crouch, crouchBefore, roll, rollBefore;
        /** Velocidade horizontal de 0 a 1 no chão; a corrida fica mais forte quanto mais rápido o passo. */
        float speed, speedBefore;
        /** Ticks seguidos carregando ki, até 40: o tremor cresce com o tempo de carga. */
        float charge;
        /** Sentido da esquiva em relação ao corpo: 1 para a frente, -1 para trás. */
        float dashDir = 1, dashDirBefore = 1;
        float fly(float partial) { return Mth.lerp(partial, flyBefore, fly); }
        float lean(float partial) { return Mth.lerp(partial, leanBefore, lean); }
        float run(float partial) { return Mth.lerp(partial, runBefore, run); }
        float dash(float partial) { return Mth.lerp(partial, dashBefore, dash); }
        float crouch(float partial) { return Mth.lerp(partial, crouchBefore, crouch); }
        float roll(float partial) { return Mth.lerp(partial, rollBefore, roll); }
        float speed(float partial) { return Mth.lerp(partial, speedBefore, speed); }
        float dir(float partial) { return Mth.lerp(partial, dashDirBefore, dashDir); }
    }
    private static final Map<UUID, State> STATES = new HashMap<>();
    /** Preenchido só enquanto o jogo desenha um jogador no mundo ou numa tela; o braço em primeira pessoa não passa por aqui. */
    private static Player drawn;
    private static PoseStack stack;
    private BodyMotion() {}

    private static float clock(UUID id) {
        Minecraft mc = Minecraft.getInstance();
        Player p = mc.level == null ? null : mc.level.getPlayerByUUID(id);
        return p == null ? -100 : p.tickCount;
    }
    public static void onPose(DbuNet.Pose m) {
        State s = STATES.computeIfAbsent(m.player(), k -> new State());
        s.flying = m.flying();
        if (s.pose == m.body()) return;
        float now = clock(m.player()), done = now - s.poseAt;
        // Desfeita no meio da passagem (toque rápido na defesa), a volta começa de onde o corpo está, sem pulo.
        s.poseAt = m.body() == s.before && done >= 0 && done < BLEND ? now - (BLEND - done) : now;
        s.before = s.pose; s.pose = m.body();
    }
    public static void onBlow(DbuNet.Blow m) {
        State s = STATES.computeIfAbsent(m.player(), k -> new State());
        s.step = m.step(); s.blowAt = clock(m.player());
    }
    static void clear() { STATES.clear(); drawing(null, null); }
    static void drawing(Player p, PoseStack at) { drawn = p; stack = at; }
    static State state(UUID id) { return STATES.get(id); }
    /** Para o roteiro de teste no cliente. */
    public static BodyPose shown(UUID id) { State s = STATES.get(id); return s == null ? BodyPose.NORMAL : s.pose; }

    static void tick(Minecraft mc) {
        STATES.entrySet().removeIf(e -> mc.level.getPlayerByUUID(e.getKey()) == null);
        STATES.forEach((id, s) -> {
            Player p = mc.level.getPlayerByUUID(id);
            // Renascer ou trocar de dimensão zera o tickCount: sem isto a pose antiga ficava presa por minutos.
            if (s.poseAt > p.tickCount) s.poseAt = -100;
            if (s.blowAt > p.tickCount) s.blowAt = -100;
            float yaw = p.yBodyRot * Mth.DEG_TO_RAD;
            double ahead = (p.getZ() - p.zo) * Mth.cos(yaw) - (p.getX() - p.xo) * Mth.sin(yaw);
            s.flyBefore = s.fly; s.leanBefore = s.lean;
            s.runBefore = s.run; s.dashBefore = s.dash; s.crouchBefore = s.crouch; s.rollBefore = s.roll;
            s.speedBefore = s.speed; s.dashDirBefore = s.dashDir;
            s.fly = Mth.lerp(0.25f, s.fly, s.flying ? 1 : 0);
            // Com as mãos ocupadas o corpo fica em pé no ar: deitado, o feixe sairia do peito.
            float want = s.flying && s.pose == BodyPose.NORMAL ? Mth.clamp((float) ahead / FULL_SPEED, -0.35f, 1) * FULL_LEAN : 0;
            s.lean = Mth.lerp(0.2f, s.lean, want);
            double dx = p.getX() - p.xo, dz = p.getZ() - p.zo, speed = Math.hypot(dx, dz);
            boolean ground = !s.flying && !p.isFallFlying() && !p.isVisuallySwimming() && !p.isPassenger();
            // 0,28 bloco por tick é a corrida cheia; o passo normal fica perto de 0,22.
            s.speed = Mth.lerp(0.35f, s.speed, ground ? Mth.clamp((float) speed / 0.28f, 0, 1) : 0);
            s.run = Mth.lerp(0.25f, s.run, ground && p.isSprinting() && !p.isCrouching() && speed > 0.06 ? 1 : 0);
            s.charge = s.pose == BodyPose.CONCENTRANDO ? Math.min(40, s.charge + 1) : 0;
            s.crouch = Mth.lerp(0.3f, s.crouch, ground && p.isCrouching() ? 1 : 0);
            // Esquiva ou empurrão: um pico de velocidade horizontal. O corpo acompanha e volta sozinho.
            s.dash = ground && speed > DASH_SPEED ? 1 : Mth.lerp(0.3f, s.dash, 0);
            s.dashDir = Mth.lerp(0.3f, s.dashDir, ahead >= 0 ? 1 : -1);
            // Curva no voo: o corpo deita para o lado da virada.
            float turnRate = Mth.wrapDegrees(p.yBodyRot - p.yBodyRotO);
            s.roll = Mth.lerp(0.25f, s.roll, s.flying ? Mth.clamp(-turnRate * 0.09f, -0.35f, 0.35f) : 0);
        });
    }

    @Mod.EventBusSubscriber(modid = DbuExperimentalMod.MODID, value = Dist.CLIENT, bus = Mod.EventBusSubscriber.Bus.MOD)
    public static final class Register {
        @SubscribeEvent public static void models(EntityRenderersEvent.AddLayers e) {
            for (String skin : e.getSkins()) {
                // Outro mod já trocou o modelo do jogador: fica o dele, sem as poses.
                if (!(e.getSkin(skin) instanceof PlayerRenderer r) || r.getModel().getClass() != PlayerModel.class) continue;
                boolean slim = skin.equals("slim");
                try {
                    ObfuscationReflectionHelper.setPrivateValue(LivingEntityRenderer.class, r, new Model(e.getEntityModels().bakeLayer(slim ? ModelLayers.PLAYER_SLIM : ModelLayers.PLAYER), slim), "f_115290_");
                } catch (RuntimeException ex) { LogUtils.getLogger().warn("DBU: poses do corpo desligadas", ex); }
            }
        }
    }

    /** Ângulos que as poses mexem, na ordem: braço direito xyz, braço esquerdo xyz, perna direita xz, perna esquerda xz, giro do tronco. */
    private static final int RX = 0, RY = 1, RZ = 2, LX = 3, LY = 4, LZ = 5, RLX = 6, RLZ = 7, LLX = 8, LLZ = 9, TURN = 10;

    private static final class Model extends PlayerModel<AbstractClientPlayer> {
        Model(ModelPart root, boolean slim) { super(root, slim); }

        @Override public void setupAnim(AbstractClientPlayer p, float swing, float amount, float age, float headYaw, float headPitch) {
            State s = drawn != p ? null : p instanceof BossActors.Actor a ? a.motion : STATES.get(p.getUUID());
            PoseStack at = stack;
            drawing(null, null);
            if (s == null || p.isPassenger() || p.isSleeping() || p.isFallFlying() || p.isVisuallySwimming()) { super.setupAnim(p, swing, amount, age, headYaw, headPitch); return; }
            float partial = age - p.tickCount, blend = Mth.clamp((age - s.poseAt) / BLEND, 0, 1), blow = (age - s.blowAt) / BLOW;
            float fly = s.fly(partial), lean = s.lean(partial);
            float run = s.run(partial), dash = s.dash(partial), crouch = s.crouch(partial), roll = s.roll(partial), dir = s.dir(partial);
            float spd = s.speed(partial), charge = s.charge;
            float ease = blend * blend * (3 - 2 * blend);
            // Um golpe cortado por uma pose some junto com a passagem, em vez de sumir de uma vez.
            boolean punching = blow >= 0 && blow < 1 && (s.pose == BodyPose.NORMAL || blend < 1);
            if (s.pose == BodyPose.NORMAL && blend >= 1 && !punching && fly < 0.01f && Math.abs(lean) < 0.01f
                && run < 0.01f && dash < 0.01f && crouch < 0.01f && Math.abs(roll) < 0.01f) { super.setupAnim(p, swing, amount, age, headYaw, headPitch); return; }

            float attack = attackTime;
            if (punching || s.pose != BodyPose.NORMAL) attackTime = 0;
            // Correndo, o passo abre mais e os braços balançam mais alto.
            super.setupAnim(p, swing, amount * (1 - fly) * (1 + 0.22f * run * spd), age, headYaw, headPitch);
            attackTime = attack;

            float[] base = {rightArm.xRot, rightArm.yRot, rightArm.zRot, leftArm.xRot, leftArm.yRot, leftArm.zRot, rightLeg.xRot, rightLeg.zRot, leftLeg.xRot, leftLeg.zRot, body.yRot};
            if (fly > 0.01f) {
                float[] air = flight(base, lean, age);
                // Braço ocupado (batendo, mirando arco, usando escudo ou luneta) continua fazendo isso no ar.
                boolean swinging = !punching && attack > 0, swingRight = (p.swingingArm == InteractionHand.MAIN_HAND) == (p.getMainArm() == HumanoidArm.RIGHT);
                if (swinging && swingRight || busy(rightArmPose)) { air[RX] = base[RX]; air[RZ] = base[RZ]; }
                if (swinging && !swingRight || busy(leftArmPose)) { air[LX] = base[LX]; air[LZ] = base[LZ]; }
                mix(base, air, fly);
            }
            float pitch = headPitch * Mth.DEG_TO_RAD, yaw = Mth.clamp(headYaw, -50, 50) * Mth.DEG_TO_RAD;
            float[] now = angles(s.before, base, pitch, yaw, age, fly, charge);
            mix(now, angles(s.pose, base, pitch, yaw, age, fly, charge), ease);
            float tip = 0, lunge = 0;
            // O braço sai e volta com aceleração e freio suaves, sem quina no meio do golpe.
            if (punching) {
                float reach = blow < 0.2f ? smooth(blow / 0.2f) : blow < 0.6f ? 1 : smooth((1 - blow) / 0.4f);
                if (s.pose != BodyPose.NORMAL) reach *= 1 - ease;
                mix(now, blow(base, s.step, pitch, yaw), reach);
                boolean kick = s.step == ExperimentalNumbers.comboLength();
                if (kick) tip = -0.4f * reach;
                // O corpo avança junto com o golpe e volta junto; o chute vai mais longe.
                lunge = (kick ? 0.1f : 0.055f) * reach;
            }

            float gather = s.pose == BodyPose.CONCENTRANDO ? ease : s.before == BodyPose.CONCENTRANDO ? 1 - ease : 0;
            // Carregando ki, o corpo treme mais forte conforme a carga sobe, sem parar de respirar.
            if (gather > 0.01f) {
                float amp = 0.03f * (0.35f + charge / 40f) * gather * (1 - fly * 0.6f), w = Mth.sin(age * 3.7f) * amp, w2 = Mth.cos(age * 4.3f) * amp;
                now[RX] += w; now[LX] += w2; now[RY] += w * 0.5f; now[LY] -= w2 * 0.5f;
            }
            float free = (s.pose == BodyPose.NORMAL ? 1 : 1 - ease) * (1 - fly), dashNow = smooth(dash);
            // Esquiva: braços varridos para o lado oposto ao movimento, pernas em tesoura.
            if (dash > 0.01f) mix(now, dashPose(base, dir, age), dashNow);

            // Andar e correr: o tronco torce e balança com o passo; os braços chegam um pouco depois das pernas.
            float stepPhase = swing * 0.6662F, walk = Mth.clamp(amount, 0, 1), stride = 1 + 0.22f * run * spd;
            float walking = walk * (1 - fly) * free * (1 - dashNow), sway = 0;
            if (walking > 0.001f && !punching) {
                float trunk = stepPhase - 0.5f, sprint = run * spd;
                // O tronco acompanha o passo com atraso: torce para um lado e deita para o outro.
                sway = Mth.sin(trunk) * 0.045f * walking * (1 + 0.6f * sprint);
                now[TURN] += Mth.sin(trunk) * 0.14f * walking * (1 + 0.4f * sprint);
                if (attack <= 0 && !p.isUsingItem()) {
                    // Correndo, os braços sobem um pouco, como dobrados no cotovelo, e balançam mais alto.
                    float lift = 0.55f * sprint, amp = walk * (1 - fly) * stride, weight = free * (1 - dashNow);
                    if (!busy(rightArmPose)) now[RX] = Mth.lerp(weight, now[RX], Mth.cos(stepPhase + Mth.PI - ARM_LAG) * amp - lift);
                    if (!busy(leftArmPose)) now[LX] = Mth.lerp(weight, now[LX], Mth.cos(stepPhase - ARM_LAG) * amp - lift);
                }
            } else sway = 0;
            // Agachado: os braços fecham um pouco à frente; as pernas continuam as do passo.
            if (crouch > 0.01f && !punching) { float c = smooth(crouch) * free; now[RX] -= c * 0.3f; now[LX] -= c * 0.3f; }

            rightArm.xRot = now[RX]; rightArm.yRot = now[RY] + now[TURN]; rightArm.zRot = now[RZ];
            leftArm.xRot = now[LX]; leftArm.yRot = now[LY] + now[TURN]; leftArm.zRot = now[LZ];
            rightLeg.xRot = now[RLX]; rightLeg.zRot = now[RLZ]; leftLeg.xRot = now[LLX]; leftLeg.zRot = now[LLZ];
            // O ombro acompanha o giro do tronco, como no golpe do próprio Minecraft.
            body.yRot = now[TURN];
            float sin = Mth.sin(now[TURN]) * 5, cos = Mth.cos(now[TURN]) * 5;
            rightArm.z = sin; rightArm.x = -cos; leftArm.z = -sin; leftArm.x = cos;
            // Inclinado no voo, na corrida ou na esquiva, a cabeça continua olhando para onde o jogador mira.
            float tilt = lean + dashNow * DASH_LEAN * dir + run * spd * RUN_LEAN * (1 - fly);
            head.xRot = Mth.clamp(head.xRot - tilt * 0.85f, -1.5f, 1.4f);
            hat.copyFrom(head); jacket.copyFrom(body); rightSleeve.copyFrom(rightArm); leftSleeve.copyFrom(leftArm); rightPants.copyFrom(rightLeg); leftPants.copyFrom(leftLeg);

            float turn = tilt + tip;
            // A esquiva e o passo também deitam o tronco para o lado.
            float bank = roll + dir * 0.18f * dashNow + sway;
            // O corpo sobe um pouco no meio de cada passo.
            float bob = walking * 0.02f * (1 - Math.abs(Mth.sin(stepPhase)));
            at.translate(0, 0.75f + fly * 0.04f * Mth.sin(age * 0.12f) + gather * 0.03f * Mth.sin(age * 0.45f) + bob, 0);
            at.mulPose(Axis.XP.rotation(turn));
            if (Math.abs(bank) > 0.001f) at.mulPose(Axis.ZP.rotation(bank));
            at.translate(0, -0.75f, -lunge);
        }
    }

    private static boolean busy(HumanoidModel.ArmPose arm) { return arm != HumanoidModel.ArmPose.EMPTY && arm != HumanoidModel.ArmPose.ITEM; }

    /** Curva de 0 a 1 que começa e termina devagar. */
    private static float smooth(float t) { t = Mth.clamp(t, 0, 1); return t * t * (3 - 2 * t); }

    private static void mix(float[] a, float[] b, float t) { for (int i = 0; i < a.length; i++) a[i] = Mth.lerp(t, a[i], b[i]); }

    private static float[] flight(float[] v, float lean, float age) {
        float speed = Mth.clamp(lean / FULL_LEAN, 0, 1), drift = 0.05f * Mth.sin(age * 0.1f);
        float[] f = v.clone();
        // Parado, os braços ficam um pouco abertos; rápido, eles vão para trás e as pernas esticam.
        f[RX] = Mth.lerp(speed, 0.15f, 0.85f) + drift; f[LX] = Mth.lerp(speed, 0.15f, 0.85f) - drift;
        f[RZ] = Mth.lerp(speed, 0.32f, 0.14f); f[LZ] = -f[RZ];
        f[RLX] = Mth.lerp(speed, 0.12f, 0.28f) + drift * 0.6f; f[LLX] = Mth.lerp(speed, 0.5f, 0.62f) - drift * 0.6f;
        f[RLZ] = Mth.lerp(speed, 0.04f, 0.02f); f[LLZ] = -f[RLZ];
        return f;
    }

    /** Corpo esticado na direção da esquiva: braços seguem o impulso, pernas vão uma à frente da outra. */
    private static float[] dashPose(float[] v, float dir, float age) {
        float[] a = v.clone();
        float shake = 0.04f * Mth.sin(age * 1.3f);
        a[RX] = 0.95f * dir + shake; a[RY] = 0; a[RZ] = 0.16f;
        a[LX] = 0.95f * dir - shake; a[LY] = 0; a[LZ] = -0.16f;
        a[RLX] = 0.55f * dir; a[RLZ] = 0.05f;
        a[LLX] = -0.5f * dir; a[LLZ] = -0.05f;
        a[TURN] = 0;
        return a;
    }

    private static float[] angles(BodyPose pose, float[] v, float pitch, float yaw, float age, float fly, float charge) {
        float[] a = v.clone();
        float ahead = -Mth.HALF_PI + pitch, shake = 0.02f * Mth.sin(age * 1.9f);
        float load = Mth.clamp(charge / 40f, 0, 1);
        switch (pose) {
            case NORMAL -> { return a; }
            case DEFESA -> { arms(a, -1.75f, -0.72f, 0, -1.55f, 0.72f, 0); a[TURN] = 0; stance(a, -0.2f, 0.25f, fly); }
            case MAOS_NA_CINTURA -> { arms(a, 0.1f + shake, -0.35f, 0.05f, -0.85f + shake, 0.55f, 0); a[TURN] = 0.6f; stance(a, 0.4f, -0.4f, fly); }
            case MAO_A_FRENTE -> { arms(a, ahead, yaw + 0.25f, 0, 0.25f, 0, -0.3f); a[TURN] = -0.3f; stance(a, -0.25f, 0.3f, fly); }
            case DISPARO -> { arms(a, ahead + shake, yaw - 0.42f, 0, ahead - shake, yaw + 0.42f, 0); a[TURN] = 0; stance(a, 0.45f, -0.45f, fly); }
            case CONCENTRANDO -> {
                // Com a carga alta, os joelhos dobram devagar e os braços fecham mais perto do corpo.
                float bend = 0.1f + 0.12f * load, grip = 0.55f + 0.15f * load;
                arms(a, -0.1f + shake, 0, grip + shake, -0.1f - shake, 0, -grip + shake); a[TURN] = 0;
                a[RLX] = a[LLX] = bend; a[RLZ] = 0.2f + 0.04f * load; a[LLZ] = -a[RLZ];
            }
        }
        return a;
    }
    private static void arms(float[] a, float rx, float ry, float rz, float lx, float ly, float lz) { a[RX] = rx; a[RY] = ry; a[RZ] = rz; a[LX] = lx; a[LY] = ly; a[LZ] = lz; }
    /** Pernas abertas para a frente e para trás. Andando elas continuam andando; voando, ficam as do voo. */
    private static void stance(float[] a, float right, float left, float fly) {
        float still = (1 - fly) * (1 - Math.min(1, Math.abs(a[RLX]) * 3));
        a[RLX] = Mth.lerp(still, a[RLX], right); a[LLX] = Mth.lerp(still, a[LLX], left);
        a[RLZ] = Mth.lerp(still, a[RLZ], 0.08f); a[LLZ] = Mth.lerp(still, a[LLZ], -0.08f);
    }

    /** Direita, esquerda, direita cruzada e chute. */
    private static float[] blow(float[] v, int step, float pitch, float yaw) {
        float[] a = v.clone();
        float ahead = -Mth.HALF_PI + pitch;
        if (step >= ExperimentalNumbers.comboLength()) { arms(a, -0.5f, 0, 0.5f, -0.7f, 0, -0.4f); a[TURN] = 0.35f; a[RLX] = -1.75f; a[RLZ] = 0; a[LLX] = 0.35f; }
        else if (step == 2) { arms(a, -1.1f, -0.5f, 0, ahead, yaw - 0.35f, 0); a[TURN] = 0.5f; }
        else { arms(a, ahead, yaw + (step == 3 ? 0.35f : 0.45f), 0, -1.1f, 0.5f, 0); a[TURN] = step == 3 ? -0.75f : -0.5f; }
        return a;
    }
}