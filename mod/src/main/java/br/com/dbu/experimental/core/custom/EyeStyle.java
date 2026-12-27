package br.com.dbu.experimental.core.custom;

/** Formato dos olhos. É só visual e serve em qualquer raça. A cor continua sendo a escolhida em "Olhos". */
public enum EyeStyle implements CodedOption {
    DA_RACA(1, "da_raca", "Da raça", "O desenho próprio da raça: se ela mudar, os olhos mudam junto."),
    FEROZ(2, "feroz", "Feroz", "Fenda afiada, com a sobrancelha descendo até o nariz."),
    SERENO(3, "sereno", "Sereno", "Pálpebra a meio caminho: calmo e seguro."),
    VIVO(4, "vivo", "Vivo", "Grande e redondo, com brilho forte."),
    AFIADO(5, "afiado", "Afiado", "Comprido, com cílios e a ponta de fora para cima."),
    ACESO(6, "aceso", "Aceso", "Sem pupila: o olho inteiro brilha na cor escolhida."),
    CICATRIZ(7, "cicatriz", "Cicatriz", "O olho da raça com um corte antigo por cima de um dos lados.");

    private final int code;
    private final String id, label, description;
    EyeStyle(int code, String id, String label, String description) {
        this.code = code; this.id = id; this.label = label; this.description = description;
    }
    @Override public int code() { return code; }
    @Override public String id() { return id; }
    @Override public String label() { return label; }
    @Override public String description() { return description; }
}
