package br.com.dbu.experimental.forge.client;

import br.com.dbu.experimental.core.RaceId;
import br.com.dbu.experimental.core.combat.ExperimentalNumbers;
import br.com.dbu.experimental.core.combat.TechniqueCatalog;
import br.com.dbu.experimental.core.combat.TechniqueDefinition;
import br.com.dbu.experimental.core.combat.TechniqueMastery;
import br.com.dbu.experimental.core.form.FormCatalog;
import br.com.dbu.experimental.core.form.FormDefinition;
import br.com.dbu.experimental.forge.ClientHooks;
import br.com.dbu.experimental.forge.ServerConfig;
import br.com.dbu.experimental.forge.fight.Fighting;
import br.com.dbu.experimental.forge.net.DbuNet;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

import java.util.List;

/** Aprender e escolher técnicas. O servidor confere TP e requisitos. */
public final class SkillsScreen extends Screen implements Ui.Page {
    private DbuNet.Fight shown;
    private long shownTp;
    private boolean forms;
    /** Primeiro golpe à mostra; a roda do mouse e as setas andam na lista. */
    private int first;
    public SkillsScreen() { super(Component.translatable("screen.dbuexperimental.skills")); }

    private int left() { return width / 2 - Math.min(200, width / 2 - 6); }
    private int top() { return Math.max(44, height / 2 - 92); }

    private static final List<String> SKILLS = List.copyOf(Fighting.PRICES.keySet());
    /** Quantos golpes cabem de uma vez, e a altura de cada um. */
    private int rows() { return Math.max(1, Math.min(SKILLS.size(), (height - top() - 2) / 31)); }
    private int row() { return Math.max(30, Math.min(34, (height - top() - 2) / rows())); }
    private List<String> visible() { first = Math.max(0, Math.min(first, SKILLS.size() - rows())); return SKILLS.subList(first, first + rows()); }
    private void scroll(int by) { int before = first; first += by; visible(); if (first != before) rebuildWidgets(); }
    @Override public boolean mouseScrolled(double x, double y, double delta) {
        if (forms) return super.mouseScrolled(x, y, delta);
        scroll(delta > 0 ? -1 : 1);
        return true;
    }
    private static boolean close(String id) { return TechniqueCatalog.find(id).filter(TechniqueCatalog.affinity(race())::contains).isPresent(); }

    /** Altura de cada cartão de forma, com o vão: cresce até onde a tela deixa, para o texto caber. */
    private int formStep() { return Math.max(38, Math.min(64, (height - top()) / options().size())); }
    private static RaceId race() { return RaceId.parse(ClientState.own.race()).orElse(null); }
    private static List<FormDefinition> options() { return FormCatalog.options(race()); }

    /** Onde começa o texto: com o ícone ao lado, ou rente à borda em tela estreita. */
    private int pad() { return width - 2 * left() < 380 ? 8 : 34; }
    @Override protected void init() {
        shown = ClientState.fight; shownTp = ClientState.own.tp();
        int y = top();
        Ui.nav(left(), width, Ui.Tab.TECNICAS, this::addRenderableWidget);
        if (ServerConfig.FORMS.get()) for (int i = 0; i < 2; i++) {
            boolean page = i == 1;
            addRenderableWidget(Ui.button(page ? "Formas" : "Golpes", left() + i * 72, 25, 70, 15, () -> { forms = page; rebuildWidgets(); }).chosen(page == forms));
        }
        if (forms) {
            for (FormDefinition f : options()) {
                boolean known = shown.learned().contains(f.id()), selected = f.id().equals(shown.form());
                String missing = known ? "" : missing(f);
                Ui.Btn b = Ui.button(!known ? "Despertar" : selected ? "Tecla " + ClientHooks.FORM.getTranslatedKeyMessage().getString() : "Usar", width - left() - 112, y + 1, 106, formStep() < 48 ? 12 : 14,
                    () -> DbuNet.sendAct(known ? DbuNet.Act.SELECT : DbuNet.Act.LEARN, f.id(), 0, 0));
                if (selected) b.chosen(true);
                else if (!missing.isEmpty()) b.enabled(false).tip("Falta: " + missing + ". O TP não é gasto.");
                else if (known && transformed()) b.enabled(false).tip("Volte ao normal antes de trocar de forma.");
                addRenderableWidget(b);
                y += formStep();
            }
            return;
        }
        List<String> visible = visible();
        if (visible.size() < SKILLS.size()) {
            addRenderableWidget(Ui.button("Subir", width - left() - 104, 25, 48, 15, () -> scroll(-rows())).enabled(first > 0));
            addRenderableWidget(Ui.button("Descer", width - left() - 54, 25, 48, 15, () -> scroll(rows())).enabled(first + rows() < SKILLS.size()));
        }
        for (String id : visible) {
            long price = Fighting.price(id, race());
            boolean known = shown.learned().contains(id), flight = id.equals(Fighting.FLIGHT), selected = id.equals(shown.selected());
            String text = !known ? "Aprender: " + price + " TP" : flight ? "Tecla H" : selected ? "Em uso" : "Usar";
            Ui.Btn b = Ui.button(text, width - left() - 104, y + 6, 98, 20, () -> DbuNet.sendAct(known ? DbuNet.Act.SELECT : DbuNet.Act.LEARN, id, 0, 0));
            if (known) { if (selected) b.chosen(true); else b.enabled(!flight); }
            else if (shownTp < price) b.enabled(false).tip("Faltam " + Ui.number(price - shownTp) + " TP." + (close(id) ? " Combina com sua raça: 30% mais barata." : ""));
            else if (close(id)) b.tip("Combina com sua raça: 30% mais barata.");
            addRenderableWidget(b);
            y += row();
        }
    }
    @Override public void tick() { if (shown != ClientState.fight || shownTp != ClientState.own.tp()) rebuildWidgets(); }
    private static boolean transformed() { return ClientState.fight.formState().equals("ATIVA") || ClientState.fight.formState().equals("ATIVANDO"); }
    private static boolean missionDone() { return ClientState.own.stage().equals("COMPLETED"); }
    private static String missing(FormDefinition f) { return f.missing(race(), ClientState.fight.mind(), ClientState.own.tp(), missionDone(), previousPractice(f)); }
    private static int previousPractice(FormDefinition f) { return f.previous() == null ? 0 : FormCatalog.find(f.previous()).map(SkillsScreen::formPractice).orElse(0); }
    private static String percent(double multiplier) { long v = Math.round((multiplier - 1) * 100); return (v > 0 ? "+" : "") + v + "%"; }
    private static String effects(FormDefinition f) {
        var m = f.modifiers();
        return "Dano " + percent(m.damageDealt()) + "  Sofre " + percent(m.damageTaken()) + "  Veloc. " + percent(m.speed()) + "  " + f.kiPerSecond() + " Ki/s" + (m.canFly() ? "" : "  Sem voo");
    }
    private static String requirements(FormDefinition f) {
        var r = f.requirements();
        return "Exige: treino mental " + Math.min(ClientState.fight.mind(), r.mentalMastery()) + "/" + r.mentalMastery() + ", " + Math.min(ClientState.own.tp(), r.tp()) + "/" + r.tp() + " TP"
            + (f.previous() == null ? "" : ", domínio " + Math.min(25, previousPractice(f) * 100 / ExperimentalNumbers.FORM_MAX_MASTERY) + "/25%") + (missionDone() ? "." : " e a primeira missão.");
    }
    /** Centésimos de por cento, na ordem do catálogo, como o servidor manda. */
    private static int formPractice(FormDefinition f) {
        int i = List.copyOf(FormCatalog.all()).indexOf(f);
        return i < ClientState.fight.formMastery().size() ? ClientState.fight.formMastery().get(i) : 0;
    }
    /** Pontos na ordem do catálogo, como o servidor manda. */
    private static int practice(TechniqueDefinition t) {
        int i = List.copyOf(TechniqueCatalog.all()).indexOf(t);
        return i < ClientState.fight.mastery().size() ? ClientState.fight.mastery().get(i) : 0;
    }
    @Override public boolean isPauseScreen() { return false; }

    @Override public void render(GuiGraphics g, int mouseX, int mouseY, float partial) {
        Ui.backdrop(g, this);
        HudOverlay.Colors c = Ui.colors();
        int accent = Ui.accent(), y = top(), textX = left() + pad(), textWidth = width - 2 * left() - 114 - pad();
        Ui.tp(g, width - left());
        if (forms) {
            int card = formStep() - 4, full = width - 2 * left() - 16;
            for (FormDefinition f : options()) {
                Ui.plate(g, left(), y, width - 2 * left(), card, c.panel());
                if (f.id().equals(ClientState.fight.form())) g.fill(left(), y, left() + 3, y + card, accent);
                g.drawString(font, f.displayName(), left() + 8, y + 4, c.text(), false);
                boolean known = ClientState.fight.learned().contains(f.id());
                int practice = formPractice(f), line = y + (formStep() < 48 ? 15 : 17);
                // Do mais útil para o menos: em tela baixa, o que não couber no cartão é a descrição.
                String[] texts = {effects(f), known ? "Domínio " + practice * 100 / ExperimentalNumbers.FORM_MAX_MASTERY + "%: sobe lutando transformado." : requirements(f), f.risk(), f.concept()};
                for (int i = 0; i < texts.length; i++)
                    for (var part : font.split(Component.literal(texts[i]), full)) {
                        if (line + 9 > y + card - 2) break;
                        g.drawString(font, part, left() + 8, line, i == 0 ? c.text() : Ui.soft(), false);
                        line += 9;
                    }
                if (known) Ui.bar(g, left() + 3, y + card - 1, width - 2 * left() - 3, 1, practice, ExperimentalNumbers.FORM_MAX_MASTERY, accent);
                y += formStep();
            }
            super.render(g, mouseX, mouseY, partial);
            return;
        }
        for (String id : visible()) {
            TechniqueDefinition t = TechniqueCatalog.find(id).orElse(null);
            boolean known = ClientState.fight.learned().contains(id);
            Ui.plate(g, left(), y, width - 2 * left(), row() - 2, c.panel());
            if (pad() > 8) {
                boolean now = id.equals(ClientState.fight.selected());
                g.fill(left() + 7, y + 5, left() + 28, y + 26, 0x60000000);
                if (now) g.renderOutline(left() + 7, y + 5, 21, 21, accent);
                Icon.technique(id).draw(g, left() + 13, y + 11, known ? Ui.ink() : 0xFF000000 | ModelBrush.mix(c.panel() & 0xFFFFFF, c.text() & 0xFFFFFF, 45));
            }
            g.fill(left(), y, left() + 3, y + row() - 2, id.equals(ClientState.fight.selected()) ? accent : known ? HudOverlay.STAMINA : 0x60000000);
            g.drawString(font, t == null ? "Voo" : t.displayName() + "  (" + t.kiCost() + " Ki)" + (known ? (pad() > 8 ? "  Domínio " : "  Nv ") + TechniqueMastery.levelOf(practice(t)) + "/" + ExperimentalNumbers.MASTERY_MAX_LEVEL : ""), textX, y + 2, c.text(), false);
            var lines = font.split(Component.literal(t == null ? "Sobe e paira gastando Ki. Sem Ki, você desce devagar." : t.concept()), textWidth);
            for (int i = 0; i < Math.min(2, lines.size()); i++) g.drawString(font, lines.get(i), textX, y + 11 + i * 9, Ui.soft(), false);
            if (t != null && known) {
                int points = practice(t), level = TechniqueMastery.levelOf(points), from = TechniqueMastery.pointsFor(level);
                boolean full = level == ExperimentalNumbers.MASTERY_MAX_LEVEL;
                Ui.bar(g, left() + 3, y + row() - 3, width - 2 * left() - 3, 1, full ? 1 : points - from, full ? 1 : TechniqueMastery.pointsFor(level + 1) - from, accent);
            }
            y += row();
        }
        super.render(g, mouseX, mouseY, partial);
    }
}
