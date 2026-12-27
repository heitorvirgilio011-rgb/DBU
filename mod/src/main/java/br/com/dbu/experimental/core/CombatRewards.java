package br.com.dbu.experimental.core;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/** Quanto TP base cada inimigo derrotado rende, com teto a cada janela de tempo por jogador. */
public final class CombatRewards {
    private static final class Window { long start; long earned; }
    private final Map<UUID, Window> windows = new HashMap<>();

    /** 0 = teto da janela atingido ou dado inválido. */
    public long award(UUID player, double maxHealth, long now) {
        if (!(maxHealth > 0)) return 0;
        Window w = windows.computeIfAbsent(player, k -> { Window n = new Window(); n.start = now; return n; });
        if (now < w.start || now - w.start >= GameRules.DEFEAT_WINDOW_TICKS) { w.start = now; w.earned = 0; }
        long tp = Math.max(1, Math.min(GameRules.DEFEAT_MAX_TP, Math.round(maxHealth / GameRules.DEFEAT_HEALTH_PER_TP)));
        tp = Math.min(tp, GameRules.DEFEAT_WINDOW_TP - w.earned);
        w.earned += tp;
        return tp;
    }
    public void clear() { windows.clear(); }
}