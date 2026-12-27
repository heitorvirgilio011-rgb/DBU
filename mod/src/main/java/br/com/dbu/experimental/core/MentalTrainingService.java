package br.com.dbu.experimental.core;

import br.com.dbu.experimental.core.custom.TrainingActivity;
import br.com.dbu.experimental.core.custom.TrainingConfig;
import br.com.dbu.experimental.core.custom.TrainingEffect;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/** Treino mental interativo: sem AFK, dano real, dimensão especial ou premiação por tick. */
public final class MentalTrainingService {
    public enum Action { RESPIRAR, VISUALIZAR, DEFENDER, ATACAR }
    public record Outcome(boolean success, boolean completed, String message) {}
    private static final Action[] ORDER = Action.values();
    private static final class Session {
        final long startTick;
        long lastActionTick;
        int nextStep;
        final TrainingEffect effect;
        Session(long now, TrainingEffect effect) { this.effect=effect; startTick=now; lastActionTick=now; }
    }
    private final Map<UUID, Session> sessions = new HashMap<>();

    public Outcome start(UUID player, PlayerProfile profile, long now) {
        return start(player, profile, now, TrainingConfig.DEFAULT.effect(TrainingActivity.MENTAL));
    }

    public Outcome start(UUID player, PlayerProfile profile, long now, TrainingEffect effect) {
        int cost = effect.kiCost(GameRules.MENTAL_START_KI);
        Session active = sessions.get(player);
        if (active != null && !expired(active, now)) return new Outcome(false,false,"Sessão mental já em andamento.");
        sessions.remove(player);
        if (!profile.mentalTrainingReady(now)) return new Outcome(false,false,"Treino mental em recarga.");
        if (!profile.consumeKi(cost)) return new Outcome(false,false,"Ki insuficiente (" + cost + " necessários).");
        sessions.put(player, new Session(now, effect));
        return new Outcome(true,false,"Concentração iniciada! Aguarde um instante e execute: /dbu mental respirar");
    }

    public Outcome act(UUID player, Action action, PlayerProfile profile, long now) { return act(player, action, profile, now, 99); }

    public Outcome act(UUID player, Action action, PlayerProfile profile, long now, int roll) {
        Session s = sessions.get(player);
        if (s == null) return new Outcome(false,false,"Nenhuma sessão ativa. /dbu mental iniciar");
        if (expired(s, now)) {
            sessions.remove(player);
            return new Outcome(false,false,"A visualização terminou por tempo excedido.");
        }
        if (action != ORDER[s.nextStep]) return new Outcome(false,false,"Ação incorreta! Próximo passo: " + ORDER[s.nextStep].name().toLowerCase(java.util.Locale.ROOT));
        if (now < s.lastActionTick || now - s.lastActionTick < GameRules.MENTAL_STEP_INTERVAL_TICKS)
            return new Outcome(false,false,"Concentre-se antes da próxima ação (aguarde alguns instantes).");
        s.lastActionTick = now;
        s.nextStep++;
        if (s.nextStep < ORDER.length) {
            return new Outcome(true,false,"Passo correto ("+s.nextStep+"/4)! Próximo: /dbu mental " + ORDER[s.nextStep].name().toLowerCase(java.util.Locale.ROOT));
        }
        sessions.remove(player);
        boolean ok = !s.effect.fails(roll);
        long base = s.effect.award(GameRules.MENTAL_REWARD_TP, 0).tp();
        profile.completeMentalTraining(now, base, s.effect.waitTicks(GameRules.MENTAL_COOLDOWN_TICKS), ok);
        if (!ok) return new Outcome(true,true,"Você perdeu a concentração no fim. Sem TP desta vez.");
        return new Outcome(true,true,"Treino mental concluído! +" + profile.race().scaleTp(base) + " TP e +1 maestria mental.");
    }

    /** Passo atual, de 0 a 3, ou -1 sem sessão. */
    public int step(UUID player) { Session s = sessions.get(player); return s == null ? -1 : s.nextStep; }
    public boolean isActive(UUID player) { return sessions.containsKey(player); }
    public boolean cancel(UUID player) { return sessions.remove(player) != null; }
    public void clear() { sessions.clear(); }

    private static boolean expired(Session s, long now) {
        return now < s.startTick || now - s.startTick > GameRules.MENTAL_SESSION_TIMEOUT_TICKS;
    }
}
