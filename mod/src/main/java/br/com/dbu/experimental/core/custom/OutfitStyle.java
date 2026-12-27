package br.com.dbu.experimental.core.custom;

import br.com.dbu.experimental.core.RaceId;

import java.util.Arrays;
import java.util.List;

/** Roupas originais do mod. A cor 1 é a base e a cor 2 é o detalhe. */
public enum OutfitStyle implements CodedOption {
    MANTO_DO_VALE(1, "manto_do_vale", "Manto do Vale", "Túnica assimétrica com uma faixa larga de tear na diagonal."),
    TRAJE_DE_CANOEIRO(2, "traje_de_canoeiro", "Traje de Canoeiro", "Colete acolchoado curto e calça amarrada na canela."),
    COURACA_DE_CASCA(3, "couraca_de_casca", "Couraça de Casca", "Placas irregulares sobrepostas, com textura de tronco."),
    AVENTAL_DE_MOSAICO(4, "avental_de_mosaico", "Avental de Mosaico", "Avental comprido coberto de pequenos ladrilhos."),
    CAPOTE_DE_NEBLINA(5, "capote_de_neblina", "Capote de Neblina", "Casaco longo de gola larga e barra em pontas desiguais."),
    QUIMONO_DE_TREINO(6, "quimono_de_treino", "Quimono de Treino", "Gola em V, faixa na cintura, munhequeiras e botas."),
    ARMADURA_DE_BATALHA(7, "armadura_de_batalha", "Armadura de Batalha", "Peitoral com ombreiras sobre um traje justo."),
    COLETE_ABERTO(8, "colete_aberto", "Colete Aberto", "Colete curto aberto no peito e calça larga."),
    CAPA_COM_OMBREIRAS(9, "capa_com_ombreiras", "Capa com Ombreiras", "Quimono com ombreiras largas e capa comprida."),
    CORPO_NATURAL(10, "corpo_natural", "Corpo Natural", "Sem roupa: aparecem as placas do corpo. Só Arcosiano e Bioandroide.");

    private final int code;
    private final String id, label, description;
    OutfitStyle(int code, String id, String label, String description) {
        this.code = code; this.id = id; this.label = label; this.description = description;
    }
    public boolean fits(RaceId r) { return this != CORPO_NATURAL || r == RaceId.CLA_FREEZA || r == RaceId.BIOANDROIDE; }
    /** O que a tela oferece para a raça. */
    public static List<OutfitStyle> options(RaceId r) { return Arrays.stream(values()).filter(o -> o.fits(r)).toList(); }

    @Override public int code() { return code; }
    @Override public String id() { return id; }
    @Override public String label() { return label; }
    @Override public String description() { return description; }
}
