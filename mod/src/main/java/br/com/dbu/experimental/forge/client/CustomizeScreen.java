package br.com.dbu.experimental.forge.client;

import br.com.dbu.experimental.core.RaceId;
import br.com.dbu.experimental.core.custom.*;
import br.com.dbu.experimental.forge.DbuMenuScreen;
import br.com.dbu.experimental.forge.net.DbuNet;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.ConfirmScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

import java.util.Arrays;
import java.util.List;
import java.util.Random;
import java.util.Set;
import java.util.function.BiFunction;
import java.util.function.Consumer;
import java.util.function.Function;

/** Personalização em abas. Edita só o rascunho; quem grava é o servidor. */
public final class CustomizeScreen extends Screen implements Ui.Page {
    private record ColorSlot(String label, Function<Customization, Rgb> get, BiFunction<Customization, Rgb, Customization> set, Function<RaceId, List<Rgb>> palette) {}
    private static final String TRAIT = "Traço", HAIR = "Cabelo", EYES = "Olhos";
    private static final int SIDE = 108;
    private static final List<ColorSlot> LOOK_COLORS = List.of(
        new ColorSlot("Pele", c -> c.appearance().skin(), (c, v) -> c.with(c.appearance().withSkin(v)), RacePalette::skin),
        new ColorSlot(HAIR, c -> c.appearance().hairColor(), (c, v) -> c.with(c.appearance().withHair(c.appearance().hair(), v)), r -> RacePalette.HAIR),
        new ColorSlot(EYES, c -> c.appearance().eyes(), (c, v) -> c.with(c.appearance().withEyes(v)), r -> RacePalette.EYES),
        new ColorSlot("Roupa", c -> c.appearance().outfitPrimary(), (c, v) -> c.with(c.appearance().withOutfit(c.appearance().outfit(), v, c.appearance().outfitSecondary())), r -> RacePalette.CLOTH),
        new ColorSlot("Detalhe", c -> c.appearance().outfitSecondary(), (c, v) -> c.with(c.appearance().withOutfit(c.appearance().outfit(), c.appearance().outfitPrimary(), v)), r -> RacePalette.CLOTH),
        new ColorSlot(TRAIT, c -> c.appearance().shownTraitColor(race()), (c, v) -> c.with(c.appearance().paintTrait(race(), v)), RacePalette::trait));
    private static final List<ColorSlot> AURA_COLORS = List.of(
        new ColorSlot("Cor 1", c -> c.aura().primary(), (c, v) -> c.with(new AuraConfig(v, c.aura().secondary(), c.aura().shape(), c.aura().intensity())), r -> RacePalette.LIGHT),
        new ColorSlot("Cor 2", c -> c.aura().secondary(), (c, v) -> c.with(new AuraConfig(c.aura().primary(), v, c.aura().shape(), c.aura().intensity())), r -> RacePalette.LIGHT));
    private static final List<ColorSlot> MENU_COLORS = List.of(
        new ColorSlot("Destaque", c -> c.menu().accent(), (c, v) -> c.with(new MenuConfig(c.menu().theme(), v, c.menu().scale(), c.menu().positions())), r -> RacePalette.LIGHT));
    private static RaceId race() { return RaceId.parse(ClientState.own.race()).orElse(RaceId.HUMANO); }

    private final CustomizationEditor editor = new CustomizationEditor(ClientState.custom);
    private final LookPreview view = new LookPreview();
    private final Random random = new Random();
    private Section tab = Section.APPEARANCE;
    private int color;
    /** Mexendo nos olhos, a prévia mostra o rosto de perto. */
    private boolean close;
    private Component status = Component.empty();
    private int left, top, swatchY;

    public CustomizeScreen() { super(Component.translatable("screen.dbuexperimental.customize")); }

    private Customization d() { return editor.draft(); }
    private void show() { ClientState.preview(d()); Ui.draft = d().menu(); }
    private void edit(java.util.function.UnaryOperator<Customization> f) {
        close = false;
        CustomizationEditor.EditResult r = editor.edit(f);
        if (!r.ok()) status = Component.literal(r.message());
        show();
    }
    /** Raça sem cabelo não mostra a cor de cabelo. */
    private List<ColorSlot> colors() {
        return switch (tab) {
            case APPEARANCE -> LOOK_COLORS.stream().filter(s -> !s.label.equals(HAIR) || HairStyle.grows(race())).toList();
            case AURA -> AURA_COLORS;
            case MENU -> MENU_COLORS;
            default -> List.of();
        };
    }
    private int x() { return left + SIDE + 6; }
    private int w() { return Math.min(300, width - x() - 6); }
    private <E extends Enum<E> & Option> void choice(String name, List<E> values, E now, int x, int y, int w, Consumer<E> set) {
        addRenderableWidget(new Ui.Choice<>(name, values, now, x, y, w, set));
    }

    /** Nome que não cabe no botão aparece inteiro ao passar o ponteiro. */
    private Ui.Btn named(Ui.Btn b) {
        String s = b.getMessage().getString();
        return font.width(s) > b.getWidth() - 6 ? b.tip(s) : b;
    }

    @Override protected void init() {
        left = Math.max(4, width / 2 - 207); top = Math.max(18, height / 2 - 105);
        int x = x(), w = w(), y = top;
        Section[] tabs = Section.values();
        for (int i = 0; i < tabs.length; i++) {
            Section s = tabs[i];
            addRenderableWidget(named(Ui.button(s.label(), x + i * (w / tabs.length), y, w / tabs.length - 2, 20, () -> { tab = s; color = 0; close = false; rebuildWidgets(); }).chosen(s == tab)));
        }
        y += 24;
        int half = w / 2 - 2;
        switch (tab) {
            case APPEARANCE -> {
                Appearance a = d().appearance();
                boolean hair = HairStyle.grows(race());
                if (hair) choice(HAIR, HairStyle.options(race()), a.hair(), x, y, half, v -> edit(c -> c.with(c.appearance().withHair(v, c.appearance().hairColor()))));
                choice("Roupa", OutfitStyle.options(race()), a.shownOutfit(race()), hair ? x + half + 2 : x, y, hair ? half : w,
                    v -> edit(c -> c.with(c.appearance().withOutfit(v, c.appearance().outfitPrimary(), c.appearance().outfitSecondary()))));
                y += 22;
                addRenderableWidget(new Ui.IntSlider(x, y, half, "Altura", "%", Appearance.MIN_HEIGHT, Appearance.MAX_HEIGHT, a.height(),
                    v -> edit(c -> c.with(c.appearance().withBody(v, c.appearance().build())))));
                addRenderableWidget(new Ui.IntSlider(x + half + 2, y, half, "Porte", "%", Appearance.MIN_BUILD, Appearance.MAX_BUILD, a.build(),
                    v -> edit(c -> c.with(c.appearance().withBody(c.appearance().height(), v)))));
                y += 22;
                List<RaceTrait> traits = RaceTrait.options(race());
                choice(TRAIT, traits, traits.contains(a.trait()) ? a.trait() : RaceTrait.DA_RACA, x, y, half, v -> {
                    edit(c -> c.with(c.appearance().withTrait(v, v == RaceTrait.DA_RACA ? c.appearance().traitColor() : c.appearance().shownTraitColor(race()))));
                    if (colors().get(color).label.equals(TRAIT)) rebuildWidgets();
                });
                choice(EYES, Arrays.asList(EyeStyle.values()), a.eyeStyle(), x + half + 2, y, half, v -> { edit(c -> c.with(c.appearance().withEyeStyle(v))); close = true; });
            }
            case TRAINING -> {
                choice("Foco", Arrays.asList(TrainingFocus.values()), d().training().focus(), x, y, w, v -> edit(c -> c.with(new TrainingConfig(v, c.training().intensity()))));
                choice("Intensidade", Arrays.asList(TrainingIntensity.values()), d().training().intensity(), x, y + 22, w, v -> edit(c -> c.with(new TrainingConfig(c.training().focus(), v))));
                y += 106;
            }
            case STORY -> {
                choice("Dificuldade", Arrays.asList(StoryDifficulty.values()), d().story().difficulty(), x, y, w, v -> edit(c -> c.with(new StoryConfig(v, c.story().pace(), c.story().tips()))));
                choice("Cenas", Arrays.asList(StoryPace.values()), d().story().pace(), x, y + 22, w, v -> edit(c -> c.with(new StoryConfig(c.story().difficulty(), v, c.story().tips()))));
                addRenderableWidget(Ui.button("Dicas: " + (d().story().tips() ? "ligadas" : "desligadas"), x, y + 44, w, 20,
                    () -> { edit(c -> c.with(new StoryConfig(c.story().difficulty(), c.story().pace(), !c.story().tips()))); rebuildWidgets(); }));
                addRenderableWidget(Ui.button("Trocar de raça (" + RaceChangeRules.COST_TP + " TP)", x, y + 70, w, 20, () -> {
                    if (editor.hasChanges()) { status = Component.literal("Salve antes de trocar."); return; }
                    minecraft.setScreen(new DbuMenuScreen());
                }));
                y += 106;
            }
            case AURA -> {
                choice("Forma", Arrays.asList(AuraShape.values()), d().aura().shape(), x, y, w, v -> edit(c -> c.with(new AuraConfig(c.aura().primary(), c.aura().secondary(), v, c.aura().intensity()))));
                y += 22;
                addRenderableWidget(new Ui.IntSlider(x, y, w, "Intensidade", "%", AuraConfig.MIN_INTENSITY, AuraConfig.MAX_INTENSITY, d().aura().intensity(),
                    v -> edit(c -> c.with(new AuraConfig(c.aura().primary(), c.aura().secondary(), c.aura().shape(), v)))));
            }
            default -> {
                choice("Tema", Arrays.asList(MenuTheme.values()), d().menu().theme(), x, y, half, v -> edit(c -> c.with(new MenuConfig(v, c.menu().accent(), c.menu().scale(), c.menu().positions()))));
                addRenderableWidget(new Ui.IntSlider(x + half + 2, y, half, "Escala", "%", MenuConfig.MIN_SCALE, MenuConfig.MAX_SCALE, d().menu().scale(),
                    v -> edit(c -> c.with(new MenuConfig(c.menu().theme(), c.menu().accent(), v, c.menu().positions())))));
                y += 22;
                HudElement[] shown = {HudElement.KI_BAR, HudElement.TP_COUNTER, HudElement.MISSION};
                for (int i = 0; i < shown.length; i++) {
                    HudElement e = shown[i];
                    choice(e.label(), Arrays.asList(HudAnchor.values()), d().menu().position(e).anchor(), x, y + i * 22, w,
                        v -> edit(c -> c.with(c.menu().withPosition(e, new HudPosition(v, c.menu().position(e).offsetX(), c.menu().position(e).offsetY())))));
                }
                y += 44;
            }
        }
        y += 24;
        swatchY = y;
        List<ColorSlot> slots = colors();
        if (!slots.isEmpty()) {
            int sw = w / slots.size();
            for (int i = 0; i < slots.size(); i++) {
                int n = i;
                addRenderableWidget(named(Ui.button(slots.get(i).label, x + i * sw, y, sw - 2, 20, () -> { color = n; close = slots.get(n).label.equals(EYES); rebuildWidgets(); }).chosen(i == color)));
            }
            y += 28;
            ColorSlot slot = slots.get(color);
            List<Rgb> palette = slot.palette.apply(race());
            int pw = w / palette.size();
            for (int i = 0; i < palette.size(); i++) {
                Rgb v = palette.get(i);
                addRenderableWidget(new Swatch(x + i * pw, y, pw - 2, 14, v, () -> slot.get.apply(d()).equals(v), () -> { edit(c -> slot.set.apply(c, v)); close = slot.label.equals(EYES); rebuildWidgets(); }));
            }
            y += 17;
            String[] names = {w < 231 ? "Verm." : "Vermelho", "Verde", "Azul"}; // o número não pode ser cortado
            int cw = w / 3;
            for (int i = 0; i < 3; i++) {
                int shift = 16 - i * 8;
                addRenderableWidget(new Ui.IntSlider(x + i * cw, y, cw - 2, names[i], "", 0, 255, slot.get.apply(d()).value() >> shift & 255,
                    v -> { edit(c -> slot.set.apply(c, new Rgb(slot.get.apply(c).value() & ~(255 << shift) | v << shift))); close = slot.label.equals(EYES); }));
            }
        }
        if (tab == Section.APPEARANCE && y + 54 < height) {
            y += 25;
            addRenderableWidget(Ui.button("Copiar código", x, y, w / 2 - 2, 20, () -> { minecraft.keyboardHandler.setClipboard(LookCode.encode(d())); status = Component.literal("Código copiado."); }));
            addRenderableWidget(Ui.button("Colar código", x + w / 2, y, w / 2 - 2, 20, () -> {
                LookCode.Result r = LookCode.decode(minecraft.keyboardHandler.getClipboard());
                if (r.ok()) { edit(r.look()::applyTo); rebuildWidgets(); }
                status = Component.literal(r.message());
            }));
        }
        // Estreita demais para cinco nomes lado a lado: três em cima e dois embaixo.
        boolean two = w < 260;
        y = Math.min(y + (slots.isEmpty() ? 0 : 25), height - (two ? 39 : 24));
        int q = two ? w / 3 : w / 5, h = two ? 18 : 20, low = two ? y + 19 : y, half2 = w / 2;
        addRenderableWidget(Ui.button("Salvar", x, y, q - 2, h, () -> { status = Component.literal("Salvando..."); DbuNet.sendSave(d()); }));
        addRenderableWidget(Ui.button("Desfazer", x + q, y, q - 2, h, () -> { editor.undo(); rebuildWidgets(); }));
        addRenderableWidget(Ui.button("Modelo", x + 2 * q, y, q - 2, h, () -> {
            Customization starter = tab == Section.APPEARANCE ? StarterLooks.nextModel(race(), d().appearance()) : StarterLooks.forRace(race());
            edit(c -> c.withSections(starter, Set.of(tab)));
            rebuildWidgets();
        }).tip("Aparência: passa pelos três modelos da sua raça. Outras abas: volta ao inicial."));
        addRenderableWidget(Ui.button("Sortear", two ? x : x + 3 * q, low, two ? half2 - 2 : q - 2, h,() -> { Customization r = StarterLooks.random(race(), random); edit(c -> c.withSections(r, Set.of(tab))); rebuildWidgets(); })
            .enabled(tab == Section.APPEARANCE || tab == Section.AURA).tip("Mistura cores e traços da sua raça nesta aba."));
        addRenderableWidget(Ui.button("Fechar", two ? x + half2 : x + 4 * q, low, two ? half2 - 2 : q - 2, h, this::onClose));
        addRenderableWidget(Ui.button("Virar", left, top + 158, SIDE / 2 - 1, 16, () -> { close = false; view.flip(); }).tip("Também dá para arrastar o personagem."));
        boolean on = ClientConfig.GENERATED_SKIN.get();
        if (!on) ClientState.part = LookPart.ALL;
        addRenderableWidget(Ui.button(ClientState.part.label, left + SIDE / 2 + 1, top + 158, SIDE / 2 - 1, 16, () -> { ClientState.part = ClientState.part.next(); rebuildWidgets(); }).enabled(on)
            .tip("Mostra tudo, só o corpo ou só a roupa. Vale só nesta tela: não tira a roupa no jogo."));
        addRenderableWidget(Ui.button("Visual: " + (on ? "da raça" : "minha skin"), left, top + 176, SIDE, 16, () -> { ClientConfig.GENERATED_SKIN.set(!on); rebuildWidgets(); })
            .tip("Da raça: o mod desenha pele, rosto e roupa em todos os jogadores. Minha skin: usa a skin do Minecraft, só com cabelo, cauda e chifres por cima. Vale só na sua tela."));
        show();
    }

    void serverAnswer(boolean accepted, Customization saved) {
        if (accepted) editor.serverSaved(saved);
        status = Component.literal(accepted ? "Salvo." : "Recusado. Espere e salve de novo.");
    }

    @Override public void removed() { ClientState.part = LookPart.ALL; ClientState.preview(null); Ui.draft = null; }
    @Override public void onClose() {
        if (!editor.hasChanges()) { super.onClose(); return; }
        minecraft.setScreen(new ConfirmScreen(yes -> minecraft.setScreen(yes ? null : this),
            Component.literal("Sair sem salvar?"), Component.literal("As mudanças desta tela serão perdidas.")));
    }
    @Override public boolean isPauseScreen() { return false; }
    @Override public boolean mouseDragged(double x, double y, int button, double dx, double dy) {
        if (super.mouseDragged(x, y, button, dx, dy)) return true;
        if (x < left || x > left + SIDE) return false;
        view.drag(dx);
        return true;
    }

    @Override public void render(GuiGraphics g, int mouseX, int mouseY, float partial) {
        Ui.backdrop(g, this);
        Ui.panel(g, left, top, SIDE, 156);
        g.drawCenteredString(font, title.copy().append(" · " + race().display()), width / 2, top - 13, 0xFFFFFF);
        boolean menu = tab == Section.MENU;
        // Na aba Menu a miniatura da tela divide o painel com o personagem.
        Ui.stage(g, left, menu ? top + 78 : top, SIDE, menu ? 78 : 156, top + 143, d().aura().primary().value());
        if (close && ClientState.part != LookPart.OUTFIT) view.face(g, left + 1, top + 2, SIDE - 2, 153, d().appearance().height());
        else view.draw(g, left + SIDE / 2, top + 144, menu ? 28 : 54);
        if (ClientState.part == LookPart.OUTFIT && ClientState.part.outfit(d().appearance(), race()) == null)
            g.drawWordWrap(font, Component.literal("Sem roupa: as placas são do corpo."), left + 8, top + 60, SIDE - 16, Ui.soft());
        g.drawWordWrap(font, status, left + 2, top + 195, SIDE - 4, 0xFFFFFFFF);
        int x = x(), w = w();
        if (tab == Section.TRAINING) {
            TrainingEffect a = d().training().effect(TrainingActivity.PHYSICAL), m = d().training().effect(TrainingActivity.MENTAL);
            g.drawString(font, "Físico: TP " + a.gainPercent() + "%, espera " + a.waitPercent() + "%", x + 4, top + 74, 0xFFFFFF);
            g.drawString(font, "Mental: TP " + m.gainPercent() + "%, espera " + m.waitPercent() + "%, Ki " + m.kiCostPercent() + "%", x + 4, top + 86, 0xFFFFFF);
            g.drawString(font, "Risco de não render: " + a.failurePercent() + "%", x + 4, top + 98, 0xFFFFFF);
        }
        List<ColorSlot> slots = colors();
        int sw = slots.isEmpty() ? 0 : w / slots.size();
        super.render(g, mouseX, mouseY, partial);
        for (int i = 0; i < slots.size(); i++)
            g.fill(x + i * sw + 1, swatchY + 21, x + i * sw + sw - 3, swatchY + 25, 0xFF000000 | slots.get(i).get.apply(d()).value());
        if (!menu) return;
        // Tela em miniatura: mostra canto, escala e cores sem tapar os botões.
        int mw = SIDE - 10, mh = Math.min(68, mw * height / width), mx = left + 5, my = top + 7;
        g.fill(mx - 1, my - 1, mx + mw + 1, my + mh + 1, 0xFF000000);
        g.fillGradient(mx, my, mx + mw, my + mh * 3 / 5, 0xFF6F9BD8, 0xFFA9C6EE);
        g.fillGradient(mx, my + mh * 3 / 5, mx + mw, my + mh, 0xFF4C7A35, 0xFF2F5222);
        g.pose().pushPose();
        g.pose().translate(mx, my, 0);
        g.pose().scale(mw / (float) width, mh / (float) height, 1);
        HudOverlay.draw(g, width, height, d().menu());
        g.pose().popPose();
    }
}
