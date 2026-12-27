package br.com.dbu.experimental.core.custom;

/** Temas de cor do menu. */
public enum MenuTheme implements Option {
    PAPER("papel", "Papel de Arroz"), SLATE("ardosia", "Ardósia"), CLAY("barro", "Barro"),
    HIGH_CONTRAST("alto_contraste", "Alto contraste");

    private final String id, label;
    MenuTheme(String id, String label) { this.id = id; this.label = label; }
    @Override public String id() { return id; }
    @Override public String label() { return label; }
}
