package br.com.dbu.experimental.core.combat;

import static br.com.dbu.experimental.core.combat.ExperimentalNumbers.*;

import java.util.Collection;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;

/** Quatro técnicas próprias do mod e o Kamehameha, pedido pelo fundador. */
public final class TechniqueCatalog {
    public static final TechniqueDefinition FAGULHA_ERRANTE = new TechniqueDefinition("fagulha_errante", "Fagulha Errante",
            "Estalo rápido solto da ponta de dois dedos, para manter pressão à distância.", TechniqueShape.PROJETIL,
            FAGULHA_CHARGE, FAGULHA_KI, FAGULHA_COOLDOWN, FAGULHA_RANGE, FAGULHA_DAMAGE, TechniqueWeakness.DEFESA_FRONTAL);
    public static final TechniqueDefinition LANCA_DA_MARE_ALTA = new TechniqueDefinition("lanca_da_mare_alta", "Lança da Maré Alta",
            "Ki empurrado pelo braço como água numa represa, solto num feixe reto e estreito.", TechniqueShape.FEIXE,
            LANCA_CHARGE, LANCA_KI, LANCA_COOLDOWN, LANCA_RANGE, LANCA_DAMAGE, TechniqueWeakness.CARGA_FRAGIL);
    public static final TechniqueDefinition KAMEHAMEHA = new TechniqueDefinition("kamehameha", "Kamehameha",
            "Feixe das duas mãos que segue a mira. Esquivar ou defender o interrompe.", TechniqueShape.FEIXE_CONTINUO,
            KAMEHAMEHA_CHARGE, KAMEHAMEHA_KI, KAMEHAMEHA_COOLDOWN, KAMEHAMEHA_RANGE, KAMEHAMEHA_DAMAGE, TechniqueWeakness.CARGA_FRAGIL);
    public static final TechniqueDefinition DOBRE_DO_SINO_FUNDO = new TechniqueDefinition("dobre_do_sino_fundo", "Dobre do Sino Fundo",
            "Palma no chão que faz o solo soar como um sino e afasta quem está em volta.", TechniqueShape.ONDA,
            SINO_CHARGE, SINO_KI, SINO_COOLDOWN, SINO_RANGE, SINO_DAMAGE, TechniqueWeakness.ALVO_NO_AR);
    public static final TechniqueDefinition SEMENTE_DO_MEIO_DIA = new TechniqueDefinition("semente_do_meio_dia", "Semente do Meio-Dia",
            "Ponto de luz plantado no terreno; a marca fica visível e estoura depois de um instante.", TechniqueShape.SEMENTE,
            SEMENTE_CHARGE, SEMENTE_KI, SEMENTE_COOLDOWN, SEMENTE_RANGE, SEMENTE_DAMAGE, TechniqueWeakness.SAIR_DA_MARCA);

    private static final Map<String, TechniqueDefinition> BY_ID = new LinkedHashMap<>();
    static {
        for (TechniqueDefinition t : new TechniqueDefinition[]{FAGULHA_ERRANTE, LANCA_DA_MARE_ALTA, KAMEHAMEHA, DOBRE_DO_SINO_FUNDO, SEMENTE_DO_MEIO_DIA})
            if (BY_ID.put(t.id(), t) != null) throw new IllegalStateException("duplicate technique " + t.id());
    }
    private TechniqueCatalog() {}
    public static Optional<TechniqueDefinition> find(String id) { return Optional.ofNullable(BY_ID.get(id)); }
    public static Collection<TechniqueDefinition> all() { return Collections.unmodifiableCollection(BY_ID.values()); }
}
