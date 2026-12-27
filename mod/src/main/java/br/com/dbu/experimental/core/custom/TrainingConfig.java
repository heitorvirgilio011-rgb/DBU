package br.com.dbu.experimental.core.custom;

public record TrainingConfig(TrainingFocus focus, TrainingIntensity intensity) {
    public static final TrainingConfig DEFAULT = new TrainingConfig(TrainingFocus.BALANCED, TrainingIntensity.NORMAL);
    public TrainingConfig { Checks.present(focus, intensity); }

    /** Efeito desta escolha em uma atividade. Só o servidor deve aplicar. */
    public TrainingEffect effect(TrainingActivity activity) {
        Checks.present(activity);
        boolean body = activity == TrainingActivity.PHYSICAL;
        return new TrainingEffect(
            (body ? focus.physicalGain : focus.mentalGain) * intensity.gain / 100,
            percentUp(focus.kiCost, intensity.kiCost),
            percentUp(body ? focus.physicalWait : focus.mentalWait, intensity.wait),
            intensity.failure);
    }
    private static int percentUp(int a, int b) { return (a * b + 99) / 100; }
}
