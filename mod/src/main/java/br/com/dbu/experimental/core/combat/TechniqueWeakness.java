package br.com.dbu.experimental.core.combat;

/** Contramedida que o adversário pode aprender. */
public enum TechniqueWeakness {
    /** Some contra defesa voltada para o disparo. */
    DEFESA_FRONTAL,
    /** Qualquer dano de oponente que não foi defendido desfaz a carga. */
    CARGA_FRAGIL,
    /** Não alcança quem está fora do chão. */
    ALVO_NO_AR,
    /** Não alcança quem saiu do raio marcado antes do estouro. */
    SAIR_DA_MARCA
}
