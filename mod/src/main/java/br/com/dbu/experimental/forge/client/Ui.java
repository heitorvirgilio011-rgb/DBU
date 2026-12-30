package br.com.dbu.experimental.forge.client;

import br.com.dbu.experimental.core.custom.CodedOption;
import br.com.dbu.experimental.core.custom.MenuConfig;
import br.com.dbu.experimental.core.custom.Option;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractButton;
import net.minecraft.client.gui.components.AbstractSliderButton;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

import java.util.List;
import java.util.function.Consumer;
import java.util.function.IntConsumer;

import static br.com.dbu.experimental.forge.client.ModelBrush.mix;

/** Peças das telas do mod: mesmas cores, botões e abas em todas, no tema e destaque escolhidos pelo jogador. */
public final class Ui {
    private Ui() {}

    /** Marca as telas do mod: enquanto uma delas está aberta, o HUD sai de trás. */
    public interface Page {}

    /** Rascunho da tela de personalização; null = o que está salvo. */
    static MenuConfig draft;
    private static MenuConfig menu() { return draft != null ? draft : ClientState.custom.menu(); }
    public static HudOverlay.Colors colors() { return HudOverlay.colors(menu().theme()); }
    public static int accent() { return 0xFF000000 | menu().accent().value(); }
    /** Cor dos icones: no papel claro o destaque puro some, entao puxa para a cor do texto. */
    static int ink() { return menu().theme() == br.com.dbu.experimental.core.custom.MenuTheme.PAPER ? 0xFF000000 | mix(accent() & 0xFFFFFF, colors().text() & 0xFFFFFF, 55) : accent(); }
    static int soft() { return colors().text() & 0xFFFFFF | 0xB4000000; }
    /** Preto ou branco, o que der para ler por cima da cor. */
    static int over(int c) { return (c >> 16 & 255) * 3 + (c >> 8 & 255) * 6 + (c & 255) > 1300 ? 0xFF17191E : 0xFFFFFFFF; }

    private static int alpha(int c, int a) { return c & 0xFFFFFF | a << 24; }
    /** Mistura mantendo a transparência da primeira cor. */
    private static int tint(int c, int over, int pct) { return c & 0xFF000000 | mix(c & 0xFFFFFF, over, pct); }

    /** Escurece o mundo; feixes inclinados e faíscas sobem devagar na cor de destaque, atrás dos painéis. */
    public static void backdrop(GuiGraphics g, Screen s) {
        float t = (net.minecraft.Util.getMillis() % 600000) / 1000f;
        g.fillGradient(0, 0, s.width, s.height, 0xEE080A10, 0xF2161C28);
        g.fillGradient(0, s.height / 3, s.width, s.height, alpha(accent(), 0), alpha(accent(), 0x38));
        g.pose().pushPose();
        g.pose().translate(s.width / 2f, s.height, 0);
        g.pose().mulPose(com.mojang.math.Axis.ZP.rotationDegrees(24));
        int reach = s.width + s.height;
        for (int i = 0; i < 9; i++) {
            int wide = 8 + i * 37 % 34, x = (int) ((i * 131 + t * (4 + i % 3 * 3)) % (reach * 1.2f)) - reach * 3 / 5;
            g.fillGradient(x, -reach, x + wide, reach / 2, alpha(accent(), 0), alpha(accent(), 0x10 + i % 3 * 6));
        }
        g.pose().popPose();
        for (int i = 0; i < 26; i++) {
            float rise = (t * (0.05f + i % 5 * 0.018f) + i * 0.37f) % 1;
            int x = (int) ((i * 0.618f % 1) * s.width + 5 * Math.sin(t + i)), y = (int) (s.height * (1 - rise)), size = 1 + i % 2;
            g.fill(x, y, x + size, y + size + 1, alpha(accent(), (int) (150 * (1 - rise)) + 8));
        }
        // Faixa das abas.
        g.fillGradient(0, 0, s.width, 23, 0xB0000000, 0x60000000);
        g.fill(0, 23, s.width, 24, alpha(accent(), 0x70));
    }
    /** Barra inclinada do HUD: moldura, fundo, rastro claro do que acabou de sair e brilho em cima. Avança (h-1)/2 pontos para a direita. */
    static void slant(GuiGraphics g, int x, int y, int w, int h, float part, float trail, int color, int frame) {
        int end = Math.round(w * Math.max(0, Math.min(1, part))), old = Math.round(w * Math.max(0, Math.min(1, trail)));
        if (part > 0 && end == 0) end = 1;
        for (int r = -1; r <= h; r++) {
            int left = x + (h - 1 - Math.max(0, Math.min(h - 1, r))) / 2;
            g.fill(left - 1, y + r, left + w + 1, y + r + 1, frame);
            if (r < 0 || r == h) continue;
            g.fill(left, y + r, left + w, y + r + 1, 0xFF14171E);
            if (old > end) g.fill(left + end, y + r, left + old, y + r + 1, 0xFFF4E3B0);
            if (end > 0) g.fill(left, y + r, left + end, y + r + 1, r == 0 ? tint(color, 0xFFFFFF, 48) : r < h / 3 ? tint(color, 0xFFFFFF, 10) : tint(color, 0, 10 + 30 * r / h));
        }
    }
    /** Placa com cantos cortados, sombra e luz de cima para baixo. É a base de painéis e do HUD. */
    static void plate(GuiGraphics g, int x, int y, int w, int h, int color) {
        g.fill(x + 2, y + h, x + w + 1, y + h + 1, 0x50000000);
        g.fill(x + w, y + 2, x + w + 1, y + h, 0x50000000);
        int high = tint(color, 0xFFFFFF, 11), low = tint(color, 0x000000, 24);
        // Contorno escuro: separa a placa do céu claro.
        g.fill(x + 1, y - 1, x + w - 1, y, 0x90000000);
        g.fill(x - 1, y + 1, x, y + h - 1, 0x90000000);
        g.fill(x + 1, y, x + w - 1, y + 1, high);
        g.fillGradient(x, y + 1, x + w, y + h - 1, high, low);
        g.fill(x + 1, y + h - 1, x + w - 1, y + h, low);
    }
    public static void panel(GuiGraphics g, int x, int y, int w, int h) {
        plate(g, x, y, w, h, colors().panel());
        g.fill(x + 1, y, x + w - 1, y + 2, accent());
        g.fillGradient(x, y + 2, x + w, y + 14, alpha(accent(), 0x30), alpha(accent(), 0));
    }
    /** Quadro azul de céu com borda preta, atrás do personagem. */
    public static void sky(GuiGraphics g, int x, int y, int w, int h) {
        g.fill(x + 2, y, x + w - 2, y + h, 0xFF10131A);
        g.fill(x, y + 2, x + w, y + h - 2, 0xFF10131A);
        g.fill(x + 2, y + 1, x + w - 2, y + h - 1, 0xFF7CC4FF);
        g.fill(x + 1, y + 2, x + w - 1, y + h - 2, 0xFF7CC4FF);
    }
    /** Botão quadrado amarelo com seta. */
    private static void arrow(GuiGraphics g, int x, int y, boolean right, boolean hot) {
        g.fill(x, y, x + 16, y + 16, 0xFF10131A);
        g.fill(x + 1, y + 1, x + 15, y + 15, hot ? 0xFFFFFFFF : 0xFF2F9BE8);
        g.fill(x + 2, y + 2, x + 14, y + 14, hot ? 0xFFFFF27A : 0xFFFFE100);
        for (int i = 0; i < 5; i++) {
            int at = right ? x + 5 + i : x + 10 - i;
            g.fill(at, y + 3 + i, at + 2, y + 4 + i, 0xFF10131A);
            g.fill(at, y + 12 - i, at + 2, y + 13 - i, 0xFF10131A);
        }
    }
    public static void bar(GuiGraphics g, int x, int y, int w, int h, long value, long max, int color) {
        g.fill(x, y, x + w, y + h, 0x80000000);
        int end = (int) (w * Math.max(0, Math.min(value, max)) / Math.max(1, max));
        if (end <= 0) return;
        if (h < 3) { g.fill(x, y, x + end, y + h, color); if (h == 2) g.fill(x, y, x + end, y + 1, tint(color, 0xFFFFFF, 30)); return; }
        g.fillGradient(x, y, x + end, y + h, tint(color, 0xFFFFFF, 22), tint(color, 0x000000, 22));
        g.fill(x, y, x + end, y + 1, tint(color, 0xFFFFFF, 50));
        g.fill(x + end - 1, y, x + end, y + h, tint(color, 0xFFFFFF, 65));
    }
    /** Luz e chão atrás do personagem, na cor da aura dele. feet é a linha dos pés. */
    public static void stage(GuiGraphics g, int x, int y, int w, int h, int feet, int color) {
        g.fillGradient(x + 1, y + h / 4, x + w - 1, feet, alpha(color, 0), alpha(color, 0x48));
        g.fillGradient(x + 1, feet, x + w - 1, y + h - 1, alpha(color, 0x48), alpha(color, 0x08));
        // Aura viva atrás do corpo, em três camadas.
        float t = (net.minecraft.Util.getMillis() % 600000) / 1000f;
        int tall = Math.min(feet - y - 6, h * 9 / 10);
        for (int layer = 0; layer < 3; layer++) for (int row = 0; row < tall; row += 2) {
            float up = row / (float) tall;
            double wide = (w * 0.44 - layer * w * 0.09) * Math.sin(Math.PI * (0.18 + 0.82 * Math.pow(up, 0.8))) * (1 + 0.10 * Math.sin(t * 5 - up * 16 + layer * 2));
            int half = (int) wide;
            if (half > 0) g.fill(x + w / 2 - half, feet - row - 2, x + w / 2 + half, feet - row, alpha(layer == 2 ? 0xFF000000 | mix(color & 0xFFFFFF, 0xFFFFFF, 35) : color, (int) (0x26 * (1 - up * 0.75f))));
        }
        for (int ring = 0; ring < 2; ring++) {
            int rx = (w - 16) / 2 - ring * 9, ry = 7 - ring * 2;
            for (int d = -ry; d <= ry; d++) {
                int half = (int) (rx * Math.sqrt(1 - d * d / (ry * ry + 1.0)));
                g.fill(x + w / 2 - half, feet + d, x + w / 2 + half, feet + d + 1, ring == 0 ? alpha(color, 0x50) : 0x70000000);
            }
        }
    }
    /** Faixa da linha em uso: some para a direita em degraus. */
    static void glow(GuiGraphics g, int x, int y, int w, int h) {
        for (int i = 0; i < 8; i++) g.fill(x + w * i / 8, y, x + w * (i + 1) / 8, y + h, alpha(accent(), 0x58 - i * 9));
        g.fill(x, y, x + 2, y + h, accent());
    }
    /** Quadrinho de passo: feito, em andamento ou por vir. */
    static void step(GuiGraphics g, int x, int y, boolean past, boolean now, int number) {
        int c = past ? HudOverlay.STAMINA : now ? accent() : 0xFF000000 | mix(colors().panel() & 0xFFFFFF, 0, 45);
        g.fill(x + 1, y, x + 9, y + 10, c);
        g.fill(x, y + 1, x + 10, y + 9, c);
        Font f = Minecraft.getInstance().font;
        String mark = past ? "✔" : String.valueOf(number);
        g.drawString(f, mark, x + 5 - f.width(mark) / 2, y + 1, past || now ? over(c) : 0xFFFFFFFF, false);
    }
    public static String number(long n) { return String.format(java.util.Locale.ROOT, "%,d", n).replace(',', '.'); }

    private static void face(GuiGraphics g, int x, int y, int w, int h, boolean active, boolean hot, boolean chosen) {
        int panel = colors().panel() & 0xFFFFFF, text = colors().text() & 0xFFFFFF;
        int fill = chosen ? accent() : 0xFF000000 | mix(panel, text, !active ? 5 : hot ? 26 : 14);
        int edge = chosen || hot && active ? accent() : 0xFF000000 | mix(panel, text, active ? 34 : 14);
        g.fill(x + 1, y, x + w - 1, y + h, edge);
        g.fill(x, y + 1, x + w, y + h - 1, edge);
        g.fillGradient(x + 1, y + 1, x + w - 1, y + h - 1, tint(fill, 0xFFFFFF, active || chosen ? 10 : 0), tint(fill, 0x000000, active || chosen ? 16 : 0));
        if (active || chosen) g.fill(x + 2, y + 1, x + w - 2, y + 2, tint(fill, 0xFFFFFF, chosen ? 40 : 20));
        if (hot && active) g.fillGradient(x + 1, y + h / 2, x + w - 1, y + h - 1, alpha(accent(), 0), alpha(accent(), 0x50));
    }
    private static void label(GuiGraphics g, Component text, int x, int y, int w, int h, int color) {
        Font f = Minecraft.getInstance().font;
        String s = text.getString();
        if (f.width(s) > w - 6) s = f.plainSubstrByWidth(s, w - 12) + "…";
        g.drawString(f, s, x + (w - f.width(s)) / 2, y + (h - 8) / 2, color, false);
    }

    /** Botão liso. chosen pinta com a cor de destaque: aba aberta ou opção em uso. */
    public static final class Btn extends AbstractButton {
        private final Runnable press;
        private boolean chosen;
        private Icon icon;
        Btn icon(Icon v) { icon = v; return this; }
        Btn(String text, int x, int y, int w, int h, Runnable press) { super(x, y, w, h, Component.literal(text)); this.press = press; }
        public Btn chosen(boolean v) { chosen = v; if (v) active = false; return this; }
        public Btn enabled(boolean v) { active = v; return this; }
        public Btn tip(String text) { setTooltip(Tooltip.create(Component.literal(text))); return this; }
        @Override public void onPress() { press.run(); }
        @Override protected void renderWidget(GuiGraphics g, int mouseX, int mouseY, float partial) {
            face(g, getX(), getY(), width, height, active, isHoveredOrFocused(), chosen);
            int ink = chosen ? over(accent()) : active ? colors().text() : colors().text() & 0xFFFFFF | 0x78000000, pad = 0;
            // Ícone e nome ficam juntos no centro; sem espaço para os dois, fica só o nome.
            int name = Minecraft.getInstance().font.width(getMessage()), both = name + Icon.SIZE + 4;
            if (icon != null && both <= width - 6) { icon.draw(g, getX() + (width - both) / 2, getY() + (height - Icon.SIZE) / 2, chosen ? ink : active ? ink() : ink); pad = Icon.SIZE + 4; }
            label(g, getMessage(), getX() + pad, getY(), width - pad, height, ink);
        }
        @Override protected void updateWidgetNarration(NarrationElementOutput out) { defaultButtonNarrationText(out); }
    }
    public static Btn button(String text, int x, int y, int w, int h, Runnable press) { return new Btn(text, x, y, w, h, press); }

    /** Escolha com setas: a metade esquerda volta, a direita avança. */
    static final class Choice<E extends Enum<E> & Option> extends AbstractButton {
        private final String name;
        private final List<E> values;
        private final Consumer<E> set;
        private int at;
        Choice(String name, List<E> values, E now, int x, int y, int w, Consumer<E> set) {
            super(x, y, w, 20, Component.empty());
            this.name = name; this.values = values; this.set = set; at = Math.max(0, values.indexOf(now));
            refresh();
        }
        private void refresh() {
            E v = values.get(at);
            setMessage(Component.literal(name + ": " + v.label()));
            setTooltip(v instanceof CodedOption c ? Tooltip.create(Component.literal(c.description())) : null);
        }
        private void step(int by) { at = Math.floorMod(at + by, values.size()); refresh(); set.accept(values.get(at)); }
        @Override public void onClick(double x, double y) { step(x < getX() + width / 2.0 ? -1 : 1); }
        @Override public void onPress() { step(1); }
        @Override protected void renderWidget(GuiGraphics g, int mouseX, int mouseY, float partial) {
            face(g, getX(), getY(), width, height, active, isHoveredOrFocused(), false);
            boolean left = isHovered() && mouseX < getX() + width / 2, right = isHovered() && !left;
            Font f = Minecraft.getInstance().font;
            arrow(g, getX() + 2, getY() + 2, false, left);
            arrow(g, getX() + width - 18, getY() + 2, true, right);
            // Sem espaço para "nome: valor", fica só o valor.
            label(g, f.width(getMessage()) > width - 44 ? Component.literal(values.get(at).label()) : getMessage(), getX() + 18, getY(), width - 36, height, colors().text());
        }
        @Override protected void updateWidgetNarration(NarrationElementOutput out) { defaultButtonNarrationText(out); }
    }

    static final class IntSlider extends AbstractSliderButton {
        private final String name, unit;
        private final int min, max;
        private final IntConsumer set;
        IntSlider(int x, int y, int w, String name, String unit, int min, int max, int now, IntConsumer set) {
            super(x, y, w, 20, Component.empty(), (now - min) / (double) (max - min));
            this.name = name; this.unit = unit; this.min = min; this.max = max; this.set = set;
            updateMessage();
        }
        private int current() { return (int) Math.round(min + value * (max - min)); }
        @Override protected void updateMessage() { setMessage(Component.literal(name + ": " + current() + unit)); }
        @Override protected void applyValue() { set.accept(current()); }
        @Override public void renderWidget(GuiGraphics g, int mouseX, int mouseY, float partial) {
            face(g, getX(), getY(), width, height, true, isHoveredOrFocused(), false);
            int end = (int) ((width - 6) * value);
            bar(g, getX() + 2, getY() + height - 4, width - 4, 2, end, width - 4, accent());
            g.fill(getX() + 1 + end, getY() + height - 6, getX() + 5 + end, getY() + height - 2, colors().text());
            label(g, getMessage(), getX(), getY() - 1, width, height, colors().text());
        }
    }

    public enum Tab { PERSONAGEM("Status", Icon.PERSON), TREINO("Treino", Icon.WEIGHT), TECNICAS("Técnicas", Icon.SPARK), MISSOES("Missões", Icon.FLAG), VISUAL("Visual", Icon.BRUSH);
        final String label; final Icon icon; Tab(String label, Icon icon) { this.label = label; this.icon = icon; } }
    static final int NAV_WIDTH = 66;

    /** Abas que ligam as telas, no alto. Em tela estreita cada aba fica do tamanho do nome, para sobrar o lugar do TP. */
    static void nav(int x, int screen, Tab now, Consumer<Btn> add) {
        boolean narrow = screen - 2 * x < 400;
        int at = x;
        for (Tab t : Tab.values()) {
            int w = narrow ? Minecraft.getInstance().font.width(t.label) + 8 : NAV_WIDTH - 2;
            add.accept(button(t.label, at, 5, w, 16, () -> Minecraft.getInstance().setScreen(switch (t) {
                case PERSONAGEM -> new CharacterScreen();
                case TREINO -> new TrainingScreen();
                case TECNICAS -> new SkillsScreen();
                case MISSOES -> missions();
                case VISUAL -> new CustomizeScreen();
            })).icon(t.icon).chosen(t == now));
            at += w + 2;
        }
    }
    /** A saga abre quando a primeira missão termina. */
    public static Screen missions() { return ClientState.story.open() ? new SagaScreen() : new MissionScreen(); }
    /** TP do jogador no canto direito, na altura das abas. */
    static void tp(GuiGraphics g, int right) {
        Font f = Minecraft.getInstance().font;
        String s = number(ClientState.own.tp()) + " TP";
        g.drawString(f, s, right - f.width(s), 9, accent(), true);
    }
    static void send(String command) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player != null) mc.player.connection.sendCommand(command);
    }
}
