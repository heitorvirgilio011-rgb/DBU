package br.com.dbu.experimental.core.form;

import static br.com.dbu.experimental.core.combat.ExperimentalNumbers.*;

import br.com.dbu.experimental.core.PlayerProfile;
import br.com.dbu.experimental.core.combat.ActionResult;
import br.com.dbu.experimental.core.combat.KiDrain;
import br.com.dbu.experimental.core.combat.KiPool;
import br.com.dbu.experimental.core.combat.Ticks;

import java.util.HashMap;
import java.util.Map;

/**
 * Transformação de UM jogador, no servidor. Uma forma por vez; a exaustão vale para todas.
 * O bônus existe apenas enquanto a fase é ATIVA e sai de modifiers().
 */
public final class FormMachine {
    /** masteryByUnlockedForm: a chave presente significa forma liberada. */
    public record Saved(Map<String, Integer> masteryByUnlockedForm, double strain, long exhaustionRemaining) {
        public Saved { masteryByUnlockedForm = Map.copyOf(masteryByUnlockedForm); }
    }

    private final Map<String, Integer> mastery = new HashMap<>();
    private final KiDrain drain = new KiDrain();
    private FormDefinition current;
    private boolean active;
    private long activeAt, lastTick = -1, exhaustedUntil, masteryTicks;
    private double strain;

    /** Libera se os requisitos foram cumpridos. Só chamar por regra do servidor. */
    public boolean unlock(String id, PlayerProfile profile) {
        FormDefinition f = FormCatalog.find(id).orElse(null);
        return f != null && f.fits(profile == null ? null : profile.race()) && f.requirements().metBy(profile)
                && (f.previous() == null || mastery(f.previous()) >= FORM_NEXT_MASTERY) && mastery.putIfAbsent(id, 0) == null;
    }

    /** Id da forma ligada ou ligando, ou vazio. É a única fonte: a forma escolhida na tela pode ser outra. */
    public String current() { return current == null ? "" : current.id(); }
    public boolean active() { return active; }

    public FormState state(String id, long now) {
        if (id == null || !mastery.containsKey(id)) return FormState.BLOQUEADA;
        if (current != null && current.id().equals(id)) return active ? FormState.ATIVA : FormState.ATIVANDO;
        return now < exhaustedUntil ? FormState.EXAUSTA : FormState.DISPONIVEL;
    }

    public ActionResult activate(String id, long now, KiPool ki) {
        FormDefinition f = FormCatalog.find(id).orElse(null);
        if (f == null) return ActionResult.DADOS_INVALIDOS;
        if (!Ticks.accepts(lastTick, now)) return ActionResult.TICK_INVALIDO;
        if (!mastery.containsKey(id)) return ActionResult.BLOQUEADA;
        if (current != null) return ActionResult.JA_ATIVO;
        if (now < exhaustedUntil) return ActionResult.EXAUSTO;
        if (ki.ki() <= f.activationKi()) return ActionResult.KI_INSUFICIENTE; // precisa sobrar Ki para manter
        settleIdle(now);
        current = f;
        active = false;
        activeAt = now + f.activationTicks();
        return ActionResult.OK;
    }

    private void settleIdle(long now) {
        if (lastTick >= 0) strain = Math.max(0, strain - (now - lastTick) * FORM_STRAIN_RECOVERY_PER_TICK);
        lastTick = now;
    }

    /**
     * Chamar todo tick. O custo de entrada é cobrado só quando a ativação termina.
     * @param inCombat houve luta recente; parado, a forma gasta Ki mas não ganha domínio
     * @return verdadeiro se a fase mudou e o cliente precisa ser avisado
     */
    public boolean tick(long now, KiPool ki, boolean inCombat) {
        if (!Ticks.accepts(lastTick, now)) return false;
        boolean wasExhausted = lastTick >= 0 && lastTick < exhaustedUntil;
        if (current == null) {
            settleIdle(now);
            return wasExhausted && now >= exhaustedUntil;
        }
        if (!active) {
            settleIdle(now);
            if (now < activeAt) return false;
            if (ki.ki() <= current.activationKi() || !ki.consume(current.activationKi())) { current = null; return true; }
            active = true;
            return true;
        }
        long elapsed = Ticks.elapsed(lastTick, now);
        lastTick = now;
        double discount = 1 - FORM_MASTERY_DISCOUNT * mastery(current.id()) / FORM_MAX_MASTERY;
        strain = Math.min(FORM_MAX_STRAIN, strain + current.strainPerTick() * discount * elapsed);
        boolean hasKi = drain.advance((int) Math.round(current.kiPerSecond() * 1000 * discount), elapsed, ki);
        if (inCombat) {
            masteryTicks += elapsed;
            int gained = (int) (masteryTicks / FORM_TICKS_PER_MASTERY);
            masteryTicks %= FORM_TICKS_PER_MASTERY;
            if (gained > 0) mastery.merge(current.id(), gained, (a, b) -> Math.min(FORM_MAX_MASTERY, a + b));
        }
        if (!hasKi || strain >= FORM_MAX_STRAIN) {
            exhaustedUntil = now + current.exhaustionTicks();
            clear();
            return true;
        }
        return false;
    }

    /** Saída voluntária, morte, logout ou troca de dimensão. Sempre remove o bônus. */
    public ActionResult end(long now) {
        if (current == null) return ActionResult.NAO_ATIVO;
        // Um tick inválido não pode impedir a remoção do bônus.
        long when = Ticks.accepts(lastTick, now) ? now : Math.max(0, lastTick);
        exhaustedUntil = when + exhaustionIfEnded();
        lastTick = when;
        clear();
        return ActionResult.OK;
    }

    /** Golpe forte recebido durante a ativação: desfaz sem cobrar Ki. */
    public boolean interruptActivation() {
        if (current == null || active) return false;
        clear();
        return true;
    }

    private void clear() { current = null; active = false; }

    private long exhaustionIfEnded() {
        if (!active || strain < FORM_SAFE_EXIT_STRAIN) return 0;
        return (long) Math.ceil(current.exhaustionTicks() * strain / FORM_MAX_STRAIN);
    }

    public FormModifiers modifiers(long now) {
        if (active) return current.modifiers();
        if (now < exhaustedUntil) return new FormModifiers(EXHAUSTED_DAMAGE, EXHAUSTED_TAKEN, EXHAUSTED_SPEED, true);
        return FormModifiers.NEUTRAL;
    }
    public int mastery(String id) { return mastery.getOrDefault(id, 0); }
    public double strain() { return strain; }
    public long exhaustionRemaining(long now) { return Ticks.remaining(exhaustedUntil, now); }

    /** Salvar com a forma ligada grava como se ela tivesse acabado agora: queda do servidor não vira vantagem. */
    public Saved save(long now) {
        if (!Ticks.valid(now)) throw new IllegalArgumentException("invalid tick");
        return new Saved(mastery, strain, current != null ? exhaustionIfEnded() : exhaustionRemaining(now));
    }

    /** Nunca volta transformado. Dado inválido lança exceção e o save original deve ser preservado. */
    public static FormMachine restore(Saved s, long now) {
        if (s == null || !Ticks.valid(now) || !Double.isFinite(s.strain()) || s.strain() < 0 || s.strain() > FORM_MAX_STRAIN)
            throw new IllegalArgumentException("invalid form save");
        long limit = FormCatalog.all().stream().mapToLong(FormDefinition::exhaustionTicks).max().orElse(0);
        if (s.exhaustionRemaining() < 0 || s.exhaustionRemaining() > limit) throw new IllegalArgumentException("invalid exhaustion");
        FormMachine m = new FormMachine();
        s.masteryByUnlockedForm().forEach((id, value) -> {
            if (FormCatalog.find(id).isEmpty() || value < 0 || value > FORM_MAX_MASTERY)
                throw new IllegalArgumentException("invalid form mastery " + id);
            m.mastery.put(id, value);
        });
        m.strain = s.strain();
        m.exhaustedUntil = now + s.exhaustionRemaining();
        m.lastTick = now;
        return m;
    }
}
