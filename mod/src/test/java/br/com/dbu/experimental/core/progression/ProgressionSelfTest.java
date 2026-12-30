package br.com.dbu.experimental.core.progression;

import static br.com.dbu.experimental.core.combat.Check.*;
import static br.com.dbu.experimental.core.combat.ExperimentalNumbers.*;

import br.com.dbu.experimental.core.PlayerProfile;
import br.com.dbu.experimental.core.RaceId;
import br.com.dbu.experimental.core.combat.StaminaState;
import br.com.dbu.experimental.core.progression.AttributeLevels.Purchase;

import java.util.HashMap;
import java.util.Map;

public final class ProgressionSelfTest {
    public static void main(String[] args) {
        buying(); bulk(); combat(); effects(); saving(); stamina(); bodyAndClass();
        finish("ProgressionSelfTest");
    }
    private static PlayerProfile rich(long tp) { PlayerProfile p = new PlayerProfile(RaceId.SAIYAJIN); p.grantStoryTp(tp); return p; }

    private static void buying() {
        AttributeLevels a = new AttributeLevels();
        PlayerProfile p = rich(50);
        that(a.buy(Attribute.FORCA, 0, p) == Purchase.OK && p.tp() == 30 && a.level(Attribute.FORCA) == 1, "primeiro nível custa 20");
        that(a.buy(Attribute.FORCA, 0, p) == Purchase.PEDIDO_ANTIGO && p.tp() == 30, "pedido repetido não cobra");
        that(a.buy(Attribute.FORCA, 2, p) == Purchase.PEDIDO_ANTIGO && p.tp() == 30, "nível inventado não cobra");
        that(a.buy(Attribute.FORCA, 0.5, p) == Purchase.PEDIDO_ANTIGO, "nível quebrado");
        that(a.buy(Attribute.FORCA, Double.NaN, p) == Purchase.DADOS_INVALIDOS, "NaN");
        that(a.buy(null, 0, p) == Purchase.DADOS_INVALIDOS, "atributo desconhecido");
        that(a.buy(Attribute.FORCA, 1, p) == Purchase.OK && p.tp() == 0, "TP exato compra");
        that(a.buy(Attribute.VIGOR, 0, p) == Purchase.TP_INSUFICIENTE && a.level(Attribute.VIGOR) == 0, "sem TP não sobe");
        p = rich(1_000_000);
        long before = p.tp(), sum = 0;
        for (int i = 0; i < AttributeLevels.MAX_LEVEL; i++) { that(a.buy(Attribute.ESPIRITO, i, p) == Purchase.OK, "nível " + (i + 1)); sum += AttributeLevels.cost(i); }
        that(before - p.tp() == sum, "soma dos preços");
        that(a.buy(Attribute.ESPIRITO, AttributeLevels.MAX_LEVEL, p) == Purchase.NIVEL_MAXIMO && before - p.tp() == sum, "limite não cobra");
    }

    private static void bulk() {
        AttributeLevels a = new AttributeLevels();
        PlayerProfile p = rich(200);
        for (int from = 0; from < 20; from++) for (int n = 1; from + n <= 20; n++) {
            long sum = 0;
            for (int i = 0; i < n; i++) sum += AttributeLevels.cost(from + i);
            that(AttributeLevels.cost(from, n) == sum, "preço em lote " + from + "+" + n);
        }
        that(a.buy(Attribute.FORCA, 0, 5, p) == Purchase.OK && p.tp() == 0 && a.level(Attribute.FORCA) == 5, "cinco níveis custam 200");
        that(a.buy(Attribute.FORCA, 0, 5, p) == Purchase.PEDIDO_ANTIGO && p.tp() == 0, "lote repetido não cobra");
        p = rich(100);
        that(a.buy(Attribute.VIGOR, 0, 5, p) == Purchase.TP_INSUFICIENTE && p.tp() == 100 && a.level(Attribute.VIGOR) == 0, "lote é tudo ou nada");
        for (double bad : new double[]{0, -1, 1.5, 21, Double.NaN, Double.POSITIVE_INFINITY})
            that(a.buy(Attribute.VIGOR, 0, bad, p) == Purchase.DADOS_INVALIDOS && p.tp() == 100, "quantidade inválida " + bad);
        p = rich(1_000_000);
        that(a.buy(Attribute.FORCA, 5, 16, p) == Purchase.NIVEL_MAXIMO && p.tp() == 1_000_000, "lote não passa do limite");
        that(AttributeLevels.affordable(0, 200) == 5 && AttributeLevels.affordable(0, 199) == 4 && AttributeLevels.affordable(0, 19) == 0, "quanto o TP paga");
        that(AttributeLevels.affordable(18, 1_000_000) == 2 && AttributeLevels.affordable(20, 1_000_000) == 0, "máximo respeita o limite");
    }

    private static void combat() {
        br.com.dbu.experimental.core.CombatRewards r = new br.com.dbu.experimental.core.CombatRewards();
        java.util.UUID a = java.util.UUID.randomUUID(), b = java.util.UUID.randomUUID();
        that(r.award(a, 20, 0) == 4 && r.award(a, 1, 1) == 1 && r.award(a, 500, 2) == 40, "TP conforme a vida, com mínimo e teto");
        that(r.award(a, Double.NaN, 3) == 0 && r.award(a, 0, 3) == 0, "vida inválida não rende");
        long sum = 45;
        for (int i = 0; i < 50; i++) sum += r.award(a, 20, 10 + i);
        that(sum == br.com.dbu.experimental.core.GameRules.DEFEAT_WINDOW_TP, "teto da janela: " + sum);
        that(r.award(b, 20, 60) == 4, "teto é de cada jogador");
        that(r.award(a, 20, br.com.dbu.experimental.core.GameRules.DEFEAT_WINDOW_TICKS) == 4, "janela nova volta a render");
        PlayerProfile p = rich(0);
        that(p.earnCombatTp(10) == 12 && p.tp() == 12, "ritmo da raça vale na luta");
    }

    private static void effects() {
        AttributeLevels a = new AttributeLevels();
        near(a.strikeMultiplier(), 1, "sem nível, soco igual"); near(a.techniqueMultiplier(), 1, "técnica igual"); near(a.takenMultiplier(), 1, "dano recebido igual");
        that(a.maxStamina() == 100, "stamina base");
        a = AttributeLevels.restore(Map.of("forca", 20, "resistencia", 20, "vigor", 20, "espirito", 20));
        near(a.strikeMultiplier(), 1.8, "força máxima"); near(a.techniqueMultiplier(), 1.8, "espírito máximo"); near(a.takenMultiplier(), 0.6, "nunca invulnerável");
        that(a.maxStamina() == 200, "vigor máximo");
    }

    private static void saving() {
        AttributeLevels a = AttributeLevels.restore(Map.of("forca", 3, "vigor", 7));
        that(AttributeLevels.restore(a.save()).save().equals(a.save()), "salvar e ler");
        that(a.level(Attribute.ESPIRITO) == 0, "ausente vale zero");
        rejects(() -> AttributeLevels.restore(Map.of("forca", 21)), "acima do limite");
        rejects(() -> AttributeLevels.restore(Map.of("forca", -1)), "negativo");
        rejects(() -> AttributeLevels.restore(Map.of("sorte", 1)), "atributo de versão futura");
        Map<String, Integer> broken = new HashMap<>(); broken.put("forca", null);
        rejects(() -> AttributeLevels.restore(broken), "nulo");
        rejects(() -> AttributeLevels.restore(null), "sem dados");
    }

    private static void stamina() {
        StaminaState s = new StaminaState(100);
        that(s.spend(10, 100) && s.value() == 0, "gasta tudo");
        that(!s.spend(10, 1) && s.value() == 0, "não fica negativo");
        s.tick(10 + STAMINA_REST_TICKS); near(s.value(), 0, "descanso ainda não recupera");
        s.tick(11 + STAMINA_REST_TICKS); near(s.value(), STAMINA_RECOVERY_PER_TICK, "um tick depois recupera");
        s.tick(10_000); near(s.value(), 100, "para no limite");
        s.tick(5); near(s.value(), 100, "relógio voltando é ignorado");
        that(!s.spend(5, 1), "não gasta com relógio voltando");
        that(!s.spend(10_000, -5) && s.value() == 100, "gasto negativo não dá stamina");
        s.limit(150); near(s.value(), 100, "aumentar o limite não enche");
        s.limit(80); near(s.value(), 80, "limite menor corta");
        near(StaminaState.restore(12.5, 100).value(), 12.5, "volta com o que tinha");
        near(StaminaState.restore(500, 100).value(), 100, "save acima do limite é cortado");
        rejects(() -> StaminaState.restore(-1, 100), "negativa"); rejects(() -> StaminaState.restore(Double.NaN, 100), "NaN");
    }

    private static void bodyAndClass() {
        AttributeLevels a = new AttributeLevels();
        that(a.bonusHealth() == 0 && a.maxKi() == 100 && a.fighterClass() == FighterClass.NENHUMA, "save antigo fica igual");
        a = AttributeLevels.restore(Map.of("vida", 20, "ki", 20));
        that(a.bonusHealth() == 40 && a.maxKi() == 300, "vida e Ki no máximo");
        java.util.Set<String> ids = new java.util.HashSet<>();
        for (FighterClass c : FighterClass.values()) {
            that(ids.add(c.id()), "id repetido " + c.id());
            that(FighterClass.find(c.id()).isPresent() == (c != FighterClass.NENHUMA), "busca " + c.id());
            for (int level : new int[]{0, 20}) {
                AttributeLevels x = AttributeLevels.restore(Map.of("forca", level, "resistencia", level, "vigor", level, "espirito", level, "vida", level, "ki", level)).withClass(c);
                that(x.maxKi() > 0 && x.maxKi() <= br.com.dbu.experimental.core.GameRules.KI_LIMIT && x.bonusHealth() >= 0 && x.maxStamina() >= 100 && x.takenMultiplier() > 0.5, "limites de " + c.id());
            }
        }
        PlayerProfile p = rich(250);
        a = new AttributeLevels();
        that(a.choose(FighterClass.NENHUMA, 0, p) == Purchase.DADOS_INVALIDOS && a.choose(null, 0, p) == Purchase.DADOS_INVALIDOS && a.choose(FighterClass.GUERREIRO, Double.NaN, p) == Purchase.DADOS_INVALIDOS, "pedido inválido");
        that(a.choose(FighterClass.GUERREIRO, 0, p) == Purchase.OK && p.tp() == 250, "primeira é grátis");
        that(a.choose(FighterClass.GUERREIRO, 200, p) == Purchase.PEDIDO_ANTIGO && a.choose(FighterClass.ESPIRITUALISTA, 0, p) == Purchase.PEDIDO_ANTIGO && p.tp() == 250, "repetido não cobra");
        near(a.strikeMultiplier(), 1.15, "soco do Guerreiro"); that(a.maxKi() == 90, "Ki do Guerreiro");
        that(a.choose(FighterClass.ESPIRITUALISTA, 200, p) == Purchase.OK && p.tp() == 50, "troca paga");
        that(a.choose(FighterClass.GUERREIRO, 200, p) == Purchase.TP_INSUFICIENTE && a.fighterClass() == FighterClass.ESPIRITUALISTA && p.tp() == 50, "sem TP não troca");
        p.gainKi(500, 140); that(p.ki() == 140, "Ki ganho para no máximo");
        p.gainKi(10, 90); that(p.ki() == 140, "ganhar Ki nunca tira");
        that(!p.chargeKi(0, 140), "cheio não carrega");
        that(p.consumeKi(140) && p.chargeKi(0, 300) && p.ki() == 45, "carga é 15% do máximo");
        rejects(() -> p.chargeKi(1, 0), "máximo zero"); rejects(() -> p.gainKi(-1, 100), "ganho negativo");
    }
}
