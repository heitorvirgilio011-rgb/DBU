package br.com.dbu.experimental.core.story;

import java.util.List;
import java.util.Map;

/**
 * EXPERIMENTAL: como cada objetivo da saga é jogado e a ficha de cada chefe. Os lugares da história ainda não existem no
 * mundo, então os objetivos funcionam em qualquer terreno. Números à espera do fundador.
 */
public final class SagaPlan {
    /** MARCAS: ir a pontos de luz. CONVERSA: ir até a pessoa e falar com ela. CHEFE: vencer. RESISTIR: aguentar até o Ki acabar. */
    public enum Kind { MARCAS, CONVERSA, CHEFE, RESISTIR }
    public record Goal(Kind kind, int total) {}
    /** Um nome por corpo. Vida em pontos do Minecraft (2 = 1 coração); body é o id do corpo usado no mundo. */
    public record Boss(List<String> names, String body, double health, double damage, double speed) {}

    public static final double MARK_REACH = 2.5, MARK_MIN = 12, MARK_MAX = 22, BOSS_LEASH = 48, DRAIN_REACH = 24;
    public static final int DRAIN_KI = 5, DRAIN_TICKS = 20, SUMMON_WAIT_TICKS = 200;

    private static final Map<String, Goal> GOALS = Map.ofEntries(
        marks("medir_poco", 1), marks("comparar_marcas", 3), talk("falar_com_bento"),
        talk("encontrar_jussa"), marks("soltar_ancoras", 3), boss("derrotar_orcal"),
        marks("retirar_moradores", 5), boss("derrotar_casco"),
        marks("vencer_salas", 3), marks("ler_livro", 1), boss("derrotar_aferidores"),
        marks("subir_raizes", 2), Map.entry("resistir_raiz", new Goal(Kind.RESISTIR, 1)), boss("derrotar_raiz"),
        marks("reunir_vale", 4), talk("afinar_sino"), boss("derrotar_badalo"),
        marks("seguir_marcas", 5), boss("derrotar_sevo"),
        marks("subir_muro", 3), boss("derrotar_ilvane"));

    private static final Map<String, Boss> BOSSES = Map.of(
        "orcal_guarda_nivel", new Boss(List.of("Orcal, o Guarda-Nível"), "minecraft:husk", 40, 5, 0.25),
        "casco_bravo", new Boss(List.of("Casco Bravo"), "minecraft:ravager", 60, 5, 0.3),
        "aferidores_gemeos", new Boss(List.of("Par, o Aferidor", "Ímpar, o Aferidor"), "minecraft:vindicator", 32, 5, 0.33),
        "raiz_surda", new Boss(List.of("Raiz Surda"), "minecraft:iron_golem", 60, 4, 0.25),
        "badalo_partido", new Boss(List.of("Badalo Partido"), "minecraft:iron_golem", 70, 4, 0.3),
        "sevo_aldra", new Boss(List.of("Sevo Aldra, chefe dos Batedores"), "minecraft:husk", 70, 7, 0.33),
        "ilvane_torr", new Boss(List.of("Ilvane Torr, a Medideira"), "minecraft:vindicator", 100, 8, 0.36));

    private SagaPlan() {}
    private static Map.Entry<String, Goal> marks(String id, int n) { return Map.entry(id, new Goal(Kind.MARCAS, n)); }
    private static Map.Entry<String, Goal> talk(String id) { return Map.entry(id, new Goal(Kind.CONVERSA, 1)); }
    private static Map.Entry<String, Goal> boss(String id) { return Map.entry(id, new Goal(Kind.CHEFE, 1)); }

    /** null = objetivo sem regra; o teste do núcleo garante que nenhum da saga fica assim. */
    public static Goal goal(String objective) { return GOALS.get(objective); }
    public static Boss boss(StoryNode node) { return BOSSES.get(node.boss()); }
    /** Os objetivos são feitos na ordem escrita. null = capítulo sem nada pendente. */
    public static StoryNode.Objective current(StorySession s) {
        for (StoryNode.Objective o : s.node().objectives()) if (!s.completedObjectives().contains(o.id())) return o;
        return null;
    }
}