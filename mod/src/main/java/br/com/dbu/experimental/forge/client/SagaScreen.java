package br.com.dbu.experimental.forge.client;

import br.com.dbu.experimental.forge.net.DbuNet;
import br.com.dbu.experimental.forge.story.Saga;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.util.FormattedCharSequence;

/** Capítulo, decisão ou final em que o jogador está. Só mostra e pede: quem decide é o servidor. */
public final class SagaScreen extends Screen implements Ui.Page {
    private static final int TOP = 27;
    public SagaScreen() { super(Component.translatable("screen.dbuexperimental.missions")); }

    private DbuNet.Story s() { return ClientState.story; }
    private int w() { return Math.min(400, width - 12); }
    private int left() { return (width - w()) / 2; }
    private int bottom() { return Math.min(height - 28, TOP + 220); }
    void changed() { rebuildWidgets(); }
    private void ask(int op, String id) { DbuNet.sendAct(DbuNet.Act.STORY, id, op, 0); }

    @Override protected void init() {
        Ui.nav(left(), width, Ui.Tab.MISSOES, this::addRenderableWidget);
        int x = left() + 10, wide = w() - 20, rows = Math.max(s().options().size(), s().review().size()), y = bottom() - 8 - rows * 22;
        for (DbuNet.Choice c : s().options()) {
            Ui.Btn b = Ui.button(c.text(), x, y, wide, 20, () -> ask(Saga.CHOOSE, s().node() + ":" + c.id())).enabled(c.open());
            // Opção fechada mostra o motivo; aberta, o texto inteiro, só quando não cabe no botão.
            if (!c.open() && !c.hint().isEmpty()) b.tip(c.hint()); else if (font.width(c.text()) > wide - 8) b.tip(c.text());
            addRenderableWidget(b);
            y += 22;
        }
        for (DbuNet.Choice c : s().review()) { addRenderableWidget(Ui.button("Rever a escolha: " + c.text(), x, y, wide, 20, () -> ask(Saga.REVIEW, c.id()))); y += 22; }
        String press = switch (s().goalKind()) { case "CHEFE", "RESISTIR" -> s().fighting() ? "Em luta" : "Enfrentar"; case "CONVERSA" -> "Conversar"; default -> ""; };
        int half = press.isEmpty() ? 0 : 52;
        addRenderableWidget(Ui.button("Fechar", width / 2 - 49 + half, bottom() + 4, 98, 20, this::onClose));
        if (!press.isEmpty()) addRenderableWidget(Ui.button(press, width / 2 - 49 - half, bottom() + 4, 98, 20, () -> {
            boolean talk = s().goalKind().equals("CONVERSA");
            ask(talk ? Saga.TALK : Saga.FACE, s().node());
            if (!talk) onClose();
        }).enabled(!s().fighting()));
    }
    @Override public boolean isPauseScreen() { return false; }

    @Override public void render(GuiGraphics g, int mouseX, int mouseY, float partial) {
        Ui.backdrop(g, this);
        HudOverlay.Colors c = Ui.colors();
        int accent = Ui.accent(), left = left(), w = w(), y = TOP + 9;
        Ui.panel(g, left, TOP, w, bottom() - TOP);
        String kind = switch (s().kind()) { case "DECISION" -> "Decisão"; case "ENDING" -> "Final"; default -> s().goalsDone() + "/" + s().goals().size(); };
        g.drawString(font, s().title(), left + 10, y, c.text(), false);
        g.drawString(font, kind, left + w - 10 - font.width(kind), y, accent, false);
        y += 15;
        for (String text : s().text()) { y = wrapped(g, text, left + 10, y, w - 20, Ui.soft()) + 3; }
        y += 5;
        for (int i = 0; i < s().goals().size(); i++) {
            boolean past = i < s().goalsDone(), now = i == s().goalsDone();
            String text = s().goals().get(i) + (now && s().total() > 1 ? "  (" + s().done() + "/" + s().total() + ")" : "");
            int h = font.split(Component.literal(text), w - 44).size() * 9;
            if (now) Ui.glow(g, left + 4, y - 4, w - 8, h + 7);
            Ui.step(g, left + 9, y - 1, past, now, i + 1);
            y = wrapped(g, text, left + 26, y, w - 44, now ? c.text() : Ui.soft()) + 7;
        }
        if (s().goalKind().equals("MARCAS")) g.drawString(font, "Siga a seta do HUD até a coluna de luz.", left + 10, bottom() - 14, Ui.soft(), false);
        if (s().goalKind().equals("CONVERSA")) g.drawString(font, "Siga a seta e clique na pessoa com o botão direito.", left + 10, bottom() - 14, Ui.soft(), false);
        Ui.tp(g, left + w);
        super.render(g, mouseX, mouseY, partial);
    }
    private int wrapped(GuiGraphics g, String text, int x, int y, int w, int color) {
        for (FormattedCharSequence line : font.split(Component.literal(text), w)) { g.drawString(font, line, x, y, color, false); y += 9; }
        return y;
    }
}