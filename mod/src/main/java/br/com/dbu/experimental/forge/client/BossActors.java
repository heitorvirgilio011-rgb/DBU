package br.com.dbu.experimental.forge.client;

import br.com.dbu.experimental.core.combat.ExperimentalNumbers;
import br.com.dbu.experimental.core.story.SagaCast;
import br.com.dbu.experimental.forge.DbuExperimentalMod;
import br.com.dbu.experimental.forge.net.DbuNet;
import com.mojang.authlib.GameProfile;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.RemotePlayer;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.player.PlayerModelPart;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RenderLivingEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.util.HashMap;
import java.util.Map;

/**
 * Chefes da saga que são gente. O servidor continua com o monstro do Minecraft; no lugar dele o cliente desenha um ator
 * com o mesmo corpo, cabelo, roupa e golpes dos jogadores. O ator não existe no mundo: só copia o movimento do chefe.
 */
@Mod.EventBusSubscriber(modid = DbuExperimentalMod.MODID, value = Dist.CLIENT)
public final class BossActors {
    static final class Actor extends RemotePlayer {
        final ClientState.Shown shown;
        final BodyMotion.State motion = new BodyMotion.State();
        private final LivingEntity mob;
        private boolean swung, turning;
        /** Corpo de quem está parado: o giro é só daqui, o monstro no servidor não se mexe. */
        private float body, bodyBefore;

        Actor(ClientLevel level, LivingEntity mob, SagaCast.Role role) {
            super(level, new GameProfile(mob.getUUID(), "chefe"));
            this.mob = mob;
            shown = new ClientState.Shown(role.look(), role.race());
            body = bodyBefore = mob.yBodyRot;
        }
        @Override public ResourceLocation getSkinTextureLocation() { return ClientState.texture(shown); }
        /** LookTexture pinta braços de 4 pixels. Sem isto o Minecraft sorteia o modelo fino pelo número do monstro. */
        @Override public String getModelName() { return "default"; }
        @Override public boolean isModelPartShown(PlayerModelPart part) { return part != PlayerModelPart.CAPE; }
        @Override public Component getDisplayName() { return mob.getDisplayName(); }

        /** Acima do cabelo. */
        @Override public float getNameTagOffsetY() { return super.getNameTagOffsetY() + 0.3f; }

        /** Uma vez por tick: passos e golpes. */
        void follow() {
            walkAnimation.update(mob.walkAnimation.speed(), 1);
            if (mob.swinging && !swung) { motion.step = motion.step % ExperimentalNumbers.comboLength() + 1; motion.blowAt = mob.tickCount; }
            swung = mob.swinging;
            faceVisitor();
        }
        /** Quem não tem IA e vê o jogador chegar: o Mestre, Bento e Jussa. */
        private Player visitor() {
            Player near = Minecraft.getInstance().player;
            return mob instanceof Mob m && m.isNoAi() && near != null && near.distanceTo(mob) < 8 ? near : null;
        }
        private float toward(Player p) { return (float) Math.toDegrees(Math.atan2(mob.getX() - p.getX(), p.getZ() - mob.getZ())); }
        /** Uma vez por tick: passou de 40 graus, o corpo vira até ficar de frente; sem visita, volta ao lugar. */
        private void faceVisitor() {
            bodyBefore = body;
            Player near = visitor();
            float off = Mth.wrapDegrees((near == null ? mob.yBodyRot : toward(near)) - body);
            if (near == null || Math.abs(off) > 40) turning = true;
            else if (Math.abs(off) < 4) turning = false;
            if (turning) body += Mth.clamp(off * 0.25f, -9, 9);
        }
        /** A cada quadro: posição, giro, dor e queda. */
        void copy() {
            setPos(mob.getX(), mob.getY(), mob.getZ());
            xo = mob.xo; yo = mob.yo; zo = mob.zo; xOld = mob.xOld; yOld = mob.yOld; zOld = mob.zOld;
            setYRot(mob.getYRot()); yRotO = mob.yRotO; setXRot(mob.getXRot()); xRotO = mob.xRotO;
            yBodyRot = mob.yBodyRot; yBodyRotO = mob.yBodyRotO; yHeadRot = mob.yHeadRot; yHeadRotO = mob.yHeadRotO;
            tickCount = mob.tickCount; hurtTime = mob.hurtTime; hurtDuration = mob.hurtDuration; deathTime = mob.deathTime;
            // Sem IA, quem acompanha a visita é o desenho: a cabeça na hora e o corpo atrás dela.
            if (mob instanceof Mob m && m.isNoAi()) {
                yBodyRot = body; yBodyRotO = bodyBefore; yHeadRot = body; yHeadRotO = bodyBefore;
                Player near = visitor();
                if (near != null) {
                    float to = toward(near);
                    yHeadRot = body + Mth.clamp(Mth.wrapDegrees(to - body), -65, 65);
                    yHeadRotO = bodyBefore + Mth.clamp(Mth.wrapDegrees(to - bodyBefore), -65, 65);
                    double x = near.getX() - getX(), y = near.getEyeY() - mob.getEyeY(), z = near.getZ() - getZ();
                    setXRot(xRotO = (float) Mth.clamp(-Math.toDegrees(Math.atan2(y, Math.hypot(x, z))), -40, 40));
                }
            }
            setOnGround(mob.onGround());
            if (getMainHandItem() != mob.getMainHandItem()) setItemSlot(EquipmentSlot.MAINHAND, mob.getMainHandItem());
        }
    }
    /** Papel de cada chefe por perto, pelo número da entidade. */
    private static final Map<Integer, String> ROLES = new HashMap<>();
    private static final Map<Integer, Actor> ACTORS = new HashMap<>();
    private BossActors() {}

    public static void onBoss(DbuNet.Boss m) {
        ACTORS.remove(m.entity());
        if (SagaCast.role(m.role()) == null && !BossShapes.has(m.role())) ROLES.remove(m.entity()); else ROLES.put(m.entity(), m.role());
    }
    static void clear() { ROLES.clear(); ACTORS.clear(); }
    static Iterable<Actor> all() { return ACTORS.values(); }

    static void tick(Minecraft mc) {
        ROLES.keySet().removeIf(id -> mc.level.getEntity(id) == null);
        ACTORS.entrySet().removeIf(e -> mc.level.getEntity(e.getKey()) != e.getValue().mob);
        ACTORS.values().forEach(Actor::follow);
    }

    @SubscribeEvent public static void render(RenderLivingEvent.Pre<?, ?> e) {
        LivingEntity mob = e.getEntity();
        String role = ROLES.get(mob.getId());
        Minecraft mc = Minecraft.getInstance();
        if (role == null || mob instanceof Actor || mob.level() != mc.level || mob.isInvisible()) return;
        if (BossShapes.has(role)) {
            e.setCanceled(true);
            BossShapes.draw(role, mob, e.getPartialTick(), e.getPoseStack(), e.getMultiBufferSource(), e.getPackedLight());
            return;
        }
        Actor a = ACTORS.get(mob.getId());
        if (a == null || a.mob != mob) ACTORS.put(mob.getId(), a = new Actor(mc.level, mob, SagaCast.role(role)));
        a.copy();
        e.setCanceled(true);
        EntityRenderer<? super Actor> renderer = mc.getEntityRenderDispatcher().getRenderer(a);
        renderer.render(a, Mth.rotLerp(e.getPartialTick(), a.yRotO, a.getYRot()), e.getPartialTick(), e.getPoseStack(), e.getMultiBufferSource(), e.getPackedLight());
    }
}