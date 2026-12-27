package br.com.dbu.experimental.core.story;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** Onde Bento e Jussa aparecem na saga e o que dizem. A cena é o id do objetivo atual ou, sem objetivo, o do nó. */
public final class SagaTalk {
    public static final String BENTO = "bento_urzal/0", JUSSA = "jussa_breu/0";
    /** Distância para conversar, em blocos. */
    public static final double REACH = 6;
    private static final Map<String, String> NAMES = Map.of(BENTO, "Bento Urzal", JUSSA, "Jussa Breu");
    /** Com quem é cada objetivo de conversa. */
    private static final Map<String, String> SPEAKERS = Map.of("falar_com_bento", BENTO, "encontrar_jussa", JUSSA, "afinar_sino", BENTO);
    private static final Map<String, Map<String, List<String>>> SCENES = Map.ofEntries(
        scene("falar_com_bento", BENTO, "Três marcas, e a água abaixo de todas. Então não foi a seca.",
            "Alguém leva a maré por um cano, debaixo da terra. Se não me engano, ele sai no Estaleiro.",
            "Procure Jussa Breu. Ela reclama antes de dizer bom-dia, mas conhece cada casco daquela areia."),
        scene("encontrar_jussa", JUSSA, "Cuidado com o degrau. Era a popa.",
            "Quer chegar à comporta? Três âncoras fecham a passagem. Solte as três, e não me peça para empurrar.",
            "Orcal guarda a alavanca. Ele não larga por educação."),
        scene("soltar_ancoras", JUSSA, "Âncora presa em areia. Nunca pensei que fosse dizer isso.", "Ainda falta âncora. Siga a luz."),
        scene("derrotar_orcal", JUSSA, "Orcal bate pesado. Defenda primeiro, responda depois.", "Se cair, tente de novo. Barco encalhado também volta, com sorte."),
        scene("comporta_pequena", JUSSA, "Por mim, eu quebrava. Mas eu já quebrei muita coisa.", "Se quebrar, a água vem sem pedir licença. Se esperar, a sede também não pede."),
        scene("retirar_moradores", JUSSA, "Convés alto! Primeiro gente, depois panela!", "Ainda tem gente lá embaixo. Siga a luz!"),
        scene("derrotar_casco", JUSSA, "Aquele barco já foi meu. Derrube com respeito."),
        scene("chave_de_bento", BENTO, "Ilvane fazia as contas, eu fazia os desenhos. Nós chamávamos aquilo de ajuda.", "A chave é sua, se quiser. Se me quiser junto, eu também vou."),
        scene("reunir_vale", BENTO, "Convide quem quer ouvir. Quem não quer, convide também.", "Vou contar tudo. Inclusive a parte em que a culpa é minha."),
        scene("afinar_sino", BENTO, "Devagar. O sino só responde a quem espera.", "Agora comigo: uma, e silêncio. Duas, e silêncio.", "Ouviu? Esse último som não é nosso. Prepare-se."),
        scene("derrotar_badalo", BENTO, "É o som da primeira comporta. Eu o prendi errado."),
        scene("subir_muro", BENTO, "Os níveis mudam porque ela manda. Siga a luz e suba sem parar."),
        scene("derrotar_ilvane", BENTO, "Ilvane mede a distância antes de bater. Não fique na medida dela."),
        scene("ultima_medida", BENTO, "Eu desenhei este muro. A última linha é sua."),
        scene("mare_solta", JUSSA, "Estou navegando! Não sei para onde, mas estou navegando!"),
        Map.entry("mil_comportas", both(List.of("Mil desenhos. Vou precisar de mais papel e de menos orgulho."), List.of("Mil comportas, e ninguém pensou em passagem para barco."))));

    private SagaTalk() {}
    private static Map.Entry<String, Map<String, List<String>>> scene(String id, String who, String... lines) { return Map.entry(id, Map.of(who, List.of(lines))); }
    private static Map<String, List<String>> both(List<String> bento, List<String> jussa) {
        Map<String, List<String>> m = new LinkedHashMap<>();
        m.put(BENTO, bento); m.put(JUSSA, jussa);
        return m;
    }

    public static String name(String who) { return NAMES.get(who); }
    /** null quando o objetivo não é uma conversa. */
    public static String speaker(String objective) { return SPEAKERS.get(objective); }
    public static List<String> scenes() { return SCENES.keySet().stream().sorted().toList(); }
    /** Quem está em cena agora, com as falas. No fim da viagem, Bento só está se veio junto. */
    public static Map<String, List<String>> scene(StorySession s) {
        StoryNode.Objective o = SagaPlan.current(s);
        String node = s.node().id();
        if ((node.equals("comporta_mae") || node.equals("ultima_medida")) && s.variables().getOrDefault("bento", 0) == 0) return Map.of();
        return SCENES.getOrDefault(o == null ? node : o.id(), Map.of());
    }
}