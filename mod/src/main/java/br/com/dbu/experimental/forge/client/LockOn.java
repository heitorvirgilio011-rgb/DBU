package br.com.dbu.experimental.forge.client;

import br.com.dbu.experimental.forge.DbuExperimentalMod;
import br.com.dbu.experimental.forge.net.DbuNet;
import net.minecraft.client.Minecraft;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.ClientPlayerNetworkEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/** Trava de mira: só vira a câmera do próprio jogador. Acerto e dano continuam no servidor, que também informa o poder do alvo. */
@Mod.EventBusSubscriber(modid = DbuExperimentalMod.MODID, value = Dist.CLIENT)
public final class LockOn {
    private static final double REACH = 32, KEEP = 40;
    /** Alvo atrás de uma parede por este tempo solta a trava. */
    private static final int HIDDEN_TICKS = 40;
    private static LivingEntity target;
    private static DbuNet.Sense sense;
    private static int hidden;
    private static long lastFrame;
    private LockOn() {}

    public static LivingEntity target() { return target; }
    /** Poder do alvo: negativo = escondido, 0 = o servidor ainda não respondeu. */
    static int power() { return target != null && sense != null && sense.entity() == target.getId() ? sense.power() : 0; }
    public static void onSense(DbuNet.Sense m) { sense = m; }

    public static void toggle(Minecraft mc) {
        if (target != null) { release(true); return; }
        Vec3 eye = mc.player.getEyePosition(), look = mc.player.getLookAngle();
        double best = 0;
        for (LivingEntity e : mc.level.getEntitiesOfClass(LivingEntity.class, mc.player.getBoundingBox().inflate(REACH), e -> valid(mc, e, REACH) && mc.player.hasLineOfSight(e))) {
            Vec3 to = aim(e, 1).subtract(eye);
            double facing = to.normalize().dot(look), score = facing - to.length() * 0.004;
            // Uns 30 graus em volta da mira; entre dois, ganha o mais centrado e perto.
            if (facing > 0.86 && score > best) { best = score; target = e; }
        }
        if (target == null) return;
        hidden = 0;
        lastFrame = 0;
        DbuNet.sendAct(DbuNet.Act.SENSE, String.valueOf(target.getId()), 0, 0);
    }
    private static void release(boolean tell) {
        if (target != null && tell) DbuNet.sendAct(DbuNet.Act.SENSE);
        target = null; sense = null;
    }
    private static boolean valid(Minecraft mc, LivingEntity e, double reach) {
        return e != mc.player && e.isAlive() && !e.isRemoved() && e.level() == mc.level && !e.isSpectator() && !e.isInvisibleTo(mc.player)
            && !(e instanceof ArmorStand) && !(e instanceof BossActors.Actor) && e.distanceTo(mc.player) <= reach;
    }
    private static Vec3 aim(LivingEntity e, float partial) { return e.getPosition(partial).add(0, e.getBbHeight() * 0.65, 0); }

    @SubscribeEvent public static void logout(ClientPlayerNetworkEvent.LoggingOut e) { release(false); }

    @SubscribeEvent public static void tick(TickEvent.ClientTickEvent e) {
        Minecraft mc = Minecraft.getInstance();
        if (e.phase != TickEvent.Phase.END || target == null) return;
        if (mc.player == null || mc.level == null) { release(false); return; }
        hidden = mc.player.hasLineOfSight(target) ? 0 : hidden + 1;
        if (!mc.player.isAlive() || !valid(mc, target, KEEP) || hidden > HIDDEN_TICKS) release(true);
    }

    /** Vira um pouco a cada quadro, na mesma velocidade com 30 ou 144 quadros por segundo. */
    @SubscribeEvent public static void frame(TickEvent.RenderTickEvent e) {
        Minecraft mc = Minecraft.getInstance();
        if (e.phase != TickEvent.Phase.START || target == null || mc.player == null) return;
        long now = System.nanoTime();
        double seconds = lastFrame == 0 ? 0 : Math.min(0.1, (now - lastFrame) / 1e9);
        lastFrame = now;
        if (mc.screen != null || mc.isPaused() || mc.getCameraEntity() != mc.player) return;
        Vec3 to = aim(target, e.renderTickTime).subtract(mc.player.getEyePosition(e.renderTickTime));
        double flat = to.horizontalDistance();
        // Colado, por cima ou por baixo do alvo o ângulo pula de lado a cada quadro.
        if (flat < 0.6) return;
        double follow = 1 - Math.exp(-12 * seconds);
        double yaw = Mth.wrapDegrees(Math.toDegrees(Math.atan2(-to.x, to.z)) - mc.player.getYRot());
        double pitch = -Math.toDegrees(Math.atan2(to.y, flat)) - mc.player.getXRot();
        mc.player.turn(yaw * follow / 0.15, pitch * follow / 0.15); // turn multiplica por 0,15, como no mouse
    }
}
