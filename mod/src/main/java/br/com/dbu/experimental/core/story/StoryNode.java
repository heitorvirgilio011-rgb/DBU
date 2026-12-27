package br.com.dbu.experimental.core.story;

import java.util.List;

/** Um ponto da história. Os IDs são gravados no save. */
public record StoryNode(String id, Kind kind, String title, List<String> text, String place, String boss,
        List<Scene> scenes, List<Objective> objectives, List<StoryEffect> effects,
        List<StoryReward> rewards, List<Transition> transitions, List<Option> options) {

    /** CHAPTER tem objetivos e segue sozinho; DECISION espera o jogador; ENDING encerra a linha do tempo. */
    public enum Kind { CHAPTER, DECISION, ENDING }

    public record Objective(String id, String text) {}

    /** {@code when} é "inicio", "fim" ou o ID do objetivo cuja conclusão dispara a cena. */
    public record Scene(String id, String when) {}

    /** A primeira transição cujas condições valem é a usada. */
    public record Transition(String target, List<StoryCondition> conditions) {
        public Transition { conditions = List.copyOf(conditions); }
    }

    /** {@code hint} explica ao jogador por que a opção está bloqueada; pode ser vazio. */
    public record Option(String id, String text, String target, List<StoryCondition> conditions,
            List<StoryEffect> effects, String hint) {
        public Option { conditions = List.copyOf(conditions); effects = List.copyOf(effects); }
    }

    public StoryNode {
        text = List.copyOf(text);
        scenes = List.copyOf(scenes);
        objectives = List.copyOf(objectives);
        effects = List.copyOf(effects);
        rewards = List.copyOf(rewards);
        transitions = List.copyOf(transitions);
        options = List.copyOf(options);
    }

    static boolean allTrue(List<StoryCondition> conditions, java.util.Map<String, Integer> variables) {
        for (StoryCondition c : conditions) if (!c.test(variables)) return false;
        return true;
    }
}
