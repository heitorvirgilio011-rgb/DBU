package br.com.dbu.experimental.core.form;

import br.com.dbu.experimental.core.RaceId;
import br.com.dbu.experimental.core.combat.ExperimentalNumbers;

/**
 * Forma descrita por dados. O id é gravado em save: não mudar sem migração; o nome mostrado pode mudar à vontade.
 * race null = serve para todas. previous é o id da forma anterior da linha, ou null. look null = só as marcas de FormPaint.
 */
public record FormDefinition(String id, String displayName, String concept, String silhouette, String risk,
        FormRequirements requirements, int activationTicks, int activationKi, int kiPerSecond,
        double strainPerTick, int exhaustionTicks, FormModifiers modifiers,
        RaceId race, int tier, String previous, FormLook look) {
    /** Forma sem raça. */
    public FormDefinition(String id, String displayName, String concept, String silhouette, String risk, FormRequirements requirements,
            int activationTicks, int activationKi, int kiPerSecond, double strainPerTick, int exhaustionTicks, FormModifiers modifiers) {
        this(id, displayName, concept, silhouette, risk, requirements, activationTicks, activationKi, kiPerSecond, strainPerTick, exhaustionTicks, modifiers, null, 0, null, null);
    }
    public FormDefinition {
        if (id == null || !id.matches("[a-z][a-z0-9_]{2,39}") || blank(displayName) || blank(concept)
                || blank(silhouette) || blank(risk) || requirements == null || modifiers == null
                || activationTicks < 1 || activationTicks > 1200 || activationKi < 1
                || kiPerSecond < 1 || kiPerSecond > 1000 || !Double.isFinite(strainPerTick) || strainPerTick <= 0
                || exhaustionTicks < 1 || exhaustionTicks > 72_000)
            throw new IllegalArgumentException("invalid form: " + id);
    }
    public boolean fits(RaceId r) { return race == null || race == r; }
    /** O que falta para despertar, em texto; vazio quando nada falta. previousMastery é o domínio na forma anterior. */
    public String missing(RaceId own, int mind, long tp, boolean missionDone, int previousMastery) {
        if (!fits(own)) return "ser " + race.display();
        String s = requirements.missing(mind, tp, missionDone);
        if (previous == null || previousMastery >= ExperimentalNumbers.FORM_NEXT_MASTERY) return s;
        return s + (s.isEmpty() ? "" : ", ") + ExperimentalNumbers.FORM_NEXT_MASTERY * 100 / ExperimentalNumbers.FORM_MAX_MASTERY + "% de domínio em "
                + FormCatalog.find(previous).map(FormDefinition::displayName).orElse(previous);
    }
    private static boolean blank(String s) { return s == null || s.isBlank(); }
}
