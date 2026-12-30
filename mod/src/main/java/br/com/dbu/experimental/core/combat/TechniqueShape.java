package br.com.dbu.experimental.core.combat;

public enum TechniqueShape {
    PROJETIL, FEIXE, FEIXE_CONTINUO, ONDA, SEMENTE,
    /** Atravessa todos na linha, um corte em cada um, e para na parede. */
    DISCO,
    /** Cega quem está perto e olhando para o usuário. */
    CLARAO,
    /** Bola enorme e lenta que explode no primeiro contato. */
    ESFERA
}
