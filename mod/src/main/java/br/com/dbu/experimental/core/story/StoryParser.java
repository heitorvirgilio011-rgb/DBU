package br.com.dbu.experimental.core.story;

import br.com.dbu.experimental.core.story.StoryNode.Kind;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** Leitor estrito do formato de texto ".story". Todo erro informa a linha. */
public final class StoryParser {
    public static final int FORMAT = 1;

    private static final String ID = "[a-z0-9_]{1,64}";
    private static final Pattern SECTION = Pattern.compile("\\[(capitulo|decisao|final) (" + ID + ")]");
    private static final Pattern CONDITION = Pattern.compile("(" + ID + ")\\s*(==|!=|>=|<=|>|<)\\s*(-?\\d{1,4})");
    private static final Pattern EFFECT = Pattern.compile("(" + ID + ")\\s*(=|\\+=)\\s*(-?\\d{1,4})");
    private static final Pattern RESOURCE = Pattern.compile("[a-z0-9_.-]+:[a-z0-9_/.-]+");

    private final Map<String, Integer> variables = new LinkedHashMap<>();
    private final Map<String, StoryNode> nodes = new LinkedHashMap<>();
    private String storyId, storyTitle, start;
    private int format, version;
    private Draft draft;

    private StoryParser() {}

    /** @throws IllegalArgumentException se o texto não seguir o formato */
    public static StoryDefinition parse(String source) {
        return new StoryParser().read(source);
    }

    private StoryDefinition read(String source) {
        String[] lines = source.split("\\R", -1);
        for (int i = 0; i < lines.length; i++) {
            String line = lines[i].strip();
            if (i == 0 && line.startsWith("\uFEFF")) line = line.substring(1).strip();
            if (line.isEmpty() || line.startsWith("#")) continue;
            try {
                accept(line);
            } catch (IllegalArgumentException ex) {
                throw new IllegalArgumentException("linha " + (i + 1) + ": " + ex.getMessage(), ex);
            }
        }
        closeNode();
        require(format == FORMAT, "falta 'formato: " + FORMAT + "'");
        require(storyId != null && storyTitle != null && start != null && version > 0,
                "cabeçalho incompleto: historia, versao, titulo e inicio são obrigatórios");
        require(!nodes.isEmpty(), "história sem nós");
        return new StoryDefinition(storyId, version, storyTitle, start, variables, nodes);
    }

    private void accept(String line) {
        Matcher section = SECTION.matcher(line);
        if (section.matches()) {
            closeNode();
            require(!nodes.containsKey(section.group(2)), "nó repetido: " + section.group(2));
            draft = new Draft(section.group(2), switch (section.group(1)) {
                case "capitulo" -> Kind.CHAPTER;
                case "decisao" -> Kind.DECISION;
                default -> Kind.ENDING;
            });
            return;
        }
        require(!line.startsWith("["), "seção inválida: " + line);
        int colon = line.indexOf(':');
        require(colon > 0, "esperado 'chave: valor'");
        String key = line.substring(0, colon).strip();
        String value = line.substring(colon + 1).strip();
        require(!value.isEmpty(), "valor vazio em '" + key + "'");
        if (draft == null) header(key, value); else body(key, value);
    }

    private void header(String key, String value) {
        switch (key) {
            case "formato" -> {
                format = number(value);
                require(format == FORMAT, "formato não suportado: " + value);
            }
            case "historia" -> { once(storyId, key); storyId = id(value); }
            case "titulo" -> { once(storyTitle, key); storyTitle = value; }
            case "inicio" -> { once(start, key); start = id(value); }
            case "versao" -> { require(version == 0, "'versao' repetida"); version = number(value); }
            case "variavel" -> {
                String[] p = value.split("\\s*=\\s*", 2);
                require(p.length == 2, "use 'variavel: nome = 0'");
                require(variables.put(id(p[0]), number(p[1])) == null, "variável repetida: " + p[0]);
            }
            default -> throw new IllegalArgumentException("chave desconhecida no cabeçalho: " + key);
        }
    }

    private void body(String key, String value) {
        Draft d = draft;
        switch (key) {
            case "titulo" -> { once(d.title, key); d.title = value; }
            case "texto" -> d.text.add(value);
            case "lugar" -> { only(Kind.CHAPTER, key); once(d.place, key); d.place = id(value); }
            case "chefe" -> { only(Kind.CHAPTER, key); once(d.boss, key); d.boss = id(value); }
            case "cena" -> {
                String[] p = parts(value, 2, "cena: id | inicio, fim ou objetivo");
                d.scenes.add(new StoryNode.Scene(id(p[0]), id(p[1])));
            }
            case "objetivo" -> {
                only(Kind.CHAPTER, key);
                String[] p = parts(value, 2, "objetivo: id | texto");
                require(d.names.add(id(p[0])), "objetivo repetido: " + p[0]);
                d.objectives.add(new StoryNode.Objective(p[0], p[1]));
            }
            case "recompensa" -> {
                require(d.kind != Kind.DECISION, "decisão não paga recompensa; pague no capítulo do ramo");
                d.rewards.add(reward(value));
            }
            case "ir" -> {
                only(Kind.CHAPTER, key);
                String[] p = value.split("\\s+se\\s+", 2);
                d.transitions.add(new StoryNode.Transition(id(p[0]), conditions(p.length == 2 ? p[1] : null)));
            }
            case "opcao" -> {
                only(Kind.DECISION, key);
                closeOption();
                String[] p = parts(value, 3, "opcao: id | destino | texto");
                require(d.names.add(id(p[0])), "opção repetida: " + p[0]);
                d.option = new OptionDraft(p[0], id(p[1]), p[2]);
            }
            case "se" -> option(key).conditions.addAll(conditions(value));
            case "dica" -> { once(option(key).hint, key); d.option.hint = value; }
            case "efeito" -> {
                require(d.kind != Kind.ENDING, "final não tem efeito");
                Matcher m = EFFECT.matcher(value);
                require(m.matches(), "efeito inválido: " + value);
                StoryEffect effect = new StoryEffect(variable(m.group(1)), m.group(2).equals("+="), number(m.group(3)));
                if (d.kind == Kind.DECISION) option(key).effects.add(effect); else d.effects.add(effect);
            }
            default -> throw new IllegalArgumentException("chave desconhecida: " + key);
        }
    }

    private StoryReward reward(String value) {
        String[] p = value.split("\\s*\\|\\s*", -1);
        if (p.length == 3 && p[1].equals("tp")) {
            return new StoryReward(id(p[0]), StoryReward.Type.TP, "", positive(p[2]));
        }
        require(p.length == 4 && p[1].equals("item"),
                "use 'recompensa: id | tp | 10' ou 'recompensa: id | item | mod:item | 1'");
        require(RESOURCE.matcher(p[2]).matches(), "item inválido: " + p[2]);
        return new StoryReward(id(p[0]), StoryReward.Type.ITEM, p[2], positive(p[3]));
    }

    private List<StoryCondition> conditions(String value) {
        List<StoryCondition> result = new ArrayList<>();
        if (value == null) return result;
        for (String piece : value.split("&", -1)) {
            Matcher m = CONDITION.matcher(piece.strip());
            require(m.matches(), "condição inválida: " + piece.strip());
            result.add(new StoryCondition(variable(m.group(1)), StoryCondition.Op.of(m.group(2)), number(m.group(3))));
        }
        return result;
    }

    private void closeOption() {
        if (draft.option == null) return;
        OptionDraft o = draft.option;
        draft.options.add(new StoryNode.Option(o.id, o.text, o.target, o.conditions, o.effects,
                o.hint == null ? "" : o.hint));
        draft.option = null;
    }

    private void closeNode() {
        if (draft == null) return;
        closeOption();
        Draft d = draft;
        require(d.title != null, "nó sem título: " + d.id);
        nodes.put(d.id, new StoryNode(d.id, d.kind, d.title, d.text, d.place == null ? "" : d.place,
                d.boss == null ? "" : d.boss, d.scenes, d.objectives, d.effects, d.rewards, d.transitions, d.options));
        draft = null;
    }

    private OptionDraft option(String key) {
        only(Kind.DECISION, key);
        require(draft.option != null, "'" + key + "' antes da primeira opção");
        return draft.option;
    }

    private void only(Kind kind, String key) {
        require(draft.kind == kind, "'" + key + "' não vale neste tipo de nó");
    }

    private String variable(String name) {
        require(variables.containsKey(name), "variável não declarada: " + name);
        return name;
    }

    private static String[] parts(String value, int count, String usage) {
        String[] p = value.split("\\s*\\|\\s*", count);
        require(p.length == count && !p[count - 1].isEmpty(), "use '" + usage + "'");
        return p;
    }

    private static String id(String raw) {
        require(raw.matches(ID), "ID inválido: '" + raw + "'");
        return raw;
    }

    private static int number(String raw) {
        require(raw.matches("-?\\d{1,4}"), "número inválido: " + raw);
        return Integer.parseInt(raw);
    }

    private static int positive(String raw) {
        int n = number(raw);
        require(n > 0, "quantidade deve ser positiva");
        return n;
    }

    private static void once(String current, String key) {
        require(current == null, "'" + key + "' repetido");
    }

    private static void require(boolean ok, String message) {
        if (!ok) throw new IllegalArgumentException(message);
    }

    private static final class Draft {
        final String id;
        final Kind kind;
        String title, place, boss;
        OptionDraft option;
        final Set<String> names = new HashSet<>();
        final List<String> text = new ArrayList<>();
        final List<StoryNode.Scene> scenes = new ArrayList<>();
        final List<StoryNode.Objective> objectives = new ArrayList<>();
        final List<StoryEffect> effects = new ArrayList<>();
        final List<StoryReward> rewards = new ArrayList<>();
        final List<StoryNode.Transition> transitions = new ArrayList<>();
        final List<StoryNode.Option> options = new ArrayList<>();
        Draft(String id, Kind kind) { this.id = id; this.kind = kind; }
    }

    private static final class OptionDraft {
        final String id, target, text;
        String hint;
        final List<StoryCondition> conditions = new ArrayList<>();
        final List<StoryEffect> effects = new ArrayList<>();
        OptionDraft(String id, String target, String text) { this.id = id; this.target = target; this.text = text; }
    }
}
