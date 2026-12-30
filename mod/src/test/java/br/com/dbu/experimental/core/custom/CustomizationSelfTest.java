package br.com.dbu.experimental.core.custom;

import br.com.dbu.experimental.core.GameRules;
import br.com.dbu.experimental.core.PlayerProfile;
import br.com.dbu.experimental.core.RaceId;

import java.util.EnumSet;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Random;
import java.util.Set;

/** Autotestes sem JUnit. Roda todos os grupos e sai com código 1 se algo falhar. */
public final class CustomizationSelfTest {
    private static int checks, failures;
    private interface Block { void run() throws Exception; }

    private static void expect(boolean ok, String what) {
        checks++;
        if (!ok) { failures++; System.err.println("FAIL [" + checks + "]: " + what); }
    }
    private static void rejects(String what, Runnable r) {
        boolean refused = false;
        try { r.run(); } catch (IllegalArgumentException ex) { refused = true; }
        expect(refused, "deveria recusar: " + what);
    }
    private static void group(String name, Block b) {
        int before = failures;
        try { b.run(); }
        catch (Throwable t) { failures++; System.err.println("FAIL em " + name + ": " + t); t.printStackTrace(); }
        System.out.println((failures == before ? "PASS " : "FAIL ") + name);
    }

    public static void main(String[] args) {
        group("modelo", CustomizationSelfTest::model);
        group("visual inicial", CustomizationSelfTest::starters);
        group("racas", CustomizationSelfTest::races);
        group("treino", CustomizationSelfTest::training);
        group("gravacao", CustomizationSelfTest::codec);
        group("edicao", CustomizationSelfTest::editor);
        group("predefinicoes", CustomizationSelfTest::presets);
        group("codigo de visual", CustomizationSelfTest::lookCode);
        group("troca de raca", CustomizationSelfTest::raceChange);
        System.out.println(checks + " verificações, " + failures + " falhas");
        if (failures > 0) System.exit(1);
    }

    private static <E extends Enum<E> & Option> void uniqueIds(Class<E> type) {
        Set<String> ids = new HashSet<>();
        for (E e : type.getEnumConstants()) {
            expect(e.id().matches("[a-z0-9_]+") && ids.add(e.id()), "id estável e único " + e);
            expect(!e.label().isBlank() && Option.parse(type, e.id()).orElseThrow() == e, "leitura do id " + e);
        }
        expect(Option.parse(type, null).isEmpty() && Option.parse(type, "nada").isEmpty(), "id desconhecido " + type.getSimpleName());
    }
    private static <E extends Enum<E> & CodedOption> void uniqueCodes(Class<E> type) {
        Set<Integer> codes = new HashSet<>();
        for (E e : type.getEnumConstants()) expect(e.code() > 0 && e.code() <= 255 && codes.add(e.code()), "código único " + e);
    }

    private static void starters() {
        Set<String> looks = new HashSet<>();
        for (RaceId race : RaceId.values()) {
            Customization c = StarterLooks.forRace(race);
            expect(looks.add(LookCode.encode(c)), "visual inicial único " + race);
            CustomizationCodec.Loaded back = CustomizationCodec.decode(CustomizationCodec.encode(c, PresetBook.EMPTY, Map.of()).values());
            expect(back.customization().equals(c) && back.warnings().isEmpty(), "visual inicial grava e volta " + race);
        }
    }

    private static void races() {
        Set<String> all = new HashSet<>();
        Set<RaceTrait> natural = new HashSet<>();
        for (RaceId race : RaceId.values()) {
            expect(StarterLooks.models(race).size() == 3 && StarterLooks.models(race).get(0).equals(StarterLooks.forRace(race)), "três modelos, o primeiro é o inicial " + race);
            Appearance now = StarterLooks.forRace(race).appearance();
            for (Customization c : StarterLooks.models(race)) {
                expect(all.add(LookCode.encode(c)) && c.appearance().trait().fits(race), "modelo único e com traço da raça " + race);
                now = StarterLooks.nextModel(race, now).appearance();
            }
            expect(now.equals(StarterLooks.forRace(race).appearance()), "três cliques em Modelo voltam ao começo " + race);
            expect(StarterLooks.nextModel(race, now.withBody(85, 80)).equals(StarterLooks.forRace(race)), "visual próprio vai para o primeiro modelo " + race);
            RaceTrait own = RaceTrait.DA_RACA.resolve(race);
            expect(own != RaceTrait.NENHUM && natural.add(own) && RaceTrait.options(race).size() >= 4, "traço próprio da raça " + race);
            expect(RaceTrait.NENHUM.resolve(race) == RaceTrait.NENHUM, "dá para ficar sem traço " + race);
            for (RaceTrait t : RaceTrait.values())
                expect(t.resolve(race).fits(race) && t.resolve(race) != RaceTrait.DA_RACA && (t == RaceTrait.DA_RACA || !t.fits(race) || t.resolve(race) == t), "traço resolvido " + race + "/" + t);
            boolean bald = race == RaceId.NAMEKUSEIJIN || race == RaceId.CLA_FREEZA || race == RaceId.MAJIN;
            for (HairStyle s : HairStyle.values())
                expect(Appearance.DEFAULT.withHair(s, Appearance.DEFAULT.hairColor()).shownHair(race) == (bald ? HairStyle.SEIXO : s), "cabelo desenhado " + race + "/" + s);
            expect(HairStyle.options(race).size() == (bald ? 1 : HairStyle.values().length), "cabelos oferecidos " + race);
            for (OutfitStyle o : OutfitStyle.values())
                expect(Appearance.DEFAULT.withOutfit(o, Appearance.DEFAULT.skin(), Appearance.DEFAULT.skin()).shownOutfit(race).fits(race), "roupa serve na raça " + race + "/" + o);
            for (Customization c : StarterLooks.models(race))
                expect((!bald || c.appearance().hair() == HairStyle.SEIXO) && c.appearance().outfit().fits(race), "modelo respeita a raça " + race);
            Rgb pink = new Rgb(0xFF00AA);
            Appearance a = Appearance.DEFAULT;
            expect(a.shownTraitColor(race).equals(race == RaceId.NAMEKUSEIJIN || race == RaceId.MAJIN ? a.skin() : own.color()), "padrão usa a cor natural " + race);
            expect(a.paintTrait(race, pink).trait() == own && a.paintTrait(race, pink).shownTraitColor(race).equals(pink), "pintar fixa o traço " + race);
            for (RaceId other : RaceId.values()) if (other != race)
                expect(a.paintTrait(race, pink).shownTraitColor(other).equals(a.naturalTraitColor(other)), "traço de outra raça não vaza " + race + "/" + other);
            for (var palette : java.util.List.of(RacePalette.skin(race), RacePalette.trait(race), RacePalette.HAIR, RacePalette.EYES, RacePalette.CLOTH, RacePalette.LIGHT))
                expect(new HashSet<>(palette).size() == RacePalette.SIZE, "oito cores diferentes " + race);
            Random r = new Random(5);
            for (int n = 0; n < 50; n++) {
                Customization c = StarterLooks.random(race, r);
                expect(HairStyle.options(race).contains(c.appearance().hair()) && c.appearance().outfit().fits(race) && c.appearance().trait().fits(race) && RacePalette.skin(race).contains(c.appearance().skin())
                    && CustomizationCodec.decode(CustomizationCodec.encode(c, PresetBook.EMPTY, Map.of()).values()).customization().equals(c), "sorteio válido " + race);
            }
        }
    }

    private static void model() {
        uniqueIds(HairStyle.class); uniqueIds(OutfitStyle.class); uniqueIds(AuraShape.class); uniqueIds(Section.class); uniqueIds(RaceTrait.class); uniqueCodes(RaceTrait.class);
        uniqueIds(TrainingActivity.class); uniqueIds(TrainingFocus.class); uniqueIds(TrainingIntensity.class);
        uniqueIds(StoryDifficulty.class); uniqueIds(StoryPace.class); uniqueIds(MenuTheme.class);
        uniqueIds(HudElement.class); uniqueIds(HudAnchor.class);
        uniqueCodes(HairStyle.class); uniqueCodes(OutfitStyle.class); uniqueCodes(AuraShape.class); uniqueIds(EyeStyle.class); uniqueCodes(EyeStyle.class);

        Appearance a = Appearance.DEFAULT;
        expect(a.withBody(85, 80).height() == 85 && a.withBody(115, 120).build() == 120, "limites do corpo aceitos");
        rejects("altura 84", () -> a.withBody(84, 100));
        rejects("altura 116", () -> a.withBody(116, 100));
        rejects("porte 79", () -> a.withBody(100, 79));
        rejects("porte 121", () -> a.withBody(100, 121));
        rejects("cabelo nulo", () -> a.withHair(null, a.hairColor()));
        rejects("cor negativa", () -> new Rgb(-1));
        rejects("cor grande", () -> new Rgb(0x1000000));
        rejects("aura 101", () -> new AuraConfig(a.skin(), a.skin(), AuraShape.FIOS_DE_TEAR, 101));
        rejects("escala 151", () -> new MenuConfig(MenuTheme.PAPER, a.skin(), 151, Map.of()));
        rejects("posição negativa", () -> new HudPosition(HudAnchor.TOP_LEFT, -1, 0));
        rejects("aba nula", () -> Customization.DEFAULT.with((AuraConfig) null));
        expect(new Rgb(10).hex().equals("#00000A") && Rgb.parse("#00000a").orElseThrow().value() == 10, "cor em texto");
        expect(Rgb.parse("00000A").isEmpty() && Rgb.parse("#12345G").isEmpty() && Rgb.parse("#1234567").isEmpty(), "cor malformada");

        Map<HudElement, HudPosition> mutable = new HashMap<>();
        mutable.put(HudElement.KI_BAR, new HudPosition(HudAnchor.BOTTOM_LEFT, 1, 2));
        MenuConfig menu = new MenuConfig(MenuTheme.PAPER, a.skin(), 100, mutable);
        mutable.clear();
        expect(menu.position(HudElement.KI_BAR).offsetY() == 2 && menu.positions().size() == HudElement.values().length, "mapa copiado e completo");
        boolean locked = false;
        try { menu.positions().clear(); } catch (UnsupportedOperationException ex) { locked = true; }
        expect(locked, "mapa de posições imutável");
        expect(new HudPosition(HudAnchor.BOTTOM_RIGHT, 10, 20).resolve(320, 240, 100, 10).equals(new HudPosition.Point(210, 210)), "canto inferior direito");
        for (HudAnchor anchor : HudAnchor.values()) {
            HudPosition.Point p = new HudPosition(anchor, 400, 400).resolve(320, 240, 100, 10);
            expect(p.x() >= 0 && p.x() <= 220 && p.y() >= 0 && p.y() <= 230, "elemento dentro da tela " + anchor);
        }
    }

    private static void training() {
        for (TrainingActivity act : TrainingActivity.values()) {
            expect(TrainingConfig.DEFAULT.effect(act).equals(new TrainingEffect(100, 100, 100, 0)), "padrão igual ao núcleo " + act);
            for (TrainingFocus f : TrainingFocus.values()) for (TrainingIntensity i : TrainingIntensity.values()) {
                TrainingEffect e = new TrainingConfig(f, i).effect(act);
                String name = act + "/" + f + "/" + i + " " + e;
                boolean moreGain = e.gainPercent() > 100;
                boolean costs = e.waitPercent() > 100 || e.kiCostPercent() > 100 || e.failurePercent() > 0;
                expect(!moreGain || costs, "ganho maior exige custo " + name);
                boolean relief = e.waitPercent() < 100 || e.kiCostPercent() < 100;
                expect(!relief || e.gainPercent() < 100 || costs, "alívio exige perda " + name);
                // Ganho esperado por tempo de espera nunca passa do padrão.
                expect(e.gainPercent() * (100 - e.failurePercent()) <= 100 * e.waitPercent(), "ganho por tempo justo " + name);
            }
        }
        TrainingEffect body = new TrainingConfig(TrainingFocus.BODY, TrainingIntensity.NORMAL).effect(TrainingActivity.PHYSICAL);
        long total = 0; int carry = 0;
        for (int n = 0; n < 5; n++) { TrainingEffect.Award w = body.award(2, carry); total += w.tp(); carry = w.carry(); }
        expect(total == 12 && carry == 0, "sobra de TP acumula sem perder nem criar");
        TrainingEffect hard = new TrainingConfig(TrainingFocus.BALANCED, TrainingIntensity.HARD).effect(TrainingActivity.MENTAL);
        expect(hard.kiCost(GameRules.MENTAL_START_KI) == 14 && hard.waitTicks(1200) == 1440, "custos aplicados");
        expect(hard.fails(9) && !hard.fails(10), "limite do risco");
        expect(hard.kiCost(1) == 2, "custo arredonda para cima");
        rejects("sorteio 100", () -> hard.fails(100));
        rejects("sobra 100", () -> hard.award(1, 100));
    }

    private static Customization sample(Random r) {
        Map<HudElement, HudPosition> pos = new HashMap<>();
        for (HudElement e : HudElement.values()) pos.put(e, new HudPosition(pick(r, HudAnchor.values()), r.nextInt(401), r.nextInt(401)));
        return new Customization(
            new Appearance(rgb(r), pick(r, HairStyle.values()), rgb(r), rgb(r), 85 + r.nextInt(31), 80 + r.nextInt(41),
                pick(r, OutfitStyle.values()), rgb(r), rgb(r), pick(r, RaceTrait.values()), rgb(r), pick(r, EyeStyle.values())),
            new AuraConfig(rgb(r), rgb(r), pick(r, AuraShape.values()), r.nextInt(101)),
            new TrainingConfig(pick(r, TrainingFocus.values()), pick(r, TrainingIntensity.values())),
            new StoryConfig(pick(r, StoryDifficulty.values()), pick(r, StoryPace.values()), r.nextBoolean()),
            new MenuConfig(pick(r, MenuTheme.values()), rgb(r), 75 + r.nextInt(76), pos));
    }
    private static <T> T pick(Random r, T[] v) { return v[r.nextInt(v.length)]; }
    private static Rgb rgb(Random r) { return new Rgb(r.nextInt(0x1000000)); }
    private static PresetBook book(PresetBook b, String name, Customization c) {
        PresetBook.Change ch = b.save(name, c, false);
        if (!ch.ok()) throw new AssertionError(ch.message());
        return ch.book();
    }

    private static void codec() {
        Random r = new Random(7);
        CustomizationCodec.Loaded empty = CustomizationCodec.decode(Map.of());
        expect(empty.customization().equals(Customization.DEFAULT) && !empty.readOnly() && empty.warnings().isEmpty(), "save vazio usa padrão");
        for (int n = 0; n < 200; n++) {
            Customization c = sample(r);
            PresetBook b = PresetBook.EMPTY;
            for (int k = 0; k < n % 6; k++) b = book(b, "Visual " + k, sample(r));
            CustomizationCodec.Loaded back = CustomizationCodec.decode(CustomizationCodec.encode(c, b, Map.of()).values());
            expect(back.customization().equals(c) && back.presets().equals(b) && back.warnings().isEmpty(), "ida e volta " + n);
        }

        Customization c = sample(r);
        PresetBook one = book(PresetBook.EMPTY, "Festa", sample(r));
        Map<String, String> good = CustomizationCodec.encode(c, one, Map.of()).values();
        Map<String, String> defaults = CustomizationCodec.encode(Customization.DEFAULT, PresetBook.EMPTY, Map.of()).values();
        for (String key : defaults.keySet()) {
            if (key.equals(CustomizationCodec.VERSION_KEY)) continue;
            for (String bad : new String[]{"?", "", "-1", "99999999999", null}) {
                Map<String, String> broken = new LinkedHashMap<>(good);
                broken.put(key, bad);
                CustomizationCodec.Loaded l = CustomizationCodec.decode(broken);
                Map<String, String> expected = new LinkedHashMap<>(good);
                expected.put(key, defaults.get(key));
                expect(l.warnings().size() == 1 && CustomizationCodec.encode(l.customization(), l.presets(), Map.of()).values().equals(expected),
                    "só " + key + " volta ao padrão com " + bad);
            }
            Map<String, String> missing = new LinkedHashMap<>(good);
            missing.remove(key);
            expect(CustomizationCodec.decode(missing).warnings().isEmpty(), "chave ausente sem aviso " + key);
        }
        // Chaves gravadas são contrato de save: mudar esta lista exige migração.
        expect(defaults.size() == 37 && defaults.get("aparencia.olhos_estilo").equals("da_raca") && defaults.get("aparencia.traco").equals("da_raca") && defaults.get("aparencia.cabelo").equals("mare_rasa") && defaults.get("treino.foco").equals("equilibrado")
            && defaults.get("menu.pos.ki.canto").equals("topo_esquerda") && defaults.get("custom.versao").equals("1"), "chaves estáveis");

        // Save anterior a esta rodada não tem as chaves de traço: abre sem aviso e sem mudar o resto.
        Map<String, String> before = new LinkedHashMap<>(good);
        before.keySet().removeIf(k -> k.contains("aparencia.traco"));
        CustomizationCodec.Loaded opened = CustomizationCodec.decode(before);
        expect(opened.warnings().isEmpty() && opened.customization().equals(c.with(c.appearance().withTrait(RaceTrait.DA_RACA, RaceTrait.DA_RACA.color()))), "save antigo abre com o traço da raça");
        Map<String, String> noEyes = new LinkedHashMap<>(good);
        noEyes.keySet().removeIf(k -> k.contains("olhos_estilo"));
        CustomizationCodec.Loaded plain = CustomizationCodec.decode(noEyes);
        expect(plain.warnings().isEmpty() && plain.customization().equals(c.with(c.appearance().withEyeStyle(EyeStyle.DA_RACA))), "save da TX102 abre com os olhos da raça");

        for (String v : new String[]{"2", "0002", "999999999999999999999"}) {
            Map<String, String> future = new LinkedHashMap<>(good);
            future.put(CustomizationCodec.VERSION_KEY, v);
            future.put("nova.opcao", "x");
            Map<String, String> copy = new LinkedHashMap<>(future);
            expect(CustomizationCodec.decode(future).readOnly(), "versão futura só leitura " + v);
            CustomizationCodec.Saved s = CustomizationCodec.encode(Customization.DEFAULT, PresetBook.EMPTY, future);
            expect(!s.written() && s.values().equals(copy) && future.equals(copy), "versão futura preservada " + v);
        }
        for (String v : new String[]{"abc", "0", "-2", ""}) {
            Map<String, String> odd = new LinkedHashMap<>(good);
            odd.put(CustomizationCodec.VERSION_KEY, v);
            CustomizationCodec.Loaded l = CustomizationCodec.decode(odd);
            expect(!l.readOnly() && l.customization().equals(c) && l.warnings().size() == 1, "versão estragada não perde dados " + v);
        }
        Map<String, String> extra = new LinkedHashMap<>(good);
        extra.put("outro.modulo", "42");
        Map<String, String> saved = CustomizationCodec.encode(c, PresetBook.EMPTY, extra).values();
        expect("42".equals(saved.get("outro.modulo")) && saved.keySet().stream().noneMatch(k -> k.startsWith("predef.")),
            "chave desconhecida mantida e predefinição apagada removida");
        expect(extra.containsKey("predef.1.nome"), "mapa de entrada não é alterado");

        Map<String, String> names = new LinkedHashMap<>(
            CustomizationCodec.encode(c, book(book(one, "B", c), "Predefinição 3", c), Map.of()).values());
        names.put("predef.1.nome", "§c");
        names.put("predef.2.nome", "PREDEFINIÇÃO 1");
        CustomizationCodec.Loaded fixed = CustomizationCodec.decode(names);
        expect(fixed.presets().presets().size() == 3 && fixed.warnings().size() == 2
            && fixed.presets().presets().get(0).customization().equals(one.presets().get(0).customization()), "nome ruim não apaga predefinição");
    }

    private static void editor() {
        CustomizationEditor ed = new CustomizationEditor(Customization.DEFAULT);
        expect(!ed.hasChanges() && !ed.canUndo() && !ed.undo(), "começa limpo");
        expect(ed.edit(c -> c.with(c.appearance().withBody(110, 90))).ok() && ed.hasChanges(), "rascunho alterado");
        expect(ed.saved().equals(Customization.DEFAULT), "salvo não muda antes de confirmar");
        Customization draft = ed.draft();
        CustomizationEditor.EditResult bad = ed.edit(c -> c.with(c.appearance().withBody(999, 100)));
        expect(!bad.ok() && !bad.message().isBlank() && ed.draft().equals(draft), "erro não muda rascunho");
        expect(!ed.edit(c -> null).ok(), "nulo recusado");
        expect(ed.confirm().equals(draft) && !ed.hasChanges(), "confirmar");
        expect(ed.undo() && ed.draft().equals(Customization.DEFAULT) && ed.hasChanges(), "desfazer depois de confirmar volta ao rascunho");
        ed.discard();
        expect(ed.draft().equals(draft) && ed.undo() && ed.draft().equals(Customization.DEFAULT), "descartar e desfazer o descarte");

        Customization full = sample(new Random(3));
        CustomizationEditor e2 = new CustomizationEditor(full);
        e2.restoreDefaults(EnumSet.of(Section.AURA));
        expect(e2.draft().equals(full.with(AuraConfig.DEFAULT)), "restaurar só uma aba");
        e2.restoreDefaults(EnumSet.allOf(Section.class));
        expect(e2.draft().equals(Customization.DEFAULT) && e2.saved().equals(full), "restaurar tudo no rascunho");
        for (Section s : Section.values())
            expect(!full.withSections(Customization.DEFAULT, EnumSet.of(s)).equals(full), "aba copiada " + s);

        for (int n = 0; n < 200; n++) { int h = 85 + n % 31; e2.edit(c -> c.with(c.appearance().withBody(h, 100))); }
        int undone = 0;
        while (e2.undo()) undone++;
        expect(undone == CustomizationEditor.MAX_UNDO, "histórico limitado");

        CustomizationEditor net = new CustomizationEditor(Customization.DEFAULT);
        net.edit(c -> full);
        Customization sent = net.draft();
        net.edit(c -> c.with(AuraConfig.DEFAULT));
        net.serverSaved(sent);
        expect(net.saved().equals(sent) && net.draft().aura().equals(AuraConfig.DEFAULT) && net.hasChanges(), "resposta do servidor não apaga edição nova");
        CustomizationEditor idle = new CustomizationEditor(Customization.DEFAULT);
        idle.serverSaved(full);
        expect(idle.draft().equals(full) && !idle.hasChanges(), "sem edição, acompanha o servidor");
    }

    private static void presets() {
        Customization c = Customization.DEFAULT;
        for (String bad : new String[]{null, "", "   ", "§cVermelho", "a\nb", "-x", "a/b", "x".repeat(25), "x".repeat(10000), "😀"})
            expect(!PresetBook.EMPTY.save(bad, c, false).ok(), "nome recusado " + (bad == null ? null : bad.substring(0, Math.min(10, bad.length()))));
        expect(PresetBook.normalizeName("  Festa Junina_2 ").orElseThrow().equals("Festa Junina_2"), "nome aparado");
        expect(PresetBook.normalizeName("Ac\u0327a\u0303o").orElseThrow().equals("Ação"), "acento normalizado");
        expect(PresetBook.normalizeName("x".repeat(24)).isPresent(), "24 letras aceitas");
        PresetBook b = PresetBook.EMPTY;
        for (int n = 1; n <= 5; n++) b = book(b, "P" + n, c);
        expect(!b.save("P6", c, false).ok() && b.presets().size() == 5, "limite de cinco");
        Customization other = sample(new Random(1));
        expect(!b.save("p3", other, false).ok(), "nome repetido pede confirmação");
        PresetBook.Change rep = b.save("p3", other, true);
        expect(rep.ok() && rep.book().presets().size() == 5 && rep.book().find("P3").orElseThrow().customization().equals(other), "substituir com cinco");
        expect(b.find("P3").orElseThrow().customization().equals(c), "livro antigo intacto");
        PresetBook.Change del = b.delete("P1");
        expect(del.ok() && del.book().find("P1").isEmpty() && !del.book().delete("P1").ok(), "apagar");
        expect(PresetBook.EMPTY.presets().isEmpty(), "livro vazio não muda");
    }

    private static void lookCode() {
        Random r = new Random(11);
        for (int n = 0; n < 300; n++) {
            Customization c = sample(r);
            String code = LookCode.encode(c);
            LookCode.Result res = LookCode.decode(" " + code + "\n");
            expect(code.length() == 53 && res.ok() && res.look().appearance().equals(c.appearance()) && res.look().aura().equals(c.aura()), "ida e volta " + n);
        }
        Customization mine = sample(r), theirs = sample(r);
        String code = LookCode.encode(theirs);
        Customization applied = LookCode.decode(code).look().applyTo(mine);
        expect(applied.aura().equals(theirs.aura()) && applied.training().equals(mine.training())
            && applied.story().equals(mine.story()) && applied.menu().equals(mine.menu()), "código muda só aparência e aura");
        String alphabet = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789-_";
        boolean allCaught = true;
        for (int i = LookCode.PREFIX.length(); i < code.length(); i++) for (char ch : alphabet.toCharArray())
            if (ch != code.charAt(i) && LookCode.decode(code.substring(0, i) + ch + code.substring(i + 1)).ok()) allCaught = false;
        expect(allCaught, "todo erro de um caractere é detectado");
        for (String bad : new String[]{null, "", "oi", code.substring(1), code.substring(0, 52), code + "A", "x".repeat(100000),
                code.substring(0, 20) + "!" + code.substring(21), "DBU4-" + code.substring(5), "DBU2-" + code.substring(5), "DBU1-" + code.substring(5), "DBU0-", "DBU1-", "DBU2-", "DBU3-"})
            expect(!LookCode.decode(bad).ok() && LookCode.decode(bad).look() == null, "código recusado");
        expect(LookCode.decode("DBU4-abc").message().contains("versão"), "avisa versão diferente");
        // CRC correto não basta: valores fora do limite também são recusados.
        for (int[] change : new int[][]{{3, 200}, {10, 255}, {11, 0}, {12, 99}, {25, 77}, {26, 101}, {27, 99}, {31, 0}, {31, 99}})
            expect(!LookCode.decode(forged(code, change[0], change[1])).ok(), "valor forjado no byte " + change[0]);
        expect(LookCode.decode(forged(code, 0, 5)).ok(), "controle: a forja com valor válido passa");
        // Código real gerado pela TX86 com o visual inicial que o Saiyajin tinha nela.
        LookCode.Result old = LookCode.decode("DBU1-mmJAA1s6Hmt6OmZqA3pLKsm0isRqPerZsAE8d2yVmg");
        Appearance first = new Appearance(new Rgb(0x9A6240), HairStyle.TELHADO, new Rgb(0x5B3A1E), new Rgb(0x6B7A3A), 102, 106, OutfitStyle.COURACA_DE_CASCA, new Rgb(0x7A4B2A), new Rgb(0xC9B48A));
        AuraConfig glow = new AuraConfig(new Rgb(0xC46A3D), new Rgb(0xEAD9B0), AuraShape.ANEIS_DE_ECO, AuraConfig.DEFAULT.intensity());
        expect(old.ok() && old.look().appearance().equals(first) && old.look().aura().equals(glow), "código antigo DBU1 continua valendo");
        // Código real gerado pela TX102 com o terceiro modelo do Saiyajin.
        LookCode.Result two = LookCode.decode("DBU2-zpZoCRwaIFs6Hm5yByQmLrB6RY9v4PTx3gQ8CjoqIth4ZpM");
        // Escrito por extenso: o modelo atual pode mudar, o visual guardado no código não.
        Customization third = Customization.DEFAULT
            .with(new Appearance(new Rgb(0xCE9668), HairStyle.JUBA_LONGA, new Rgb(0x1C1A20), new Rgb(0x5B3A1E), 110, 114, OutfitStyle.ARMADURA_DE_BATALHA, new Rgb(0x24262E), new Rgb(0xB07A45), RaceTrait.CAUDA_SOLTA, new Rgb(0x3A2A22)))
            .with(new AuraConfig(new Rgb(0x8F6FE0), new Rgb(0xF4F1DE), AuraShape.FIOS_DE_TEAR, AuraConfig.DEFAULT.intensity()));
        expect(two.ok() && two.look().appearance().equals(third.appearance()) && two.look().aura().equals(third.aura()), "código antigo DBU2 continua valendo com os olhos da raça");
        for (EyeStyle e : EyeStyle.values()) {
            Appearance a = third.appearance().withEyeStyle(e);
            expect(a.eyeStyle() == e && a.withSkin(new Rgb(1)).withHair(HairStyle.SEIXO, new Rgb(2)).withEyes(new Rgb(3)).withBody(90, 90).withOutfit(OutfitStyle.COLETE_ABERTO, new Rgb(4), new Rgb(5)).paintTrait(RaceId.MAJIN, new Rgb(6)).eyeStyle() == e, "estilo sobrevive às outras mudanças " + e);
        }
    }
    private static String forged(String code, int index, int value) {
        byte[] b = java.util.Base64.getUrlDecoder().decode(code.substring(5));
        b[index] = (byte) value;
        java.util.zip.CRC32 crc = new java.util.zip.CRC32();
        crc.update(new byte[]{'D', 'B', 'U', '3', '-'});
        crc.update(b, 0, 32);
        java.nio.ByteBuffer.wrap(b).putInt(32, (int) crc.getValue());
        return "DBU3-" + java.util.Base64.getUrlEncoder().withoutPadding().encodeToString(b);
    }

    private static RaceChangeRules.Context ctx(RaceId race, long tp, long now) { return new RaceChangeRules.Context(race, tp, false, now); }
    private static void raceChange() {
        RaceId from = RaceId.HUMANO, to = RaceId.MAJIN;
        long cost = RaceChangeRules.COST_TP, t = 1000, cd = RaceChangeRules.COOLDOWN_TICKS;
        RaceChangeRules.State fresh = RaceChangeRules.State.NEW;
        expect(status(RaceChangeRules.confirm(ctx(from, cost, t), fresh, to), "NOTHING_PENDING"), "sem pedido não confirma");
        expect(status(RaceChangeRules.request(ctx(from, cost - 1, t), fresh, to), "NOT_ENOUGH_TP"), "TP insuficiente");
        expect(status(RaceChangeRules.request(ctx(from, cost, t), fresh, from), "SAME_RACE"), "mesma raça");
        expect(status(RaceChangeRules.request(ctx(from, cost, t), fresh, null), "INVALID_INPUT"), "raça nula");
        expect(status(RaceChangeRules.request(new RaceChangeRules.Context(from, cost, true, t), fresh, to), "BUSY"), "ocupado");
        RaceChangeRules.Result req = RaceChangeRules.request(ctx(from, cost, t), fresh, to);
        expect(status(req, "AWAITING_CONFIRMATION") && req.newRace() == null && req.tpCost() == 0, "etapa 1 não cobra");
        RaceChangeRules.State st = req.state();
        RaceChangeRules.Result soon = RaceChangeRules.confirm(ctx(from, cost, t + 39), st, to);
        expect(status(soon, "TOO_SOON") && soon.waitTicks() == 1 && soon.state().equals(st), "clique duplo não confirma");
        expect(status(RaceChangeRules.confirm(ctx(from, cost, t + 601), st, to), "EXPIRED"), "expira");
        expect(status(RaceChangeRules.confirm(ctx(from, cost, t - 1), st, to), "EXPIRED"), "relógio voltou");
        expect(status(RaceChangeRules.confirm(ctx(from, cost, t + 40), st, RaceId.SAIYAJIN), "DIFFERENT_REQUEST"), "alvo diferente");
        expect(status(RaceChangeRules.confirm(ctx(RaceId.SAIYAJIN, cost, t + 40), st, to), "DIFFERENT_REQUEST"), "raça mudou no meio");
        expect(status(RaceChangeRules.confirm(ctx(from, cost - 1, t + 40), st, to), "NOT_ENOUGH_TP"), "TP gasto no meio");
        expect(status(RaceChangeRules.confirm(new RaceChangeRules.Context(from, cost, true, t + 40), st, to), "BUSY"), "combate no meio");
        RaceChangeRules.Result cancelled = RaceChangeRules.cancel(st);
        expect(status(cancelled, "CANCELLED") && cancelled.state().equals(fresh), "cancelar limpa o pedido");
        for (long when : new long[]{t + 40, t + 600}) {
            RaceChangeRules.Result ok = RaceChangeRules.confirm(ctx(from, cost, when), st, to);
            expect(ok.approved() && ok.newRace() == to && ok.tpCost() == cost && ok.state().lastChangeTick() == when, "aprovada em " + when);
            expect(status(RaceChangeRules.confirm(ctx(to, cost, when), ok.state(), to), "NOTHING_PENDING"), "não aprova duas vezes");
            RaceChangeRules.State later = RaceChangeRules.State.restored(when);
            RaceChangeRules.Result wait = RaceChangeRules.request(ctx(to, cost, when + cd - 1), later, from);
            expect(status(wait, "COOLDOWN") && wait.waitTicks() == 1, "espera ativa");
            expect(status(RaceChangeRules.request(ctx(to, cost, when - 1), later, from), "COOLDOWN"), "voltar relógio não burla espera");
            expect(status(RaceChangeRules.request(ctx(to, cost, when + cd), later, from), "AWAITING_CONFIRMATION"), "espera termina");
        }
        rejects("estado estragado", () -> RaceChangeRules.State.restored(-2));

        // Caminho descrito em INTEGRACAO.md: reconstruir o perfil pelo restore já existente.
        PlayerProfile p = PlayerProfile.restore("humano", cost + 150, 60, 7, 900, 800, 700, "FIGHT", true, false, true, false, 1, 2, 3, "demo:mundo");
        PlayerProfile q = PlayerProfile.restore(to.id(), p.tp() - cost, p.ki(), p.mentalMastery(), p.lastMentalRewardTick(),
            p.lastPhysicalRewardTick(), p.lastKiChargeTick(), p.stage().name(), p.didPhysical(), p.didMental(), p.mentalSkipped(),
            p.missionRewarded(), p.originX(), p.originY(), p.originZ(), p.originDimension());
        expect(q.race() == to && q.tp() == 150 && q.ki() == 60 && q.mentalMastery() == 7 && q.lastMentalRewardTick() == 900
            && q.lastPhysicalRewardTick() == 800 && q.lastKiChargeTick() == 700 && q.stage() == p.stage() && q.mentalSkipped()
            && q.originZ() == 3 && p.race() == from && p.tp() == cost + 150, "perfil reconstruído sem perder campos");
    }
    private static boolean status(RaceChangeRules.Result r, String name) { return r.status().name().equals(name) && !r.message().isBlank(); }
}
