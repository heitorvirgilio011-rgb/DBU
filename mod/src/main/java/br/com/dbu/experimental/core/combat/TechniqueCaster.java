package br.com.dbu.experimental.core.combat;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.function.Predicate;
import java.util.function.ToDoubleFunction;

/** Aprendizado, carga, disparo e espera das técnicas de UM jogador. */
public final class TechniqueCaster {
    /** Dados para salvar. Espera em ticks restantes, para não depender do relógio do mundo. */
    public record Saved(Set<String> learned, Map<String, Long> cooldownRemaining) {
        public Saved { learned = Set.copyOf(learned); cooldownRemaining = Map.copyOf(cooldownRemaining); }
    }

    private final CombatState combat;
    private final Set<String> learned = new HashSet<>();
    private final Map<String, Long> readyAt = new HashMap<>();
    private TechniqueDefinition current;
    private long startedAt;

    public TechniqueCaster(CombatState combat) {
        if (combat == null) throw new IllegalArgumentException("combat null");
        this.combat = combat;
    }

    /** Só chamar por regra do servidor (mestre, missão), nunca por pacote direto do cliente. */
    public boolean learn(String id) { return TechniqueCatalog.find(id).isPresent() && learned.add(id); }
    public boolean knows(String id) { return id != null && learned.contains(id); }

    /** Começa a carga. Nada é cobrado aqui; o Ki é conferido só para avisar cedo. */
    public ActionResult begin(String id, long now, KiPool ki) {
        TechniqueDefinition t = TechniqueCatalog.find(id).orElse(null);
        if (t == null) return ActionResult.DADOS_INVALIDOS;
        if (!Ticks.valid(now)) return ActionResult.TICK_INVALIDO;
        if (!knows(id)) return ActionResult.BLOQUEADA;
        if (now < readyAt.getOrDefault(id, 0L)) return ActionResult.EM_ESPERA;
        if (ki.ki() < t.kiCost()) return ActionResult.KI_INSUFICIENTE;
        ActionResult started = combat.startCharge(now, t.weakness() == TechniqueWeakness.CARGA_FRAGIL);
        if (started.ok()) { current = t; startedAt = now; }
        return started;
    }

    /**
     * Solta a técnica. O lançador tenta criar o efeito no mundo e devolve verdadeiro só se conseguiu.
     * Ki e espera são cobrados apenas nesse caso. O lançador não deve gastar Ki.
     */
    public ActionResult release(long now, KiPool ki, Predicate<TechniqueDefinition> launcher) { return release(now, ki, launcher, t -> 1); }

    /** @param wait fração da espera da técnica, de 0 a 1: o domínio só encurta */
    public ActionResult release(long now, KiPool ki, Predicate<TechniqueDefinition> launcher, ToDoubleFunction<TechniqueDefinition> wait) {
        if (launcher == null || wait == null) return ActionResult.DADOS_INVALIDOS;
        if (current == null) return ActionResult.NAO_ATIVO;
        if (!Ticks.accepts(startedAt, now)) return ActionResult.TICK_INVALIDO;
        TechniqueDefinition t = current;
        boolean interrupted = !combat.isCharging();
        cancel();
        long held = now - startedAt;
        if (interrupted) return ActionResult.CARGA_INTERROMPIDA;
        if (held < t.chargeTicks()) return ActionResult.CARGA_CANCELADA;
        if (held > t.chargeTicks() + ExperimentalNumbers.CHARGE_HOLD_LIMIT_TICKS) return ActionResult.CARGA_EXPIRADA;
        if (ki.ki() < t.kiCost()) return ActionResult.KI_INSUFICIENTE;
        if (!launcher.test(t)) return ActionResult.DISPARO_RECUSADO;
        if (!ki.consume(t.kiCost())) throw new IllegalStateException("launcher changed Ki");
        readyAt.put(t.id(), now + Math.max(1, Math.min(t.cooldownTicks(), Math.round(t.cooldownTicks() * wait.applyAsDouble(t)))));
        return ActionResult.OK;
    }

    /** Chamar todo tick: limpa carga interrompida ou segurada por tempo demais. */
    public ActionResult tick(long now) {
        if (current == null) return ActionResult.NAO_ATIVO;
        if (!Ticks.accepts(startedAt, now)) return ActionResult.TICK_INVALIDO;
        if (!combat.isCharging()) { cancel(); return ActionResult.CARGA_INTERROMPIDA; }
        if (now - startedAt > current.chargeTicks() + ExperimentalNumbers.CHARGE_HOLD_LIMIT_TICKS) {
            cancel();
            return ActionResult.CARGA_EXPIRADA;
        }
        return ActionResult.OK;
    }

    /** Morte, saída, troca de dimensão ou desistência. Sem custo. */
    public void cancel() {
        if (current == null) return;
        current = null;
        combat.endCharge();
    }

    /** Técnica em carga agora, ou null. Pode diferir da selecionada se o jogador trocar durante a carga. */
    public TechniqueDefinition charging() { return current != null && combat.isCharging() ? current : null; }

    public long cooldownRemaining(String id, long now) { return Ticks.remaining(readyAt.getOrDefault(id, 0L), now); }

    public Saved save(long now) {
        if (!Ticks.valid(now)) throw new IllegalArgumentException("invalid tick");
        Map<String, Long> left = new HashMap<>();
        for (String id : readyAt.keySet()) if (cooldownRemaining(id, now) > 0) left.put(id, cooldownRemaining(id, now));
        return new Saved(learned, left);
    }

    /** Leitura estrita: dado inválido lança exceção e o save original deve ser preservado. */
    public static TechniqueCaster restore(CombatState combat, Saved saved, long now) {
        if (saved == null || !Ticks.valid(now)) throw new IllegalArgumentException("invalid technique save");
        TechniqueCaster c = new TechniqueCaster(combat);
        for (String id : saved.learned()) if (!c.learn(id)) throw new IllegalArgumentException("unknown technique " + id);
        saved.cooldownRemaining().forEach((id, left) -> {
            if (!c.knows(id) || left < 0 || left > TechniqueCatalog.find(id).orElseThrow().cooldownTicks())
                throw new IllegalArgumentException("invalid cooldown " + id);
            c.readyAt.put(id, now + left);
        });
        return c;
    }
}
