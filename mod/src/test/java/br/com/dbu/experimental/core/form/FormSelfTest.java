package br.com.dbu.experimental.core.form;

import br.com.dbu.experimental.core.combat.KiPool;
import static br.com.dbu.experimental.core.combat.Check.*;
import static br.com.dbu.experimental.core.combat.ExperimentalNumbers.*;

import br.com.dbu.experimental.core.PlayerProfile;
import br.com.dbu.experimental.core.RaceId;
import br.com.dbu.experimental.core.custom.*;
import br.com.dbu.experimental.core.combat.ActionResult;
import br.com.dbu.experimental.core.combat.Check.TestKi;

import java.util.Map;

public final class FormSelfTest {
    private static final FormDefinition F = FormCatalog.RAIZ_DE_BASALTO;
    private static final FormDefinition V = FormCatalog.VEU_DE_MONCAO;

    private static PlayerProfile profile(int mind, long tp, boolean done) {
        return PlayerProfile.restore("humano", tp, 100, mind, -1, -1, -1, done ? "COMPLETED" : "FIGHT",
                true, true, done, 0, 0, 0, "demo:world");
    }
    private static FormMachine ready() {
        return FormMachine.restore(new FormMachine.Saved(Map.of(F.id(), 0, V.id(), 0), 0, 0), 0);
    }

    public static void main(String[] args) {
        requirements(); lifecycle(); endings(); masteryAndSave(); lines();
        finish("FormSelfTest");
    }

    private static PlayerProfile of(RaceId race) {
        return PlayerProfile.restore(race.id(), 1000, 100, 100, -1, -1, -1, "COMPLETED", true, true, true, 0, 0, 0, "demo:world");
    }
    private static void lines() {
        java.util.Set<String> ids = new java.util.HashSet<>(), names = new java.util.HashSet<>();
        for (FormDefinition f : FormCatalog.all()) that(ids.add(f.id()) && names.add(f.race() + f.displayName()), "repetida " + f.id());
        for (RaceId race : RaceId.values()) {
            java.util.List<FormDefinition> line = FormCatalog.options(race);
            that(line.size() == 5 && line.get(3) == F && line.get(4) == V, "linha e formas de todos: " + race);
            FormMachine m = new FormMachine();
            for (int i = 0; i < 3; i++) {
                FormDefinition f = line.get(i);
                that(f.race() == race && f.tier() == i + 1 && (i == 0 ? f.previous() == null : f.previous().equals(line.get(i - 1).id())), "ordem " + f.id());
                that(f.activationKi() < 90 && f.kiPerSecond() > 0 && f.modifiers().damageTaken() < 1.05 && f.modifiers().damageTaken() > 0.5, "números " + f.id());
                if (i > 0) that(f.modifiers().damageDealt() > line.get(i - 1).modifiers().damageDealt() && f.kiPerSecond() > line.get(i - 1).kiPerSecond(), "mais forte e mais cara " + f.id());
                RaceId other = RaceId.values()[(race.ordinal() + 1) % RaceId.values().length];
                that(!m.unlock(f.id(), of(other)) && !f.missing(other, 100, 1000, true, 10_000).isEmpty(), "outra raça não desperta " + f.id());
                if (i > 0) {
                    that(!m.unlock(f.id(), of(race)) && f.missing(race, 100, 1000, true, m.mastery(f.previous())).contains("25% de domínio em " + line.get(i - 1).displayName()), "pulou degrau " + f.id());
                    m = FormMachine.restore(new FormMachine.Saved(Map.of(f.previous(), FORM_NEXT_MASTERY - 1), 0, 0), 0);
                    that(!m.unlock(f.id(), of(race)), "um ponto a menos " + f.id());
                    m = FormMachine.restore(new FormMachine.Saved(Map.of(f.previous(), FORM_NEXT_MASTERY), 0, 0), 0);
                }
                that(m.unlock(f.id(), of(race)) && f.missing(race, 100, 1000, true, FORM_NEXT_MASTERY).isEmpty(), "desperta " + f.id());
                // A aparência do jogador em qualquer extremo tem de aceitar a forma.
                for (int size : new int[]{0, 1}) {
                    Appearance a = Appearance.DEFAULT.withBody(size == 0 ? Appearance.MIN_HEIGHT : Appearance.MAX_HEIGHT, size == 0 ? Appearance.MIN_BUILD : Appearance.MAX_BUILD);
                    that(f.look().apply(a, race).outfit() == a.outfit(), "visual " + f.id());
                }
                Appearance bald = Appearance.DEFAULT.withHair(HairStyle.SEIXO, new Rgb(0));
                that(f.look().apply(bald, race).hair() == HairStyle.SEIXO, "careca continua careca " + f.id());
                that(f.look().apply(new AuraConfig(new Rgb(0), new Rgb(0), AuraShape.ANEIS_DE_ECO, 0)).intensity() == 0, "aura desligada " + f.id());
            }
        }
    }

    private static void requirements() {
        FormMachine m = new FormMachine();
        TestKi ki = new TestKi(100);
        that(FormCatalog.all().size() == 23, "duas de todos e três por raça");
        that(m.state(F.id(), 0) == FormState.BLOQUEADA && m.state(null, 0) == FormState.BLOQUEADA, "começa bloqueada");
        that(m.activate(F.id(), 0, ki) == ActionResult.BLOQUEADA, "não ativa bloqueada");
        that(m.activate("x", 0, ki) == ActionResult.DADOS_INVALIDOS && m.activate(null, 0, ki) == ActionResult.DADOS_INVALIDOS, "id inválido");
        that(!m.unlock(F.id(), profile(BASALTO_MIND - 1, BASALTO_TP, true)), "mente insuficiente");
        that(!m.unlock(F.id(), profile(BASALTO_MIND, BASALTO_TP - 1, true)), "TP insuficiente");
        that(!m.unlock(F.id(), profile(BASALTO_MIND, BASALTO_TP, false)), "missão pendente");
        that(!m.unlock(F.id(), null) && !m.unlock(null, null), "nulos");
        that(m.unlock(F.id(), profile(BASALTO_MIND, BASALTO_TP, true)), "requisitos exatos");
        that(!m.unlock(F.id(), profile(BASALTO_MIND, BASALTO_TP, true)), "liberar repetido");
        that(m.state(F.id(), 0) == FormState.DISPONIVEL, "disponível");
        that(F.requirements().missing(0, 0, false).equals("3 treinos mentais, 25 TP, O Caminho do Guerreiro")
                && F.requirements().missing(2, 25, true).equals("1 treino mental") && F.requirements().missing(3, 25, true).isEmpty(), "diz o que falta");
        FormMachine swap = ready();
        KiPool full = new KiPool() { public int ki() { return 100; } public boolean consume(int n) { return true; } };
        that(swap.current().isEmpty() && swap.activate(F.id(), 0, full).ok() && swap.current().equals(F.id()) && !swap.active(), "ligando já conta como atual");
        swap.tick(F.activationTicks(), full, false);
        that(swap.active() && swap.activate(V.id(), F.activationTicks(), full) == ActionResult.JA_ATIVO && swap.current().equals(F.id()), "uma forma por vez");
        that(swap.end(F.activationTicks()).ok() && swap.current().isEmpty() && swap.modifiers(F.activationTicks()).equals(FormModifiers.NEUTRAL), "sair zera a atual");
    }

    private static void lifecycle() {
        FormMachine m = ready();
        TestKi ki = new TestKi(F.activationKi());
        that(m.activate(F.id(), 0, ki) == ActionResult.KI_INSUFICIENTE, "Ki exato da entrada não sustenta");
        ki.value = F.activationKi() + 1;
        that(m.activate(F.id(), 0, ki).ok() && ki.value == F.activationKi() + 1, "ativar não cobra ainda");
        that(m.state(F.id(), 0) == FormState.ATIVANDO && m.modifiers(0).equals(FormModifiers.NEUTRAL), "ativando sem bônus");
        that(m.activate(V.id(), 0, ki) == ActionResult.JA_ATIVO, "uma forma por vez");
        that(!m.tick(F.activationTicks() - 1, ki, true), "um tick antes");
        that(m.tick(F.activationTicks(), ki, true) && ki.value == 1, "ativa no tick exato e cobra a entrada");
        that(m.state(F.id(), 40) == FormState.ATIVA && m.modifiers(40) == F.modifiers() && !m.modifiers(40).canFly(), "bônus e limite de voo");
        that(!m.tick(F.activationTicks(), ki, true) && ki.value == 1 && m.strain() == 0, "tick repetido não cobra");
        that(!m.tick(F.activationTicks() + 9, ki, true), "meio segundo quase");
        long end = F.activationTicks() + 10;
        that(m.tick(end, ki, true) && ki.value == 0, "Ki exato acaba");
        that(m.state(F.id(), end) == FormState.EXAUSTA && m.state(V.id(), end) == FormState.EXAUSTA, "exaustão vale para todas");
        that(m.modifiers(end).damageDealt() < 1, "exausto enfraquece");
        ki.value = 100;
        that(m.activate(F.id(), end + 1, ki) == ActionResult.EXAUSTO, "não ativa exausto");
        that(!m.tick(end + F.exhaustionTicks() - 1, ki, false), "último tick exausto");
        that(m.tick(end + F.exhaustionTicks(), ki, false), "avisa fim da exaustão");
        that(m.state(F.id(), end + F.exhaustionTicks()) == FormState.DISPONIVEL
                && m.modifiers(end + F.exhaustionTicks()).equals(FormModifiers.NEUTRAL), "volta ao normal");
    }

    /** Ativa e mantém por n ticks. */
    private static long run(FormMachine m, FormDefinition f, long ticks, boolean combat) {
        TestKi ki = new TestKi(100);
        m.activate(f.id(), 0, ki);
        long t = f.activationTicks();
        m.tick(t, ki, combat);
        for (long i = 0; i < ticks; i++) { ki.value = 100; m.tick(++t, ki, combat); }
        return t;
    }

    private static void endings() {
        FormMachine m = ready();
        long t = run(m, V, 10_000, false);
        that(m.state(V.id(), t) != FormState.ATIVA, "tensão máxima derruba mesmo com Ki cheio");
        m = ready();
        t = run(m, V, 100, false);
        that(m.end(t).ok() && m.state(V.id(), t) == FormState.DISPONIVEL && m.strain() > 0, "sair cedo evita exaustão e mantém tensão");
        that(m.end(t) == ActionResult.NAO_ATIVO, "encerrar repetido");
        m = ready();
        t = run(m, V, 300, false);
        FormMachine.Saved crash = m.save(t);
        that(crash.exhaustionRemaining() > 0, "autosave ativo já grava a exaustão");
        FormMachine back = FormMachine.restore(crash, 7);
        that(back.state(V.id(), 7) == FormState.EXAUSTA && back.modifiers(7).damageDealt() < 1, "relog nunca volta transformado");
        that(m.end(-5).ok() && m.modifiers(t).damageDealt() < 1, "tick inválido não impede remover bônus");
        that(m.exhaustionRemaining(t) == crash.exhaustionRemaining(), "saída e queda custam igual");

        m = ready();
        TestKi ki = new TestKi(100);
        m.activate(F.id(), 0, ki);
        that(m.interruptActivation() && !m.interruptActivation() && ki.value == 100, "interromper ativação não cobra");
        that(m.state(F.id(), 1) == FormState.DISPONIVEL, "pode tentar de novo");
        m.activate(F.id(), 1, ki);
        ki.value = F.activationKi();
        that(m.tick(1 + F.activationTicks(), ki, true) && ki.value == F.activationKi()
                && m.state(F.id(), 50) == FormState.DISPONIVEL, "Ki caiu durante a ativação: cancela sem cobrar");
        t = run(m = ready(), F, 5, false);
        that(!m.interruptActivation(), "forma ativa não cai por interrupção de ativação");
        that(m.activate(F.id(), Long.MAX_VALUE, ki) == ActionResult.TICK_INVALIDO, "tick gigante");
        ki.value = 100;
        double before = m.strain();
        m.tick(t + 1_000_000, ki, true);
        near(m.strain(), before + F.strainPerTick() * MAX_CATCHUP_TICKS, "pausa longa limitada");
        that(m.mastery(F.id()) <= MAX_CATCHUP_TICKS / FORM_TICKS_PER_MASTERY, "pausa longa não dá domínio de graça");
    }

    private static void masteryAndSave() {
        FormMachine m = ready();
        run(m, F, 200, false);
        that(m.mastery(F.id()) == 0, "parado não ganha domínio");
        m = ready();
        run(m, F, 200, true);
        that(m.mastery(F.id()) == 200 / FORM_TICKS_PER_MASTERY && m.mastery(V.id()) == 0, "domínio cresce com uso em combate");
        FormMachine novice = ready();
        FormMachine master = FormMachine.restore(new FormMachine.Saved(Map.of(F.id(), FORM_MAX_MASTERY), 0, 0), 0);
        run(novice, F, 200, false); run(master, F, 200, true);
        near(master.strain(), novice.strain() * (1 - FORM_MASTERY_DISCOUNT), "domínio reduz tensão");
        that(master.mastery(F.id()) == FORM_MAX_MASTERY, "domínio não passa do máximo");
        TestKi a = new TestKi(100), b = new TestKi(100);
        novice = ready(); master = FormMachine.restore(new FormMachine.Saved(Map.of(F.id(), FORM_MAX_MASTERY), 0, 0), 0);
        novice.activate(F.id(), 0, a); master.activate(F.id(), 0, b);
        for (int t = 1; t <= 240; t++) { novice.tick(t, a, false); master.tick(t, b, false); }
        that(a.value == 65 && b.value == 73, "custo por segundo com e sem domínio: " + a.value + "/" + b.value);

        FormMachine.Saved s = m.save(500);
        that(FormMachine.restore(s, 0).save(0).equals(s), "salvar e ler preserva");
        rejects(() -> FormMachine.restore(null, 0), "save nulo");
        rejects(() -> FormMachine.restore(new FormMachine.Saved(Map.of("sumiu", 1), 0, 0), 0), "forma desconhecida");
        rejects(() -> FormMachine.restore(new FormMachine.Saved(Map.of(F.id(), -1), 0, 0), 0), "domínio negativo");
        rejects(() -> FormMachine.restore(new FormMachine.Saved(Map.of(F.id(), FORM_MAX_MASTERY + 1), 0, 0), 0), "domínio excessivo");
        rejects(() -> FormMachine.restore(new FormMachine.Saved(Map.of(), Double.NaN, 0), 0), "tensão NaN");
        rejects(() -> FormMachine.restore(new FormMachine.Saved(Map.of(), 0, 999_999), 0), "exaustão absurda");
        rejects(() -> new FormModifiers(0, 1, 1, true), "multiplicador zero");
        rejects(() -> new FormRequirements(-1, 0, false), "requisito negativo");
    }
}
