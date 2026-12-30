package br.com.dbu.experimental.core.combat;

/** O que o corpo está fazendo, decidido pelo servidor e mostrado a todos por perto. Só visual: não muda acerto nem dano. */
public enum BodyPose {
    NORMAL, DEFESA, MAOS_NA_CINTURA, MAO_A_FRENTE, DISPARO, CONCENTRANDO,
    /** Genki Dama, e a bola gigante da vitrine. */
    BRACOS_ERGUIDOS,
    /** Kienzan: um braço para o alto, com o disco em cima da mão. */
    BRACO_ERGUIDO,
    /** Taiyoken: as mãos abertas ao lado dos olhos. */
    MAOS_NO_ROSTO;

    /** Como o corpo prepara esta técnica. */
    public static BodyPose charging(TechniqueDefinition t) {
        return switch (t.shape()) {
            case FEIXE_CONTINUO -> MAOS_NA_CINTURA;
            case DISCO -> BRACO_ERGUIDO;
            case CLARAO -> MAOS_NO_ROSTO;
            case ESFERA -> BRACOS_ERGUIDOS;
            default -> MAO_A_FRENTE;
        };
    }

    /** Uma pose por vez, da que mais prende o corpo para a que menos prende. */
    public static BodyPose of(boolean firingBeam, boolean charging, TechniqueDefinition technique, boolean guarding, boolean justReleased, boolean gathering) {
        if (firingBeam) return DISPARO;
        if (charging) return charging(technique);
        if (guarding) return DEFESA;
        if (justReleased) return technique.shape() == TechniqueShape.CLARAO ? MAOS_NO_ROSTO : MAO_A_FRENTE;
        return gathering ? CONCENTRANDO : NORMAL;
    }
}