package br.com.dbu.experimental.core.combat;

/** Situação do alvo medida pelo servidor no instante do impacto. */
public record TargetContext(boolean guardingFront, boolean airborne, boolean leftMarkedArea) {
    public static final TargetContext OPEN = new TargetContext(false, false, false);
}
