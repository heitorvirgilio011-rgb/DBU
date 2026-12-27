package br.com.dbu.experimental.core.form;

import static br.com.dbu.experimental.core.combat.ExperimentalNumbers.*;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

/** Duas formas próprias do mod. A descrição visual é briefing para arte nova. */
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

    private static final List<FormDefinition> ALL = List.of(RAIZ_DE_BASALTO, VEU_DE_MONCAO);
    private FormCatalog() {}
    public static Collection<FormDefinition> all() { return ALL; }
    public static Optional<FormDefinition> find(String id) {
        return ALL.stream().filter(f -> f.id().equals(id)).findFirst();
    }
}
