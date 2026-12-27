package br.com.dbu.experimental.core.custom;

/** Canto da tela de onde a distância é medida, sempre para dentro. */
public enum HudAnchor implements Option {
    TOP_LEFT("topo_esquerda", "Topo, esquerda"), TOP_RIGHT("topo_direita", "Topo, direita"),
    BOTTOM_LEFT("base_esquerda", "Base, esquerda"), BOTTOM_RIGHT("base_direita", "Base, direita");
    boolean right() { return this == TOP_RIGHT || this == BOTTOM_RIGHT; }
    boolean bottom() { return this == BOTTOM_LEFT || this == BOTTOM_RIGHT; }

    private final String id, label;
    HudAnchor(String id, String label) { this.id = id; this.label = label; }
    @Override public String id() { return id; }
    @Override public String label() { return label; }
}
