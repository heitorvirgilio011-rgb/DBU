package br.com.dbu.experimental.core.progression;

import java.util.Optional;

/** Atributos comprados com TP. Os IDs vão para o save e não podem mudar. VIDA e KI entraram na TX182 a pedido do fundador; novos ficam no fim, a tela e a rede usam a ordem. */
public enum Attribute {
    FORCA("forca", "Força", "Socos mais fortes"),
    RESISTENCIA("resistencia", "Resistência", "Menos dano de inimigos"),
    VIGOR("vigor", "Vigor", "Mais stamina"),
    ESPIRITO("espirito", "Espírito", "Técnicas mais fortes"),
    VIDA("vida", "Vida", "Mais vida máxima"),
    KI("ki", "Ki", "Mais Ki máximo");

    private final String id, display, effect;
    Attribute(String id, String display, String effect) { this.id = id; this.display = display; this.effect = effect; }
    public String id() { return id; }
    public String display() { return display; }
    public String effect() { return effect; }

    public static Optional<Attribute> find(String id) {
        for (Attribute a : values()) if (a.id.equals(id)) return Optional.of(a);
        return Optional.empty();
    }
}
