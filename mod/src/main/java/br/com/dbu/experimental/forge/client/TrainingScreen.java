package br.com.dbu.experimental.forge.client;

import br.com.dbu.experimental.core.GameRules;
import br.com.dbu.experimental.core.MentalTrainingService;
import br.com.dbu.experimental.core.RaceId;
import br.com.dbu.experimental.core.custom.TrainingActivity;
import br.com.dbu.experimental.core.custom.TrainingEffect;
import br.com.dbu.experimental.forge.net.DbuNet;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

import java.util.Locale;

/** Onde se ganha TP: treinos com botões, sem digitar comando. Passos, esperas e prêmio são do servidor. */
public final class TrainingScreen extends Screen implements Ui.Page {
    private static final int PANEL = 128;
    private DbuNet.Training shown;
    private boolean physicalReady, mentalReady;
    private int hold;
    public TrainingScreen() { super(Component.literal("Treino")); }

    private int w() { return Math.min(400, width - 12); }
    private int left() { return (width - w()) / 2; }
    private int top() { return Math.max(28, height / 2 - 88); }
    private int half() { return w() / 2 - 3; }
    private int right() { return left() + w() - half(); }
    private static TrainingEffect effect(TrainingActivity a) { return ClientState.custom.training().effect(a); }
    private static long gain(TrainingActivity a, int base) {
        long tp = effect(a).award(base, 0).tp();
        return RaceId.parse(ClientState.own.race()).map(r -> r.scaleTp(tp)).orElse(tp);
    }
    private static String action(int step) { return MentalTrainingService.Action.values()[step].name().toLowerCase(Locale.ROOT); }
    private static String title(String s) { return s.substring(0, 1).toUpperCase(Locale.ROOT) + s.substring(1); }

    @Override protected void init() {
        shown = ClientState.own.training();
        physicalReady = ClientState.physicalWait() == 0; mentalReady = ClientState.mentalWait() == 0;
        Ui.nav(left(), width, Ui.Tab.TREINO, this::addRenderableWidget);
        int y = top() + PANEL - 26;
        boolean running = shown.effort() >= 0;
        // Fecha a tela: o treino físico conta pulos e golpes de verdade.
        addRenderableWidget(Ui.button(running ? "Em andamento" : physicalReady ? "Começar" : "Descansando", left() + 6, y, half() - 12, 20, () -> { Ui.send("dbu treinar"); onClose(); })
            .enabled(!running && physicalReady));
        int step = shown.step(), cost = effect(TrainingActivity.MENTAL).kiCost(GameRules.MENTAL_START_KI);
        if (step < 0) {
            Ui.Btn b = Ui.button(mentalReady ? "Começar (" + cost + " Ki)" : "Descansando", right() + 6, y, half() - 12, 20, () -> mental("iniciar")).enabled(mentalReady && ClientState.own.ki() >= cost && hold == 0);
            if (ClientState.own.ki() < cost) b.tip("Ki insuficiente.");
            addRenderableWidget(b);
        } else {
            addRenderableWidget(Ui.button(title(action(step)), right() + 6, y, half() - 76, 20, () -> mental(action(step))).enabled(hold == 0));
            addRenderableWidget(Ui.button("Cancelar", right() + half() - 68, y, 62, 20, () -> mental("cancelar")));
        }
    }
    /** O servidor pede uma pausa entre os passos; o botão espera junto. */
    private void mental(String action) { Ui.send("dbu mental " + action); hold = (int) GameRules.MENTAL_STEP_INTERVAL_TICKS + 4; rebuildWidgets(); }

    @Override public void tick() {
        boolean free = hold > 0 && --hold == 0;
        if (free || shown != ClientState.own.training() || physicalReady != (ClientState.physicalWait() == 0) || mentalReady != (ClientState.mentalWait() == 0)) rebuildWidgets();
    }
    @Override public boolean isPauseScreen() { return false; }

    private int lines(GuiGraphics g, String text, int x, int y, int color) {
        for (var line : font.split(Component.literal(text), half() - 14)) { g.drawString(font, line, x + 7, y, color, false); y += 10; }
        return y;
    }
    private void head(GuiGraphics g, int x, String name, long tp) {
        Ui.panel(g, x, top(), half(), PANEL);
        (x == left() ? Icon.FIST : Icon.FLAME).draw(g, x + 7, top() + 8, Ui.ink());
        g.drawString(font, name, x + 20, top() + 9, Ui.colors().text(), false);
        String s = "+" + Ui.number(tp) + " TP";
        g.drawString(font, s, x + half() - 7 - font.width(s), top() + 9, Ui.accent(), false);
    }
    private void wait(GuiGraphics g, int x, int left, long full) {
        if (left <= 0) return;
        int y = top() + PANEL - 42;
        g.drawString(font, "Pronto em " + (left + 19) / 20 + "s", x + 7, y, Ui.soft(), false);
        Ui.bar(g, x + 7, y + 10, half() - 14, 3, full - left, full, Ui.accent());
    }

    @Override public void render(GuiGraphics g, int mouseX, int mouseY, float partial) {
        Ui.backdrop(g, this);
        int soft = Ui.soft();
        head(g, left(), "Treino físico", gain(TrainingActivity.PHYSICAL, GameRules.PHYSICAL_REWARD_TP));
        int y = lines(g, "Pule ou golpeie " + GameRules.PHYSICAL_EFFORT_NEEDED + " vezes em 45 segundos.", left(), top() + 24, soft);
        int risk = effect(TrainingActivity.PHYSICAL).failurePercent();
        if (risk > 0) lines(g, "Risco de não render: " + risk + "%", left(), y + 2, soft);
        if (shown.effort() >= 0) {
            g.drawString(font, "Esforço " + shown.effort() + "/" + GameRules.PHYSICAL_EFFORT_NEEDED, left() + 7, top() + PANEL - 42, Ui.colors().text(), false);
            Ui.bar(g, left() + 7, top() + PANEL - 32, half() - 14, 3, shown.effort(), GameRules.PHYSICAL_EFFORT_NEEDED, Ui.accent());
        } else wait(g, left(), ClientState.physicalWait(), effect(TrainingActivity.PHYSICAL).waitTicks(GameRules.PHYSICAL_COOLDOWN_TICKS));

        head(g, right(), "Treino mental", gain(TrainingActivity.MENTAL, GameRules.MENTAL_REWARD_TP));
        if (shown.step() < 0) {
            lines(g, "Fique parado e siga quatro passos. Andar ou levar dano interrompe.", right(), top() + 24, soft);
            wait(g, right(), ClientState.mentalWait(), effect(TrainingActivity.MENTAL).waitTicks(GameRules.MENTAL_COOLDOWN_TICKS));
        } else for (int i = 0; i < 4; i++) {
            int r = top() + 26 + i * 16;
            boolean now = i == shown.step();
            if (now) Ui.glow(g, right() + 4, r - 3, half() - 8, 14);
            Ui.step(g, right() + 9, r - 1, i < shown.step(), now, i + 1);
            g.drawString(font, title(action(i)), right() + 24, r, now ? Ui.colors().text() : soft, false);
        }

        int by = top() + PANEL + 6;
        Ui.panel(g, left(), by, w(), 40);
        g.drawString(font, "Luta", left() + 7, by + 8, Ui.colors().text(), false);
        long cap = RaceId.parse(ClientState.own.race()).map(r -> r.scaleTp(GameRules.DEFEAT_WINDOW_TP)).orElse((long) GameRules.DEFEAT_WINDOW_TP);
        g.drawWordWrap(font, Component.literal("Derrotar monstros rende TP conforme a vida deles, até cerca de " + cap + " TP a cada 5 minutos. Os de gerador não contam."), left() + 44, by + 8, w() - 52, soft);
        Ui.tp(g, left() + w());
        super.render(g, mouseX, mouseY, partial);
    }
}
