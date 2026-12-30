package br.com.dbu.experimental.core.form;

/** Desenho da forma no corpo. Só visual; o que cada uma ganha está em FormModel, HairModel e FormPaint. */
public enum FormShape {
    SUPER_SAIYAJIN, SUPER_SAIYAJIN_2, SUPER_SAIYAJIN_3,
    PODER_MAXIMO, PODER_TOTAL, POTENCIAL_LIBERADO,
    GIGANTE, SUPER_NAMEKUSEIJIN, LARANJA,
    CEM_POR_CENTO, QUINTA_FORMA, DOURADA,
    MAJIN_MAU, SUPER_MAJIN, MAJIN_PURO,
    SEMIPERFEITA, PERFEITA, SUPERPERFEITA;

    /** Troca o penteado do jogador por um próprio da forma. */
    public boolean ownHair() { return this == SUPER_SAIYAJIN || this == SUPER_SAIYAJIN_2 || this == SUPER_SAIYAJIN_3 || this == POTENCIAL_LIBERADO; }
    /** Raios em volta do corpo. */
    public boolean lightning() { return this == SUPER_SAIYAJIN_2 || this == SUPER_SAIYAJIN_3 || this == SUPERPERFEITA; }
}
