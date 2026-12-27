package br.com.dbu.experimental.core.combat;

import static br.com.dbu.experimental.core.combat.ExperimentalNumbers.*;

/**
 * Estado de luta de UM jogador, mantido só no servidor e nunca salvo.
 * O cliente pede; estes métodos decidem. Usar apenas na thread do servidor.
 */
public final class CombatState {
    /** step 0 quando nada saiu. damage é a base, antes de forma e atributos. */
    public record Strike(ActionResult result, int step, double damage, double knockback, boolean finisher) {}
    /** attackerStaggerTicks maior que zero: chamar stagger() no estado do atacante. */
    public record Hit(double damage, boolean dodged, boolean blocked, boolean perfect,
                      boolean guardBroken, long attackerStaggerTicks) {}

    private long lastTick = -1;
    private int comboStep;
    private long nextStrikeAt, comboExpiresAt = -1;
    private boolean rushed;
    private boolean guarding, perfectArmed;
    private long guardRaisedAt, perfectReadyAt, guardBrokenUntil;
    private double fatigue;
    private long protectedUntil, dodgeReadyAt, staggeredUntil;
    private boolean charging, fragileCharge;

    private boolean sync(long now) {
        if (!Ticks.accepts(lastTick, now)) return false;
        if (!guarding && lastTick >= 0) fatigue = Math.max(0, fatigue - (now - lastTick) * GUARD_RECOVERY_PER_TICK);
        lastTick = now;
        return true;
    }

    private static Strike refused(ActionResult why) { return new Strike(why, 0, 0, 0, false); }

    /** @param connected o servidor confirmou alvo vivo, alcance e linha de visão */
    public Strike strike(long now, boolean connected) {
        if (!sync(now)) return refused(ActionResult.TICK_INVALIDO);
        if (now < staggeredUntil) return refused(ActionResult.ATORDOADO);
        if (now < guardBrokenUntil) return refused(ActionResult.GUARDA_QUEBRADA);
        if (guarding) return refused(ActionResult.DEFENDENDO);
        if (charging) return refused(ActionResult.CARREGANDO);
        if (now < protectedUntil) return refused(ActionResult.ESQUIVANDO);
        if (now < nextStrikeAt) { rushed = true; return refused(ActionResult.EM_ESPERA); }
        boolean weak = rushed;
        rushed = false;
        if (!connected) {
            breakCombo();
            nextStrikeAt = now + MISS_RECOVERY_TICKS;
            return new Strike(ActionResult.OK, 0, 0, 0, false);
        }
        comboStep = comboStep > 0 && now <= comboExpiresAt ? comboStep + 1 : 1;
        int step = comboStep;
        boolean finisher = step == comboLength();
        nextStrikeAt = now + comboRecovery(step);
        comboExpiresAt = now + COMBO_WINDOW_TICKS;
        if (finisher) breakCombo();
        return new Strike(ActionResult.OK, step, comboDamage(step) * (weak ? RUSHED_DAMAGE_MULTIPLIER : 1),
                comboKnockback(step), finisher);
    }

    private void breakCombo() { comboStep = 0; comboExpiresAt = -1; }

    public ActionResult raiseGuard(long now) {
        if (!sync(now)) return ActionResult.TICK_INVALIDO;
        if (guarding) return ActionResult.JA_ATIVO;
        if (now < staggeredUntil) return ActionResult.ATORDOADO;
        if (now < guardBrokenUntil) return ActionResult.GUARDA_QUEBRADA;
        if (charging) return ActionResult.CARREGANDO;
        if (now < protectedUntil) return ActionResult.ESQUIVANDO;
        guarding = true;
        guardRaisedAt = now;
        perfectArmed = now >= perfectReadyAt;
        return ActionResult.OK;
    }

    public ActionResult lowerGuard(long now) {
        if (!sync(now)) return ActionResult.TICK_INVALIDO;
        if (!guarding) return ActionResult.NAO_ATIVO;
        dropGuard(now);
        return ActionResult.OK;
    }

    private void dropGuard(long now) {
        if (!guarding) return;
        guarding = false;
        perfectReadyAt = now + PERFECT_BLOCK_REARM_TICKS;
    }

    /** Esquivar baixa a defesa, cancela carga de técnica e serve de fuga após guarda quebrada. */
    public ActionResult dodge(long now, KiPool ki) {
        if (!sync(now)) return ActionResult.TICK_INVALIDO;
        if (now < staggeredUntil) return ActionResult.ATORDOADO;
        if (now < dodgeReadyAt) return ActionResult.EM_ESPERA;
        if (!ki.consume(DODGE_KI)) return ActionResult.KI_INSUFICIENTE;
        dropGuard(now);
        endCharge();
        breakCombo();
        protectedUntil = now + DODGE_PROTECTION_TICKS;
        dodgeReadyAt = now + DODGE_COOLDOWN_TICKS;
        return ActionResult.OK;
    }

    /** Recebe dano já calculado. Valor inválido vira dano zero, sem outros efeitos. */
    public Hit receive(long now, double damage, HitKind kind, boolean frontal) {
        if (!DamageFormula.validDamage(damage) || kind == null) return hit(0);
        if (kind == HitKind.AMBIENTE) return hit(damage); // sem limite: /kill e vazio precisam funcionar
        damage = Math.min(damage, MAX_DAMAGE_PER_HIT);
        // Relógio inválido não pode virar invulnerabilidade: o dano passa sem defesa.
        if (!sync(now)) return hit(damage);
        if (now < protectedUntil) return new Hit(0, true, false, false, false, 0);
        if (damage == 0) return hit(0);
        if (guarding && frontal) {
            if (perfectArmed && now - guardRaisedAt < PERFECT_BLOCK_TICKS)
                return new Hit(0, false, true, true, false, kind == HitKind.GOLPE ? PERFECT_BLOCK_STAGGER_TICKS : 0);
            fatigue = Math.min(GUARD_MAX_FATIGUE, fatigue + damage * GUARD_FATIGUE_PER_DAMAGE);
            if (fatigue < GUARD_MAX_FATIGUE)
                return new Hit(damage * GUARD_DAMAGE_PASSED, false, true, false, false, 0);
            dropGuard(now);
            guardBrokenUntil = now + GUARD_BREAK_TICKS;
            breakCombo();
            return new Hit(damage, false, false, false, true, 0);
        }
        breakCombo();
        if (fragileCharge) endCharge();
        return hit(damage);
    }

    private static Hit hit(double damage) { return new Hit(damage, false, false, false, false, 0); }

    /** Atordoa quem teve o golpe bloqueado com perfeição. */
    public boolean stagger(long now) {
        if (!sync(now)) return false;
        staggeredUntil = Math.max(staggeredUntil, now + PERFECT_BLOCK_STAGGER_TICKS);
        dropGuard(now);
        endCharge();
        breakCombo();
        return true;
    }

    ActionResult startCharge(long now, boolean fragile) {
        if (!sync(now)) return ActionResult.TICK_INVALIDO;
        if (charging) return ActionResult.CARREGANDO;
        if (now < staggeredUntil) return ActionResult.ATORDOADO;
        if (now < guardBrokenUntil) return ActionResult.GUARDA_QUEBRADA;
        if (guarding) return ActionResult.DEFENDENDO;
        if (now < protectedUntil) return ActionResult.ESQUIVANDO;
        charging = true;
        fragileCharge = fragile;
        return ActionResult.OK;
    }
    void endCharge() { charging = false; fragileCharge = false; }

    /** Consulta sem efeito; serve ao evento que cancela o ataque antes do dano. */
    public boolean isProtected(long now) { return Ticks.accepts(lastTick, now) && now < protectedUntil; }
    /** Defendendo, carregando, atordoado ou com a guarda quebrada: não dá para atacar. Consulta sem efeito. */
    public boolean handsBusy(long now) { return guarding || charging || now < staggeredUntil || now < guardBrokenUntil; }
    /** Atordoado ou de guarda quebrada. Consulta sem efeito. */
    public boolean isStunned(long now) { return now < staggeredUntil || now < guardBrokenUntil; }
    public boolean isGuarding() { return guarding; }
    public boolean isCharging() { return charging; }
    public double fatigue() { return fatigue; }
}
