package br.com.dbu.experimental.core.combat;

/**
 * EXPERIMENTAL: todos os números de combate, técnicas, formas e voo ficam aqui.
 * Nenhum valor é balanceamento final; a aprovação é do fundador.
 * Tempo em ticks (20 = 1 s). Dano em pontos de vida do Minecraft (2 = 1 coração).
 */
public final class ExperimentalNumbers {
    // Tempo
    public static final long TICKS_PER_SECOND = 20L;
    /** Maior tick aceito: impede estouro ao somar esperas. */
    public static final long MAX_TICK = 1L << 52;
    /** Uma pausa longa do servidor cobra e fortalece no máximo este intervalo. */
    public static final long MAX_CATCHUP_TICKS = 20L;
    public static final double MAX_DAMAGE_PER_HIT = 40.0;

    // Combo (índice 0 = primeiro golpe)
    private static final double[] COMBO_DAMAGE = {2.0, 2.0, 3.0, 5.0};
    private static final double[] COMBO_KNOCKBACK = {0.1, 0.1, 0.2, 1.1};
    private static final long[] COMBO_RECOVERY = {7L, 7L, 9L, 22L};
    /** O próximo golpe vale até este número de ticks depois do anterior, inclusive. */
    public static final long COMBO_WINDOW_TICKS = 24L;
    public static final long MISS_RECOVERY_TICKS = 16L;
    /** Quem tenta bater antes da hora tem o próximo golpe enfraquecido. */
    public static final double RUSHED_DAMAGE_MULTIPLIER = 0.7;

    // Defesa
    public static final long PERFECT_BLOCK_TICKS = 4L;
    public static final long PERFECT_BLOCK_REARM_TICKS = 20L;
    public static final long PERFECT_BLOCK_STAGGER_TICKS = 18L;
    public static final double GUARD_DAMAGE_PASSED = 0.25;
    public static final double GUARD_MAX_FATIGUE = 100.0;
    public static final double GUARD_FATIGUE_PER_DAMAGE = 8.0;
    public static final double GUARD_RECOVERY_PER_TICK = 0.8;
    public static final long GUARD_BREAK_TICKS = 40L;

    // Stamina
    public static final int STRIKE_STAMINA = 4, DODGE_STAMINA = 12;
    public static final long STAMINA_REST_TICKS = 20L;
    public static final double STAMINA_RECOVERY_PER_TICK = 1.0;
    /** Soco sem stamina ainda sai, mas fraco. */
    public static final double TIRED_DAMAGE_MULTIPLIER = 0.5;

    // Esquiva
    public static final int DODGE_KI = 8;
    public static final long DODGE_PROTECTION_TICKS = 6L;
    public static final long DODGE_COOLDOWN_TICKS = 30L;

    // Técnicas
    public static final long CHARGE_HOLD_LIMIT_TICKS = 60L;
    public static final int FAGULHA_CHARGE = 3, FAGULHA_KI = 6, FAGULHA_COOLDOWN = 14;
    public static final double FAGULHA_RANGE = 24.0, FAGULHA_DAMAGE = 3.0;
    public static final int LANCA_CHARGE = 40, LANCA_KI = 30, LANCA_COOLDOWN = 160;
    public static final double LANCA_RANGE = 32.0, LANCA_DAMAGE = 12.0;
    /** Feixe contínuo: o dano é o total, dividido em pulsos iguais para quem ficar nele até o fim. */
    public static final int KAMEHAMEHA_CHARGE = 50, KAMEHAMEHA_KI = 40, KAMEHAMEHA_COOLDOWN = 240;
    public static final double KAMEHAMEHA_RANGE = 32.0, KAMEHAMEHA_DAMAGE = 18.0, KAMEHAMEHA_HALF_WIDTH = 0.8;
    public static final int KAMEHAMEHA_PULSES = 6, KAMEHAMEHA_PULSE_TICKS = 4;
    public static final int SINO_CHARGE = 16, SINO_KI = 18, SINO_COOLDOWN = 100;
    public static final double SINO_RANGE = 5.0, SINO_DAMAGE = 6.0;
    public static final int SEMENTE_CHARGE = 24, SEMENTE_KI = 22, SEMENTE_COOLDOWN = 140;
    public static final double SEMENTE_RANGE = 16.0, SEMENTE_DAMAGE = 9.0;
    /** Atraso visível entre plantar a semente e ela estourar, e raio do estouro. */
    public static final int SEMENTE_FUSE_TICKS = 30;
    public static final double SEMENTE_BURST_RADIUS = 3.0;

    /** Mais rápido e mais barato que o Kamehameha, com menos dano. Pulsos e largura são os mesmos. */
    public static final int GALICK_CHARGE = 38, GALICK_KI = 34, GALICK_COOLDOWN = 220;
    public static final double GALICK_RANGE = KAMEHAMEHA_RANGE, GALICK_DAMAGE = 15.0;
    public static final int KIENZAN_CHARGE = 30, KIENZAN_KI = 28, KIENZAN_COOLDOWN = 160;
    public static final double KIENZAN_RANGE = 36.0, KIENZAN_DAMAGE = 11.0, KIENZAN_SPEED = 1.4, KIENZAN_RADIUS = 0.7;
    /** Quase não fere: serve para abrir distância ou preparar outro golpe. */
    public static final int TAIYOKEN_CHARGE = 14, TAIYOKEN_KI = 20, TAIYOKEN_COOLDOWN = 300, TAIYOKEN_BLIND_TICKS = 60;
    public static final double TAIYOKEN_RANGE = 10.0, TAIYOKEN_DAMAGE = 1.0;
    public static final int GENKI_CHARGE = 100, GENKI_KI = 75, GENKI_COOLDOWN = 900;
    public static final double GENKI_RANGE = 48.0, GENKI_DAMAGE = 28.0, GENKI_SPEED = 0.7, GENKI_RADIUS = 1.9, GENKI_BURST_RADIUS = 5.0;
    /** Desconto no TP das três técnicas que combinam com a raça. */
    public static final double AFFINITY_DISCOUNT = 0.3;

    // Formas: regras comuns
    public static final double FORM_MAX_STRAIN = 100.0;
    public static final double FORM_STRAIN_RECOVERY_PER_TICK = 0.05;
    /** Sair a partir desta tensão causa exaustão proporcional. */
    public static final double FORM_SAFE_EXIT_STRAIN = 50.0;
    public static final int FORM_MAX_MASTERY = 10_000;
    /** Ticks ativos EM COMBATE para ganhar 1 ponto de domínio: 25% em cerca de 10 minutos de luta transformado. */
    public static final long FORM_TICKS_PER_MASTERY = 5L;
    /** Domínio na forma anterior que libera a próxima da linha: 25%. */
    public static final int FORM_NEXT_MASTERY = FORM_MAX_MASTERY / 4;
    /** Com domínio máximo, custo por segundo e tensão caem nesta fração. */
    public static final double FORM_MASTERY_DISCOUNT = 0.4;
    public static final double EXHAUSTED_DAMAGE = 0.85, EXHAUSTED_TAKEN = 1.1, EXHAUSTED_SPEED = 0.85;

    // Formas de raça, da primeira à terceira. O jeito de cada raça soma-se em FormCatalog.
    public static final int[] LINE_MIND = {2, 5, 8}, LINE_TP = {50, 150, 300};
    public static final int[] LINE_ACTIVATION_TICKS = {30, 35, 40}, LINE_ACTIVATION_KI = {15, 25, 40}, LINE_KI_PER_SECOND = {3, 5, 8};
    public static final double[] LINE_STRAIN_PER_TICK = {0.10, 0.14, 0.20};
    public static final int[] LINE_EXHAUSTION_TICKS = {400, 500, 700};
    public static final double[] LINE_DAMAGE = {1.20, 1.40, 1.65}, LINE_TAKEN = {0.95, 0.90, 0.85}, LINE_SPEED = {1.10, 1.15, 1.20};

    // Forma Raiz de Basalto
    public static final int BASALTO_MIND = 3;
    public static final long BASALTO_TP = 25L;
    public static final int BASALTO_ACTIVATION_TICKS = 40, BASALTO_ACTIVATION_KI = 15, BASALTO_KI_PER_SECOND = 2;
    public static final double BASALTO_STRAIN_PER_TICK = 0.10;
    public static final int BASALTO_EXHAUSTION_TICKS = 400;
    public static final double BASALTO_DAMAGE = 1.15, BASALTO_TAKEN = 0.70, BASALTO_SPEED = 0.80;

    // Forma Véu de Monção
    public static final int MONCAO_MIND = 10;
    public static final long MONCAO_TP = 60L;
    public static final int MONCAO_ACTIVATION_TICKS = 30, MONCAO_ACTIVATION_KI = 20, MONCAO_KI_PER_SECOND = 4;
    public static final double MONCAO_STRAIN_PER_TICK = 0.20;
    public static final int MONCAO_EXHAUSTION_TICKS = 600;
    public static final double MONCAO_DAMAGE = 1.35, MONCAO_TAKEN = 1.25, MONCAO_SPEED = 1.20;

    // Liberação de poder, em por cento. No normal o dano é o mesmo de antes da liberação existir.
    public static final int RELEASE_MIN = 10, RELEASE_CONCEALED = 20, RELEASE_NORMAL = 50, RELEASE_MAX = 100, RELEASE_PER_TICK = 1;
    public static final double RELEASE_MIN_DAMAGE = 0.6, RELEASE_MAX_DAMAGE = 1.3;
    /** Milésimos de Ki por segundo para cada ponto acima do normal: 3 Ki por segundo no máximo. */
    public static final int RELEASE_MILLI_KI_PER_POINT = 60;

    // Domínio de técnica
    public static final int MASTERY_MAX_LEVEL = 10, MASTERY_POINTS_STEP = 10;
    public static final double MASTERY_DAMAGE_PER_LEVEL = 0.02, MASTERY_COOLDOWN_PER_LEVEL = 0.02;

    // Voo
    public static final int FLIGHT_MIN_KI = 10;
    public static final int FLIGHT_TAKEOFF_KI = 3;
    public static final int HOVER_KI_PER_SECOND = 1, CRUISE_KI_PER_SECOND = 2, FAST_KI_PER_SECOND = 5;
    /** Velocidade horizontal máxima, em blocos por tick. */
    public static final double HOVER_SPEED = 0.15, CRUISE_SPEED = 0.45, FAST_SPEED = 0.90;
    /** Queda máxima no pouso seguro, em blocos por tick. */
    public static final double SAFE_DESCENT_SPEED = 0.25;

    public static int comboLength() { return COMBO_DAMAGE.length; }
    public static double comboDamage(int step) { return COMBO_DAMAGE[step - 1]; }
    public static double comboKnockback(int step) { return COMBO_KNOCKBACK[step - 1]; }
    public static long comboRecovery(int step) { return COMBO_RECOVERY[step - 1]; }
    private ExperimentalNumbers() {}
}
