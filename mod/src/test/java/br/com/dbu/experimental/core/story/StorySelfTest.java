package br.com.dbu.experimental.core.story;

import br.com.dbu.experimental.core.story.StoryNode.Kind;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import java.util.TreeSet;
import java.util.function.Consumer;

/** Autoteste sem bibliotecas. Uso: StorySelfTest [arquivo.story]; sem argumento, lê do classpath. */
public final class StorySelfTest {
    private static final String RESOURCE = "/data/dbuexperimental/story/primeira_saga.story";
    private static final Set<String> ENDINGS = Set.of("mare_solta", "nova_medideira", "mil_comportas", "longo_silencio");
    private static int passed, failed;

    private interface Body { void run() throws Exception; }

    public static void main(String[] args) throws Exception {
        StoryDefinition saga;
        try {
            saga = StoryParser.parse(source(args));
        } catch (Exception ex) {
            System.out.println("FAIL leitura da saga: " + ex.getMessage());
            System.exit(1);
            return;
        }
        test("saga passa no validador", () -> eq(List.of(), StoryValidator.validate(saga)));
        test("saga tem três decisões e quatro finais", () -> {
            eq(3L, saga.nodes().values().stream().filter(n -> n.kind() == Kind.DECISION).count());
            eq(4L, saga.nodes().values().stream().filter(n -> n.kind() == Kind.ENDING).count());
        });
        test("todos os caminhos chegam a um final, com save em cada passo", () -> allPaths(saga));
        test("um único save vê os quatro finais e nunca recebe duas vezes", () -> reviewAll(saga));
        test("ações inválidas não mudam o estado", () -> invalidActions(saga));
        test("saves corrompidos ou futuros são recusados", () -> badSaves(saga));
        test("recompensa retirada dos dados continua marcada como paga", () -> {
            Map<String, String> save = new HashMap<>(new StorySession(saga).save());
            save.put("story.rewards", "recompensa_antiga");
            eq("recompensa_antiga", StorySession.load(saga, save).save().get("story.rewards"));
        });
        test("Mestre e Batedor têm rosto, roupa e traço que servem na raça", () -> {
            for (String key : java.util.List.of(SagaCast.MASTER, SagaCast.SCOUT, SagaTalk.BENTO, SagaTalk.JUSSA)) {
                SagaCast.Role r = SagaCast.role(key);
                if (r == null || !r.look().appearance().outfit().fits(r.race()) || r.look().appearance().trait().resolve(r.race()) != r.look().appearance().trait()) throw new AssertionError(key);
            }
        });
        test("todo objetivo e todo chefe da saga têm regra de jogo", () -> {
            for (StoryNode n : saga.nodes().values()) {
                for (StoryNode.Objective o : n.objectives()) {
                    SagaPlan.Goal g = SagaPlan.goal(o.id());
                    if (g == null || g.total() < 1) throw new AssertionError("sem regra: " + o.id());
                    boolean fight = g.kind() == SagaPlan.Kind.CHEFE || g.kind() == SagaPlan.Kind.RESISTIR;
                    if (fight && SagaPlan.boss(n) == null) throw new AssertionError("sem chefe: " + n.id());
                }
                for (int i = 0; SagaPlan.boss(n) != null && i < SagaPlan.boss(n).names().size(); i++) {
                    SagaCast.Role r = SagaCast.role(SagaCast.key(n.boss(), i));
                    boolean thing = java.util.Set.of("casco_bravo", "raiz_surda", "badalo_partido").contains(n.boss());
                    if (thing != (r == null)) throw new AssertionError("rosto do chefe: " + n.boss());
                    if (r != null && (!r.look().appearance().outfit().fits(r.race()) || r.look().appearance().trait().resolve(r.race()) != r.look().appearance().trait())) throw new AssertionError("roupa ou traço não serve: " + n.boss());
                }
                if (!n.boss().isEmpty() && SagaPlan.boss(n) == null) throw new AssertionError("chefe sem ficha: " + n.boss());
            }
        });
        test("todo objetivo de conversa tem quem fale e fala na cena", () -> talkGoals(saga));
        test("toda cena de conversa pertence a um objetivo ou nó e aparece no jogo", () -> talkScenes(saga));
        test("todo papel das conversas tem nome e rosto", () -> talkRoles(saga));
        test("sem vir junto, Bento some da Comporta-Mãe e da última medida", () -> bentoStayed(saga));
        test("validador encontra defeitos", StorySelfTest::validatorDefects);
        test("condições em ciclo", StorySelfTest::loops);
        test("primeira transição verdadeira vence", () -> {
            StorySession s = new StorySession(story("variavel: x = 0",
                    "[capitulo a]", "titulo: A", "efeito: x += 2", "ir: b se x > 5", "ir: c se x >= 2", "ir: b",
                    "[final b]", "titulo: B", "[final c]", "titulo: C"));
            eq("c", s.advance("a").node().id());
        });
        test("leitor recusa texto inválido e informa a linha", StorySelfTest::parserErrors);
        System.out.println("RESULTADO: " + passed + " PASS, " + failed + " FAIL");
        if (failed > 0) System.exit(1);
    }

    private static void allPaths(StoryDefinition saga) {
        Map<String, Integer> byEnding = new TreeMap<>();
        Set<String> nodes = new HashSet<>();
        Set<String> branches = new HashSet<>();
        walk(saga, new StorySession(saga).save(), 0, byEnding, nodes, branches);
        eq(ENDINGS, byEnding.keySet());
        eq(saga.nodes().keySet(), nodes);
        eq(8, branches.size());
        // 2 x 2 combinações; três permitem 3 finais e quebrar + caminhar_junto permite 2.
        eq(Map.of("mare_solta", 4, "nova_medideira", 4, "mil_comportas", 1, "longo_silencio", 2), byEnding);
        System.out.println("     caminhos por final: " + byEnding);
    }

    private static void walk(StoryDefinition saga, Map<String, String> save, int tp, Map<String, Integer> byEnding,
            Set<String> nodes, Set<String> branches) {
        StorySession s = StorySession.load(saga, save);
        eq(save, s.save());
        nodes.add(s.node().id());
        switch (s.node().kind()) {
            case ENDING -> {
                byEnding.merge(s.node().id(), 1, Integer::sum);
                branches.addAll(s.branchesOpened());
                eq(1950, tp);
            }
            case CHAPTER -> {
                for (StoryNode.Objective o : s.node().objectives()) {
                    check(s.completeObjective(s.node().id(), o.id()), "objetivo recusado");
                    s = StorySession.load(saga, s.save());
                }
                int gained = tp(s.advance(s.node().id()).rewards());
                walk(saga, s.save(), tp + gained, byEnding, nodes, branches);
            }
            case DECISION -> {
                List<StoryNode.Option> options = s.availableOptions();
                check(options.size() >= 2, "decisão sem escolha real em " + s.node().id());
                for (StoryNode.Option o : options) {
                    StorySession branch = StorySession.load(saga, save);
                    int gained = tp(branch.choose(branch.node().id(), o.id()).rewards());
                    walk(saga, branch.save(), tp + gained, byEnding, nodes, branches);
                }
            }
        }
    }

    /** Passa por cada situação de todos os caminhos: antes de cada objetivo, em cada decisão e em cada final. */
    private static void states(StoryDefinition saga, Map<String, String> save, Consumer<StorySession> visit) {
        StorySession s = StorySession.load(saga, save);
        switch (s.node().kind()) {
            case ENDING -> visit.accept(s);
            case CHAPTER -> {
                for (StoryNode.Objective o : s.node().objectives()) {
                    visit.accept(s);
                    check(s.completeObjective(s.node().id(), o.id()), "objetivo recusado");
                }
                s.advance(s.node().id());
                states(saga, s.save(), visit);
            }
            case DECISION -> {
                visit.accept(s);
                for (StoryNode.Option o : s.availableOptions()) {
                    StorySession branch = StorySession.load(saga, save);
                    branch.choose(branch.node().id(), o.id());
                    states(saga, branch.save(), visit);
                }
            }
        }
    }

    private static void talkGoals(StoryDefinition saga) {
        Set<String> talks = new TreeSet<>();
        for (StoryNode n : saga.nodes().values()) {
            for (StoryNode.Objective o : n.objectives()) {
                SagaPlan.Goal g = SagaPlan.goal(o.id());
                boolean talk = g != null && g.kind() == SagaPlan.Kind.CONVERSA;
                check(talk == (SagaTalk.speaker(o.id()) != null), "quem fala e tipo do objetivo não batem: " + o.id());
                if (talk) talks.add(o.id());
            }
        }
        Set<String> spoken = new TreeSet<>();
        states(saga, new StorySession(saga).save(), s -> {
            StoryNode.Objective o = SagaPlan.current(s);
            if (o == null || !talks.contains(o.id())) return;
            List<String> lines = SagaTalk.scene(s).get(SagaTalk.speaker(o.id()));
            check(lines != null && !lines.isEmpty(), "quem deve falar não está em cena: " + o.id());
            spoken.add(o.id());
        });
        eq(talks, spoken);
    }

    private static void talkScenes(StoryDefinition saga) {
        Set<String> valid = new HashSet<>();
        for (StoryNode n : saga.nodes().values()) {
            // Capítulo avança sozinho ao terminar os objetivos: cena com o id dele nunca apareceria.
            if (n.kind() != Kind.CHAPTER) valid.add(n.id());
            for (StoryNode.Objective o : n.objectives()) valid.add(o.id());
        }
        for (String id : SagaTalk.scenes()) check(valid.contains(id), "cena sem objetivo ou nó: " + id);
        Set<String> seen = new TreeSet<>();
        states(saga, new StorySession(saga).save(), s -> {
            StoryNode.Objective o = SagaPlan.current(s);
            if (!SagaTalk.scene(s).isEmpty()) seen.add(o == null ? s.node().id() : o.id());
        });
        eq(new TreeSet<>(SagaTalk.scenes()), seen);
    }

    private static void talkRoles(StoryDefinition saga) {
        Set<String> whos = new TreeSet<>(List.of(SagaTalk.BENTO, SagaTalk.JUSSA));
        states(saga, new StorySession(saga).save(), s -> whos.addAll(SagaTalk.scene(s).keySet()));
        for (String who : whos) {
            SagaCast.Role r = SagaCast.role(who);
            check(SagaTalk.name(who) != null, "sem nome: " + who);
            check(r != null, "sem rosto: " + who);
            check(r.look().appearance().outfit().fits(r.race()) && r.look().appearance().trait().resolve(r.race()) == r.look().appearance().trait(),
                    "roupa ou traço não serve: " + who);
        }
    }

    private static void bentoStayed(StoryDefinition saga) {
        Set<String> checked = new TreeSet<>();
        states(saga, new StorySession(saga).save(), s -> {
            String node = s.node().id();
            if (!node.equals("comporta_mae") && !node.equals("ultima_medida")) return;
            boolean came = s.variables().getOrDefault("bento", 0) == 1;
            check(came == SagaTalk.scene(s).containsKey(SagaTalk.BENTO), (came ? "Bento veio e sumiu: " : "Bento não veio e apareceu: ") + node);
            checked.add(node + (came ? " com" : " sem"));
        });
        eq(Set.of("comporta_mae com", "comporta_mae sem", "ultima_medida com", "ultima_medida sem"), checked);
    }

    private static void reviewAll(StoryDefinition saga) {
        StorySession s = new StorySession(saga);
        eq(List.of(), s.reviewPoints());
        List<String> paid = new ArrayList<>();
        play(s, paid, "seguir", "caminhar_junto", "repartir");
        eq("mil_comportas", s.node().id());
        eq(List.of("comporta_pequena", "chave_de_bento", "ultima_medida"), s.reviewPoints());

        s = StorySession.load(saga, s.save());
        s.review("ultima_medida");
        eq(1, s.variables().get("livro"));
        eq(1, s.variables().get("bento"));
        play(s, paid, "abrir");
        s.review("ultima_medida");
        play(s, paid, "guardar");
        s.review("chave_de_bento");
        eq(0, s.variables().get("bento"));
        play(s, paid, "ir_sem_ele", "adormecer");
        s = StorySession.load(saga, s.save());
        eq(ENDINGS, s.endingsSeen());

        s.review("comporta_pequena");
        eq(0, s.variables().get("livro"));
        play(s, paid, "quebrar", "caminhar_junto", "abrir");
        eq(8, s.branchesOpened().size());

        Set<String> all = new TreeSet<>();
        int total = 0;
        for (StoryNode n : saga.nodes().values()) {
            for (StoryReward r : n.rewards()) all.add(r.id());
            total += tp(n.rewards());
        }
        eq(all.size(), paid.size());
        eq(all, new TreeSet<>(paid));
        eq(3650, total);

        int before = paid.size();
        s.review("comporta_pequena");
        play(s, paid, "seguir", "caminhar_junto", "repartir");
        eq(before, paid.size());
    }

    private static void play(StorySession s, List<String> paid, String... choices) {
        int next = 0;
        while (!s.finished()) {
            StorySession.Result r;
            if (s.node().kind() == Kind.DECISION) {
                r = s.choose(s.node().id(), choices[next++]);
            } else {
                for (StoryNode.Objective o : s.node().objectives()) s.completeObjective(s.node().id(), o.id());
                r = s.advance(s.node().id());
            }
            for (StoryReward reward : r.rewards()) paid.add(reward.id());
        }
        eq(choices.length, next);
    }

    private static void invalidActions(StoryDefinition saga) {
        StorySession s = new StorySession(saga);
        Map<String, String> before = s.save();
        fails(IllegalStateException.class, () -> s.advance("poco_baixo"));
        fails(IllegalStateException.class, () -> s.choose("comporta_pequena", "quebrar"));
        fails(IllegalStateException.class, () -> s.review("comporta_pequena"));
        check(!s.completeObjective("poco_baixo", "derrotar_orcal"), "objetivo de outro capítulo aceito");
        check(!s.completeObjective("estaleiro_seco", "medir_poco"), "capítulo errado aceito");
        eq(before, s.save());
        check(s.completeObjective("poco_baixo", "medir_poco"), "objetivo válido recusado");
        check(!s.completeObjective("poco_baixo", "medir_poco"), "objetivo contado duas vezes");

        for (StoryNode.Objective o : s.node().objectives()) s.completeObjective("poco_baixo", o.id());
        s.advance("poco_baixo");
        fails(IllegalStateException.class, () -> s.advance("poco_baixo"));

        for (StoryNode.Objective o : s.node().objectives()) s.completeObjective("estaleiro_seco", o.id());
        s.advance("estaleiro_seco");
        for (String step : new String[] {"quebrar", "caminhar_junto"}) {
            s.choose(s.node().id(), step);
            while (s.node().kind() == Kind.CHAPTER) {
                for (StoryNode.Objective o : s.node().objectives()) s.completeObjective(s.node().id(), o.id());
                s.advance(s.node().id());
            }
        }
        Map<String, String> atLast = s.save();
        fails(IllegalStateException.class, () -> s.choose("ultima_medida", "repartir"));
        fails(IllegalStateException.class, () -> s.choose("ultima_medida", "adormecer"));
        eq(atLast, s.save());
    }

    private static void badSaves(StoryDefinition saga) {
        Map<String, String> good = new StorySession(saga).save();
        for (String key : good.keySet()) {
            Map<String, String> missing = new HashMap<>(good);
            missing.remove(key);
            fails(IllegalArgumentException.class, () -> StorySession.load(saga, missing));
        }
        String[][] changes = {
            {"story.version", "2"}, {"story.id", "outra"}, {"story.data", "2"}, {"story.data", "x"},
            {"story.node", "comporta_mae"}, {"story.path", "comporta_mae"}, {"story.path", "poco_baixo:abrir"},
            {"story.path", "poco_baixo,,"}, {"story.goals", "derrotar_orcal"}, {"story.goals", "medir_poco,medir_poco"},
            {"story.rewards", "a b"}, {"story.novidade", "1"}
        };
        for (String[] c : changes) {
            Map<String, String> bad = new HashMap<>(good);
            bad.put(c[0], c[1]);
            fails(IllegalArgumentException.class, () -> StorySession.load(saga, bad));
        }
        StorySession done = new StorySession(saga);
        play(done, new ArrayList<>(), "seguir", "caminhar_junto", "repartir");
        for (String key : new String[] {"story.endings", "story.branches"}) {
            Map<String, String> bad = new HashMap<>(done.save());
            bad.put(key, "");
            fails(IllegalArgumentException.class, () -> StorySession.load(saga, bad));
        }
        Map<String, String> shared = new HashMap<>(good);
        shared.put("race", "humano");
        eq(good, StorySession.load(saga, shared).save());
    }

    private static void validatorDefects() {
        String end = "[final z]\ntitulo: Z";
        finds("DESTINO_INEXISTENTE a", "[capitulo a]", "titulo: A", "ir: nada", end);
        finds("INICIO_INVALIDO a", end);
        finds("INICIO_INVALIDO a", "[final a]", "titulo: A");
        finds("INALCANCAVEL b", "[capitulo a]", "titulo: A", "ir: z", "[capitulo b]", "titulo: B", "ir: z", end);
        finds("SEM_SAIDA a", "[capitulo a]", "titulo: A", "[capitulo b]", "titulo: B", "ir: z", end);
        finds("SEM_FINAL t", "[capitulo a]", "titulo: A", "ir: a");
        finds("CICLO_SEM_SAIDA b", "[decisao a]", "titulo: A", "opcao: x | b | X", "opcao: y | z | Y",
                "[capitulo b]", "titulo: B", "ir: c", "[capitulo c]", "titulo: C", "ir: b", end);
        finds("RECOMPENSA_REPETIDA z", "[capitulo a]", "titulo: A", "recompensa: r | tp | 1", "ir: z",
                end, "recompensa: r | tp | 1");
        finds("CENA_INVALIDA a", "[capitulo a]", "titulo: A", "cena: c | nunca", "ir: z", end);
        // Defeitos que só aparecem por causa das condições.
        finds("SEM_SAIDA a", "variavel: k = 0", "[capitulo a]", "titulo: A", "ir: z se k == 1", end);
        finds("INALCANCAVEL b", "variavel: k = 0", "[capitulo a]", "titulo: A", "ir: b se k == 1", "ir: z",
                "[capitulo b]", "titulo: B", "ir: z", end);
        finds("OPCAO_IMPOSSIVEL a", "variavel: k = 0", "[decisao a]", "titulo: A", "opcao: x | z | X",
                "opcao: y | z | Y", "se: k == 1", end);
    }

    private static void loops() {
        String loop = "[capitulo a]\ntitulo: A\nefeito: n += %s\nir: z se n >= 3\nir: a\n[final z]\ntitulo: Z";
        eq(List.of(), StoryValidator.validate(story("variavel: n = 0", loop.formatted("1"))));
        finds("CICLO_SEM_SAIDA a", "variavel: n = 0", loop.formatted("0"));
        StorySession s = new StorySession(story("variavel: n = 0", loop.formatted("1")));
        for (int i = 0; i < 3; i++) s.advance("a");
        check(s.finished(), "ciclo com saída deveria terminar");
    }

    private static void parserErrors() {
        String[] bad = {
            "chave: x", "[capitulo A]", "[capitulo a]\ntitulo: A\nefeito: x = 1", "[capitulo a]\ntitulo: A\nopcao: a | b | c",
            "[capitulo a]\ntitulo: A\n[capitulo a]", "[capitulo a]\ntitulo:", "[capitulo a]\nrecompensa: r | tp | 0",
            "[capitulo a]\nrecompensa: r | item | Errado | 1", "[decisao a]\nse: x == 1", "[capitulo a]\nir: b se x ~ 1",
            "[decisao a]\nopcao: x | z | X\nopcao: x | z | X", "[capitulo a]\nobjetivo: o | O\nobjetivo: o | O",
            "variavel: v = 99999", "sem dois pontos"
        };
        for (String text : bad) {
            Exception ex = fails(IllegalArgumentException.class, () -> story(text));
            check(ex.getMessage().startsWith("linha "), "sem número de linha: " + ex.getMessage());
        }
        fails(IllegalArgumentException.class, () -> StoryParser.parse(""));
        fails(IllegalArgumentException.class, () -> StoryParser.parse("formato: 2"));
    }

    private static StoryDefinition story(String... lines) {
        return StoryParser.parse("formato: 1\nhistoria: t\nversao: 1\ntitulo: T\ninicio: a\n" + String.join("\n", lines));
    }

    private static void finds(String expected, String... lines) {
        List<StoryValidator.Issue> issues = StoryValidator.validate(story(lines));
        check(issues.stream().anyMatch(i -> (i.code() + " " + i.nodeId()).equals(expected)),
                "esperado " + expected + ", obtido " + issues);
    }

    private static String source(String[] args) throws Exception {
        if (args.length > 0) return Files.readString(Path.of(args[0]));
        try (InputStream in = StorySelfTest.class.getResourceAsStream(RESOURCE)) {
            if (in == null) throw new IllegalStateException("recurso ausente no classpath: " + RESOURCE);
            return new String(in.readAllBytes(), StandardCharsets.UTF_8);
        }
    }

    private static int tp(List<StoryReward> rewards) {
        return rewards.stream().filter(r -> r.type() == StoryReward.Type.TP).mapToInt(StoryReward::amount).sum();
    }

    private static void test(String name, Body body) {
        try {
            body.run();
            passed++;
            System.out.println("PASS " + name);
        } catch (Throwable ex) {
            failed++;
            System.out.println("FAIL " + name + ": " + ex);
        }
    }

    private static Exception fails(Class<? extends Exception> type, Body body) {
        try {
            body.run();
        } catch (Exception ex) {
            check(type.isInstance(ex), "exceção errada: " + ex);
            return ex;
        }
        throw new AssertionError("deveria ter falhado");
    }

    private static void eq(Object expected, Object actual) {
        check(expected.equals(actual), "esperado " + expected + ", obtido " + actual);
    }

    private static void check(boolean ok, String message) {
        if (!ok) throw new AssertionError(message);
    }
}
