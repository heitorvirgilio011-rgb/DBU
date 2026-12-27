package br.com.dbu.experimental.core.custom;

/** Elementos da tela que o jogador pode mover. */
public enum HudElement implements Option {
    KI_BAR("ki", "Barra de Ki"), TP_COUNTER("tp", "Contador de TP"),
    MISSION("missao", "Missão atual"), TIPS("dicas", "Dicas");

    private final String id, label;
    HudElement(String id, String label) { this.id = id; this.label = label; }
    @Override public String id() { return id; }
    @Override public String label() { return label; }
}
