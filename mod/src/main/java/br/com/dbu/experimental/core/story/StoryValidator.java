package br.com.dbu.experimental.core.story;

import br.com.dbu.experimental.core.story.StoryNode.Kind;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;

/**
 * Confere a história em duas passadas: primeiro só as ligações, depois os estados reais
 * (nó + variáveis), o que pega também becos criados por condições.
 */
public final class StoryValidator {
    public static final int STATE_LIMIT = 50_000;

    public enum Code {
        DESTINO_INEXISTENTE, INICIO_INVALIDO, SEM_SAIDA, CICLO_SEM_SAIDA, INALCANCAVEL, OPCAO_IMPOSSIVEL,
        RECOMPENSA_REPETIDA, CENA_INVALIDA, SEM_FINAL, LIMITE_DE_ESTADOS
    }

    public record Issue(Code code, String nodeId, String message) {
        @Override public String toString() { return code + " [" + nodeId + "] " + message; }
    }

    private record State(String node, Map<String, Integer> variables) {}

    private final StoryDefinition story;
    private final List<Issue> issues = new ArrayList<>();

    private StoryValidator(StoryDefinition story) { this.story = story; }

    /** Lista vazia significa que a história pode entrar em jogo. */
    public static List<Issue> validate(StoryDefinition story) {
        StoryValidator v = new StoryValidator(story);
        v.checkNodes();
        // Sem ligações válidas não há como percorrer os estados.
        if (v.issues.stream().noneMatch(i -> i.code() == Code.DESTINO_INEXISTENTE || i.code() == Code.INICIO_INVALIDO)) {
            v.checkStates();
        }
        return List.copyOf(v.issues);
    }

    private void checkNodes() {
        StoryNode start = story.nodes().get(story.start());
        if (start == null) add(Code.INICIO_INVALIDO, story.start(), "o nó inicial não existe");
        else if (start.kind() == Kind.ENDING) add(Code.INICIO_INVALIDO, story.start(), "a história começa em um final");
        Set<String> rewards = new HashSet<>();
        boolean hasEnding = false;
        for (StoryNode node : story.nodes().values()) {
            hasEnding |= node.kind() == Kind.ENDING;
            for (String target : targets(node)) {
                if (!story.nodes().containsKey(target)) {
                    add(Code.DESTINO_INEXISTENTE, node.id(), "aponta para '" + target + "'");
                }
            }
            for (StoryReward r : node.rewards()) {
                if (!rewards.add(r.id())) add(Code.RECOMPENSA_REPETIDA, node.id(), r.id());
            }
            for (StoryNode.Scene s : node.scenes()) {
                boolean known = s.when().equals("inicio") || s.when().equals("fim")
                        || node.objectives().stream().anyMatch(o -> o.id().equals(s.when()));
                if (!known) add(Code.CENA_INVALIDA, node.id(), s.id() + " espera por '" + s.when() + "'");
            }
        }
        if (!hasEnding) add(Code.SEM_FINAL, story.id(), "nenhum final declarado");
    }

    private void checkStates() {
        State first = new State(story.start(), new TreeMap<>(story.variables()));
        Map<State, List<State>> forward = new LinkedHashMap<>();
        Map<State, List<State>> backward = new HashMap<>();
        Set<String> usedOptions = new HashSet<>();
        ArrayDeque<State> queue = new ArrayDeque<>();
        queue.add(first);
        forward.put(first, null);
        while (!queue.isEmpty()) {
            State state = queue.remove();
            List<State> next = expand(state, usedOptions);
            forward.put(state, next);
            for (State n : next) {
                backward.computeIfAbsent(n, k -> new ArrayList<>()).add(state);
                if (!forward.containsKey(n)) {
                    if (forward.size() >= STATE_LIMIT) {
                        add(Code.LIMITE_DE_ESTADOS, n.node(), "mais de " + STATE_LIMIT + " estados; reduza contadores em ciclos");
                        return;
                    }
                    forward.put(n, null);
                    queue.add(n);
                }
            }
        }

        Set<String> visited = new HashSet<>();
        Set<State> finishes = new HashSet<>();
        for (State s : forward.keySet()) {
            visited.add(s.node());
            if (story.node(s.node()).kind() == Kind.ENDING && finishes.add(s)) queue.add(s);
        }
        while (!queue.isEmpty()) {
            for (State before : backward.getOrDefault(queue.remove(), List.of())) {
                if (finishes.add(before)) queue.add(before);
            }
        }

        Set<String> reported = new HashSet<>();
        for (Map.Entry<State, List<State>> e : forward.entrySet()) {
            State s = e.getKey();
            if (finishes.contains(s)) continue;
            if (e.getValue().isEmpty()) {
                if (reported.add("beco " + s.node())) {
                    add(Code.SEM_SAIDA, s.node(), "nenhuma saída disponível com " + s.variables());
                }
            } else if (returnsTo(s, forward) && reported.add("ciclo " + s.node())) {
                add(Code.CICLO_SEM_SAIDA, s.node(), "volta a si mesmo e nunca chega a um final com " + s.variables());
            }
        }
        for (StoryNode node : story.nodes().values()) {
            if (!visited.contains(node.id())) {
                add(Code.INALCANCAVEL, node.id(), "nenhum caminho real chega aqui");
                continue;
            }
            for (StoryNode.Option o : node.options()) {
                if (!usedOptions.contains(node.id() + ":" + o.id())) {
                    add(Code.OPCAO_IMPOSSIVEL, node.id(), "a opção '" + o.id() + "' nunca fica disponível");
                }
            }
        }
    }

    private List<State> expand(State state, Set<String> usedOptions) {
        StoryNode node = story.node(state.node());
        List<State> next = new ArrayList<>();
        if (node.kind() == Kind.CHAPTER) {
            Map<String, Integer> vars = after(state.variables(), node.effects());
            for (StoryNode.Transition t : node.transitions()) {
                if (StoryNode.allTrue(t.conditions(), vars)) {
                    next.add(new State(t.target(), vars));
                    break;
                }
            }
        } else if (node.kind() == Kind.DECISION) {
            for (StoryNode.Option o : node.options()) {
                if (!StoryNode.allTrue(o.conditions(), state.variables())) continue;
                usedOptions.add(node.id() + ":" + o.id());
                next.add(new State(o.target(), after(state.variables(), o.effects())));
            }
        }
        return next;
    }

    private static Map<String, Integer> after(Map<String, Integer> before, List<StoryEffect> effects) {
        Map<String, Integer> vars = new TreeMap<>(before);
        for (StoryEffect effect : effects) effect.apply(vars);
        return vars;
    }

    private static boolean returnsTo(State origin, Map<State, List<State>> forward) {
        Set<State> seen = new HashSet<>();
        ArrayDeque<State> queue = new ArrayDeque<>(forward.get(origin));
        while (!queue.isEmpty()) {
            State s = queue.remove();
            if (s.equals(origin)) return true;
            if (seen.add(s)) queue.addAll(forward.get(s));
        }
        return false;
    }

    private static List<String> targets(StoryNode node) {
        List<String> result = new ArrayList<>();
        for (StoryNode.Transition t : node.transitions()) result.add(t.target());
        for (StoryNode.Option o : node.options()) result.add(o.target());
        return result;
    }

    private void add(Code code, String node, String message) { issues.add(new Issue(code, node, message)); }
}
