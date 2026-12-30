package br.com.dbu.experimental.forge.client;

import br.com.dbu.experimental.core.MissionStage;
import br.com.dbu.experimental.forge.net.DbuNet;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

/** Passos de O Caminho do Guerreiro. Só mostra: quem avança a missão é o servidor. */
public final class MissionScreen extends Screen implements Ui.Page {
    private static final MissionStage[] STEPS = {MissionStage.NOT_STARTED, MissionStage.EXPLORE, MissionStage.TRAIN, MissionStage.FIGHT};
    public MissionScreen() { super(Component.translatable("screen.dbuexperimental.missions")); }

    private int w() { return Math.min(400, width - 12); }
    private int left() { return (width - w()) / 2; }

    @Override protected void init() {
        Ui.nav(left(), width, Ui.Tab.MISSOES, this::addRenderableWidget);
        boolean open = !ClientState.own.stage().equals(MissionStage.COMPLETED.name());
        addRenderableWidget(Ui.button("Fechar", width / 2 - 49 + (open ? 56 : 0), height / 2 + 76, 98, 20, this::onClose));
        if (open) addRenderableWidget(Ui.button("Chamar o Mestre", width / 2 - 105, height / 2 + 76, 106, 20, () -> { DbuNet.sendAct(DbuNet.Act.MASTER); onClose(); }));
    }
    @Override public boolean isPauseScreen() { return false; }

    @Override public void render(GuiGraphics g, int mouseX, int mouseY, float partial) {
        Ui.backdrop(g, this);
        HudOverlay.Colors c = Ui.colors();
        int accent = Ui.accent(), left = left(), top = height / 2 - 74, w = w();
        int now = ClientState.own.stage().isEmpty() ? 0 : MissionStage.valueOf(ClientState.own.stage()).ordinal();
        boolean done = now >= MissionStage.COMPLETED.ordinal();
        Ui.panel(g, left, top, w, 142);
        g.drawString(font, Component.translatable("screen.dbuexperimental.missions.first"), left + 10, top + 10, c.text(), false);
        int finished = 0;
        for (int i = 0; i < STEPS.length; i++) {
            int y = top + 40 + i * 19, step = STEPS[i].ordinal();
            boolean past = done || step < now, current = !done && step == now;
            if (past) finished++;
            if (current) Ui.glow(g, left + 4, y - 4, w - 8, 16);
            Ui.step(g, left + 9, y - 1, past, current, i + 1);
            g.drawString(font, Component.translatable("hud.dbuexperimental.stage." + STEPS[i].name().toLowerCase(java.util.Locale.ROOT)), left + 26, y, current ? c.text() : Ui.soft(), false);
        }
        String count = finished + "/" + STEPS.length;
        g.drawString(font, count, left + w - 10 - font.width(count), top + 10, accent, false);
        Ui.bar(g, left + 10, top + 24, w - 20, 4, finished, STEPS.length, accent);
        g.drawWordWrap(font, Component.translatable(done ? "screen.dbuexperimental.missions.done" : "screen.dbuexperimental.missions.help"), left + 10, top + 122, w - 20, c.text());
        Ui.tp(g, left + w);
        super.render(g, mouseX, mouseY, partial);
    }
}
