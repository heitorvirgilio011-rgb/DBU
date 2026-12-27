package br.com.dbu.experimental.core;

import br.com.dbu.experimental.core.custom.TrainingActivity;
import br.com.dbu.experimental.core.custom.TrainingConfig;
import br.com.dbu.experimental.core.custom.TrainingEffect;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/** Treino físico com esforço real: pulos e golpes contam; ficar parado não rende TP. */
public final class PhysicalTrainingService {
    public enum Result { NONE, PROGRESS, COMPLETED, FAILED, EXPIRED }
    private static final class Session {
        final long startTick;
        long lastEffortTick;
        final TrainingEffect effect;
        int effort;
        Session(long now, TrainingEffect effect) {
            this.effect = effect; startTick = now; lastEffortTick = now; }
    }
    private final Map<UUID, Session> sessions = new HashMap<>();

    public boolean start(UUID player, PlayerProfile profile, long now) {
        return start(player, profile, now, TrainingConfig.DEFAULT.effect(TrainingActivity.PHYSICAL));
    }

    /** O efeito fica preso à sessão: trocar a opção no meio não muda o custo já escolhido. */
    public boolean start(UUID player, PlayerProfile profile, long now, TrainingEffect effect) {
        Session active = sessions.get(player);
        if (active != null && !expired(active, now)) return false;
        if (!profile.physicalTrainingReady(now)) return false;
        sessions.put(player, new Session(now, effect));
        return true;
    }

    public Result effort(UUID player, PlayerProfile profile, long now) { return effort(player, profile, now, 99); }

    /** roll: sorteio de 0 a 99 feito no servidor. */
    public Result effort(UUID player, PlayerProfile profile, long now, int roll) {
        Session s = sessions.get(player);
        if (s == null) return Result.NONE;
        if (expired(s, now)) { sessions.remove(player); return Result.EXPIRED; }
        if (now - s.lastEffortTick < GameRules.PHYSICAL_EFFORT_INTERVAL_TICKS) return Result.NONE;
        s.lastEffortTick = now;
        if (++s.effort < GameRules.PHYSICAL_EFFORT_NEEDED) return Result.PROGRESS;
        sessions.remove(player);
        boolean ok = !s.effect.fails(roll);
        if (!profile.physicalTraining(now, s.effect.award(GameRules.PHYSICAL_REWARD_TP, 0).tp(), s.effect.waitTicks(GameRules.PHYSICAL_COOLDOWN_TICKS), ok)) return Result.NONE;
        return ok ? Result.COMPLETED : Result.FAILED;
    }

    public int progress(UUID player) { Session s = sessions.get(player); return s == null ? 0 : s.effort; }
    public boolean isActive(UUID player) { return sessions.containsKey(player); }
    public boolean cancel(UUID player) { return sessions.remove(player) != null; }
    public void clear() { sessions.clear(); }

    private static boolean expired(Session s, long now) {
        return now < s.startTick || now - s.startTick > GameRules.PHYSICAL_SESSION_TIMEOUT_TICKS;
    }
}
