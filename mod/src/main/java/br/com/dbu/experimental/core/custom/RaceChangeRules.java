package br.com.dbu.experimental.core.custom;

import br.com.dbu.experimental.core.RaceId;

/**
 * Troca de raça como regra pura: só diz o que pode acontecer. Não altera PlayerProfile.
 * Valores experimentais, sujeitos ao balanceamento do fundador.
 */
public final class RaceChangeRules {
    public static final long COST_TP = 3_000L;
    public static final long COOLDOWN_TICKS = 20L * 60L * 60L * 2L;
    public static final long MIN_CONFIRM_TICKS = 20L * 2L;
    public static final long CONFIRM_TIMEOUT_TICKS = 20L * 30L;

    public enum Status {
        AWAITING_CONFIRMATION, APPROVED, CANCELLED, INVALID_INPUT, SAME_RACE, BUSY, COOLDOWN,
        NOT_ENOUGH_TP, NOTHING_PENDING, TOO_SOON, EXPIRED, DIFFERENT_REQUEST
    }
    /** Pedido à espera da segunda etapa. Fica só na memória do servidor. */
    public record Pending(RaceId from, RaceId target, long requestedTick) {}
    /** Só lastChangeTick (-1 = nunca trocou) precisa ser salvo. */
    public record State(long lastChangeTick, Pending pending) {
        public static final State NEW = new State(-1L, null);
        public State {
            if (lastChangeTick < -1L) throw new IllegalArgumentException("Data da última troca inválida.");
        }
        public static State restored(long lastChangeTick) { return new State(lastChangeTick, null); }
    }
    /** Dados lidos do servidor. busy: em combate, em sessão de treino ou em chefe de missão. */
    public record Context(RaceId race, long tp, boolean busy, long now) {}
    /** newRace e tpCost só vêm preenchidos em APPROVED. waitTicks só em COOLDOWN e TOO_SOON. */
    public record Result(Status status, State state, RaceId newRace, long tpCost, long waitTicks, String message) {
        public boolean approved() { return status == Status.APPROVED; }
    }

    private RaceChangeRules() {}

    /** Etapa 1. Um pedido novo substitui o anterior. */
    public static Result request(Context c, State state, RaceId target) {
        Checks.present(state);
        Result refusal = check(c, state, target);
        if (refusal != null) return refusal;
        return result(Status.AWAITING_CONFIRMATION, new State(state.lastChangeTick(), new Pending(c.race(), target, c.now())),
            "Trocar de " + c.race().display() + " para " + target.display() + " custa " + COST_TP + " TP. Confirme em até 30 segundos.");
    }

    /** Etapa 2. Repete todas as verificações, porque TP, raça e situação podem ter mudado. */
    public static Result confirm(Context c, State state, RaceId target) {
        Checks.present(state);
        Pending p = state.pending();
        if (p == null) return result(Status.NOTHING_PENDING, state, "Não há troca de raça para confirmar.");
        if (c == null || target == null) return result(Status.INVALID_INPUT, state, "Dados inválidos para a troca.");
        State cleared = State.restored(state.lastChangeTick());
        if (p.from() != c.race() || p.target() != target)
            return result(Status.DIFFERENT_REQUEST, cleared, "A confirmação não corresponde ao pedido. Comece de novo.");
        long elapsed = c.now() - p.requestedTick();
        if (c.now() < p.requestedTick() || elapsed > CONFIRM_TIMEOUT_TICKS)
            return result(Status.EXPIRED, cleared, "O pedido expirou. Comece de novo.");
        if (elapsed < MIN_CONFIRM_TICKS)
            return new Result(Status.TOO_SOON, state, null, 0L, MIN_CONFIRM_TICKS - elapsed, "Leia o aviso antes de confirmar.");
        Result refusal = check(c, state, target);
        if (refusal != null) return refusal;
        return new Result(Status.APPROVED, new State(c.now(), null), target, COST_TP, 0L, "Troca aprovada: " + target.display() + ".");
    }

    public static Result cancel(State state) {
        Checks.present(state);
        if (state.pending() == null) return result(Status.NOTHING_PENDING, state, "Não há troca de raça para cancelar.");
        return result(Status.CANCELLED, State.restored(state.lastChangeTick()), "Troca de raça cancelada.");
    }

    private static Result check(Context c, State state, RaceId target) {
        if (c == null || c.race() == null || target == null || c.tp() < 0 || c.now() < 0)
            return result(Status.INVALID_INPUT, state, "Dados inválidos para a troca.");
        if (c.race() == target) return result(Status.SAME_RACE, state, "Você já é dessa raça.");
        if (c.busy()) return result(Status.BUSY, state, "Termine o combate ou o treino antes de trocar de raça.");
        long last = state.lastChangeTick();
        // Relógio que voltou no tempo não libera troca antecipada (mesma escolha do PlayerProfile).
        long wait = last < 0 ? 0L : c.now() < last ? COOLDOWN_TICKS : COOLDOWN_TICKS - (c.now() - last);
        if (wait > 0) return new Result(Status.COOLDOWN, state, null, 0L, wait, "Aguarde para trocar de raça de novo.");
        if (c.tp() < COST_TP) return result(Status.NOT_ENOUGH_TP, state, "A troca custa " + COST_TP + " TP e você tem " + c.tp() + ".");
        return null;
    }
    private static Result result(Status status, State state, String message) {
        return new Result(status, state, null, 0L, 0L, message);
    }
}
