package br.com.dbu.experimental.core.custom;

/** Dificuldade da história, em % da regra base. De propósito não dá TP extra. */
public enum StoryDifficulty implements Option {
    CALM("tranquila", "Tranquila", 75, 70),
    NORMAL("normal", "Normal", 100, 100),
    CHALLENGE("desafio", "Desafio", 130, 125),
    RELENTLESS("implacavel", "Implacável", 170, 150);

    private final String id, label;
    private final int enemyHealthPercent, enemyDamagePercent;
    StoryDifficulty(String id, String label, int health, int damage) {
        this.id = id; this.label = label; this.enemyHealthPercent = health; this.enemyDamagePercent = damage;
    }
    @Override public String id() { return id; }
    @Override public String label() { return label; }
    public int enemyHealthPercent() { return enemyHealthPercent; }
    public int enemyDamagePercent() { return enemyDamagePercent; }
}
