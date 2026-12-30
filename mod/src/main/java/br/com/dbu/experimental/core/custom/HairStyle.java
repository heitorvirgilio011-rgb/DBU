package br.com.dbu.experimental.core.custom;

import br.com.dbu.experimental.core.RaceId;

import java.util.Arrays;
import java.util.List;

/** Cabelos do mod. Os de código 7 em diante são modelos 3D; os anteriores são só pintura. */
public enum HairStyle implements CodedOption {
    SEIXO(1, "seixo", "Seixo", "Cabeça lisa, sem cabelo."),
    MARE_RASA(2, "mare_rasa", "Maré Rasa", "Curto, em ondas baixas penteadas para um lado."),
    TELHADO(3, "telhado", "Telhado", "Três camadas retas em degraus, como telhas."),
    COPA_DE_IPE(4, "copa_de_ipe", "Copa de Ipê", "Volume redondo e cacheado, mais largo no topo."),
    VEU_DE_CHUVA(5, "veu_de_chuva", "Véu de Chuva", "Longo e liso até os ombros, com barra reta."),
    NOS_DE_BARQUEIRO(6, "nos_de_barqueiro", "Nós de Barqueiro", "Dois nós baixos na nuca, presos com corda."),
    PICOS_SOLTOS(7, "picos_soltos", "Picos Soltos", "Mechas grossas espetadas para os lados, com franja."),
    CHAMA_ALTA(8, "chama_alta", "Chama Alta", "Todo para cima, em forma de chama, com bico na testa."),
    JUBA_LONGA(9, "juba_longa", "Juba Longa", "Mechas compridas que descem até o meio das costas."),
    ESPETADO_CURTO(10, "espetado_curto", "Espetado Curto", "Curto, com pontas pequenas para cima."),
    FRANJA_LATERAL(11, "franja_lateral", "Franja Lateral", "Liso até o queixo, com a franja caída para um lado."),
    RABO_ALTO(12, "rabo_alto", "Rabo Alto", "Preso no alto da cabeça, com o rabo balançando."),
    JUBA_CHEIA(13, "juba_cheia", "Juba Cheia", "Volumosa, com blocos grossos para todos os lados."),
    MECHAS_CAIDAS(14, "mechas_caidas", "Mechas Caídas", "Camadas de mechas retas que caem em volta da cabeça, com franja.");

    private final int code;
    private final String id, label, description;
    HairStyle(int code, String id, String label, String description) {
        this.code = code; this.id = id; this.label = label; this.description = description;
    }
    /** Namekuseijin, Arcosiano e Majin não têm cabelo (pedido do fundador). */
    public static boolean grows(RaceId r) {
        Checks.present(r);
        return r != RaceId.NAMEKUSEIJIN && r != RaceId.CLA_FREEZA && r != RaceId.MAJIN;
    }
    /** O que a tela oferece para a raça. */
    public static List<HairStyle> options(RaceId r) { return grows(r) ? Arrays.asList(values()) : List.of(SEIXO); }
    public boolean modeled() { return code >= 7; }

    @Override public int code() { return code; }
    @Override public String id() { return id; }
    @Override public String label() { return label; }
    @Override public String description() { return description; }
}
