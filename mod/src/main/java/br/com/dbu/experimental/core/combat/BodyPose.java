package br.com.dbu.experimental.core.combat;

/** O que o corpo está fazendo, decidido pelo servidor e mostrado a todos por perto. Só visual: não muda acerto nem dano. */
public enum BodyPose {
    NORMAL, DEFESA, MAOS_NA_CINTURA, MAO_A_FRENTE, DISPARO, CONCENTRANDO,
    /** Só do cliente, para a vitrine da bola gigante: o servidor nunca manda esta. */
    BRACOS_ERGUIDOS;

    /** Uma pose por vez, da que mais prende o corpo para a que menos prende. */
    public static BodyPose of(boolean firingBeam, boolean charging, boolean twoHands, boolean guarding, boolean justReleased, boolean gathering) {
        if (firingBeam) return DISPARO;
        if (charging) return twoHands ? MAOS_NA_CINTURA : MAO_A_FRENTE;
        if (guarding) return DEFESA;
        if (justReleased) return MAO_A_FRENTE;
        return gathering ? CONCENTRANDO : NORMAL;
    }
}