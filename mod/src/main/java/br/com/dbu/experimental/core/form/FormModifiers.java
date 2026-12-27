package br.com.dbu.experimental.core.form;

/** Bônus calculado na hora pelo estado atual. Nunca salvar nem aplicar como atributo permanente. */
public record FormModifiers(double damageDealt, double damageTaken, double speed, boolean canFly) {
    public static final FormModifiers NEUTRAL = new FormModifiers(1, 1, 1, true);
    public FormModifiers {
        if (!ok(damageDealt) || !ok(damageTaken) || !ok(speed)) throw new IllegalArgumentException("invalid modifiers");
    }
    private static boolean ok(double v) { return Double.isFinite(v) && v > 0 && v <= 5; }
}
