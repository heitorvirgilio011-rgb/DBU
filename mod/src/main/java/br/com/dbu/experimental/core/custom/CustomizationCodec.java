package br.com.dbu.experimental.core.custom;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * Converte de/para Map de textos (no Forge, um CompoundTag de strings).
 * Campo inválido volta ao padrão sozinho. Save de versão futura nunca é reescrito.
 */
public final class CustomizationCodec {
    public static final int VERSION = 1;
    public static final String VERSION_KEY = "custom.versao";
    private static final String SLOT = "predef.";

    /** readOnly=true: save de versão futura. A sessão usa o padrão e a tela deve bloquear a edição. */
    public record Loaded(Customization customization, PresetBook presets, boolean readOnly, List<String> warnings) {}
    /** written=false: values é a cópia intacta do save anterior. */
    public record Saved(Map<String, String> values, boolean written) {}
    private enum VersionState { CURRENT, FUTURE, INVALID }

    private CustomizationCodec() {}

    public static Loaded decode(Map<String, String> raw) {
        Checks.present(raw);
        List<String> warnings = new ArrayList<>();
        VersionState version = version(raw);
        if (version == VersionState.FUTURE)
            return new Loaded(Customization.DEFAULT, PresetBook.EMPTY, true, List.of("Personalização salva em versão mais nova do mod; dados preservados."));
        if (version == VersionState.INVALID) warnings.add("Versão inválida em " + VERSION_KEY + "; leitura feita como versão 1.");

        Customization main = new Reader(raw, "", warnings).customization();
        PresetBook book = PresetBook.EMPTY;
        for (int slot = 1; slot <= PresetBook.MAX_PRESETS; slot++) {
            String prefix = SLOT + slot + ".";
            if (raw.keySet().stream().noneMatch(k -> k != null && k.startsWith(prefix))) continue;
            Customization c = new Reader(raw, prefix, warnings).customization();
            PresetBook.Change change = book.save(raw.get(prefix + "nome"), c, false);
            // Nome estragado ou repetido não apaga a predefinição: recebe o primeiro nome livre.
            for (int n = slot; !change.ok(); n++) {
                if (n == slot) warnings.add("Nome inválido ou repetido em " + prefix + "nome.");
                change = book.save("Predefinição " + n, c, false);
            }
            book = change.book();
        }
        return new Loaded(main, book, false, List.copyOf(warnings));
    }

    /** previous: o que está gravado agora. Chaves desconhecidas são mantidas; as deste módulo são atualizadas. */
    public static Saved encode(Customization c, PresetBook presets, Map<String, String> previous) {
        Checks.present(c, presets, previous);
        Map<String, String> out = new LinkedHashMap<>(previous);
        if (version(previous) == VersionState.FUTURE) return new Saved(out, false);
        out.keySet().removeIf(k -> k != null && k.matches("predef\\.[1-" + PresetBook.MAX_PRESETS + "]\\..*"));
        out.put(VERSION_KEY, Integer.toString(VERSION));
        write(out, "", c);
        int slot = 1;
        for (PresetBook.Preset p : presets.presets()) {
            String prefix = SLOT + slot++ + ".";
            out.put(prefix + "nome", p.name());
            write(out, prefix, p.customization());
        }
        return new Saved(out, true);
    }

    private static VersionState version(Map<String, String> raw) {
        if (!raw.containsKey(VERSION_KEY)) return VersionState.CURRENT;
        String s = raw.get(VERSION_KEY);
        if (s == null || !s.matches("0*[1-9][0-9]*")) return VersionState.INVALID;
        String digits = s.replaceFirst("^0+", "");
        return digits.length() > 9 || Integer.parseInt(digits) > VERSION ? VersionState.FUTURE : VersionState.CURRENT;
    }

    private static void write(Map<String, String> m, String p, Customization c) {
        Appearance a = c.appearance();
        m.put(p + "aparencia.pele", a.skin().hex());
        m.put(p + "aparencia.cabelo", a.hair().id());
        m.put(p + "aparencia.cabelo_cor", a.hairColor().hex());
        m.put(p + "aparencia.olhos", a.eyes().hex());
        m.put(p + "aparencia.altura", Integer.toString(a.height()));
        m.put(p + "aparencia.porte", Integer.toString(a.build()));
        m.put(p + "aparencia.roupa", a.outfit().id());
        m.put(p + "aparencia.roupa_cor1", a.outfitPrimary().hex());
        m.put(p + "aparencia.roupa_cor2", a.outfitSecondary().hex());
        m.put(p + "aparencia.traco", a.trait().id());
        m.put(p + "aparencia.traco_cor", a.traitColor().hex());
        m.put(p + "aparencia.olhos_estilo", a.eyeStyle().id());
        m.put(p + "aura.cor1", c.aura().primary().hex());
        m.put(p + "aura.cor2", c.aura().secondary().hex());
        m.put(p + "aura.forma", c.aura().shape().id());
        m.put(p + "aura.intensidade", Integer.toString(c.aura().intensity()));
        m.put(p + "treino.foco", c.training().focus().id());
        m.put(p + "treino.intensidade", c.training().intensity().id());
        m.put(p + "historia.dificuldade", c.story().difficulty().id());
        m.put(p + "historia.ritmo", c.story().pace().id());
        m.put(p + "historia.dicas", Boolean.toString(c.story().tips()));
        m.put(p + "menu.tema", c.menu().theme().id());
        m.put(p + "menu.destaque", c.menu().accent().hex());
        m.put(p + "menu.escala", Integer.toString(c.menu().scale()));
        c.menu().positions().forEach((e, pos) -> {
            String k = p + "menu.pos." + e.id() + ".";
            m.put(k + "canto", pos.anchor().id());
            m.put(k + "x", Integer.toString(pos.offsetX()));
            m.put(k + "y", Integer.toString(pos.offsetY()));
        });
    }

    private record Reader(Map<String, String> raw, String prefix, List<String> warnings) {
        Customization customization() {
            Appearance a = Appearance.DEFAULT;
            AuraConfig u = AuraConfig.DEFAULT;
            TrainingConfig t = TrainingConfig.DEFAULT;
            StoryConfig s = StoryConfig.DEFAULT;
            MenuConfig m = MenuConfig.DEFAULT;
            EnumMap<HudElement, HudPosition> positions = new EnumMap<>(HudElement.class);
            m.positions().forEach((e, d) -> {
                String k = "menu.pos." + e.id() + ".";
                positions.put(e, new HudPosition(option(k + "canto", HudAnchor.class, d.anchor()),
                    number(k + "x", 0, HudPosition.MAX_OFFSET, d.offsetX()), number(k + "y", 0, HudPosition.MAX_OFFSET, d.offsetY())));
            });
            return new Customization(
                new Appearance(color("aparencia.pele", a.skin()), option("aparencia.cabelo", HairStyle.class, a.hair()),
                    color("aparencia.cabelo_cor", a.hairColor()), color("aparencia.olhos", a.eyes()),
                    number("aparencia.altura", Appearance.MIN_HEIGHT, Appearance.MAX_HEIGHT, a.height()),
                    number("aparencia.porte", Appearance.MIN_BUILD, Appearance.MAX_BUILD, a.build()),
                    option("aparencia.roupa", OutfitStyle.class, a.outfit()),
                    color("aparencia.roupa_cor1", a.outfitPrimary()), color("aparencia.roupa_cor2", a.outfitSecondary()),
                    option("aparencia.traco", RaceTrait.class, a.trait()), color("aparencia.traco_cor", a.traitColor()),
                    option("aparencia.olhos_estilo", EyeStyle.class, a.eyeStyle())),
                new AuraConfig(color("aura.cor1", u.primary()), color("aura.cor2", u.secondary()),
                    option("aura.forma", AuraShape.class, u.shape()),
                    number("aura.intensidade", AuraConfig.MIN_INTENSITY, AuraConfig.MAX_INTENSITY, u.intensity())),
                new TrainingConfig(option("treino.foco", TrainingFocus.class, t.focus()),
                    option("treino.intensidade", TrainingIntensity.class, t.intensity())),
                new StoryConfig(option("historia.dificuldade", StoryDifficulty.class, s.difficulty()),
                    option("historia.ritmo", StoryPace.class, s.pace()), flag("historia.dicas", s.tips())),
                new MenuConfig(option("menu.tema", MenuTheme.class, m.theme()), color("menu.destaque", m.accent()),
                    number("menu.escala", MenuConfig.MIN_SCALE, MenuConfig.MAX_SCALE, m.scale()), positions));
        }
        private <T> T or(String key, Optional<T> parsed, T fallback) {
            if (parsed.isPresent()) return parsed.get();
            if (raw.containsKey(prefix + key)) warnings.add("Valor inválido em " + prefix + key + "; padrão usado.");
            return fallback;
        }
        private Rgb color(String key, Rgb fallback) { return or(key, Rgb.parse(raw.get(prefix + key)), fallback); }
        private <E extends Enum<E> & Option> E option(String key, Class<E> type, E fallback) {
            return or(key, Option.parse(type, raw.get(prefix + key)), fallback);
        }
        private int number(String key, int min, int max, int fallback) {
            String s = raw.get(prefix + key);
            Optional<Integer> n = s != null && s.matches("[0-9]{1,6}") ? Optional.of(Integer.parseInt(s)) : Optional.empty();
            return or(key, n.filter(v -> v >= min && v <= max), fallback);
        }
        private boolean flag(String key, boolean fallback) {
            String s = raw.get(prefix + key);
            return or(key, "true".equals(s) ? Optional.of(true) : "false".equals(s) ? Optional.of(false) : Optional.empty(), fallback);
        }
    }
}
