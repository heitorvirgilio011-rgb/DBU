package br.com.dbu.experimental.core.combat;

/** Junta dano base e multiplicadores, sempre finito, não negativo e limitado. */
public final class DamageFormula {
    private DamageFormula() {}
    public static boolean validDamage(double value) { return Double.isFinite(value) && value >= 0; }
    public static double finalDamage(double base, double attackerMultiplier, double defenderMultiplier) {
        if (!validDamage(base) || !validDamage(attackerMultiplier) || !validDamage(defenderMultiplier)) return 0;
        return Math.min(ExperimentalNumbers.MAX_DAMAGE_PER_HIT, base * attackerMultiplier * defenderMultiplier);
    }
}
