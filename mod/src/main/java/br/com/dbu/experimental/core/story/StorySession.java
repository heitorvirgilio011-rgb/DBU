package br.com.dbu.experimental.core.story;

import br.com.dbu.experimental.core.story.StoryNode.Kind;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Progresso de um jogador em uma história. Vive no servidor e não é seguro para várias threads.
 *
 * <p>O caminho percorrido é a fonte da verdade: variáveis e nó atual são recalculados a partir dele.
 * Recompensas, finais e ramos já vistos ficam fora do caminho e sobrevivem à revisão de ramos.
 */
public final class StorySession {
    public static final int SAVE_VERSION = 1;
    public static final String PREFIX = "story.";
    private static final int MAX_STEPS = 2_000;
    private static final Set<String> KEYS = Set.of("version", "id", "data", "node", "path", "goals",
            "rewards", "endings", "branches");

    /** Passo já dado: capítulo concluído (option vazia) ou decisão tomada. */
    public record Step(String node, String option) {
        @Override public String toString() { return option.isEmpty() ? node : node + ":" + option; }
    }

    /** {@code rewards} traz só o que deve ser pago agora; vem vazio quando o ramo já foi pago. */
    public record Result(StoryNode node, List<StoryReward> rewards) {
        public Result { rewards = List.copyOf(rewards); }
    }

    private final StoryDefinition story;
    private final List<Step> path = new ArrayList<>();
    private final Map<String, Integer> variables = new LinkedHashMap<>();
    private final Set<String> goals = new LinkedHashSet<>();
    private final Set<String> paid = new LinkedHashSet<>();
    private final Set<String> endings = new LinkedHashSet<>();
    private final Set<String> branches = new LinkedHashSet<>();
    private StoryNode node;

    public StorySession(StoryDefinition story) {
        this.story = story;
        reset();
    }

    public StoryNode node() { return node; }
    public boolean finished() { return node.kind() == Kind.ENDING; }
    public List<Step> path() { return List.copyOf(path); }
    public Map<String, Integer> variables() { return Collections.unmodifiableMap(new LinkedHashMap<>(variables)); }
    public Set<String> completedObjectives() { return Set.copyOf(goals); }
    public Set<String> paidRewards() { return Set.copyOf(paid); }
    public Set<String> endingsSeen() { return Set.copyOf(endings); }
    /** Ramos já abertos, no formato "decisao:opcao". */
    public Set<String> branchesOpened() { return Set.copyOf(branches); }

    /** @return false se o objetivo não é deste capítulo ou já foi concluído */
    public boolean completeObjective(String nodeId, String objectiveId) {
        if (!node.id().equals(nodeId)) return false;
        return node.objectives().stream().anyMatch(o -> o.id().equals(objectiveId)) && goals.add(objectiveId);
    }

    public boolean readyToAdvance() {
        return node.kind() == Kind.CHAPTER && goals.size() == node.objectives().size();
    }

    /** Conclui o capítulo. O ID evita que um pedido atrasado conclua o capítulo seguinte. */
    public Result advance(String nodeId) {
        expect(nodeId, Kind.CHAPTER);
        if (!readyToAdvance()) throw new IllegalStateException("objetivos pendentes em " + nodeId);
        List<StoryReward> due = new ArrayList<>(unpaid(node));
        move(new Step(nodeId, ""));
        return arrive(due);
    }

    public List<StoryNode.Option> availableOptions() {
        return node.options().stream().filter(o -> StoryNode.allTrue(o.conditions(), variables)).toList();
    }

    public Result choose(String nodeId, String optionId) {
        expect(nodeId, Kind.DECISION);
        if (availableOptions().stream().noneMatch(o -> o.id().equals(optionId))) {
            throw new IllegalStateException("opção indisponível em " + nodeId + ": " + optionId);
        }
        Step step = new Step(nodeId, optionId);
        move(step);
        branches.add(step.toString());
        return arrive(new ArrayList<>());
    }

    /** Decisões da linha atual às quais dá para voltar. Vazio até o jogador ver o primeiro final. */
    public List<String> reviewPoints() {
        if (endings.isEmpty()) return List.of();
        return path.stream().filter(s -> !s.option().isEmpty()).map(Step::node).distinct().toList();
    }

    /** Volta a uma decisão para jogar outro ramo. Nada do que já foi pago volta a ser pago. */
    public void review(String decisionId) {
        if (!reviewPoints().contains(decisionId)) {
            throw new IllegalStateException("não é possível voltar a " + decisionId);
        }
        List<Step> kept = new ArrayList<>();
        for (Step s : path) {
            if (s.node().equals(decisionId)) break;
            kept.add(s);
        }
        reset();
        for (Step s : kept) move(s);
    }

    /** Chaves com prefixo "story.", prontas para NBT ou Properties. */
    public Map<String, String> save() {
        Map<String, String> out = new LinkedHashMap<>();
        out.put(PREFIX + "version", Integer.toString(SAVE_VERSION));
        out.put(PREFIX + "id", story.id());
        out.put(PREFIX + "data", Integer.toString(story.version()));
        out.put(PREFIX + "node", node.id());
        out.put(PREFIX + "path", String.join(",", path.stream().map(Step::toString).toList()));
        out.put(PREFIX + "goals", String.join(",", goals));
        out.put(PREFIX + "rewards", String.join(",", paid));
        out.put(PREFIX + "endings", String.join(",", endings));
        out.put(PREFIX + "branches", String.join(",", branches));
        return out;
    }

    /**
     * Leitura estrita: save inválido, futuro ou incompatível lança exceção e nada é apagado.
     * Quem chama deve preservar os dados originais. Chaves fora do prefixo "story." são ignoradas.
     */
    public static StorySession load(StoryDefinition story, Map<String, String> data) {
        String saved = value(data, "version");
        check(saved.equals(Integer.toString(SAVE_VERSION)), "versão de save não suportada: " + saved);
        for (String key : data.keySet()) {
            check(!key.startsWith(PREFIX) || KEYS.contains(key.substring(PREFIX.length())), "chave desconhecida: " + key);
        }
        check(value(data, "id").equals(story.id()), "save de outra história: " + value(data, "id"));
        check(value(data, "data").matches("[1-9]\\d{0,3}"), "versão dos dados inválida");
        check(Integer.parseInt(value(data, "data")) <= story.version(), "save feito com dados mais novos");

        StorySession s = new StorySession(story);
        try {
            for (String raw : list(data, "path")) {
                String[] p = raw.split(":", 2);
                s.move(new Step(p[0], p.length == 2 ? p[1] : ""));
            }
        } catch (IllegalStateException ex) {
            throw new IllegalArgumentException("caminho incompatível com a história: " + ex.getMessage(), ex);
        }
        check(s.node.id().equals(value(data, "node")), "nó atual não bate com o caminho");
        for (String goal : list(data, "goals")) {
            check(s.completeObjective(s.node.id(), goal), "objetivo inválido: " + goal);
        }
        // IDs que saíram dos dados continuam guardados: descartá-los permitiria pagar de novo.
        s.paid.addAll(list(data, "rewards"));
        s.endings.addAll(list(data, "endings"));
        s.branches.addAll(list(data, "branches"));
        check(!s.finished() || s.endings.contains(s.node.id()), "final atual não registrado");
        for (Step step : s.path) {
            check(step.option().isEmpty() || s.branches.contains(step.toString()), "ramo não registrado: " + step);
        }
        return s;
    }

    private static String value(Map<String, String> data, String key) {
        String v = data.get(PREFIX + key);
        check(v != null, "falta a chave " + PREFIX + key);
        return v;
    }

    private static List<String> list(Map<String, String> data, String key) {
        String v = value(data, key);
        if (v.isEmpty()) return List.of();
        List<String> items = List.of(v.split(",", -1));
        for (String item : items) {
            check(item.matches("[a-z0-9_]{1,64}(:[a-z0-9_]{1,64})?"), "valor inválido em " + key + ": " + item);
        }
        return items;
    }

    private static void check(boolean ok, String message) {
        if (!ok) throw new IllegalArgumentException(message);
    }

    private void reset() {
        path.clear();
        goals.clear();
        variables.clear();
        variables.putAll(story.variables());
        node = story.node(story.start());
    }

    private void expect(String nodeId, Kind kind) {
        if (!node.id().equals(nodeId) || node.kind() != kind) {
            throw new IllegalStateException("pedido para " + nodeId + ", mas o jogador está em " + node.id());
        }
    }

    /** Aplica um passo sem pagar nada. Só altera o estado depois de achar o destino. */
    private void move(Step step) {
        if (path.size() >= MAX_STEPS) throw new IllegalStateException("caminho longo demais");
        Map<String, Integer> next = new LinkedHashMap<>(variables);
        String target = null;
        if (step.option().isEmpty()) {
            expect(step.node(), Kind.CHAPTER);
            for (StoryEffect e : node.effects()) e.apply(next);
            for (StoryNode.Transition t : node.transitions()) {
                if (StoryNode.allTrue(t.conditions(), next)) { target = t.target(); break; }
            }
        } else {
            expect(step.node(), Kind.DECISION);
            for (StoryNode.Option o : availableOptions()) {
                if (!o.id().equals(step.option())) continue;
                for (StoryEffect e : o.effects()) e.apply(next);
                target = o.target();
            }
        }
        if (target == null) throw new IllegalStateException("sem saída a partir de " + step);
        node = story.node(target);
        variables.putAll(next);
        goals.clear();
        path.add(step);
    }

    private Result arrive(List<StoryReward> due) {
        if (finished()) {
            endings.add(node.id());
            due.addAll(unpaid(node));
        }
        for (StoryReward r : due) paid.add(r.id());
        return new Result(node, due);
    }

    private List<StoryReward> unpaid(StoryNode n) {
        return n.rewards().stream().filter(r -> !paid.contains(r.id())).toList();
    }
}
