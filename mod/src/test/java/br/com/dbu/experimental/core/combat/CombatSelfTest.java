package br.com.dbu.experimental.core.combat;

import static br.com.dbu.experimental.core.combat.Check.*;
import static br.com.dbu.experimental.core.combat.ExperimentalNumbers.*;

import br.com.dbu.experimental.core.PlayerProfile;
import br.com.dbu.experimental.core.RaceId;

import java.util.Map;
import java.util.Set;

public final class CombatSelfTest {
    public static void main(String[] args) {
        combo(); guard(); dodge(); techniques(); techniqueEdges(); drain(); flight(); values(); release(); mastery(); powerLevel();
        finish("CombatSelfTest");
    }

    private static void release() {
        PowerRelease r = new PowerRelease();
        TestKi ki = new TestKi(100);
        near(r.damageMultiplier(), 1, "no normal o dano é o de antes");
        r.tick(0, ki, true);
        for (long t = 1; t <= 200; t++) r.tick(t, ki, true);
        that(r.percent() == RELEASE_NORMAL && ki.value == 100, "parado no normal não gasta Ki");
        r.hold(1);
        for (long t = 201; t <= 250; t++) r.tick(t, ki, true);
        that(r.percent() == RELEASE_MAX && !r.raising(), "sobe até o máximo");
        near(r.damageMultiplier(), RELEASE_MAX_DAMAGE, "dano no máximo");
        r.hold(0);
        int before = ki.value;
        for (long t = 251; t <= 350; t++) r.tick(t, ki, true);
        that(before - ki.value == 15, "no máximo gasta 3 Ki por segundo");
        r.tick(350, ki, true);
        that(r.percent() == RELEASE_MAX && before - ki.value == 15, "tick repetido não cobra");
        ki.value = 1;
        boolean fell = false;
        for (long t = 351; t <= 400; t++) fell |= r.tick(t, ki, true);
        that(fell && ki.value == 0 && r.percent() == RELEASE_NORMAL, "sem Ki volta ao normal");
        r.hold(1);
        for (long t = 401; t <= 430; t++) r.tick(t, ki, true);
        that(r.percent() == RELEASE_NORMAL, "sem Ki não passa do normal");
        r.hold(-1);
        for (long t = 431; t <= 500; t++) r.tick(t, ki, false);
        that(r.percent() == RELEASE_MIN && r.concealed(), "desce mesmo de mãos ocupadas e esconde a presença");
        near(r.damageMultiplier(), RELEASE_MIN_DAMAGE, "dano no mínimo");
        ki.value = 100;
        r.hold(1);
        r.tick(501, ki, false);
        that(r.percent() == RELEASE_MIN, "de mãos ocupadas não sobe");
        r.hold(Double.NaN);
        r.tick(502, ki, true);
        that(r.percent() == RELEASE_MIN, "lado inválido vale parado");
        r.hold(50);
        r.tick(100_000, ki, true);
        that(r.percent() == RELEASE_MIN + MAX_CATCHUP_TICKS, "pausa longa e valor exagerado não pulam para o máximo");
    }

    private static void mastery() {
        TechniqueDefinition t = TechniqueCatalog.LANCA_DA_MARE_ALTA;
        TechniqueMastery m = new TechniqueMastery();
        near(m.damageMultiplier(t.id()), 1, "sem domínio o dano é o de antes");
        for (int i = 0; i < 9; i++) that(!m.gain(t.id()), "ainda no nível zero");
        that(m.gain(t.id()) && m.level(t.id()) == 1, "dez acertos dão o primeiro nível");
        that(!m.gain("nada") && m.save().size() == 1, "técnica desconhecida não rende");
        for (int i = 0; i < 5000; i++) m.gain(t.id());
        that(m.points(t.id()) == TechniqueMastery.MAX_POINTS && m.level(t.id()) == MASTERY_MAX_LEVEL, "para no máximo");
        near(m.damageMultiplier(t.id()), 1.2, "dano no domínio máximo");
        near(m.cooldownMultiplier(t.id()), 0.8, "espera no domínio máximo");
        that(TechniqueMastery.restore(m.save()).points(t.id()) == TechniqueMastery.MAX_POINTS, "domínio volta do save");
        rejects(() -> TechniqueMastery.restore(Map.of("nada", 1)), "domínio de técnica desconhecida");
        rejects(() -> TechniqueMastery.restore(Map.of(t.id(), -1)), "domínio negativo");
        rejects(() -> TechniqueMastery.restore(Map.of(t.id(), TechniqueMastery.MAX_POINTS + 1)), "domínio acima do máximo");

        for (double wait : new double[] {0.8, 5}) {
            CombatState c = new CombatState();
            TechniqueCaster k = new TechniqueCaster(c);
            k.learn(t.id());
            k.begin(t.id(), 0, new TestKi(100));
            that(k.release(t.chargeTicks(), new TestKi(100), x -> true, x -> wait).ok()
                    && k.cooldownRemaining(t.id(), t.chargeTicks()) == Math.round(t.cooldownTicks() * Math.min(1, wait)), "domínio encurta e nunca alonga a espera");
        }
    }

    private static void powerLevel() {
        int base = PowerLevel.player(20, 1, 1, 1, 1);
        that(base == 160 && PowerLevel.player(20, 1, 1, 1, 1.3) == 208, "poder acompanha a liberação");
        that(PowerLevel.player(20, 1.4, 1, 1, 1) > base && PowerLevel.player(20, 1, 1, 0.8, 1) > base, "atributos aumentam o poder");
        that(PowerLevel.creature(20, 3) == 100 && PowerLevel.creature(20, -5) == 40, "poder de criatura");
        that(PowerLevel.creature(Double.NaN, 1) == 1 && PowerLevel.creature(1e300, 1) > 0, "valor absurdo não estoura");
    }

    private static void techniqueEdges() {
        TechniqueDefinition t = TechniqueCatalog.LANCA_DA_MARE_ALTA, f = TechniqueCatalog.FAGULHA_ERRANTE;
        CombatState c = new CombatState();
        TechniqueCaster k = new TechniqueCaster(c);
        k.learn(t.id());
        k.learn(f.id());
        TestKi ki = new TestKi(100);
        that(k.charging() == null, "nada em carga no começo");
        k.begin(t.id(), 100, ki);
        that(k.release(99, ki, x -> true) == ActionResult.TICK_INVALIDO && k.charging() == t, "tick voltando não perde a carga");
        that(k.release(100 + t.chargeTicks(), ki, null) == ActionResult.DADOS_INVALIDOS && k.charging() == t, "lançador nulo não perde a carga");
        long limit = 100 + t.chargeTicks() + CHARGE_HOLD_LIMIT_TICKS;
        that(k.release(limit, ki, x -> true).ok() && ki.value == 100 - t.kiCost(), "último tick segurando ainda dispara");
        that(k.cooldownRemaining(t.id(), limit) == t.cooldownTicks() && k.charging() == null && !c.isCharging(), "disparo encerra a carga e inicia a espera");

        int left = ki.value;
        that(k.begin(f.id(), limit + 1, ki).ok(), "espera de uma técnica não trava outra");
        k.cancel();
        k.cancel();
        that(k.release(limit + 5, ki, x -> true) == ActionResult.NAO_ATIVO && ki.value == left
                && k.cooldownRemaining(f.id(), limit + 5) == 0 && !c.isCharging(), "desistir não cobra Ki nem espera");
        k.begin(f.id(), limit + 10, ki);
        long late = limit + 10 + f.chargeTicks() + CHARGE_HOLD_LIMIT_TICKS + 1;
        that(k.release(late, ki, x -> true) == ActionResult.CARGA_EXPIRADA && ki.value == left
                && k.cooldownRemaining(f.id(), late) == 0, "soltar tarde demais não cobra, mesmo sem tick");

        long ready = limit + t.cooldownTicks();
        that(k.save(ready - 1).cooldownRemaining().get(t.id()) == 1L, "último tick da espera é salvo");
        that(k.save(ready).cooldownRemaining().isEmpty(), "espera vencida não vai para o save");
        TechniqueCaster full = TechniqueCaster.restore(new CombatState(),
                new TechniqueCaster.Saved(Set.of(t.id()), Map.of(t.id(), (long) t.cooldownTicks())), 0);
        that(full.cooldownRemaining(t.id(), 0) == t.cooldownTicks(), "espera cheia é aceita");
        rejects(() -> TechniqueCaster.restore(new CombatState(),
                new TechniqueCaster.Saved(Set.of(t.id()), Map.of(t.id(), t.cooldownTicks() + 1L)), 0), "espera um tick acima");
        rejects(() -> TechniqueCaster.restore(new CombatState(),
                new TechniqueCaster.Saved(Set.of(t.id()), Map.of(t.id(), -1L)), 0), "espera negativa");
        rejects(() -> TechniqueCaster.restore(new CombatState(),
                new TechniqueCaster.Saved(Set.of(f.id()), Map.of(t.id(), 1L)), 0), "espera de técnica não aprendida");

        long s = ready + 10;
        k.begin(t.id(), s, ki);
        c.stagger(s + 1);
        that(k.charging() == null && k.release(s + t.chargeTicks(), ki, x -> true) == ActionResult.CARGA_INTERROMPIDA
                && ki.value == left, "atordoar interrompe sem cobrar");
        k.begin(t.id(), s + 100, ki);
        c.receive(s + 101, 0, HitKind.GOLPE, false);
        that(k.charging() == t, "dano zero não desfaz carga frágil");
        rejects(() -> t.damageAgainst(null), "alvo nulo");
    }

    private static void drain() {
        KiDrain d = new KiDrain();
        TestKi ki = new TestKi(5);
        that(d.advance(500, MAX_CATCHUP_TICKS, ki) && ki.value == 5, "meio Ki fica guardado");
        that(d.advance(500, MAX_CATCHUP_TICKS, ki) && ki.value == 4, "a fração completa 1 Ki");

        d = new KiDrain();
        ki.value = 1;
        that(!d.advance(5000, MAX_CATCHUP_TICKS, ki) && ki.value == 0, "cobrança maior que o saldo zera sem ficar negativa");
        ki.value = 10;
        that(d.advance(1000, 1, ki) && ki.value == 10, "o que faltou pagar não vira dívida");
        rejects(() -> new KiDrain().advance(1, -1, new TestKi(1)), "ticks negativos");
        rejects(() -> new KiDrain().advance(1, MAX_CATCHUP_TICKS + 1, new TestKi(1)), "intervalo acima do máximo");

        PlayerProfile p = new PlayerProfile(RaceId.HUMANO);
        KiPool pool = KiPool.of(p);
        int all = p.ki();
        that(!pool.consume(all + 1) && !pool.consume(-1) && p.ki() == all, "consumo inválido não altera o perfil");
        that(pool.consume(all) && pool.ki() == 0, "consumo exato do saldo");
    }

    private static void combo() {
        CombatState c = new CombatState();
        long t = 0;
        for (int i = 1; i <= 4; i++) {
            CombatState.Strike s = c.strike(t, true);
            that(s.result().ok() && s.step() == i, "golpe " + i);
            near(s.damage(), comboDamage(i), "dano do golpe " + i);
            that(s.finisher() == (i == 4), "finalizador só no quarto");
            t += comboRecovery(i);
        }
        that(c.strike(t, true).step() == 1, "depois do quarto recomeça");

        c = new CombatState();
        c.strike(0, true);
        that(c.strike(0, true).result() == ActionResult.EM_ESPERA, "tick repetido não bate duas vezes");
        near(c.strike(comboRecovery(1), true).damage(), comboDamage(2) * RUSHED_DAMAGE_MULTIPLIER, "clique apressado enfraquece");
        c = new CombatState();
        c.strike(0, true);
        that(c.strike(comboRecovery(1) - 1, true).result() == ActionResult.EM_ESPERA, "um tick antes recusa");
        c = new CombatState();
        c.strike(0, true);
        that(c.strike(COMBO_WINDOW_TICKS, true).step() == 2, "último tick da janela continua");
        that(c.strike(COMBO_WINDOW_TICKS * 2 + 1, true).step() == 1, "um tick depois da janela recomeça");
        that(c.strike(3, true).result() == ActionResult.TICK_INVALIDO, "tick voltando é recusado");
        that(c.strike(-1, true).result() == ActionResult.TICK_INVALIDO, "tick negativo");
        that(c.strike(Long.MAX_VALUE, true).result() == ActionResult.TICK_INVALIDO, "tick gigante");

        c = new CombatState();
        c.strike(0, true);
        near(c.strike(10, false).damage(), 0, "errar não causa dano");
        that(c.strike(10 + MISS_RECOVERY_TICKS, true).step() == 1, "errar quebra o combo");
        c = new CombatState();
        c.strike(0, true);
        c.receive(1, 2, HitKind.AMBIENTE, false);
        that(c.strike(10, true).step() == 2, "dano ambiente não quebra combo");
        c.receive(11, 2, HitKind.GOLPE, true);
        that(c.strike(20, true).step() == 1, "levar golpe quebra combo");
    }

    private static void guard() {
        CombatState c = new CombatState();
        that(c.lowerGuard(0) == ActionResult.NAO_ATIVO, "baixar sem defender");
        that(c.raiseGuard(10).ok(), "defender");
        that(c.raiseGuard(10) == ActionResult.JA_ATIVO, "defender repetido");
        that(c.strike(10, true).result() == ActionResult.DEFENDENDO, "não ataca defendendo");
        CombatState.Hit h = c.receive(10 + PERFECT_BLOCK_TICKS - 1, 6, HitKind.GOLPE, true);
        that(h.perfect() && h.damage() == 0 && h.attackerStaggerTicks() == PERFECT_BLOCK_STAGGER_TICKS, "último tick perfeito");
        near(c.fatigue(), 0, "perfeito não cansa");
        h = c.receive(10 + PERFECT_BLOCK_TICKS, 4, HitKind.GOLPE, true);
        that(h.blocked() && !h.perfect(), "depois da janela é bloqueio comum");
        near(h.damage(), 4 * GUARD_DAMAGE_PASSED, "dano que passa");
        near(c.fatigue(), 4 * GUARD_FATIGUE_PER_DAMAGE, "fadiga");
        near(c.receive(15, 4, HitKind.GOLPE, false).damage(), 4, "pelas costas passa tudo");
        near(c.receive(15, 4, HitKind.AMBIENTE, true).damage(), 4, "ambiente ignora defesa");
        near(c.receive(15, 1000, HitKind.AMBIENTE, true).damage(), 1000, "vazio e /kill não são limitados");
        near(c.receive(100, 0, HitKind.GOLPE, true).damage(), 0, "dano zero");
        near(c.fatigue(), 4 * GUARD_FATIGUE_PER_DAMAGE, "não recupera defendendo");
        c.lowerGuard(100);
        c.raiseGuard(101);
        that(!c.receive(101, 1, HitKind.GOLPE, true).perfect(), "piscar a defesa não dá perfeito");
        c.lowerGuard(200);
        c.lowerGuard(400);
        near(c.fatigue(), 0, "fadiga recupera até zero");

        c = new CombatState();
        c.raiseGuard(0);
        double exact = GUARD_MAX_FATIGUE / GUARD_FATIGUE_PER_DAMAGE;
        h = c.receive(10, exact, HitKind.GOLPE, true);
        that(h.guardBroken() && !c.isGuarding(), "fadiga exata quebra a guarda");
        near(h.damage(), exact, "golpe que quebra passa inteiro");
        that(c.raiseGuard(10 + GUARD_BREAK_TICKS - 1) == ActionResult.GUARDA_QUEBRADA, "ainda quebrada");
        that(c.strike(10 + GUARD_BREAK_TICKS - 1, true).result() == ActionResult.GUARDA_QUEBRADA, "não ataca quebrado");
        that(c.raiseGuard(10 + GUARD_BREAK_TICKS).ok(), "volta a defender no tick exato");

        CombatState a = new CombatState();
        that(a.stagger(5), "atordoar");
        that(a.strike(5 + PERFECT_BLOCK_STAGGER_TICKS - 1, true).result() == ActionResult.ATORDOADO, "atordoado não ataca");
        that(a.strike(5 + PERFECT_BLOCK_STAGGER_TICKS, true).result().ok(), "atordoamento acaba");
        c = new CombatState();
        c.raiseGuard(0);
        that(c.receive(1, 3, HitKind.TECNICA, true).attackerStaggerTicks() == 0, "técnica à distância não atordoa o autor");
        near(c.receive(2, Double.NaN, HitKind.GOLPE, true).damage(), 0, "NaN não causa dano");
        near(c.receive(2, -5, HitKind.GOLPE, true).damage(), 0, "negativo não cura");
        near(c.receive(2, 1, null, true).damage(), 0, "tipo nulo");
        near(new CombatState().receive(-1, 5, HitKind.GOLPE, true).damage(), 5, "tick inválido não vira invulnerabilidade");
    }

    private static void dodge() {
        CombatState c = new CombatState();
        TestKi ki = new TestKi(DODGE_KI);
        that(c.dodge(0, ki).ok() && ki.value == 0, "Ki exato permite esquiva");
        that(c.dodge(0, new TestKi(99)) == ActionResult.EM_ESPERA, "tick repetido não esquiva de novo");
        that(c.strike(1, true).result() == ActionResult.ESQUIVANDO, "não ataca protegido");
        that(c.raiseGuard(1) == ActionResult.ESQUIVANDO, "não defende protegido");
        that(c.receive(DODGE_PROTECTION_TICKS - 1, 9, HitKind.GOLPE, true).dodged(), "último tick protegido");
        that(!c.isProtected(DODGE_PROTECTION_TICKS), "proteção acaba");
        near(c.receive(DODGE_PROTECTION_TICKS, 9, HitKind.GOLPE, true).damage(), 9, "depois recebe");
        ki.value = DODGE_KI - 1;
        that(c.dodge(DODGE_COOLDOWN_TICKS, ki) == ActionResult.KI_INSUFICIENTE && ki.value == DODGE_KI - 1, "falta 1 Ki: nada cobrado");
        ki.value = 50;
        that(c.dodge(DODGE_COOLDOWN_TICKS, ki).ok(), "recusa por Ki não gasta a espera");
        PlayerProfile p = new PlayerProfile(RaceId.HUMANO);
        that(new CombatState().dodge(0, KiPool.of(p)).ok() && p.ki() == 100 - DODGE_KI, "usa o Ki do perfil do núcleo");
    }

    private static void techniquesDoAnime() {
        that(TechniqueCatalog.all().stream().map(TechniqueDefinition::displayName).distinct().count() == 9, "nomes sem repetir");
        for (RaceId race : RaceId.PLAYABLE) that(TechniqueCatalog.affinity(race).size() == 3, "três técnicas combinam com " + race);
        that(TechniqueCatalog.affinity(null).isEmpty(), "sem raça não há desconto");
        TechniqueDefinition kame = TechniqueCatalog.KAMEHAMEHA, galick = TechniqueCatalog.GALICK_HO, genki = TechniqueCatalog.GENKI_DAMA;
        that(galick.chargeTicks() < kame.chargeTicks() && galick.kiCost() < kame.kiCost() && galick.damage() < kame.damage(), "galick é mais rápido e mais fraco");
        for (TechniqueDefinition t : TechniqueCatalog.all()) {
            that(t.kiCost() <= 100, t.id() + " cabe no Ki inicial");
            that(t == genki || t.damage() < genki.damage() && t.cooldownTicks() < genki.cooldownTicks(), "genki é a mais forte e a mais demorada");
        }
        near(TechniqueCatalog.TAIYOKEN.damageAgainst(new TargetContext(true, false, false)), 0, "defesa evita o clarão");
        that(BodyPose.charging(genki) == BodyPose.BRACOS_ERGUIDOS && BodyPose.charging(galick) == BodyPose.MAOS_NA_CINTURA && BodyPose.charging(TechniqueCatalog.KIENZAN) == BodyPose.BRACO_ERGUIDO, "poses de carga");
    }

    private static void techniques() {
        that(TechniqueCatalog.all().size() == 9, "nove técnicas");
        techniquesDoAnime();
        TechniqueDefinition kame = TechniqueCatalog.KAMEHAMEHA;
        that(kame.shape() == TechniqueShape.FEIXE_CONTINUO && kame.kiCost() <= 100 && kame.kiCost() > TechniqueCatalog.LANCA_DA_MARE_ALTA.kiCost()
                && kame.chargeTicks() > TechniqueCatalog.LANCA_DA_MARE_ALTA.chargeTicks(), "kamehameha custa mais Ki e carga que a lança");
        that(kame.damage() * 1.8 * MONCAO_DAMAGE / KAMEHAMEHA_PULSES <= MAX_DAMAGE_PER_HIT, "pulso no máximo não estoura o teto");
        that(TechniqueCatalog.all().stream().map(TechniqueDefinition::weakness).distinct().count() == 4, "todas as fraquezas em uso");
        TechniqueDefinition t = TechniqueCatalog.LANCA_DA_MARE_ALTA;
        CombatState c = new CombatState();
        TechniqueCaster k = new TechniqueCaster(c);
        TestKi ki = new TestKi(t.kiCost());
        that(k.begin(t.id(), 0, ki) == ActionResult.BLOQUEADA, "não aprendida");
        that(k.begin("nao_existe", 0, ki) == ActionResult.DADOS_INVALIDOS && k.begin(null, 0, ki) == ActionResult.DADOS_INVALIDOS, "id inválido");
        that(k.learn(t.id()) && !k.learn(t.id()) && !k.learn("x") && !k.learn(null), "aprender uma vez");
        that(k.begin(t.id(), -1, ki) == ActionResult.TICK_INVALIDO, "tick inválido");
        that(k.release(0, ki, x -> true) == ActionResult.NAO_ATIVO, "soltar sem carregar");
        k.begin(t.id(), 0, ki);
        that(ki.value == t.kiCost(), "carregar não cobra");
        that(k.begin(t.id(), 0, ki) == ActionResult.CARREGANDO, "carga repetida");
        that(c.strike(1, true).result() == ActionResult.CARREGANDO && c.raiseGuard(1) == ActionResult.CARREGANDO, "carregando não luta");
        boolean[] launched = {false};
        that(k.release(t.chargeTicks() - 1, ki, x -> launched[0] = true) == ActionResult.CARGA_CANCELADA && !launched[0] && ki.value == t.kiCost(), "cedo cancela sem custo");
        long at = 100;
        k.begin(t.id(), at, ki);
        that(k.release(at + t.chargeTicks(), ki, x -> false) == ActionResult.DISPARO_RECUSADO, "mundo recusou");
        that(ki.value == t.kiCost() && k.cooldownRemaining(t.id(), at + t.chargeTicks()) == 0, "recusa não cobra Ki nem espera");
        at = 200;
        k.begin(t.id(), at, ki);
        long fired = at + t.chargeTicks();
        that(k.release(fired, ki, x -> true).ok() && ki.value == 0, "Ki exato, carga exata: dispara e cobra");
        that(k.release(fired, ki, x -> true) == ActionResult.NAO_ATIVO, "soltar repetido não dispara de novo");
        ki.value = 100;
        that(k.begin(t.id(), fired + t.cooldownTicks() - 1, ki) == ActionResult.EM_ESPERA, "em espera");
        TechniqueCaster.Saved saved = k.save(fired + 10);
        TechniqueCaster r = TechniqueCaster.restore(new CombatState(), saved, 5);
        that(r.knows(t.id()) && r.cooldownRemaining(t.id(), 5) == t.cooldownTicks() - 10, "relog mantém espera, mesmo com outro relógio");
        that(k.begin(t.id(), fired + t.cooldownTicks(), ki).ok(), "espera termina no tick exato");
        long s = fired + t.cooldownTicks();
        c.receive(s + 1, 1, HitKind.AMBIENTE, false);
        that(c.isCharging(), "ambiente não interrompe");
        c.receive(s + 2, 1, HitKind.GOLPE, false);
        that(k.release(s + t.chargeTicks(), ki, x -> true) == ActionResult.CARGA_INTERROMPIDA && ki.value == 100, "fraqueza: dano interrompe sem cobrar");
        k.begin(t.id(), s + 100, ki);
        that(c.dodge(s + 101, ki).ok() && k.tick(s + 101) == ActionResult.CARGA_INTERROMPIDA, "esquiva cancela carga");
        k.begin(t.id(), s + 200, ki);
        long limit = s + 200 + t.chargeTicks() + CHARGE_HOLD_LIMIT_TICKS;
        that(k.tick(limit).ok() && k.tick(limit + 1) == ActionResult.CARGA_EXPIRADA && !c.isCharging(), "segurar demais expira");
        k.begin(t.id(), limit + 10, ki);
        ki.value = t.kiCost() - 1;
        that(k.release(limit + 10 + t.chargeTicks(), ki, x -> true) == ActionResult.KI_INSUFICIENTE && ki.value == t.kiCost() - 1, "Ki caiu durante a carga");
        that(k.begin(t.id(), limit + 300, ki) == ActionResult.KI_INSUFICIENTE && !c.isCharging(), "não começa sem Ki");

        TechniqueDefinition f = TechniqueCatalog.FAGULHA_ERRANTE;
        c = new CombatState(); k = new TechniqueCaster(c); k.learn(f.id()); ki.value = 50;
        k.begin(f.id(), 0, ki); c.receive(1, 1, HitKind.GOLPE, true);
        that(k.release(3, ki, x -> true).ok(), "outras cargas resistem a dano");
        near(TechniqueCatalog.FAGULHA_ERRANTE.damageAgainst(new TargetContext(true, false, false)), 0, "defesa apaga fagulha");
        near(TechniqueCatalog.DOBRE_DO_SINO_FUNDO.damageAgainst(new TargetContext(false, true, false)), 0, "pular evita o sino");
        near(TechniqueCatalog.SEMENTE_DO_MEIO_DIA.damageAgainst(new TargetContext(false, false, true)), 0, "sair da marca");
        near(t.damageAgainst(new TargetContext(true, true, true)), t.damage(), "lança não tem fuga posicional");
        for (TechniqueDefinition d : TechniqueCatalog.all()) near(d.damageAgainst(TargetContext.OPEN), d.damage(), d.id() + " em alvo aberto");
        rejects(() -> new TechniqueDefinition("abc", "A", "b", TechniqueShape.ONDA, 1, 0, 1, 1, 1, TechniqueWeakness.ALVO_NO_AR), "custo zero");
        rejects(() -> new TechniqueDefinition("abc", "A", "b", TechniqueShape.ONDA, 1, 1, 1, Double.NaN, 1, TechniqueWeakness.ALVO_NO_AR), "alcance NaN");
        rejects(() -> new TechniqueDefinition("Id Ruim", "A", "b", TechniqueShape.ONDA, 1, 1, 1, 1, 1, TechniqueWeakness.ALVO_NO_AR), "id ruim");
        rejects(() -> TechniqueCaster.restore(new CombatState(), new TechniqueCaster.Saved(Set.of("sumiu"), Map.of()), 0), "save com técnica desconhecida");
        rejects(() -> TechniqueCaster.restore(new CombatState(), new TechniqueCaster.Saved(Set.of(f.id()), Map.of(f.id(), 999_999L)), 0), "save com espera absurda");
    }

    private static void flight() {
        FlightState f = new FlightState();
        TestKi ki = new TestKi(FLIGHT_MIN_KI - 1);
        that(f.takeOff(0, ki, true) == ActionResult.KI_INSUFICIENTE && ki.value == FLIGHT_MIN_KI - 1, "sem Ki mínimo");
        ki.value = FLIGHT_MIN_KI;
        that(f.takeOff(0, ki, false) == ActionResult.NAO_PERMITIDO && ki.value == FLIGHT_MIN_KI, "servidor proíbe");
        that(f.takeOff(0, ki, true).ok() && ki.value == FLIGHT_MIN_KI - FLIGHT_TAKEOFF_KI, "Ki mínimo exato decola");
        that(f.takeOff(0, ki, true) == ActionResult.JA_ATIVO, "decolagem repetida");
        ki.value = CRUISE_KI_PER_SECOND;
        for (int t = 1; t <= 20; t++) {
            f.tick(t, ki, FlightState.Pace.CRUZEIRO, false, true, false);
            int before = ki.value;
            f.tick(t, ki, FlightState.Pace.CRUZEIRO, false, true, false);
            that(ki.value == before, "tick repetido não cobra");
            if (t == 19) that(f.phase() == FlightState.Phase.VOANDO && ki.value == 1, "ainda voa com 1 Ki");
        }
        that(ki.value == 0 && f.phase() == FlightState.Phase.POUSO_SEGURO, "Ki exato acaba em pouso seguro");
        that(f.preventsFallDamage(), "sem dano de queda");
        near(f.limitVerticalSpeed(-3), -SAFE_DESCENT_SPEED, "descida limitada");
        near(f.limitVerticalSpeed(0.1), 0.1, "subida intacta");
        near(f.limitVerticalSpeed(Double.NaN), -SAFE_DESCENT_SPEED, "velocidade NaN");
        that(FlightState.restore(f.saveLanding()).phase() == FlightState.Phase.POUSO_SEGURO, "relog no ar pousa");
        that(f.tick(21, ki, null, true, true, false) == FlightState.Phase.NO_CHAO && !f.preventsFallDamage(), "tocar o chão encerra");
        near(f.limitVerticalSpeed(-3), -3, "queda normal volta");

        ki.value = 100;
        f = new FlightState(); f.takeOff(0, ki, true);
        f.tick(100_000, ki, FlightState.Pace.RAPIDO, false, true, false);
        that(ki.value == 100 - FLIGHT_TAKEOFF_KI - FAST_KI_PER_SECOND, "pausa longa cobra no máximo 1 s");
        f.tick(5, ki, FlightState.Pace.RAPIDO, false, false, false);
        that(f.phase() == FlightState.Phase.VOANDO, "tick antigo ignorado");
        that(f.stop().ok() && f.stop() == ActionResult.NAO_ATIVO, "parar uma vez");
        that(f.tick(100_001, ki, null, false, true, true) == FlightState.Phase.NO_CHAO, "criativo ou elytra assume");
        f.takeOff(100_002, ki, true);
        that(f.tick(100_003, ki, null, false, false, false) == FlightState.Phase.POUSO_SEGURO, "perder permissão pousa");
        f.reset();
        that(!f.saveLanding(), "morte limpa pouso");
        that(FlightState.Pace.forSpeed(CRUISE_SPEED) == FlightState.Pace.CRUZEIRO && FlightState.Pace.forSpeed(CRUISE_SPEED + 0.01) == FlightState.Pace.RAPIDO
                && FlightState.Pace.forSpeed(Double.NaN) == FlightState.Pace.RAPIDO && FlightState.Pace.forSpeed(0) == FlightState.Pace.PAIRAR, "ritmo pela velocidade real");
    }

    private static void values() {
        near(DamageFormula.finalDamage(5, 1.35, 0.7), 4.725, "multiplicadores");
        near(DamageFormula.finalDamage(1e9, 2, 2), MAX_DAMAGE_PER_HIT, "limite por golpe");
        near(DamageFormula.finalDamage(Double.POSITIVE_INFINITY, 0, 1), 0, "infinito");
        near(DamageFormula.finalDamage(5, -1, 1), 0, "multiplicador negativo");
        for (int i = 1; i <= comboLength(); i++)
            if (i < comboLength()) that(comboRecovery(i) < COMBO_WINDOW_TICKS, "recuperação cabe na janela");
        rejects(() -> new KiDrain().advance(-1, 1, new TestKi(1)), "consumo negativo");
        that(!new KiDrain().advance(1000, 0, new TestKi(0)), "Ki zero já encerra");
        rejects(() -> KiPool.of(null), "perfil nulo");
        rejects(() -> new TechniqueCaster(null), "combate nulo");
    }
}
