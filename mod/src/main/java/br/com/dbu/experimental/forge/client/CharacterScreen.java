package br.com.dbu.experimental.forge.client;

import br.com.dbu.experimental.core.RaceId;
import br.com.dbu.experimental.core.progression.Attribute;
import br.com.dbu.experimental.core.progression.AttributeLevels;
import br.com.dbu.experimental.core.progression.FighterClass;
import br.com.dbu.experimental.forge.net.DbuNet;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

import java.util.List;

/** Tecla V: estado do personagem e compra de atributos, um a um ou em lote. O servidor confere preço, limite e TP. */
public final class CharacterScreen extends Screen implements Ui.Page {
    private static final int ROW = 21, SIDE = 104;
    /** Quantos níveis por clique; 0 = o máximo que o TP paga. */
    private static final int[] AMOUNTS = {1, 5, 0};
    private static int amount = 1;
    private final LookPreview view = new LookPreview();
    private List<Integer> shownLevels = List.of();
    private long shownTp;
    private String shownClass = "";
    public CharacterScreen() { super(Component.translatable("screen.dbuexperimental.character")); }

    private int w() { return Math.min(400, width - 12); }
    private int left() { return (width - w()) / 2; }
    private int top() { return Math.max(26, height / 2 - 98); }
    /** Em tela estreita o personagem cede largura para os atributos não ficarem embaixo dos botões. */
    private int side() { return w() < 382 ? 82 : SIDE; }
    private int x() { return left() + side() + 6; }
    private int inner() { return w() - side() - 6; }
    private int rows() { return top() + 46; }
    private static int level(Attribute a) { List<Integer> l = ClientState.fight.attributes(); return a.ordinal() < l.size() ? l.get(a.ordinal()) : 0; }

    @Override protected void init() {
        shownLevels = ClientState.fight.attributes();
        shownTp = ClientState.own.tp();
        shownClass = ClientState.fight.fighterClass();
        Ui.nav(left(), width, Ui.Tab.PERSONAGEM, this::addRenderableWidget);
        for (Attribute a : Attribute.values()) {
            int level = level(a), room = AttributeLevels.MAX_LEVEL - level;
            int n = amount == 0 ? Math.max(1, AttributeLevels.affordable(level, shownTp)) : Math.min(amount, room);
            long cost = AttributeLevels.cost(level, n);
            Ui.Btn[] self = new Ui.Btn[1];
            self[0] = Ui.button(room == 0 ? "Máximo" : "+" + n + "  (" + Ui.number(cost) + " TP)", x() + inner() - 92, rows() + a.ordinal() * ROW + 1, 88, 17, () -> {
                self[0].active = false; // volta quando o servidor responder
                DbuNet.sendAct(DbuNet.Act.ATTRIBUTE, a.id(), level, n);
            }).enabled(room > 0 && shownTp >= cost && !shownLevels.isEmpty());
            if (room > 0 && shownTp < cost) self[0].tip("Faltam " + Ui.number(cost - shownTp) + " TP.");
            addRenderableWidget(self[0]);
        }
        int y = rows() + Attribute.values().length * ROW + 3;
        for (int i = 0; i < AMOUNTS.length; i++) {
            int v = AMOUNTS[i];
            addRenderableWidget(Ui.button(v == 0 ? "Máx." : "x" + v, x() + 68 + i * 38, y, 36, 18, () -> { amount = v; rebuildWidgets(); }).chosen(amount == v));
        }
        // Sem largura para ficar ao lado das quantidades, desce uma linha.
        addRenderableWidget(Ui.button("Ganhar TP", x() + inner() - 92, inner() < 272 ? y + 20 : y, 88, 18, () -> minecraft.setScreen(new TrainingScreen())));
        addRenderableWidget(Ui.button("Virar", left(), top() + 160, side(), 17, view::flip));
        FighterClass c = ClassScreen.now();
        addRenderableWidget(Ui.button(c == FighterClass.NENHUMA ? "Classe..." : c.display(), left(), top() + 179, side(), 17, () -> minecraft.setScreen(new ClassScreen()))
            .tip(c == FighterClass.NENHUMA ? "Escolher sua classe, de graça." : "Classe: " + c.display() + ". Clique para ver ou trocar."));
    }
    @Override public void tick() { if (shownTp != ClientState.own.tp() || !shownClass.equals(ClientState.fight.fighterClass()) || !shownLevels.equals(ClientState.fight.attributes())) rebuildWidgets(); }
    @Override public boolean isPauseScreen() { return false; }
    @Override public boolean mouseDragged(double x, double y, int button, double dx, double dy) {
        if (super.mouseDragged(x, y, button, dx, dy)) return true;
        if (x < left() || x > left() + side()) return false;
        view.drag(dx);
        return true;
    }

    private void stat(GuiGraphics g, int column, String name, int value, int max, int color) {
        int size = (inner() - 16) / 3, x = x() + 6 + column * (size + 2);
        String s = name + " " + value + "/" + max;
        if (font.width(s) > size - 2) s = name + " " + value; // a barra já mostra o total
        g.drawString(font, s, x, top() + 24, Ui.colors().text(), false);
        Ui.bar(g, x, top() + 35, size - 4, 4, value, max, color);
    }

    @Override public void render(GuiGraphics g, int mouseX, int mouseY, float partial) {
        Ui.backdrop(g, this);
        int text = Ui.colors().text(), x = x(), y = top();
        Ui.panel(g, left(), y, side(), 156);
        Ui.stage(g, left(), y, side(), 156, y + 141, ClientState.custom.aura().primary().value());
        view.draw(g, left() + side() / 2, y + 142, 54);
        Ui.panel(g, x, y, inner(), 43);
        RaceId race = RaceId.parse(ClientState.own.race()).orElse(null);
        g.drawString(font, race == null ? "" : race.display() + "  Poder " + Ui.number(ClientState.fight.power()), x + 6, y + 7, text, false);
        String pace = race == null ? "" : "Ganho de TP " + race.tpPercent() + "%";
        g.drawString(font, pace, x + inner() - 6 - font.width(pace), y + 7, Ui.soft(), false);
        if (minecraft.player != null) stat(g, 0, "Vida", (int) Math.ceil(minecraft.player.getHealth()), (int) minecraft.player.getMaxHealth(), HudOverlay.LIFE);
        stat(g, 1, "Ki", ClientState.own.ki(), ClientState.fight.maxKi(), Ui.accent());
        stat(g, 2, "Stamina", ClientState.fight.stamina(), ClientState.fight.maxStamina(), HudOverlay.STAMINA);
        for (Attribute a : Attribute.values()) {
            int r = rows() + a.ordinal() * ROW, level = level(a);
            Ui.plate(g, x, r, inner(), ROW - 2, Ui.colors().panel());
            // Em tela estreita o texto precisa do lugar do icone.
            int tx = inner() < 272 ? x + 6 : x + 20;
            if (tx > x + 6) Icon.of(a).draw(g, x + 6, r + 4, Ui.ink());
            g.drawString(font, a.display() + "  " + level + "/" + AttributeLevels.MAX_LEVEL, tx, r + 1, text, false);
            g.drawString(font, a.effect(), tx, r + 10, Ui.soft(), false);
            Ui.bar(g, x + 6, r + 18, inner() - 108, 1, level, AttributeLevels.MAX_LEVEL, Ui.accent());
        }
        g.drawString(font, "Por clique:", x + 6, rows() + Attribute.values().length * ROW + 8, 0xFFFFFFFF, false);
        Ui.tp(g, left() + w());
        super.render(g, mouseX, mouseY, partial);
    }
}
