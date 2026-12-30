package br.com.dbu.experimental.core;

/** Valores apenas experimentais; EDITH, ORACLE e ATLAS deverão revisar antes do produto. */
public final class GameRules {
    public static final long MAX_TP = 1_000_000L;
    /** Ki de quem não tem nível nem classe. O máximo de cada jogador é AttributeLevels.maxKi(). */
    public static final int MAX_KI = 100;
    /** Maior Ki aceito num save; folga acima do que atributo e classe somam hoje. */
    public static final int KI_LIMIT = 1_000;
    public static final int MENTAL_START_KI = 10;
    public static final int MENTAL_REWARD_TP = 50;
    public static final int PHYSICAL_REWARD_TP = 20;
    public static final int QUEST_REWARD_TP = 150;
    public static final long MENTAL_COOLDOWN_TICKS = 20L * 60L;
    public static final long PHYSICAL_COOLDOWN_TICKS = 20L * 15L;
    public static final long KI_CHARGE_COOLDOWN_TICKS = 20L * 5L;
    public static final int PHYSICAL_EFFORT_NEEDED = 12;
    public static final long PHYSICAL_EFFORT_INTERVAL_TICKS = 5L;
    public static final long PHYSICAL_SESSION_TIMEOUT_TICKS = 20L * 45L;
    public static final int BLAST_KI = 20;
    public static final long BLAST_COOLDOWN_TICKS = 20L;
    public static final long MENTAL_STEP_INTERVAL_TICKS = 12L;
    public static final long MENTAL_SESSION_TIMEOUT_TICKS = 20L * 60L;
    public static final double EXPLORE_DISTANCE_SQUARED = 12.0 * 12.0;
    /** TP de luta: pouco por inimigo e com teto por janela, para não virar fazenda de monstros. */
    public static final int DEFEAT_HEALTH_PER_TP = 5, DEFEAT_MAX_TP = 40, DEFEAT_WINDOW_TP = 120;
    public static final long DEFEAT_WINDOW_TICKS = 20L * 60L * 5L;
    private GameRules() {}
}
