package br.com.dbu.experimental.core.custom;

/** Abas da personalização. */
public enum Section implements Option {
    APPEARANCE("aparencia", "Aparência"), AURA("aura", "Aura"), TRAINING("treino", "Treino"),
    STORY("historia", "História"), MENU("menu", "Menu");

    private final String id, label;
    Section(String id, String label) { this.id = id; this.label = label; }
    @Override public String id() { return id; }
    @Override public String label() { return label; }
}
