package br.com.dbu.experimental.forge.story;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.phys.Vec3;

import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;

/**
 * Golpe especial de cada chefe da saga: avisa com partículas e som, trava a área e só então acerta, apenas o dono da luta.
 * O dano é um golpe comum do chefe, então defesa e esquiva de Fighting valem. Nada é gravado e nenhum bloco muda.
 */
public final class BossMoves {
    /** LINHA e CONE saem na direção do golpe; CRUZ são duas barras; ANEL poupa quem está colado no centro. */
    public enum Shape { LINHA, CONE, CIRCULO, ANEL, CRUZ }

    /**
     * size: comprimento ou raio. width: meia largura (LINHA, CRUZ), meio ângulo em graus (CONE) ou raio livre (ANEL).
     * atTarget: a área nasce onde o dono estava; senão, no chefe. reach: distância para começar. share: parte do dano do chefe.
     */
    private record Move(String name, String tip, Shape shape, boolean atTarget, double size, double width, double reach,
                        int windup, int rest, double share, SimpleParticleType dust, SoundEvent warn, SoundEvent blow) {}

    private static final Map<String, Move> MOVES = Map.of(
        "orcal_guarda_nivel", new Move("Golpe de Nível", "saia da linha", Shape.LINHA, false, 8, 1.2, 7,
            25, 100, 0.8, ParticleTypes.END_ROD, SoundEvents.ANVIL_PLACE, SoundEvents.ANVIL_LAND),
        "casco_bravo", new Move("Tranco do Casco", "corra para o lado", Shape.LINHA, false, 12, 1.6, 11,
            30, 120, 0.8, ParticleTypes.FLAME, SoundEvents.RAVAGER_ROAR, SoundEvents.GENERIC_EXPLODE),
        "aferidores_gemeos", new Move("Medida Marcada", "saia do círculo", Shape.CIRCULO, true, 2.5, 0, 10,
            25, 100, 0.6, ParticleTypes.SOUL_FIRE_FLAME, SoundEvents.EVOKER_PREPARE_ATTACK, SoundEvents.EVOKER_FANGS_ATTACK),
        "raiz_surda", new Move("Raízes Surdas", "afaste-se dela", Shape.CIRCULO, false, 5, 0, 5,
            30, 120, 0.8, ParticleTypes.HAPPY_VILLAGER, SoundEvents.ROOTS_BREAK, SoundEvents.ROOTED_DIRT_BREAK),
        "badalo_partido", new Move("Dobre Partido", "cole nele ou saia do anel", Shape.ANEL, false, 8, 2.5, 7,
            30, 120, 0.8, ParticleTypes.END_ROD, SoundEvents.BELL_BLOCK, SoundEvents.BELL_RESONATE),
        "sevo_aldra", new Move("Corte do Batedor", "vá para as costas dele", Shape.CONE, false, 6, 55, 5,
            25, 90, 0.75, ParticleTypes.FLAME, SoundEvents.ILLUSIONER_PREPARE_BLINDNESS, SoundEvents.PLAYER_ATTACK_SWEEP),
        "ilvane_torr", new Move("Cruz da Medida", "saia na diagonal", Shape.CRUZ, true, 6, 1.1, 14,
            30, 100, 0.75, ParticleTypes.SOUL_FIRE_FLAME, SoundEvents.BEACON_ACTIVATE, SoundEvents.TRIDENT_THUNDER));

    /** Folga antes do primeiro golpe, entre chefes diferentes e tolerância a um aviso que ficou para trás. */
    private static final int FIRST = 60, GAP = 30, STALE = 10;
    private static final double HEIGHT = 3;

    /** strikeAt 0 = sem golpe armado. Não guarda o chefe: a chave fraca some junto com ele. */
    private static final class State {
        long readyAt, strikeAt;
        Vec3 origin;
        double fx, fz;
    }
    private static final Map<Mob, State> STATES = new WeakHashMap<>();

    private BossMoves() {}

    public static void tick(ServerPlayer owner, List<Mob> bosses, long now) {
        // Cópia: o golpe pode derrubar o dono, e a saga esvazia a lista na mesma hora.
        List<Mob> all = List.copyOf(bosses);
        for (Mob boss : all) {
            if (!owner.isAlive() || owner.isSpectator()) return;
            if (!boss.isAlive() || boss.level() != owner.level()) continue;
            String role = Saga.role(boss);
            int slash = role.indexOf('/');
            Move move = slash < 0 ? null : MOVES.get(role.substring(0, slash));
            if (move == null) continue;
            State s = STATES.get(boss);
            if (s == null) {
                s = new State();
                // Os gêmeos não começam juntos.
                s.readyAt = now + FIRST + (long) GAP * all.indexOf(boss);
                STATES.put(boss, s);
            }
            if (s.strikeAt == 0) {
                if (now >= s.readyAt && !winding(all) && near(boss, owner, move.reach())) start(owner, boss, move, s, now);
                continue;
            }
            if (now < s.strikeAt) { warn(owner, move, s); continue; }
            boolean late = now > s.strikeAt + STALE;
            s.strikeAt = 0;
            s.readyAt = now + move.rest();
            for (Mob other : all) {
                State o = other == boss ? null : STATES.get(other);
                if (o != null) o.readyAt = Math.max(o.readyAt, now + GAP);
            }
            if (!late) strike(owner, boss, move, s);
        }
    }

    public static void clear(Mob boss) { STATES.remove(boss); }

    private static boolean winding(List<Mob> bosses) {
        for (Mob m : bosses) {
            State s = STATES.get(m);
            if (s != null && s.strikeAt != 0 && m.isAlive()) return true;
        }
        return false;
    }

    private static boolean near(Mob boss, ServerPlayer owner, double reach) {
        return Math.hypot(owner.getX() - boss.getX(), owner.getZ() - boss.getZ()) <= reach
            && Math.abs(owner.getY() - boss.getY()) <= HEIGHT && boss.hasLineOfSight(owner);
    }

    private static void start(ServerPlayer owner, Mob boss, Move move, State s, long now) {
        double dx = owner.getX() - boss.getX(), dz = owner.getZ() - boss.getZ(), len = Math.hypot(dx, dz);
        s.fx = len < 1e-3 ? 0 : dx / len;
        s.fz = len < 1e-3 ? 1 : dz / len;
        s.origin = move.atTarget() ? owner.position() : boss.position();
        s.strikeAt = now + move.windup();
        // O chefe para para armar o golpe: é a janela para sair, defender ou bater.
        boss.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, move.windup(), 6, false, false));
        owner.displayClientMessage(Component.literal(move.name() + ": " + move.tip() + ", defenda ou esquive!"), true);
        owner.serverLevel().playSound(null, boss.getX(), boss.getY(), boss.getZ(), move.warn(), SoundSource.HOSTILE, 2f, 0.8f);
        warn(owner, move, s);
    }

    private static void strike(ServerPlayer owner, Mob boss, Move move, State s) {
        Vec3 o = s.origin;
        owner.serverLevel().playSound(null, o.x, o.y, o.z, move.blow(), SoundSource.HOSTILE, 1.6f, 0.9f);
        warn(owner, move, s);
        owner.serverLevel().sendParticles(owner, ParticleTypes.CLOUD, true, o.x, o.y + 0.3, o.z, 20, move.size() / 3, 0.2, move.size() / 3, 0.05);
        if (Math.abs(owner.getY() - o.y) > HEIGHT || !boss.hasLineOfSight(owner)
            || !inside(move.shape(), move.size(), move.width(), owner.getX() - o.x, owner.getZ() - o.z, s.fx, s.fz)) return;
        // O golpe avisado não é engolido pelo soco comum de um instante antes.
        owner.invulnerableTime = 0;
        owner.hurt(owner.damageSources().mobAttack(boss), (float) (boss.getAttributeValue(Attributes.ATTACK_DAMAGE) * move.share()));
    }

    /** Regra pura: (dx, dz) é a posição do alvo a partir da origem e (fx, fz) a direção do golpe, de tamanho 1. */
    public static boolean inside(Shape shape, double size, double width, double dx, double dz, double fx, double fz) {
        double ahead = dx * fx + dz * fz, side = dz * fx - dx * fz, far = Math.hypot(dx, dz);
        return switch (shape) {
            case LINHA -> ahead >= -0.5 && ahead <= size && Math.abs(side) <= width;
            case CONE -> far <= size && (far < 0.8 || ahead / far >= Math.cos(Math.toRadians(width)));
            case CIRCULO -> far <= size;
            case ANEL -> far >= width && far <= size;
            case CRUZ -> Math.abs(ahead) <= size && Math.abs(side) <= width || Math.abs(side) <= size && Math.abs(ahead) <= width;
        };
    }

    // ---- aviso ----

    /** Contorno da área, repetido a cada passada enquanto o golpe está armado. */
    private static void warn(ServerPlayer owner, Move m, State s) {
        double size = m.size(), width = m.width();
        switch (m.shape()) {
            case LINHA -> {
                line(owner, m, s, -0.5, -width, size, -width);
                line(owner, m, s, -0.5, width, size, width);
                line(owner, m, s, size, -width, size, width);
            }
            case CONE -> {
                double half = Math.toRadians(width);
                line(owner, m, s, 0, 0, Math.cos(half) * size, Math.sin(half) * size);
                line(owner, m, s, 0, 0, Math.cos(half) * size, -Math.sin(half) * size);
                arc(owner, m, s, size, half);
            }
            case CIRCULO -> arc(owner, m, s, size, Math.PI);
            case ANEL -> { arc(owner, m, s, size, Math.PI); arc(owner, m, s, width, Math.PI); }
            case CRUZ -> {
                for (int i = -1; i <= 1; i += 2) for (int j = -1; j <= 1; j += 2) {
                    line(owner, m, s, i * width, j * width, i * size, j * width);
                    line(owner, m, s, i * width, j * width, i * width, j * size);
                }
                for (int i = -1; i <= 1; i += 2) {
                    line(owner, m, s, i * size, -width, i * size, width);
                    line(owner, m, s, -width, i * size, width, i * size);
                }
            }
        }
    }

    /** Pontos em coordenadas do golpe: a = à frente, b = para o lado. */
    private static void line(ServerPlayer owner, Move m, State s, double a0, double b0, double a1, double b1) {
        int steps = Math.max(1, (int) Math.ceil(Math.hypot(a1 - a0, b1 - b0) / 0.7));
        for (int i = 0; i <= steps; i++) dot(owner, m, s, a0 + (a1 - a0) * i / steps, b0 + (b1 - b0) * i / steps);
    }

    private static void arc(ServerPlayer owner, Move m, State s, double radius, double half) {
        int steps = Math.max(4, (int) Math.ceil(2 * half * radius / 0.8));
        for (int i = 0; i <= steps; i++) {
            double a = -half + 2 * half * i / steps;
            dot(owner, m, s, Math.cos(a) * radius, Math.sin(a) * radius);
        }
    }

    private static void dot(ServerPlayer owner, Move m, State s, double ahead, double side) {
        owner.serverLevel().sendParticles(owner, m.dust(), true, s.origin.x + s.fx * ahead - s.fz * side, s.origin.y + 0.2,
            s.origin.z + s.fz * ahead + s.fx * side, 1, 0, 0, 0, 0);
    }
}
