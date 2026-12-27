package br.com.dbu.experimental.core.form;

/** Forma descrita por dados. O id é gravado em save: não mudar sem migração. */
public record FormDefinition(String id, String displayName, String concept, String silhouette, String risk,
        FormRequirements requirements, int activationTicks, int activationKi, int kiPerSecond,
        double strainPerTick, int exhaustionTicks, FormModifiers modifiers) {
    public FormDefinition {
        if (id == null || !id.matches("[a-z][a-z0-9_]{2,39}") || blank(displayName) || blank(concept)
                || blank(silhouette) || blank(risk) || requirements == null || modifiers == null
                || activationTicks < 1 || activationTicks > 1200 || activationKi < 1
                || kiPerSecond < 1 || kiPerSecond > 1000 || !Double.isFinite(strainPerTick) || strainPerTick <= 0
                || exhaustionTicks < 1 || exhaustionTicks > 72_000)
            throw new IllegalArgumentException("invalid form: " + id);
    }
    private static boolean blank(String s) { return s == null || s.isBlank(); }
}
