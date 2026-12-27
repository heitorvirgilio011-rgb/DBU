package br.com.dbu.experimental.core.custom;

/** Ritmo de cenas. Não muda missão nem recompensa. */
public enum StoryPace implements Option {
    FULL("completo", "Cenas completas"), SHORT("resumido", "Cenas resumidas"), SKIP("direto", "Pular cenas");

    private final String id, label;
    StoryPace(String id, String label) { this.id = id; this.label = label; }
    @Override public String id() { return id; }
    @Override public String label() { return label; }
}
