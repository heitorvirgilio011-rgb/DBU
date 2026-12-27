package br.com.dbu.experimental.core.combat;

/** Nível de poder: um número só para comparar lutadores. É leitura, nunca entra na conta do dano. */
public final class PowerLevel {
    private static final double PER_HEALTH = 2, PER_DAMAGE = 20;
    private static final int LIMIT = 999_999_999;
    /** O jogador reparte a força entre soco e técnica; a soma parte do soco médio do combo. */
    private static final double PLAYER_DAMAGE = 3;
    private PowerLevel() {}

    /** @param output liberação vezes forma, o mesmo multiplicador que o dano usa */
    public static int player(double maxHealth, double strike, double technique, double taken, double output) {
        double body = maxHealth * PER_HEALTH / Math.max(0.1, taken);
        return whole((body + PLAYER_DAMAGE * PER_DAMAGE * (strike + technique)) * output);
    }
    public static int creature(double maxHealth, double attack) { return whole(maxHealth * PER_HEALTH + Math.max(0, attack) * PER_DAMAGE); }

    private static int whole(double value) { return Double.isNaN(value) ? 1 : (int) Math.max(1, Math.min(LIMIT, Math.round(value))); }
}
