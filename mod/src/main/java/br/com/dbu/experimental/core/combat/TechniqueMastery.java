package br.com.dbu.experimental.core.combat;

import static br.com.dbu.experimental.core.combat.ExperimentalNumbers.*;

import java.util.HashMap;
import java.util.Map;

/** Domínio de cada técnica de UM jogador: cresce acertando, no máximo um ponto por disparo. */
public final class TechniqueMastery {
    public static final int MAX_POINTS = pointsFor(MASTERY_MAX_LEVEL);
    private final Map<String, Integer> points = new HashMap<>();

    /** Pontos somados para chegar a este nível: 10, 30, 60, 100... */
    public static int pointsFor(int level) { return MASTERY_POINTS_STEP * level * (level + 1) / 2; }
    public static int levelOf(int points) {
        int level = 0;
        while (level < MASTERY_MAX_LEVEL && points >= pointsFor(level + 1)) level++;
        return level;
    }

    /** @return verdadeiro se subiu de nível */
    public boolean gain(String id) {
        if (TechniqueCatalog.find(id).isEmpty() || points(id) >= MAX_POINTS) return false;
        int before = level(id);
        points.merge(id, 1, Integer::sum);
        return level(id) > before;
    }
    public int points(String id) { return points.getOrDefault(id, 0); }
    public int level(String id) { return levelOf(points(id)); }
    public double damageMultiplier(String id) { return 1 + MASTERY_DAMAGE_PER_LEVEL * level(id); }
    public double cooldownMultiplier(String id) { return 1 - MASTERY_COOLDOWN_PER_LEVEL * level(id); }

    public Map<String, Integer> save() { return Map.copyOf(points); }
    /** Leitura estrita: dado inválido lança exceção e o save original deve ser preservado. */
    public static TechniqueMastery restore(Map<String, Integer> saved) {
        if (saved == null) throw new IllegalArgumentException("no mastery");
        TechniqueMastery out = new TechniqueMastery();
        saved.forEach((id, n) -> {
            if (TechniqueCatalog.find(id).isEmpty() || n == null || n < 0 || n > MAX_POINTS) throw new IllegalArgumentException("invalid mastery " + id);
            out.points.put(id, n);
        });
        return out;
    }
}
