package br.com.dbu.experimental.core.custom;

/** Atividades que recebem os efeitos da opção de treino. */
public enum TrainingActivity implements Option {
    PHYSICAL("fisico", "Treino físico"), MENTAL("mental", "Treino mental");

    private final String id, label;
    TrainingActivity(String id, String label) { this.id = id; this.label = label; }
    @Override public String id() { return id; }
    @Override public String label() { return label; }
}
