package br.com.dbu.experimental.core.custom;

/** Aura. A intensidade (0 a 100) é só visual; 0 desliga o efeito. */
public record AuraConfig(Rgb primary, Rgb secondary, AuraShape shape, int intensity) {
    public static final int MIN_INTENSITY = 0, MAX_INTENSITY = 100;
    public static final AuraConfig DEFAULT = new AuraConfig(new Rgb(0x58C9B9), new Rgb(0xF4F1DE), AuraShape.ANEIS_DE_ECO, 60);
    public AuraConfig {
        Checks.present(primary, secondary, shape);
        Checks.range("Intensidade da aura", intensity, MIN_INTENSITY, MAX_INTENSITY);
    }
}
