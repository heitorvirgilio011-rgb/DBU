package br.com.dbu.experimental.forge.client;

import br.com.dbu.experimental.core.progression.FighterClass;
import br.com.dbu.experimental.forge.net.DbuNet;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

import java.util.ArrayList;
import java.util.List;

/** Escolha da classe, aberta pela tela Status. O servidor confere preço, luta em andamento e TP. */
public final class ClassScreen extends Screen implements Ui.Page {
    private static final int CARD = 150, GAP = 5;
    private static final List<FighterClass> CLASSES = java.util.Arrays.stream(FighterClass.values()).filter(c -> c != FighterClass.NENHUMA).toList();
    private FighterClass shown;
    private long shownTp;
    /** Trocar custa TP: o primeiro clique pergunta e o segundo confirma. */
    private FighterClass asking;
    public ClassScreen() { super(Component.literal("Classe")); }

    static FighterClass now() { return FighterClass.find(ClientState.fight.fighterClass()).orElse(FighterClass.NENHUMA); }
    private int w() { return Math.min(400, width - 12); }
    private int left() { return (width - w()) / 2; }
    private int top() { return Math.max(44, height / 2 - 78); }
    private int card() { return (w() - GAP * (CLASSES.size() - 1)) / CLASSES.size(); }
    private int x(int i) { return left() + i * (card() + GAP); }

    @Override protected void init() {
        shown = now(); shownTp = ClientState.own.tp();
        long price = FighterClass.price(shown);
        Ui.nav(left(), width, Ui.Tab.PERSONAGEM, this::addRenderableWidget);
        for (int i = 0; i < CLASSES.size(); i++) {
            FighterClass c = CLASSES.get(i);
            boolean mine = c == shown;
            String text = mine ? "Sua classe" : price == 0 ? "Escolher" : asking == c ? "Confirmar" : Ui.number(price) + " TP";
            Ui.Btn b = Ui.button(text, x(i) + 6, top() + CARD - 25, card() - 12, 19, () -> {
                if (price > 0 && asking != c) { asking = c; rebuildWidgets(); return; }
                asking = null;
                DbuNet.sendAct(DbuNet.Act.CLASS, c.id(), price, 0);
                rebuildWidgets();
            }).enabled(!mine && shownTp >= price);
            if (mine) b.chosen(true);
            else if (shownTp < price) b.tip("Faltam " + Ui.number(price - shownTp) + " TP.");
            addRenderableWidget(b);
        }
        addRenderableWidget(Ui.button("Voltar", left() + w() / 2 - 45, top() + CARD + 6, 90, 18, this::onClose));
    }
    @Override public void onClose() { minecraft.setScreen(new CharacterScreen()); }
    @Override public void tick() { if (shown != now() || shownTp != ClientState.own.tp()) { asking = null; rebuildWidgets(); } }
    @Override public boolean isPauseScreen() { return false; }

    private static void percent(List<String> out, String name, double multiplier) {
        long n = Math.round((multiplier - 1) * 100);
        if (n != 0) out.add(signed(n) + "% " + name);
    }
    private static void amount(List<String> out, String name, int n) { if (n != 0) out.add(signed(n) + " " + name); }
    private static String signed(long n) { return (n > 0 ? "+" : "") + n; }
    private static List<String> effects(FighterClass c) {
        List<String> out = new ArrayList<>();
        percent(out, "soco", c.strike());
        percent(out, "técnica", c.technique());
        percent(out, "dano sofrido", c.taken());
        amount(out, "vida", c.health());
        amount(out, "Ki", c.ki());
        amount(out, "stamina", c.stamina());
        return out;
    }

    @Override public void render(GuiGraphics g, int mouseX, int mouseY, float partial) {
        Ui.backdrop(g, this);
        String head = shown == FighterClass.NENHUMA ? "Escolha sua classe. A primeira é grátis." : "Trocar de classe custa " + FighterClass.price(shown) + " TP.";
        g.drawCenteredString(font, head, width / 2, top() - 14, 0xFFFFFFFF);
        for (int i = 0; i < CLASSES.size(); i++) {
            FighterClass c = CLASSES.get(i);
            int x = x(i), y = top() + 8;
            Ui.panel(g, x, top(), card(), CARD);
            Icon icon = switch (c) { case GUERREIRO -> Icon.FIST; case ARTISTA_MARCIAL -> Icon.BOLT; default -> Icon.FLAME; };
            boolean room = font.width(c.display()) + 22 <= card() - 6;
            if (room) icon.draw(g, x + 6, y, Ui.ink());
            g.drawString(font, c.display(), x + (room ? 19 : 6), y + 1, Ui.colors().text(), false);
            y += 15;
            for (var line : font.split(Component.literal(c.summary()), card() - 12)) { g.drawString(font, line, x + 6, y, Ui.soft(), false); y += 9; }
            y = top() + CARD - 28 - effects(c).size() * 10;
            for (String s : effects(c)) {
                // Sofrer menos dano é bom, mesmo com o sinal de menos.
                boolean good = s.startsWith("+") != s.endsWith("dano sofrido");
                g.fill(x + 6, y + 2, x + 9, y + 6, good ? HudOverlay.STAMINA : HudOverlay.LIFE);
                g.drawString(font, s, x + 13, y, Ui.colors().text(), false);
                y += 10;
            }
        }
        Ui.tp(g, left() + w());
        super.render(g, mouseX, mouseY, partial);
    }
}
