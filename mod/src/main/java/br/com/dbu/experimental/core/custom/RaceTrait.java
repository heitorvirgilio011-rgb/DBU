package br.com.dbu.experimental.core.custom;

import br.com.dbu.experimental.core.RaceId;

import java.util.Arrays;
import java.util.List;

/** Traço físico de cada raça. É só visual: não muda dano, alcance nem colisão. O primeiro de cada raça é o padrão dela. */
public enum RaceTrait implements CodedOption {
    DA_RACA(1, "da_raca", "Padrão da raça", "Acompanha a raça: se ela mudar, o traço muda junto.", null, 0x5B3A1E),
    NENHUM(2, "nenhum", "Nenhum", "Sem traço extra.", null, 0x5B3A1E),
    CAUDA_SOLTA(10, "cauda_solta", "Cauda solta", "Cauda peluda e comprida que balança atrás do corpo.", RaceId.SAIYAJIN, 0x5B3A1E),
    CAUDA_NA_CINTURA(11, "cauda_na_cintura", "Cauda na cintura", "Cauda enrolada como um cinto, com a ponta caída.", RaceId.SAIYAJIN, 0x5B3A1E),
    CAUDA_CURTA(14, "cauda_curta", "Cauda curta", "Cauda peluda mais curta e fina, herança do lado Saiyajin.", RaceId.HIBRIDO, 0x6B4424),
    CAUDA_PRESA(15, "cauda_presa", "Cauda presa", "Cauda curta enrolada na cintura, com a ponta caída.", RaceId.HIBRIDO, 0x6B4424),
    FAIXA_NA_TESTA(20, "faixa_na_testa", "Faixa na testa", "Faixa de pano com duas pontas soltas na nuca.", RaceId.HUMANO, 0xA83A32),
    CACHECOL(21, "cachecol", "Cachecol", "Pano em volta do pescoço, com uma ponta nas costas.", RaceId.HUMANO, 0xA83A32),
    ANTENAS_CURTAS(30, "antenas_curtas", "Antenas curtas", "Duas antenas curvadas para a frente e orelhas em ponta.", RaceId.NAMEKUSEIJIN, 0x6FA35A),
    ANTENAS_LONGAS(31, "antenas_longas", "Antenas longas", "Antenas altas curvadas para trás e orelhas em ponta.", RaceId.NAMEKUSEIJIN, 0x6FA35A),
    CUPULA_LISA(42, "cupula_lisa", "Cúpula lisa", "Cabeça lisa com uma placa brilhante, sem chifres, e cauda longa.", RaceId.CLA_FREEZA, 0x7A4FA3),
    CHIFRES_LATERAIS(40, "chifres_laterais", "Chifres laterais", "Dois chifres nos lados da cabeça e cauda grossa.", RaceId.CLA_FREEZA, 0x2B2433),
    CRISTA_DE_PLACAS(41, "crista_de_placas", "Crista de placas", "Fileira de placas no alto da cabeça e cauda grossa.", RaceId.CLA_FREEZA, 0xD9D3E3),
    COURACA_E_CHIFRES(43, "couraca_e_chifres", "Couraça e chifres", "Armadura de gomos nos ombros e no peito, chifres e cauda grossa.", RaceId.CLA_FREEZA, 0x2B2433),
    PENDAO(50, "pendao", "Pendão", "Um pendão macio que sai do alto da cabeça e cai para trás.", RaceId.MAJIN, 0xD98AA6),
    PENDAO_DUPLO(51, "pendao_duplo", "Pendão duplo", "Dois pendões finos, um de cada lado.", RaceId.MAJIN, 0xD98AA6),
    CORPO_FORTE(52, "corpo_forte", "Corpo forte", "Músculos marcados, pendão curto e orelhas pequenas.", RaceId.MAJIN, 0xD98AA6),
    TOPETE_E_ORELHAS(53, "topete_e_orelhas", "Topete e orelhas", "Topete em blocos, orelhas em ponta e músculos marcados.", RaceId.MAJIN, 0xB9B4C4),
    CRISTA_E_ASAS(60, "crista_e_asas", "Crista e asas", "Duas pontas na cabeça e asas fechadas nas costas.", RaceId.BIOANDROIDE, 0x4F7A4A),
    FERRAO(61, "ferrao", "Ferrão", "Duas pontas na cabeça e cauda com ferrão.", RaceId.BIOANDROIDE, 0x4F7A4A);

    private final int code;
    private final String id, label, description;
    private final RaceId race;
    private final Rgb color;
    RaceTrait(int code, String id, String label, String description, RaceId race, int color) {
        this.code = code; this.id = id; this.label = label; this.description = description; this.race = race; this.color = new Rgb(color);
    }
    @Override public int code() { return code; }
    @Override public String id() { return id; }
    @Override public String label() { return label; }
    @Override public String description() { return description; }
    /** Cor natural do traço. */
    public Rgb color() { return color; }
    public boolean fits(RaceId r) { return race == null || race == r; }

    /** O que a tela oferece para a raça. */
    public static List<RaceTrait> options(RaceId r) { return Arrays.stream(values()).filter(t -> t.fits(r)).toList(); }

    /** O que deve ser desenhado. Traço de outra raça (troca de raça, código colado) vira o padrão da raça atual. */
    public RaceTrait resolve(RaceId r) {
        Checks.present(r);
        if (this != DA_RACA && fits(r)) return this;
        for (RaceTrait t : values()) if (t.race == r) return t;
        return NENHUM;
    }
}
