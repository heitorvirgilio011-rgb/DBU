package br.com.dbu.experimental.core;

import java.util.List;
import java.util.Locale;
import java.util.Optional;

/** IDs de save NÃO podem ser alterados sem migração aprovada. */
public enum RaceId {
    SAIYAJIN("saiyajin", "Saiyajin", 120),
    HUMANO("humano", "Humano", 100),
    NAMEKUSEIJIN("namekuseijin", "Namekuseijin", 105),
    CLA_FREEZA("cla_freeza", "Arcosiano", 150),
    MAJIN("majin", "Majin", 110),
    BIOANDROIDE("bioandroide", "Bioandroide", 115),
    HIBRIDO("hibrido", "Híbrido", 110);

    /** As raças do jogo, na ordem da tela (decisão do fundador, 30/12/2026). As outras só continuam para quem já tem o personagem e para os chefes. */
    public static final List<RaceId> PLAYABLE = List.of(SAIYAJIN, HIBRIDO, HUMANO, NAMEKUSEIJIN);
    public boolean playable() { return PLAYABLE.contains(this); }

    private final String id;
    private final String display;
    private final int tpPercent;

    RaceId(String id, String display, int tpPercent) {
        this.id = id;
        this.display = display;
        this.tpPercent = tpPercent;
    }

    public String id() { return id; }
    public String display() { return display; }
    /** Ritmo de ganho de TP em porcentagem; valores experimentais, exceto Arcosiano acima de Saiyajin (pedido do fundador). */
    public int tpPercent() { return tpPercent; }
    public long scaleTp(long base) { return base * tpPercent / 100L; }

    public static Optional<RaceId> parse(String raw) {
        if (raw == null) return Optional.empty();
        String normalized = raw.trim().toLowerCase(Locale.ROOT);
        if (normalized.equals("arcosiano")) normalized = "cla_freeza";
        for (RaceId race : values()) {
            if (race.id.equals(normalized)) return Optional.of(race);
        }
        return Optional.empty();
    }
}
