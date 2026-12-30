package br.com.dbu.experimental.core.form;

import static br.com.dbu.experimental.core.combat.ExperimentalNumbers.*;
import static br.com.dbu.experimental.core.form.FormLook.KEEP;

import br.com.dbu.experimental.core.RaceId;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

/** Formas próprias do mod: duas para qualquer raça e uma linha de três para cada raça. A ordem vai pela rede: novas no fim. */
public final class FormCatalog {
    public static final FormDefinition RAIZ_DE_BASALTO = new FormDefinition("raiz_de_basalto", "Raiz de Basalto",
            "O lutador prende o Ki ao chão e deixa o corpo pesado como rocha recém-esfriada.",
            "Base larga e baixa: placas de pedra irregulares nos antebraços e canelas, um ombro maior que o outro, "
                    + "poeira girando rente ao chão. Cabelo e olhos não mudam.",
            "Fica lento e não voa. A tensão acumulada termina em exaustão.",
            new FormRequirements(BASALTO_MIND, BASALTO_TP, true), BASALTO_ACTIVATION_TICKS, BASALTO_ACTIVATION_KI,
            BASALTO_KI_PER_SECOND, BASALTO_STRAIN_PER_TICK, BASALTO_EXHAUSTION_TICKS,
            new FormModifiers(BASALTO_DAMAGE, BASALTO_TAKEN, BASALTO_SPEED, false));
    public static final FormDefinition VEU_DE_MONCAO = new FormDefinition("veu_de_moncao", "Véu de Monção",
            "O Ki circula por fora do corpo como frente de chuva: tudo vira impulso e quase nada vira proteção.",
            "Alta e assimétrica: uma única faixa de névoa sai do ombro esquerdo e arrasta atrás, com gotas que "
                    + "sobem em vez de cair. Cabelo molhado e colado à cabeça, sem mudar de cor.",
            "Recebe mais dano e gasta Ki depressa. Sair tarde demais deixa o corpo exausto por mais tempo.",
            new FormRequirements(MONCAO_MIND, MONCAO_TP, true), MONCAO_ACTIVATION_TICKS, MONCAO_ACTIVATION_KI,
            MONCAO_KI_PER_SECOND, MONCAO_STRAIN_PER_TICK, MONCAO_EXHAUSTION_TICKS,
            new FormModifiers(MONCAO_DAMAGE, MONCAO_TAKEN, MONCAO_SPEED, true));

    /** Jeito de cada raça, somado por degrau da linha: dano, dano sofrido, velocidade e Ki por segundo. */
    private static double[] style(RaceId race) {
        return switch (race) {
            case SAIYAJIN -> new double[] {0.05, 0.03, 0, 0};
            case HIBRIDO -> new double[] {0.03, 0.02, 0, 0};
            case HUMANO -> new double[] {-0.04, 0, 0, -1};
            case NAMEKUSEIJIN -> new double[] {-0.04, -0.06, -0.05, 0};
            case CLA_FREEZA -> new double[] {0.02, 0.01, 0.05, 1};
            case MAJIN -> new double[] {-0.03, -0.07, 0, 1};
            case BIOANDROIDE -> new double[] {0, 0, 0, 0};
        };
    }
    private static final List<FormDefinition> ALL = new ArrayList<>(List.of(RAIZ_DE_BASALTO, VEU_DE_MONCAO));
    static {
        // race, id, nome, frase da cena, risco, visual (desenho, cabelo, olhos, pele, mistura, traço, placas, aura, miolo da aura, músculo, altura, largura)
        // O id é o primeiro nome da forma (TX183) e fica nos saves; o nome mostrado é o do anime (escolha do fundador, TX207).
        add(RaceId.SAIYAJIN, "brasa_dourada", "Super Saiyajin", "A raiva vira luz e levanta o cabelo.",
            "Bate forte, mas protege pouco.",
            new FormLook(FormShape.SUPER_SAIYAJIN, 0xFFE04A, 0x1FC0A8, KEEP, 0, 0xE8BC4A, KEEP, 0xFFC400, 0xFFF7B8, 20, 101, 102));
        add(RaceId.SAIYAJIN, "centelha_dourada", "Super Saiyajin 2", "A luz não cabe no corpo e estala em raios.",
            "O Ki desce mais rápido a cada golpe trocado.",
            new FormLook(FormShape.SUPER_SAIYAJIN_2, 0xFFE663, 0x1FC0A8, KEEP, 0, 0xE8BC4A, KEEP, 0xFFCB0A, 0xFFFBD0, 30, 102, 103));
        add(RaceId.SAIYAJIN, "juba_do_sol", "Super Saiyajin 3", "O cabelo desce até as pernas e o mundo inteiro treme.",
            "Poder enorme por pouco tempo.",
            new FormLook(FormShape.SUPER_SAIYAJIN_3, 0xFFDC3E, 0x1FA8B8, KEEP, 0, 0xE8BC4A, KEEP, 0xFFB400, 0xFFF6B0, 38, 104, 104));
        add(RaceId.HUMANO, "folego_sereno", "Poder Máximo", "O corpo inteiro incha com a força guardada.",
            "Ganho menor, em troca de durar mais.",
            new FormLook(FormShape.PODER_MAXIMO, KEEP, KEEP, 0xD98A66, 25, KEEP, KEEP, 0xF4F8FF, 0xFFFFFF, 60, 106, 108));
        add(RaceId.HUMANO, "corpo_desperto", "Poder Total", "Cada músculo acorda ao mesmo tempo.",
            "Ganho menor, em troca de durar mais.",
            new FormLook(FormShape.PODER_TOTAL, KEEP, 0x3FA0E8, KEEP, 0, KEEP, KEEP, 0x2E9BFF, 0xDFF3FF, 35, 102, 102));
        add(RaceId.HUMANO, "limite_rompido", "Potencial Liberado", "O que estava escondido aparece de uma vez.",
            "Ao passar do ponto, o descanso é longo.",
            new FormLook(FormShape.POTENCIAL_LIBERADO, KEEP, KEEP, KEEP, 0, KEEP, KEEP, 0xFFFFFF, 0xFFF3B0, 26, 102, 102));
        add(RaceId.NAMEKUSEIJIN, "casca_de_cedro", "Forma Gigante", "O chão afunda e a sombra cobre tudo.",
            "Muito firme, pouco veloz.",
            new FormLook(FormShape.GIGANTE, KEEP, KEEP, KEEP, 0, KEEP, KEEP, 0x6FD84A, 0xF0FFD0, 22, 150, 150));
        add(RaceId.NAMEKUSEIJIN, "seiva_desperta", "Super Namekuseijin", "Muitas forças dentro de um corpo só.",
            "Muito firme, pouco veloz.",
            new FormLook(FormShape.SUPER_NAMEKUSEIJIN, KEEP, KEEP, 0x8FE070, 60, KEEP, KEEP, 0xD8FFE8, 0xFFFFFF, 34, 104, 104));
        add(RaceId.NAMEKUSEIJIN, "anciao_da_mata", "Namekuseijin Laranja", "A pele muda de cor e nada mais consegue empurrar você.",
            "Segura a linha, mas não alcança quem foge.",
            new FormLook(FormShape.LARANJA, KEEP, 0xE0261E, 0xFF8A24, 94, KEEP, KEEP, 0xFF7A14, 0xFFE08A, 50, 112, 112));
        add(RaceId.CLA_FREEZA, "casco_polido", "Poder 100%", "Todo o poder de uma vez, sem guardar nada.",
            "O frio por dentro cobra Ki depressa.",
            new FormLook(FormShape.CEM_POR_CENTO, KEEP, 0xE0182A, KEEP, 0, KEEP, KEEP, 0x9A3CFF, 0xF0D8FF, 55, 106, 108));
        add(RaceId.CLA_FREEZA, "casco_violeta", "Quinta Forma", "As placas crescem e fecham o rosto.",
            "O frio por dentro cobra Ki depressa.",
            new FormLook(FormShape.QUINTA_FORMA, KEEP, 0xFF1E1E, 0xC3A8EC, 70, KEEP, 0xFBFAFF, 0x7A2CFF, 0xE0C0FF, 38, 116, 112));
        add(RaceId.CLA_FREEZA, "casco_de_aurora", "Forma Dourada", "O corpo inteiro vira ouro.",
            "Rápido e caro: poucos segundos bastam.",
            new FormLook(FormShape.DOURADA, KEEP, 0xE02030, 0xFFCB2E, 94, 0x6A2FA0, 0x6A2FA0, 0xFFB800, 0xFFF3A8, 24, 103, 102));
        add(RaceId.MAJIN, "massa_viva", "Majin Mau", "Sobra só a parte que não tem pena.",
            "Aguenta tudo, menos ficar sem Ki.",
            new FormLook(FormShape.MAJIN_MAU, KEEP, 0xFF2A20, 0xABA5B2, 92, KEEP, KEEP, 0x7C62A8, 0xE4DCF4, 0, 106, 76));
        add(RaceId.MAJIN, "massa_cinzenta", "Super Majin", "O corpo se refaz alto, forte e sorrindo.",
            "Aguenta tudo, menos ficar sem Ki.",
            new FormLook(FormShape.SUPER_MAJIN, KEEP, 0xFF2A20, 0xFF9CC4, 70, KEEP, KEEP, 0xFF5AA6, 0xFFDDEE, 42, 114, 92));
        add(RaceId.MAJIN, "massa_pura", "Majin Puro", "Pequeno, sem medo e sem freio.",
            "Sem Ki, desmancha em cansaço.",
            new FormLook(FormShape.MAJIN_PURO, KEEP, 0xFF2A20, 0xFF86B6, 90, KEEP, KEEP, 0xFF2E90, 0xFFD6EA, 8, 78, 76));
        add(RaceId.BIOANDROIDE, "segunda_muda", "Forma Semiperfeita", "O corpo incha e ainda pede mais.",
            "Sem ponto forte nem ponto fraco.",
            new FormLook(FormShape.SEMIPERFEITA, KEEP, 0xD8A02A, 0x7FA84F, 40, 0x3F6A35, KEEP, 0xA6D83A, 0xF8FFC0, 45, 106, 110));
        add(RaceId.BIOANDROIDE, "carapaca_plena", "Forma Perfeita", "Não resta nada para trocar.",
            "Sem ponto forte nem ponto fraco.",
            new FormLook(FormShape.PERFEITA, KEEP, 0xC86AE8, 0x86BE58, 55, 0x20302A, 0x1C1C22, 0xFFD23A, 0xFFFBD8, 18, 102, 98));
        add(RaceId.BIOANDROIDE, "muda_perfeita", "Forma Superperfeita", "A perfeição volta mais forte do que era.",
            "Sem ponto forte nem ponto fraco.",
            new FormLook(FormShape.SUPERPERFEITA, KEEP, 0xE07AFF, 0x8FD060, 60, 0x1A2622, 0x16161C, 0xFFC400, 0xE8F8FF, 34, 105, 103));
        add(RaceId.HIBRIDO, "heranca_dourada", "Super Saiyajin", "O lado Saiyajin acorda para proteger alguém.",
            "Bate forte, mas protege pouco.",
            new FormLook(FormShape.SUPER_SAIYAJIN, 0xFFE562, 0x1FC0A8, KEEP, 0, 0xE8BC4A, KEEP, 0xFFC400, 0xFFF7B8, 18, 101, 102));
        add(RaceId.HIBRIDO, "heranca_centelha", "Super Saiyajin 2", "A raiva guardada por anos sai de uma vez, em raios.",
            "O Ki desce mais rápido a cada golpe trocado.",
            new FormLook(FormShape.SUPER_SAIYAJIN_2, 0xFFEA78, 0x1FC0A8, KEEP, 0, 0xE8BC4A, KEEP, 0xFFCB0A, 0xFFFBD0, 28, 102, 103));
        add(RaceId.HIBRIDO, "heranca_plena", "Super Saiyajin 3", "As duas heranças viram uma só e o cabelo desce até as pernas.",
            "Poder enorme por pouco tempo.",
            new FormLook(FormShape.SUPER_SAIYAJIN_3, 0xFFE24E, 0x1FA8B8, KEEP, 0, 0xE8BC4A, KEEP, 0xFFB400, 0xFFF6B0, 36, 104, 104));
    }
    private static void add(RaceId race, String id, String name, String concept, String risk, FormLook look) {
        List<FormDefinition> line = ALL.stream().filter(f -> f.race() == race).toList();
        int i = line.size(), n = i + 1;
        double[] s = style(race);
        ALL.add(new FormDefinition(id, name, concept, concept, risk, new FormRequirements(LINE_MIND[i], LINE_TP[i], true),
            LINE_ACTIVATION_TICKS[i], LINE_ACTIVATION_KI[i], LINE_KI_PER_SECOND[i] + (int) s[3], LINE_STRAIN_PER_TICK[i], LINE_EXHAUSTION_TICKS[i],
            new FormModifiers(LINE_DAMAGE[i] + s[0] * n, LINE_TAKEN[i] + s[1] * n, LINE_SPEED[i] + s[2] * n, true),
            race, n, i == 0 ? null : line.get(i - 1).id(), look));
    }
    private FormCatalog() {}
    public static Collection<FormDefinition> all() { return Collections.unmodifiableList(ALL); }
    /** O que a raça pode usar: primeiro a linha dela, depois as formas de todos. */
    public static List<FormDefinition> options(RaceId race) {
        List<FormDefinition> out = new ArrayList<>(ALL.stream().filter(f -> f.race() != null && f.race() == race).toList());
        ALL.stream().filter(f -> f.race() == null).forEach(out::add);
        return out;
    }
    public static Optional<FormDefinition> find(String id) {
        return ALL.stream().filter(f -> f.id().equals(id)).findFirst();
    }
}
