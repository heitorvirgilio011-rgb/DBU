package br.com.dbu.experimental.core.combat;

import static br.com.dbu.experimental.core.combat.ExperimentalNumbers.*;

/** Fôlego de UM jogador para golpes e esquiva. Separado do Ki. Volta sozinho depois de um descanso curto. */
public final class StaminaState {
    private double value;
    private int max;
    private long lastTick = -1, restAt;

    public StaminaState(int max) { this(max, max); }
    private StaminaState(double value, int max) { this.value = value; this.max = max; }

    private boolean settle(long now) {
        if (!Ticks.accepts(lastTick, now)) return false;
        if (lastTick >= 0) value = Math.min(max, value + Math.max(0, now - Math.max(lastTick, restAt)) * STAMINA_RECOVERY_PER_TICK);
        lastTick = now;
        return true;
    }
    public void tick(long now) { settle(now); }
    public boolean has(long now, int amount) { return settle(now) && amount >= 0 && value >= amount; }
    /** Tudo ou nada. Gastar adia a recuperação. */
    public boolean spend(long now, int amount) {
        if (!has(now, amount)) return false;
        value -= amount;
        restAt = now + STAMINA_REST_TICKS;
        return true;
    }
    /** Comprar Vigor aumenta o limite, mas não enche a barra. */
    public void limit(int newMax) { max = newMax; value = Math.min(value, max); }

    public double value() { return value; }
    public int max() { return max; }

    /** Dado inválido lança exceção. Valor acima do limite atual é cortado. */
    public static StaminaState restore(double saved, int max) {
        if (!Double.isFinite(saved) || saved < 0) throw new IllegalArgumentException("invalid stamina");
        return new StaminaState(Math.min(saved, max), max);
    }
}
