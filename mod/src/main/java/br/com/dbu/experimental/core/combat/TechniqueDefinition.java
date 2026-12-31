package br.com.dbu.experimental.core.combat;

/** Técnica descrita por dados. O id é gravado em save: não mudar sem migração. */
public record TechniqueDefinition(String id, String displayName, String concept, TechniqueShape shape,
        int chargeTicks, int kiCost, int cooldownTicks, double range, double damage, TechniqueWeakness weakness) {
    public TechniqueDefinition {
        if (id == null || !id.matches("[a-z][a-z0-9_]{2,39}") || displayName == null || displayName.isBlank()
                || concept == null || concept.isBlank() || shape == null || weakness == null
                || chargeTicks < 0 || chargeTicks > 1200 || kiCost < 1 || cooldownTicks < 1 || cooldownTicks > 72_000
                || !Double.isFinite(range) || range <= 0 || range > 128
                || !Double.isFinite(damage) || damage <= 0 || damage > ExperimentalNumbers.MAX_DAMAGE_PER_HIT)
            throw new IllegalArgumentException("invalid technique: " + id);
    }

    public double damageAgainst(TargetContext target) {
        if (target == null) throw new IllegalArgumentException("target null");
        boolean countered = switch (weakness) {
            case DEFESA_FRONTAL -> false; // Mitigacao frontal pertence exclusivamente a CombatState via LivingHurtEvent.
            case ALVO_NO_AR -> target.airborne();
            case SAIR_DA_MARCA -> target.leftMarkedArea();
            case CARGA_FRAGIL -> false; // resolvida durante a carga
        };
        return countered ? 0 : damage;
    }
}
