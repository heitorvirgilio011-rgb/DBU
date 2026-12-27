package br.com.dbu.experimental.core.custom;

/** Intensidade do treino, em % da regra base. O risco é a chance de terminar sem TP. */
public enum TrainingIntensity implements Option {
    LIGHT("leve", "Leve", 75, 60, 85, 0),
    NORMAL("normal", "Normal", 100, 100, 100, 0),
    HARD("intenso", "Intenso", 130, 140, 120, 10),
    EXTREME("extremo", "Extremo", 170, 200, 150, 20);

    private final String id, label;
    final int gain, kiCost, wait, failure;
    TrainingIntensity(String id, String label, int gain, int kiCost, int wait, int failure) {
        this.id = id; this.label = label; this.gain = gain; this.kiCost = kiCost; this.wait = wait; this.failure = failure;
    }
    @Override public String id() { return id; }
    @Override public String label() { return label; }
}
