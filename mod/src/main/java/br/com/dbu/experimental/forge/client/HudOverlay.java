package br.com.dbu.experimental.forge.client;

import br.com.dbu.experimental.core.GameRules;
import br.com.dbu.experimental.core.MissionStage;
import br.com.dbu.experimental.core.combat.ExperimentalNumbers;
import br.com.dbu.experimental.core.combat.TechniqueCatalog;
import br.com.dbu.experimental.core.custom.*;
import br.com.dbu.experimental.core.form.FormCatalog;
import br.com.dbu.experimental.core.form.FormState;
import br.com.dbu.experimental.forge.DbuExperimentalMod;
import br.com.dbu.experimental.forge.net.DbuNet;
import net.minecraft.Util;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RegisterGuiOverlaysEvent;
import net.minecraftforge.client.event.RenderGuiEvent;
import net.minecraftforge.client.event.RenderGuiOverlayEvent;
import net.minecraftforge.client.gui.overlay.VanillaGuiOverlay;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.util.ArrayList;
import java.util.List;

/** Ki, TP e missão na tela, nas cores, escala e cantos escolhidos pelo jogador. */
@Mod.EventBusSubscriber(modid = DbuExperimentalMod.MODID, value = Dist.CLIENT, bus = Mod.EventBusSubscriber.Bus.MOD)
public final class HudOverlay {
    private HudOverlay() {}

    static final int STAMINA = 0xFF6FBF73, LIFE = 0xFFC8452F, STAMINA_BAR = 0xFFE3C84A;
    private static final int PANEL_W = 178, PANEL_H = 46, KI = 0xFF2FA4EA, FRAME = 0xFF1B1D22;
    private static final float DANGER = 0.25f;
    private static final LookPreview PORTRAIT = new LookPreview();
    /** Lugares já ocupados neste desenho: um elemento salvo na posição antiga desce em vez de ficar por baixo do painel. */
    private static final List<int[]> TAKEN = new ArrayList<>();
    private static float trail;
    private static long trailAt, releaseAt;
    private static int lastRelease = -1;

    @Mod.EventBusSubscriber(modid = DbuExperimentalMod.MODID, value = Dist.CLIENT)
    public static final class Vanilla {
        /** Com uma tela do mod aberta, chat e barra de itens não aparecem por trás. */
        @SubscribeEvent public static void hide(RenderGuiEvent.Pre e) { if (Minecraft.getInstance().screen instanceof Ui.Page) e.setCanceled(true); }

        /** A vida fica no painel do mod; os corações só voltam quando ele não aparece. */
        @SubscribeEvent public static void hearts(RenderGuiOverlayEvent.Pre e) {
            Minecraft mc = Minecraft.getInstance();
            if (e.getOverlay().id().equals(VanillaGuiOverlay.PLAYER_HEALTH.id()) && ClientState.own.created() && !ScenePlayer.playing() && !mc.options.renderDebug && mc.getCameraEntity() == mc.player) e.setCanceled(true);
        }
    }
    public record Colors(int panel, int text) {}
    public static Colors colors(MenuTheme t) {
        return switch (t) {
            case PAPER -> new Colors(0xE0EDE3CC, 0xFF3B2F25);
            case SLATE -> new Colors(0xC8283038, 0xFFF0EFEA);
            case CLAY -> new Colors(0xD06B4030, 0xFFF9EBDD);
            case HIGH_CONTRAST -> new Colors(0xFF000000, 0xFFFFFFFF);
        };
    }

    @SubscribeEvent public static void register(RegisterGuiOverlaysEvent e) {
        e.registerAboveAll("status", (gui, g, partial, w, h) -> {
            Minecraft mc = Minecraft.getInstance();
            if (!mc.options.hideGui && !(mc.screen instanceof Ui.Page) && ClientState.own.created() && !mc.options.renderDebug) draw(g, w, h, ClientState.custom.menu());
        });
    }

    static void draw(GuiGraphics g, int screenW, int screenH, MenuConfig m) {
        Minecraft mc = Minecraft.getInstance();
        Colors c = colors(m.theme());
        int accent = 0xFF000000 | m.accent().value();
        float s = m.scale() / 100f;
        TAKEN.clear();
        // Com item na outra mão, o espaço dela ao lado da barra de itens fica livre.
        int side = mc.player.getOffhandItem().isEmpty() ? 100 : 124;
        // Em tela estreita, técnica e forma sobem lado a lado, acima das mensagens do jogo.
        boolean[] raised = {false};
        TechniqueCatalog.find(ClientState.fight.selected()).ifPresent(t -> {
            int wait = ClientState.fight.cooldown();
            String name = t.displayName() + (wait > 0 ? "  " + (wait + 19) / 20 + "s" : "");
            int w = mc.font.width(name) + 21, x = screenW / 2 - side - w, y = screenH - 18;
            if (x < 2) { x = Math.max(2, screenW / 2 - 2 - w); y = screenH - 90; raised[0] = true; }
            Ui.plate(g, x, y, w, 14, c.panel);
            g.fill(x + 1, y + 13, x + w - 1, y + 14, wait > 0 ? LIFE : accent);
            Icon.technique(t.id()).draw(g, x + 4, y + 2, wait > 0 ? c.text & 0xFFFFFF | 0x90000000 : m.theme() == MenuTheme.PAPER ? c.text : accent);
            g.drawString(mc.font, name, x + 17, y + 3, wait > 0 ? c.text & 0xFFFFFF | 0xB4000000 : c.text, false);
        });
        if (ClientState.fight.guarding() || ClientState.fight.fatigue() > 0) {
            int x = screenW / 2 - 30, y = screenH / 2 + 14;
            g.fill(x, y, x + 60, y + 4, 0x90000000);
            g.fill(x, y, x + 60 * ClientState.fight.fatigue() / 100, y + 4, ClientState.fight.fatigue() > 70 ? 0xFFC8452F : accent);
        }
        FormState form = ClientState.fight.formState().isEmpty() ? FormState.BLOQUEADA : FormState.valueOf(ClientState.fight.formState());
        if (form == FormState.ATIVANDO || form == FormState.ATIVA || form == FormState.EXAUSTA) FormCatalog.find(ClientState.fight.form()).ifPresent(f -> {
            String name = form == FormState.EXAUSTA ? "Exausto " + ClientState.fight.exhaustion() + "s" : f.displayName() + (form == FormState.ATIVANDO ? "..." : "");
            int w = Math.max(70, mc.font.width(name) + 8), x = screenW / 2 + side, y = screenH - 18;
            if (x + w > screenW - 2) { x = screenW / 2 + 2; y = screenH - 90; raised[0] = true; }
            Ui.plate(g, x, y, w, 16, c.panel);
            g.drawString(mc.font, name, x + 4, y + 3, c.text, false);
            Ui.bar(g, x + 1, y + 13, w - 2, 2, ClientState.fight.strain(), 100, ClientState.fight.strain() > 50 ? LIFE : accent);
        });
        danger(g, mc, screenW, screenH);
        charge(g, mc, screenW, screenH);
        at(g, m, HudElement.KI_BAR, screenW, screenH, PANEL_W, PANEL_H, s, () -> { int[] o = TAKEN.get(TAKEN.size() - 1); fighter(g, mc, o[0], o[1], s); });
        Component tp = Component.translatable("hud.dbuexperimental.tp", ClientState.own.tp());
        int tw = mc.font.width(tp) + 8;
        at(g, m, HudElement.TP_COUNTER, screenW, screenH, tw, 14, s, () -> {
            Ui.plate(g, 0, 0, tw, 14, c.panel);
            g.drawString(mc.font, tp, 4, 3, c.text, false);
            if (ClientState.gainLeft <= 0) return;
            // Aviso de ganho ao lado do contador; perto da borda direita ele vai para o outro lado.
            String plus = "+" + ClientState.gain + " TP";
            boolean flip = m.position(HudElement.TP_COUNTER).resolve(screenW, screenH, Math.round(tw * s), Math.round(14 * s)).x() > screenW / 2;
            int alpha = Math.min(255, 40 + ClientState.gainLeft * 12);
            g.drawString(mc.font, plus, flip ? -6 - mc.font.width(plus) : tw + 6, 3, accent & 0xFFFFFF | alpha << 24, true);
        });
        int effort = ClientState.own.training().effort();
        if (effort >= 0) {
            String text = "Treino físico " + effort + "/" + GameRules.PHYSICAL_EFFORT_NEEDED;
            int x = screenW / 2 - 60, y = screenH - (raised[0] ? 110 : 92);
            Ui.plate(g, x, y, 120, 18, c.panel);
            g.drawString(mc.font, text, screenW / 2 - mc.font.width(text) / 2, y + 3, c.text, false);
            Ui.bar(g, x + 4, y + 13, 112, 3, effort, GameRules.PHYSICAL_EFFORT_NEEDED, accent);
        }
        mission(g, mc, screenW, screenH, m, c, accent, s);
        // Por último: os dois procuram o espaço que sobrou.
        techniques(g, mc, screenW, screenH, accent);
        target(g, screenW, screenH, c, accent);
    }
    private static void mission(GuiGraphics g, Minecraft mc, int screenW, int screenH, MenuConfig m, Colors c, int accent, float s) {
        if (ClientState.own.stage().equals(MissionStage.COMPLETED.name())) { saga(g, screenW, screenH, m, c, accent, s); return; }
        Component goal = Component.translatable("hud.dbuexperimental.stage." + ClientState.own.stage().toLowerCase(java.util.Locale.ROOT));
        int gw = mc.font.width(goal) + 11;
        at(g, m, HudElement.MISSION, screenW, screenH, gw, 14, s, () -> {
            Ui.plate(g, 0, 0, gw, 14, c.panel);
            g.fill(0, 1, 2, 13, accent);
            g.drawString(mc.font, goal, 7, 3, c.text, false);
        });
    }
    /** Painel do lutador: medalhão com o retrato e o poder solto (%), Vida, Ki, Stamina e leitura de poder. */
    private static void fighter(GuiGraphics g, Minecraft mc, int left, int top, float s) {
        DbuNet.Fight f = ClientState.fight;
        AbstractClientPlayer p = mc.player;
        float life = p.getHealth(), max = Math.max(1, p.getMaxHealth()), extra = p.getAbsorptionAmount(), part = Mth.clamp(life / max, 0, 1);
        long now = Util.getMillis();
        float step = Math.min(1, (now - trailAt) / 1000f * 2.2f);
        trailAt = now;
        trail = trail <= life || trail > max * 1.01f ? Math.min(life, max) : Math.max(life, trail - Math.max(max * 0.08f, trail - life) * step);
        boolean danger = part <= DANGER;
        int beat = danger ? (int) (25 + 25 * Mth.sin(now % 100000 / 110f)) : 0;
        // Veneno, decomposição e gelo mudam a cor da barra e da moldura.
        int sick = p.hasEffect(MobEffects.POISON) ? 0x8A9A2C : p.hasEffect(MobEffects.WITHER) ? 0x6E5E72 : p.isFullyFrozen() ? 0x6FB6D8 : -1;
        int health = shade(part, sick, beat);

        int release = f.release(), aura = ClientState.custom.aura().primary().value();
        boolean burst = release > ExperimentalNumbers.RELEASE_NORMAL;
        if (burst) flames(g, aura, now, (release - ExperimentalNumbers.RELEASE_NORMAL) / (float) (ExperimentalNumbers.RELEASE_MAX - ExperimentalNumbers.RELEASE_NORMAL));
        // As barras saem de trás do medalhão, em escada.
        slope(g, 36, 2, 140, 11, part, trail / max, health);
        if (extra > 0) g.fill(36, 11, 36 + Math.max(10, Math.round(130 * Math.min(1, extra / max))), 13, 0xFFFFD65A);
        slope(g, 36, 15, 124, 10, ClientState.own.ki() / (float) Math.max(1, f.maxKi()), 0, KI);
        segments(g, 36, 15, 124, 10);
        slope(g, 36, 27, 110, 8, f.stamina() / (float) Math.max(1, f.maxStamina()), 0, STAMINA_BAR);
        segments(g, 36, 27, 110, 8);
        for (int r = 0; r < 9; r++) g.fill(30, 37 + r, 134 - r, 38 + r, r == 8 ? FRAME : 0xE0262930);
        portrait(g, p, left, top, s, part, sick, beat, health);
        medal(g, burst ? ModelBrush.mix(aura, 0xFFFFFF, (int) (17 + 17 * Mth.sin(now % 100000 / 130f))) : aura, Math.min(1, release / (float) ExperimentalNumbers.RELEASE_MAX));

        outlined(g, mc.font, "Vida " + Mth.ceil(life) + (extra > 0 ? "+" + Mth.ceil(extra) : "") + "/" + Mth.ceil(max), 50, 4, danger ? 0xFFFFC2B6 : 0xFFFFFFFF);
        outlined(g, mc.font, "Ki " + ClientState.own.ki() + "/" + f.maxKi(), 50, 16, 0xFFFFFFFF);
        outlined(g, mc.font, "Stamina " + f.stamina(), 50, 27, 0xFFFFFFFF);
        outlined(g, mc.font, "PODER " + Ui.number(f.power()), 50, 37, 0xFFFFE066);
        String text = release + "%";
        g.pose().pushPose();
        g.pose().translate(0, 0, 260);
        outlined(g, mc.font, text, 23 - mc.font.width(text) / 2, 38, burst ? 0xFFFFE066 : 0xFFFFFFFF);
        g.pose().popPose();
    }
    /** Chamas em quadrados atrás do medalhão quando o poder passa do normal; crescem com ele. */
    private static void flames(GuiGraphics g, int aura, long now, float power) {
        for (int i = 0; i < 12; i++) {
            double a = Math.PI * (0.02 + 0.96 * i / 11);
            int cx = 22 + (int) Math.round(Math.cos(a) * 20), cy = 20 - (int) Math.round(Math.sin(a) * 18);
            int tall = 3 + (int) ((4 + 6 * power) * (0.5 + 0.5 * Math.sin(now % 100000 / 90.0 + i * 2.3)));
            g.fill(cx - 3, cy - tall, cx + 3, cy + 6, 0xFF000000 | ModelBrush.dark(aura, 82));
            g.fill(cx - 1, cy - tall - 2, cx + 1, cy - tall, 0xFF000000 | ModelBrush.dark(aura, 82));
            g.fill(cx - 1, cy - tall + 2, cx + 1, cy + 6, 0xFF000000 | ModelBrush.mix(aura, 0xFFF6C0, 55));
        }
    }
    /** Anel por cima do retrato: contorno, medidor que enche dos dois lados de baixo para cima e filete claro. A marca branca é o poder normal. */
    private static void medal(GuiGraphics g, int fill, float part) {
        g.pose().pushPose();
        g.pose().translate(0, 0, 250); // o corpo em relevo não pode atravessar o anel
        float normal = ExperimentalNumbers.RELEASE_NORMAL / (float) ExperimentalNumbers.RELEASE_MAX;
        for (int y = 0; y < 44; y++) {
            int from = 0, last = 0;
            for (int x = 0; x <= 44; x++) {
                double dx = x - 21.5, dy = y - 21.5, r = Math.hypot(dx, dy);
                double up = 1 - Math.abs(Math.toDegrees(Math.atan2(dx, -dy))) / 180;
                int c = x == 44 || r > 22 || r < 15 ? 0 : r > 20.7 || r > 16 && r < 17 ? FRAME : r <= 16 ? 0xFFE4E7EC
                    : Math.abs(up - normal) < 0.02 ? 0xFFFFFFFF : 0xFF000000 | (up <= part ? r > 19.4 ? ModelBrush.mix(fill, 0xFFFFFF, 38) : fill : ModelBrush.dark(fill, 26));
                if (c == last) continue;
                if (last != 0) g.fill(from, y, x, y + 1, last);
                from = x; last = c;
            }
        }
        g.pose().popPose();
    }
    /** Divisões na diagonal, no mesmo corte da ponta da barra. */
    private static void segments(GuiGraphics g, int x, int y, int w, int h) {
        for (int k = 1; k < 8; k++) for (int r = 0; r < h; r++) { int at = x + w * k / 8 - r; if (at > x) g.fill(at, y + r, at + 1, y + r + 1, 0x80101218); }
    }
    /** O próprio personagem, com rosto, roupa e cabelo, dentro do medalhão; avermelha conforme a vida cai. */
    private static void portrait(GuiGraphics g, AbstractClientPlayer p, int left, int top, float s, float part, int sick, int beat, int health) {
        g.fillGradient(7, 7, 37, 37, 0xFF000000 | ModelBrush.mix(0x4A5A70, health, 25), 0xFF000000 | ModelBrush.mix(0x1C222C, health, 35));
        // Nadando, planando, dormindo, caído ou invisível o corpo não cabe em pé no quadro: entra o boneco simples.
        if (p.getSwimAmount(1) > 0 || p.isFallFlying() || p.isSleeping() || p.isDeadOrDying() || p.isInvisible()) {
            g.pose().pushPose();
            g.pose().translate(15, 11, 0);
            g.pose().scale(0.6f, 0.6f, 1);
            body(g, 0, 0, part, sick, beat);
            g.pose().popPose();
            return;
        }
        ClientState.Shown shown = ClientState.shown(p);
        float tall = shown == null ? 1 : Math.max(0.4f, shown.tall()), hurt = Math.max(0, 1 - part * 1.4f);
        g.enableScissor(left + Mth.ceil(7 * s), top + Mth.ceil(7 * s), left + Mth.floor(37 * s), top + Mth.floor(37 * s));
        g.setColor(1, 1 - 0.55f * hurt, 1 - 0.6f * hurt, 1);
        PORTRAIT.draw(g, 22, 65, Math.round(28 / tall));
        g.setColor(1, 1, 1, 1);
        g.disableScissor();
    }
    /** Verde com vida cheia, amarelo na metade, vermelho no fim. */
    private static int tone(float part) {
        return part > 0.5f ? ModelBrush.mix(0xF2C230, 0x3FBF5A, Math.round((part - 0.5f) * 200)) : ModelBrush.mix(0xC8302A, 0xF2C230, Math.round(Math.max(0, part) * 200));
    }
    /** Boneco de 24x38: pernas e braços mudam de cor antes do tronco e da cabeça. */
    private static void body(GuiGraphics g, int x, int y, float part, int sick, int beat) {
        float lost = 1 - part;
        int legs = shade(1 - lost * 1.3f, sick, beat), arms = shade(1 - lost * 1.15f, sick, beat), chest = shade(1 - lost, sick, beat), head = shade(1 - lost * 0.85f, sick, beat);
        // Traço da raça em cima da cabeça.
        switch (ClientState.own.race()) {
            case "saiyajin" -> { box(g, x + 6, y - 4, 3, 5, head); box(g, x + 10, y - 6, 3, 7, head); box(g, x + 14, y - 4, 3, 5, head); }
            case "hibrido" -> { box(g, x + 6, y - 3, 3, 4, head); box(g, x + 10, y - 4, 3, 5, head); box(g, x + 14, y - 3, 3, 4, head); }
            case "namekuseijin" -> { box(g, x + 7, y - 4, 2, 5, head); box(g, x + 14, y - 4, 2, 5, head); }
            case "cla_freeza", "bioandroide" -> { box(g, x + 4, y - 3, 2, 6, head); box(g, x + 17, y - 3, 2, 6, head); }
            case "majin" -> { box(g, x + 10, y - 5, 3, 6, head); box(g, x + 13, y - 5, 4, 3, head); }
            default -> box(g, x + 7, y - 2, 9, 3, head);
        }
        box(g, x + 6, y + 24, 5, 14, legs);
        box(g, x + 12, y + 24, 5, 14, legs);
        box(g, x, y + 11, 5, 13, arms);
        box(g, x + 18, y + 11, 5, 13, arms);
        box(g, x + 6, y + 11, 11, 13, chest);
        box(g, x + 6, y, 11, 10, head);
    }
    private static int shade(float part, int sick, int beat) { return ModelBrush.mix(sick >= 0 ? sick : tone(part), 0xFFFFFF, beat); }
    /** Bloco com contorno, luz à esquerda e lado direito escuro. */
    private static void box(GuiGraphics g, int x, int y, int w, int h, int rgb) {
        g.fill(x - 1, y - 1, x + w + 1, y + h + 1, FRAME);
        g.fill(x, y, x + w, y + h, 0xFF000000 | rgb);
        g.fill(x, y, x + w, y + 1, 0xFF000000 | ModelBrush.mix(rgb, 0xFFFFFF, 40));
        int side = Math.max(1, w / 4);
        g.fill(x + w - side, y + 1, x + w, y + h, 0xFF000000 | ModelBrush.dark(rgb, 68));
    }
    /** Com pouca vida, as bordas da tela ficam vermelhas em degraus: avisa sem tirar o olho da luta. */
    private static void danger(GuiGraphics g, Minecraft mc, int w, int h) {
        float part = mc.player.getHealth() / Math.max(1, mc.player.getMaxHealth());
        if (part > DANGER || mc.player.isDeadOrDying()) return;
        int alpha = (int) (34 + 12 * Mth.sin(Util.getMillis() % 100000 / 260f));
        for (int i = 0; i < 4; i++) {
            int in = i * 4, c = 0xC01810 | alpha * (4 - i) / 4 << 24;
            g.fill(in, in, w - in, in + 4, c);
            g.fill(in, h - in - 4, w - in, h - in, c);
            g.fill(in, in + 4, in + 4, h - in - 4, c);
            g.fill(w - in - 4, in + 4, w - in, h - in - 4, c);
        }
    }
    /** Arco ao lado da mira enquanto o poder solto muda; a marca clara é o poder normal. */
    private static void charge(GuiGraphics g, Minecraft mc, int w, int h) {
        int release = ClientState.fight.release();
        long now = Util.getMillis();
        if (release != lastRelease) { if (lastRelease >= 0) releaseAt = now; lastRelease = release; }
        long age = now - releaseAt;
        if (releaseAt == 0 || age > 1400) return;
        int a = age < 1000 ? 255 : (int) (255 - (age - 1000) * 220 / 400);
        int cx = w / 2, cy = h / 2, aura = ClientState.custom.aura().primary().value();
        double part = Math.min(1, release / (double) ExperimentalNumbers.RELEASE_MAX), normal = ExperimentalNumbers.RELEASE_NORMAL / (double) ExperimentalNumbers.RELEASE_MAX;
        for (int x = 0; x < 58; x += 2) for (int y = 2; y < 58; y += 2) {
            double r = Math.hypot(x + 1, y + 1), up = (Math.toDegrees(Math.atan2(y + 1, x + 1)) - 12) / 66;
            if (r < 44 || r >= 56 || up < -0.04 || up > 1.04) continue;
            boolean edge = r < 46 || r >= 54 || up < 0 || up > 1;
            int rgb = edge ? FRAME & 0xFFFFFF : Math.abs(up - normal) < 0.022 ? 0xFFFFFF : up <= part ? (r >= 51 ? ModelBrush.mix(aura, 0xFFFFFF, 35) : aura) : ModelBrush.dark(aura, 28);
            g.fill(cx + x, cy - y - 2, cx + x + 2, cy - y, rgb | a << 24);
        }
        String text = Ui.number(ClientState.fight.power());
        g.drawString(mc.font, text, cx + 50 - mc.font.width(text) / 2, cy - 4, 0xFFE066 | a << 24, true);
    }
    /** Texto com contorno escuro dos quatro lados: dá para ler sobre qualquer cor de barra. */
    private static void outlined(GuiGraphics g, Font f, String s, int x, int y, int color) {
        g.drawString(f, s, x - 1, y, FRAME, false);
        g.drawString(f, s, x + 1, y, FRAME, false);
        g.drawString(f, s, x, y - 1, FRAME, false);
        g.drawString(f, s, x, y + 1, FRAME, false);
        g.drawString(f, s, x, y, color, false);
    }
    /** Barra com a ponta direita cortada na diagonal, moldura e luz em cima. */
    private static void slope(GuiGraphics g, int x, int y, int w, int h, float part, float trail, int color) {
        for (int r = -1; r <= h; r++) {
            int row = Math.max(0, Math.min(h - 1, r)), wide = w - row;
            g.fill(x - 1, y + r, x + wide + 2, y + r + 1, FRAME);
            if (r < 0 || r == h) continue;
            int end = Math.round(wide * Mth.clamp(part, 0, 1)), old = Math.round(wide * Mth.clamp(trail, 0, 1));
            g.fill(x, y + r, x + wide, y + r + 1, 0xFF3A3C42);
            if (old > end) g.fill(x + end, y + r, x + old, y + r + 1, 0xFFF4E3B0);
            int rgb = color & 0xFFFFFF;
            if (end > 0) g.fill(x, y + r, x + end, y + r + 1, 0xFF000000 | (r < 2 ? ModelBrush.mix(rgb, 0xFFFFFF, 38) : r >= h - 2 ? ModelBrush.dark(rgb, 72) : rgb));
        }
    }
    /** Coluna das técnicas aprendidas na borda direita; a escolhida tem moldura clara e escurece enquanto recarrega. */
    private static void techniques(GuiGraphics g, Minecraft mc, int screenW, int screenH, int accent) {
        List<String> known = ClientState.fight.learned();
        if (known.isEmpty()) return;
        int tall = known.size() * 18, x = screenW - 18, middle = Math.max(2, (screenH - tall) / 2), y = middle;
        for (int[] o : TAKEN) if (o[2] > x && y < o[3] + 2 && y + tall > o[1]) y = o[3] + 4;
        // Sem altura para ficar embaixo do que já está na borda, a coluna vai para o lado.
        if (y + tall > screenH) { y = middle; for (int[] o : TAKEN) if (o[2] > x && y < o[3] + 2 && y + tall > o[1]) x = Math.min(x, o[0] - 20); }
        for (String id : known) {
            boolean now = id.equals(ClientState.fight.selected());
            int wait = now ? ClientState.fight.cooldown() : 0;
            g.fill(x + 1, y, x + 15, y + 16, now ? 0xFFFFF2A0 : FRAME);
            g.fill(x, y + 1, x + 16, y + 15, now ? 0xFFFFF2A0 : FRAME);
            g.fill(x + 1, y + 1, x + 15, y + 15, now ? FRAME : 0xFF8D9096);
            g.fill(x + 2, y + 2, x + 14, y + 14, now ? 0xE0343841 : 0xC0202329);
            Icon.technique(id).draw(g, x + 4, y + 4, wait > 0 ? 0xFF6A6D74 : now ? accent : 0xFFC9CCD2);
            if (wait > 0) { String s = String.valueOf((wait + 19) / 20); outlined(g, mc.font, s, x + 8 - mc.font.width(s) / 2, y + 4, 0xFFFFFFFF); }
            y += 18;
        }
    }

    /** Primeira altura livre para o painel do alvo nesta coluna, de cima para baixo. */
    private static int below(int x, int w) {
        int y = 34;
        for (int pass = 0; pass < TAKEN.size(); pass++) for (int[] o : TAKEN) if (x < o[2] + 2 && x + w > o[0] - 2 && y < o[3] + 2 && y + 31 > o[1]) y = o[3] + 5;
        return y;
    }
    /** Alvo travado: cantos em volta da mira, vida e poder lido pelo servidor. */
    private static void target(GuiGraphics g, int screenW, int screenH, Colors c, int accent) {
        LivingEntity foe = LockOn.target();
        if (foe == null) return;
        Minecraft mc = Minecraft.getInstance();
        int cx = screenW / 2, cy = screenH / 2;
        for (int sx = -1; sx <= 1; sx += 2) for (int sy = -1; sy <= 1; sy += 2) {
            int x = cx + sx * 12, y = cy + sy * 12;
            g.fill(Math.min(x, x - sx * 5), y, Math.max(x, x - sx * 5) + 1, y + 1, accent);
            g.fill(x, Math.min(y, y - sy * 5), x + 1, Math.max(y, y - sy * 5) + 1, accent);
        }
        int read = LockOn.power(), mine = ClientState.fight.power();
        String power = read == 0 ? "Sentindo..." : read < 0 ? "Poder oculto" : "Poder " + Ui.number(read) + (read > mine * 1.25 ? "  mais forte" : read < mine * 0.8 ? "  mais fraco" : "  parelho");
        String name = mc.font.plainSubstrByWidth(foe.getDisplayName().getString(), 140);
        // Abaixo de uma barra de chefe do Minecraft.
        int w = Math.max(150, Math.max(mc.font.width(name), mc.font.width(power)) + 10), x = cx - w / 2, y = below(x, w);
        // Se cair em cima da mira, vai para a esquerda do que está no caminho.
        if (y + 31 > cy - 12) for (int[] o : TAKEN) { int side = o[0] - w - 4; if (side >= 2 && below(side, w) + 31 <= cy - 12) { x = side; y = below(side, w); break; } }
        Ui.plate(g, x, y, w, 31, c.panel);
        g.fill(x + 1, y, x + w - 1, y + 2, LIFE);
        g.drawString(mc.font, name, x + (w - mc.font.width(name)) / 2, y + 3, c.text, false);
        Ui.slant(g, x + 6, y + 13, w - 14, 5, foe.getHealth() / Math.max(1, foe.getMaxHealth()), 0, LIFE, 0xFF000000 | ModelBrush.mix(c.panel & 0xFFFFFF, 0, 45));
        g.drawString(mc.font, power, x + (w - mc.font.width(power)) / 2, y + 20, c.text, false);
    }
    /** Objetivo da saga e, quando há um ponto de luz, seta e distância até ele. */
    private static void saga(GuiGraphics g, int screenW, int screenH, MenuConfig m, Colors c, int accent, float s) {
        DbuNet.Story story = ClientState.story;
        if (!story.open() || story.kind().equals("ENDING")) return;
        Minecraft mc = Minecraft.getInstance();
        String text = story.kind().equals("DECISION") ? "Decisão em Missões (B)" : story.goal() + (story.total() > 1 ? " (" + story.done() + "/" + story.total() + ")" : "");
        var lines = mc.font.split(Component.literal(text), 150);
        String way = "";
        if (story.marked()) {
            double dx = story.x() - mc.player.getX(), dz = story.z() - mc.player.getZ();
            float turn = Mth.wrapDegrees((float) Math.toDegrees(Math.atan2(-dx, dz)) - mc.player.getYRot());
            way = "↑↗→↘↓↙←↖".charAt(Math.floorMod(Math.round(turn / 45), 8)) + " " + Math.round(Math.hypot(dx, dz)) + " m";
        }
        int w = 11 + Math.max(mc.font.width(way), lines.stream().mapToInt(mc.font::width).max().orElse(0)), h = 5 + lines.size() * 9 + (way.isEmpty() ? 0 : 10);
        String arrow = way;
        at(g, m, HudElement.MISSION, screenW, screenH, w, h, s, () -> {
            Ui.plate(g, 0, 0, w, h, c.panel);
            g.fill(0, 1, 2, h - 1, accent);
            int y = 3;
            for (var line : lines) { g.drawString(mc.font, line, 7, y, c.text, false); y += 9; }
            // Na cor do texto: o destaque escolhido pode sumir no fundo (ex.: âmbar no Papel de Arroz).
            if (!arrow.isEmpty()) g.drawString(mc.font, arrow, 7, y + 1, c.text, false);
        });
    }
    private static void at(GuiGraphics g, MenuConfig m, HudElement e, int w, int h, int ew, int eh, float s, Runnable draw) {
        int bw = Math.round(ew * s), bh = Math.round(eh * s), x = m.position(e).resolve(w, h, bw, bh).x(), y = m.position(e).resolve(w, h, bw, bh).y();
        for (int[] o : TAKEN) if (x < o[2] && x + bw > o[0] && y < o[3] && y + bh > o[1]) {
            int moved = m.position(e).anchor().name().startsWith("BOTTOM") ? o[1] - bh - 4 : o[3] + 4;
            if (moved >= 0 && moved + bh <= h) y = moved;
        }
        TAKEN.add(new int[]{x, y, x + bw, y + bh});
        g.pose().pushPose();
        g.pose().translate(x, y, 0);
        g.pose().scale(s, s, 1);
        draw.run();
        g.pose().popPose();
    }
}
