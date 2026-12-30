package br.com.dbu.experimental.core.progression;

import br.com.dbu.experimental.core.GameRules;
import br.com.dbu.experimental.core.PlayerProfile;

import java.util.EnumMap;
import java.util.LinkedHashMap;
import java.util.Map;

/** Níveis de atributo de UM jogador. Todos os números são experimentais; a aprovação é do fundador. */
public final class AttributeLevels {
    public static final int MAX_LEVEL = 20;
    public static final long BASE_COST = 20L, COST_PER_LEVEL = 10L;
    public static final double STRIKE_PER_LEVEL = 0.04, TECHNIQUE_PER_LEVEL = 0.04, TAKEN_PER_LEVEL = 0.02;
    public static final int BASE_STAMINA = 100, STAMINA_PER_LEVEL = 5;
    /** Vida em pontos do Minecraft (2 = 1 coração). */
    public static final int HEALTH_PER_LEVEL = 2, KI_PER_LEVEL = 10;

    public enum Purchase { OK, PEDIDO_ANTIGO, NIVEL_MAXIMO, TP_INSUFICIENTE, DADOS_INVALIDOS }

    private final Map<Attribute, Integer> levels = new EnumMap<>(Attribute.class);
    private FighterClass fighterClass = FighterClass.NENHUMA;

    public FighterClass fighterClass() { return fighterClass; }
    /** Leitura do save. Para o jogador escolher, use choose(). */
    public AttributeLevels withClass(FighterClass c) { if (c == null) throw new IllegalArgumentException("no class"); fighterClass = c; return this; }

    /** O pedido diz o preço que o jogador via: a primeira escolha é grátis e a repetição de um pedido não vira troca paga. */
    public Purchase choose(FighterClass c, double seenPrice, PlayerProfile profile) {
        if (c == null || c == FighterClass.NENHUMA || profile == null || !Double.isFinite(seenPrice)) return Purchase.DADOS_INVALIDOS;
        long price = FighterClass.price(fighterClass);
        if (c == fighterClass || seenPrice != price) return Purchase.PEDIDO_ANTIGO;
        if (!profile.spendTp(price)) return Purchase.TP_INSUFICIENTE;
        fighterClass = c;
        return Purchase.OK;
    }

    public int level(Attribute a) { return levels.getOrDefault(a, 0); }
    /** Preço para sair deste nível e ir ao próximo. */
    public static long cost(int level) { return BASE_COST + COST_PER_LEVEL * level; }

    /** Preço somado de count níveis a partir deste. */
    public static long cost(int level, int count) { return count * BASE_COST + COST_PER_LEVEL * (count * (long) level + count * (count - 1L) / 2); }
    /** Quantos níveis este TP paga, sem passar do limite. */
    public static int affordable(int level, long tp) {
        int n = 0;
        while (level + n < MAX_LEVEL && cost(level, n + 1) <= tp) n++;
        return n;
    }

    /**
     * Compra um nível e desconta o TP do perfil. O pedido diz o nível que o jogador via na tela:
     * clique duplo ou pacote repetido chega com o nível antigo e não cobra de novo.
     */
    public Purchase buy(Attribute a, double seenLevel, PlayerProfile profile) { return buy(a, seenLevel, 1, profile); }

    /** Compra vários níveis de uma vez, tudo ou nada: nunca entrega menos do que o preço mostrado. */
    public Purchase buy(Attribute a, double seenLevel, double count, PlayerProfile profile) {
        if (a == null || profile == null || !Double.isFinite(seenLevel) || !(count >= 1 && count <= MAX_LEVEL) || count != Math.rint(count)) return Purchase.DADOS_INVALIDOS;
        int n = (int) count;
        int level = level(a);
        if (seenLevel != level) return Purchase.PEDIDO_ANTIGO;
        if (level + n > MAX_LEVEL) return Purchase.NIVEL_MAXIMO;
        if (!profile.spendTp(cost(level, n))) return Purchase.TP_INSUFICIENTE;
        levels.put(a, level + n);
        return Purchase.OK;
    }

    public double strikeMultiplier() { return (1 + STRIKE_PER_LEVEL * level(Attribute.FORCA)) * fighterClass.strike(); }
    public double techniqueMultiplier() { return (1 + TECHNIQUE_PER_LEVEL * level(Attribute.ESPIRITO)) * fighterClass.technique(); }
    public double takenMultiplier() { return (1 - TAKEN_PER_LEVEL * level(Attribute.RESISTENCIA)) * fighterClass.taken(); }
    public int maxStamina() { return BASE_STAMINA + STAMINA_PER_LEVEL * level(Attribute.VIGOR) + fighterClass.stamina(); }
    /** Quanto somar à vida máxima do Minecraft. */
    public int bonusHealth() { return HEALTH_PER_LEVEL * level(Attribute.VIDA) + fighterClass.health(); }
    public int maxKi() { return GameRules.MAX_KI + KI_PER_LEVEL * level(Attribute.KI) + fighterClass.ki(); }

    public Map<String, Integer> save() {
        Map<String, Integer> out = new LinkedHashMap<>();
        for (Attribute a : Attribute.values()) out.put(a.id(), level(a));
        return out;
    }
    /** Leitura estrita: dado inválido lança exceção e o save original deve ser preservado. */
    public static AttributeLevels restore(Map<String, Integer> saved) {
        if (saved == null) throw new IllegalArgumentException("no attributes");
        AttributeLevels out = new AttributeLevels();
        saved.forEach((id, level) -> {
            Attribute a = Attribute.find(id).orElseThrow(() -> new IllegalArgumentException("unknown attribute " + id));
            if (level == null || level < 0 || level > MAX_LEVEL) throw new IllegalArgumentException("invalid level " + id);
            out.levels.put(a, level);
        });
        return out;
    }
}
