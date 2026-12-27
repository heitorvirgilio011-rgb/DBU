package br.com.dbu.experimental.core.custom;

/** Formas originais de aura do mod. */
public enum AuraShape implements CodedOption {
    ANEIS_DE_ECO(1, "aneis_de_eco", "Anéis de Eco", "Anéis finos que sobem devagar em volta do corpo."),
    FOLHAS_EM_GIRO(2, "folhas_em_giro", "Folhas em Giro", "Pequenas folhas de luz girando na altura da cintura."),
    POEIRA_DE_MOSAICO(3, "poeira_de_mosaico", "Poeira de Mosaico", "Ladrilhos minúsculos que se montam e se desfazem."),
    FIOS_DE_TEAR(4, "fios_de_tear", "Fios de Tear", "Fios das duas cores que se cruzam em trama."),
    GOTAS_SUSPENSAS(5, "gotas_suspensas", "Gotas Suspensas", "Gotas paradas no ar que tremem com o movimento.");

    private final int code;
    private final String id, label, description;
    AuraShape(int code, String id, String label, String description) {
        this.code = code; this.id = id; this.label = label; this.description = description;
    }
    @Override public int code() { return code; }
    @Override public String id() { return id; }
    @Override public String label() { return label; }
    @Override public String description() { return description; }
}
