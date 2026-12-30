package br.com.dbu.experimental.core.progression;

import java.util.Optional;

/** Classe do lutador: soma-se aos atributos. Os IDs vão para o save e não podem mudar. Números experimentais, à espera do fundador. */
public enum FighterClass {
    /** Quem ainda não escolheu, inclusive saves antigos: nada muda. */
    NENHUMA("", "Sem classe", "", 1, 1, 1, 0, 0, 0),
    GUERREIRO("guerreiro", "Guerreiro", "Corpo forte e soco pesado. Reserva de Ki menor.", 1.15, 1, 1, 8, -10, 0),
    ARTISTA_MARCIAL("artista_marcial", "Artista Marcial", "Equilibrado: bate, resiste e tem mais fôlego.", 1.06, 1.06, 0.95, 4, 10, 25),
    ESPIRITUALISTA("espiritualista", "Espiritualista", "Técnicas fortes e muito Ki. Soco mais fraco.", 0.95, 1.15, 1, 0, 40, 0);

    public static final long CHANGE_PRICE = 200;

    private final String id, display, summary;
    private final double strike, technique, taken;
    private final int health, ki, stamina;
    FighterClass(String id, String display, String summary, double strike, double technique, double taken, int health, int ki, int stamina) {
        this.id = id; this.display = display; this.summary = summary;
        this.strike = strike; this.technique = technique; this.taken = taken; this.health = health; this.ki = ki; this.stamina = stamina;
    }
    public String id() { return id; }
    public String display() { return display; }
    public String summary() { return summary; }
    public double strike() { return strike; }
    public double technique() { return technique; }
    public double taken() { return taken; }
    /** Em pontos de vida do Minecraft (2 = 1 coração). */
    public int health() { return health; }
    public int ki() { return ki; }
    public int stamina() { return stamina; }

    /** A primeira escolha é de graça; trocar depois custa TP. */
    public static long price(FighterClass now) { return now == NENHUMA ? 0 : CHANGE_PRICE; }
    /** Só classes de verdade: NENHUMA não pode ser pedida. */
    public static Optional<FighterClass> find(String id) {
        for (FighterClass c : values()) if (c != NENHUMA && c.id.equals(id)) return Optional.of(c);
        return Optional.empty();
    }
}
