package br.com.dbu.experimental.forge;

import br.com.dbu.experimental.core.RaceId;
import br.com.dbu.experimental.core.custom.Customization;
import br.com.dbu.experimental.core.custom.HairStyle;
import br.com.dbu.experimental.core.custom.RaceChangeRules;
import br.com.dbu.experimental.core.custom.RaceTrait;
import br.com.dbu.experimental.core.custom.StarterLooks;
import br.com.dbu.experimental.forge.client.ClientState;
import br.com.dbu.experimental.forge.client.HudOverlay;
import br.com.dbu.experimental.forge.client.LookPreview;
import br.com.dbu.experimental.forge.client.Ui;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.ConfirmScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

/** Escolha de raça (somente cliente): toca na raça, vê o personagem e só depois confirma. Quem decide é o servidor. */
public final class DbuMenuScreen extends Screen implements Ui.Page {
    private static final int H = 162;
    /** Larguras da tela toda, da lista, do personagem e onde começa o texto; encolhem em tela estreita. */
    private int panelW, listW, viewW, infoX;
    private final LookPreview view = new LookPreview();
    private final RaceId own = ClientState.own.created() ? RaceId.parse(ClientState.own.race()).orElse(null) : null;
    private RaceId race = own != null ? own : RaceId.SAIYAJIN;
    private int left, top;

    public DbuMenuScreen() { super(Component.translatable(ClientState.own.created() ? "screen.dbuexperimental.race.change" : "screen.dbuexperimental.race.create")); }

    /** Quem troca de raça mantém a própria aparência; quem cria começa com o primeiro modelo. */
    private Customization look() { return own == null ? StarterLooks.forRace(race) : ClientState.custom; }

    @Override protected void init() {
        panelW = Math.min(360, width - 8);
        listW = panelW < 360 ? 88 : 104; viewW = panelW < 360 ? 96 : 122; infoX = listW + viewW + 12;
        left = (width - panelW) / 2; top = Math.max(24, height / 2 - 92);
        for (RaceId r : RaceId.PLAYABLE)
            addRenderableWidget(Ui.button(r.display(), left, top + RaceId.PLAYABLE.indexOf(r) * 41, listW, 39, () -> { race = r; rebuildWidgets(); }).chosen(r == race));
        addRenderableWidget(Ui.button("Virar", left + listW + 6, top + H + 4, viewW, 20, view::flip));
        addRenderableWidget(Ui.button(own == null ? "Criar" : "Trocar", left + infoX, top + H + 4, panelW - infoX, 20, this::confirm).enabled(refusal() == null));
        addRenderableWidget(Ui.button("Fechar", left, top + H + 4, listW, 20, this::onClose));
        ClientState.preview(look(), race);
    }

    /** Aviso antecipado; o servidor confere tudo de novo. */
    private String refusal() {
        if (own == null) return null;
        if (race == own) return "Sua raça atual.";
        return ClientState.own.tp() < RaceChangeRules.COST_TP ? "Faltam " + (RaceChangeRules.COST_TP - ClientState.own.tp()) + " TP para trocar." : null;
    }

    private void confirm() {
        boolean change = own != null;
        RaceId chosen = race;
        if (change) send("dbu raca trocar " + chosen.id());
        ConfirmScreen screen = new ConfirmScreen(yes -> {
            if (yes) send((change ? "dbu raca confirmar " : "dbu criar ") + chosen.id());
            Minecraft.getInstance().setScreen(yes ? null : this);
        }, Component.literal("Escolher " + chosen.display() + "?"), Component.literal(change
            ? "Custa " + RaceChangeRules.COST_TP + " TP. TP restante, técnicas e aparência continuam. A próxima troca só em 2 horas de jogo."
            : "Dá para trocar depois, por " + RaceChangeRules.COST_TP + " TP.")) {
            // Com o jogo pausado o relógio do servidor para, e o tempo mínimo de leitura nunca passaria.
            @Override public boolean isPauseScreen() { return false; }
        };
        Minecraft.getInstance().setScreen(screen);
        if (change) screen.setDelay((int) RaceChangeRules.MIN_CONFIRM_TICKS + 20); // folga para servidor atrasado não recusar o clique
    }

    private static void send(String command) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player != null) mc.player.connection.sendCommand(command);
    }

    @Override public void removed() { ClientState.preview(null); }
    @Override public boolean isPauseScreen() { return false; }
    @Override public boolean mouseDragged(double x, double y, int button, double dx, double dy) {
        if (super.mouseDragged(x, y, button, dx, dy)) return true;
        if (x < left + listW || x > left + infoX) return false;
        view.drag(dx);
        return true;
    }

    @Override public void render(GuiGraphics g, int mouseX, int mouseY, float partial) {
        Ui.backdrop(g, this);
        HudOverlay.Colors c = Ui.colors();
        g.drawCenteredString(font, title, width / 2, top - 14, 0xFFFFFF);
        Ui.sky(g, left + listW + 6, top, viewW, H);
        Ui.stage(g, left + listW + 6, top, viewW, H, top + 145, look().aura().primary().value());
        view.draw(g, left + listW + 6 + viewW / 2, top + 146, 60);
        int x = left + infoX, w = panelW - infoX - 12;
        Ui.panel(g, x, top, panelW - infoX, H);
        g.drawString(font, race.display(), x + 6, top + 8, Ui.accent(), false);
        g.drawString(font, "Ganho de TP: " + race.tpPercent() + "%", x + 6, top + 21, c.text(), false);
        Ui.bar(g, x + 6, top + 32, w, 3, race.tpPercent(), 150, Ui.accent());
        int y = top + 42;
        for (RaceTrait t : RaceTrait.options(race)) if (t != RaceTrait.DA_RACA && t != RaceTrait.NENHUM) {
            Component line = Component.literal("• " + t.label());
            g.drawWordWrap(font, line, x + 6, y, w, c.text());
            y += font.wordWrapHeight(line, w) + 2;
        }
        Component hair = Component.literal(HairStyle.grows(race) ? "• " + (HairStyle.values().length - 1) + " cabelos" : "• Sem cabelo");
        g.drawWordWrap(font, hair, x + 6, y, w, c.text());
        String no = refusal();
        g.drawWordWrap(font, Component.literal(no != null ? no : "O traço é só visual."), x + 6, top + 136, w, c.text());
        super.render(g, mouseX, mouseY, partial);
    }
}
