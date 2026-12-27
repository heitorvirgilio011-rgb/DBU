package br.com.dbu.experimental.core.custom;

/** Foco do treino, em % da regra base. Mais ganho sempre vem com mais espera ou menos ganho na outra atividade. */
public enum TrainingFocus implements Option {
    BALANCED("equilibrado", "Equilibrado", 100, 100, 100, 100, 100),
    BODY("corpo", "Corpo", 120, 75, 100, 120, 100),
    MIND("mente", "Mente", 75, 120, 100, 100, 120),
    ENERGY("energia", "Economia de Ki", 90, 90, 80, 100, 100);

    private final String id, label;
    final int physicalGain, mentalGain, kiCost, physicalWait, mentalWait;
    TrainingFocus(String id, String label, int physicalGain, int mentalGain, int kiCost, int physicalWait, int mentalWait) {
        this.id = id; this.label = label; this.physicalGain = physicalGain; this.mentalGain = mentalGain;
        this.kiCost = kiCost; this.physicalWait = physicalWait; this.mentalWait = mentalWait;
    }
    @Override public String id() { return id; }
    @Override public String label() { return label; }
}
