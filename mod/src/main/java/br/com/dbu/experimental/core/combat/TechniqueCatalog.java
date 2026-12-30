package br.com.dbu.experimental.core.combat;

import static br.com.dbu.experimental.core.combat.ExperimentalNumbers.*;

import br.com.dbu.experimental.core.RaceId;

import java.util.Collection;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

/** Técnicas com os nomes do anime. As constantes e ids antigos ficaram: o id está gravado nos saves. */
public final class TechniqueCatalog {
    public static final TechniqueDefinition FAGULHA_ERRANTE = new TechniqueDefinition("fagulha_errante", "Rajada de Ki",
            "Tiro rápido e barato para manter pressão. A defesa de frente apaga.", TechniqueShape.PROJETIL,
            FAGULHA_CHARGE, FAGULHA_KI, FAGULHA_COOLDOWN, FAGULHA_RANGE, FAGULHA_DAMAGE, TechniqueWeakness.DEFESA_FRONTAL);
    public static final TechniqueDefinition LANCA_DA_MARE_ALTA = new TechniqueDefinition("lanca_da_mare_alta", "Makankosappo",
            "Raio perfurante com uma espiral em volta. Levar um golpe desfaz a carga.", TechniqueShape.FEIXE,
            LANCA_CHARGE, LANCA_KI, LANCA_COOLDOWN, LANCA_RANGE, LANCA_DAMAGE, TechniqueWeakness.CARGA_FRAGIL);
    public static final TechniqueDefinition KAMEHAMEHA = new TechniqueDefinition("kamehameha", "Kamehameha",
            "Feixe das duas mãos que segue a mira. Esquivar ou defender o interrompe.", TechniqueShape.FEIXE_CONTINUO,
            KAMEHAMEHA_CHARGE, KAMEHAMEHA_KI, KAMEHAMEHA_COOLDOWN, KAMEHAMEHA_RANGE, KAMEHAMEHA_DAMAGE, TechniqueWeakness.CARGA_FRAGIL);
    public static final TechniqueDefinition DOBRE_DO_SINO_FUNDO = new TechniqueDefinition("dobre_do_sino_fundo", "Kiai",
            "Grito que empurra todos em volta. Quem está no ar escapa.", TechniqueShape.ONDA,
            SINO_CHARGE, SINO_KI, SINO_COOLDOWN, SINO_RANGE, SINO_DAMAGE, TechniqueWeakness.ALVO_NO_AR);
    public static final TechniqueDefinition SEMENTE_DO_MEIO_DIA = new TechniqueDefinition("semente_do_meio_dia", "Bakuhatsuha",
            "Explosão no ponto mirado do chão. A marca avisa: saia dela.", TechniqueShape.SEMENTE,
            SEMENTE_CHARGE, SEMENTE_KI, SEMENTE_COOLDOWN, SEMENTE_RANGE, SEMENTE_DAMAGE, TechniqueWeakness.SAIR_DA_MARCA);

    public static final TechniqueDefinition GALICK_HO = new TechniqueDefinition("galick_ho", "Galick Ho",
            "Feixe roxo que segue a mira. Sai antes do Kamehameha, mas fere menos.", TechniqueShape.FEIXE_CONTINUO,
            GALICK_CHARGE, GALICK_KI, GALICK_COOLDOWN, GALICK_RANGE, GALICK_DAMAGE, TechniqueWeakness.CARGA_FRAGIL);
    public static final TechniqueDefinition KIENZAN = new TechniqueDefinition("kienzan", "Kienzan",
            "Disco que corta todos na linha, um corte em cada. Levar um golpe desfaz a carga.", TechniqueShape.DISCO,
            KIENZAN_CHARGE, KIENZAN_KI, KIENZAN_COOLDOWN, KIENZAN_RANGE, KIENZAN_DAMAGE, TechniqueWeakness.CARGA_FRAGIL);
    public static final TechniqueDefinition TAIYOKEN = new TechniqueDefinition("taiyoken", "Taiyoken",
            "Clarão que cega quem está perto e olhando para você. Virar o rosto ou defender evita.", TechniqueShape.CLARAO,
            TAIYOKEN_CHARGE, TAIYOKEN_KI, TAIYOKEN_COOLDOWN, TAIYOKEN_RANGE, TAIYOKEN_DAMAGE, TechniqueWeakness.DEFESA_FRONTAL);
    public static final TechniqueDefinition GENKI_DAMA = new TechniqueDefinition("genki_dama", "Genki Dama",
            "Esfera gigante e lenta que explode ao tocar. Demora 5 s e um golpe desfaz a carga.", TechniqueShape.ESFERA,
            GENKI_CHARGE, GENKI_KI, GENKI_COOLDOWN, GENKI_RANGE, GENKI_DAMAGE, TechniqueWeakness.CARGA_FRAGIL);

    private static final Map<String, TechniqueDefinition> BY_ID = new LinkedHashMap<>();
    static {
        for (TechniqueDefinition t : new TechniqueDefinition[]{FAGULHA_ERRANTE, LANCA_DA_MARE_ALTA, KAMEHAMEHA, DOBRE_DO_SINO_FUNDO, SEMENTE_DO_MEIO_DIA, GALICK_HO, KIENZAN, TAIYOKEN, GENKI_DAMA})
            if (BY_ID.put(t.id(), t) != null) throw new IllegalStateException("duplicate technique " + t.id());
    }
    /** As três que combinam com a raça: qualquer um pode aprender todas, estas custam menos TP. */
    public static Set<TechniqueDefinition> affinity(RaceId race) {
        if (race == null) return Set.of();
        return switch (race) {
            case SAIYAJIN -> Set.of(GALICK_HO, GENKI_DAMA, SEMENTE_DO_MEIO_DIA);
            case HIBRIDO -> Set.of(LANCA_DA_MARE_ALTA, TAIYOKEN, GALICK_HO);
            case HUMANO -> Set.of(KIENZAN, TAIYOKEN, DOBRE_DO_SINO_FUNDO);
            case NAMEKUSEIJIN -> Set.of(LANCA_DA_MARE_ALTA, DOBRE_DO_SINO_FUNDO, SEMENTE_DO_MEIO_DIA);
            default -> Set.of();
        };
    }
    private TechniqueCatalog() {}
    public static Optional<TechniqueDefinition> find(String id) { return Optional.ofNullable(BY_ID.get(id)); }
    public static Collection<TechniqueDefinition> all() { return Collections.unmodifiableCollection(BY_ID.values()); }
}
