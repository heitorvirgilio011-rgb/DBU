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
import org.joml.Matrix4f;

import java.util.ArrayList;
import java.util.List;

/** Ki, TP e missão na tela, nas cores, escala e cantos escolhidos pelo jogador. */
@Mod.EventBusSubscriber(modid = DbuExperimentalMod.MODID, value = Dist.CLIENT, bus = Mod.EventBusSubscriber.Bus.MOD)
public final class HudOverlay {
    private HudOverlay() {}

    static final int STAMINA = 0xFF6FBF73, LIFE = 0xFFC8452F;
    private static final int PANEL_W = 146, PANEL_H = 36;
    /** Lugares já ocupados neste desenho: um elemento salvo na posição antiga desce em vez de ficar por baixo do painel. */
    private static final List<int[]> TAKEN = new ArrayList<>();
    private static float trail;
    private static long trailAt;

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
        int release = ClientState.fight.release();
        boolean power = release != ExperimentalNumbers.RELEASE_NORMAL;
        if (power) {
            // Em cima da técnica; no normal some, para a tela ficar limpa.
            String name = "Poder " + release + "%  " + Ui.number(ClientState.fight.power());
            int w = mc.font.width(name) + 8, x = raised[0] ? Math.max(2, screenW / 2 - 2 - w) : Math.max(2, screenW / 2 - side - w), y = screenH - (raised[0] ? 108 : 36);
            Ui.plate(g, x, y, w, 16, c.panel);
            g.drawString(mc.font, name, x + 4, y + 3, c.text, false);
            Ui.bar(g, x + 1, y + 13, w - 2, 2, release, ExperimentalNumbers.RELEASE_MAX, release > ExperimentalNumbers.RELEASE_NORMAL ? accent : STAMINA);
        }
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
        at(g, m, HudElement.KI_BAR, screenW, screenH, PANEL_W, PANEL_H, s, () -> fighter(g, mc, c, accent));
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
        target(g, screenW, screenH, c, accent);
        int effort = ClientState.own.training().effort();
        if (effort >= 0) {
            String text = "Treino físico " + effort + "/" + GameRules.PHYSICAL_EFFORT_NEEDED;
            int x = screenW / 2 - 60, y = screenH - (raised[0] ? power ? 128 : 110 : 92);
            Ui.plate(g, x, y, 120, 18, c.panel);
            g.drawString(mc.font, text, screenW / 2 - mc.font.width(text) / 2, y + 3, c.text, false);
            Ui.bar(g, x + 4, y + 13, 112, 3, effort, GameRules.PHYSICAL_EFFORT_NEEDED, accent);
        }
        if (ClientState.own.stage().equals(MissionStage.COMPLETED.name())) { saga(g, screenW, screenH, m, c, accent, s); return; }
        Component goal = Component.translatable("hud.dbuexperimental.stage." + ClientState.own.stage().toLowerCase(java.util.Locale.ROOT));
        int gw = mc.font.width(goal) + 11;
        at(g, m, HudElement.MISSION, screenW, screenH, gw, 14, s, () -> {
            Ui.plate(g, 0, 0, gw, 14, c.panel);
            g.fill(0, 1, 2, 13, accent);
            g.drawString(mc.font, goal, 7, 3, c.text, false);
        });
    }
    /** Painel do lutador: retrato e três barras em escada. O nome em cada barra evita depender só da cor. */
    private static void fighter(GuiGraphics g, Minecraft mc, Colors c, int accent) {
        AbstractClientPlayer p = mc.player;
        float life = p.getHealth(), max = Math.max(1, p.getMaxHealth()), extra = p.getAbsorptionAmount();
        long now = Util.getMillis();
        float step = Math.min(1, (now - trailAt) / 1000f * 2.2f);
        trailAt = now;
        trail = trail <= life || trail > max * 1.01f ? Math.min(life, max) : Math.max(life, trail - Math.max(max * 0.08f, trail - life) * step);
        // Veneno, decomposição e gelo mudam a cor, como nos corações.
        int color = p.hasEffect(MobEffects.POISON) ? 0xFF8A9A2C : p.hasEffect(MobEffects.WITHER) ? 0xFF5E5260 : p.isFullyFrozen() ? 0xFF6FB6D8 : LIFE;
        int frame = 0xFF000000 | ModelBrush.mix(c.panel & 0xFFFFFF, 0, 45);
        Ui.slant(g, 34, 3, 104, 9, life / max, trail / max, color, frame);
        if (extra > 0) g.fill(34, 11, 34 + Math.round(104 * Math.min(1, extra / max)), 12, 0xFFFFD65A);
        Ui.slant(g, 34, 14, 96, 9, ClientState.own.ki() / (float) GameRules.MAX_KI, 0, accent, frame);
        Ui.slant(g, 34, 25, 84, 7, ClientState.fight.stamina() / (float) Math.max(1, ClientState.fight.maxStamina()), 0, STAMINA, frame);
        for (int i = 1; i < 4; i++) g.fill(36 + 24 * i, 15, 37 + 24 * i, 22, 0x60000000);
        g.drawString(mc.font, "Vida " + Mth.ceil(life) + (extra > 0 ? "+" + Mth.ceil(extra) : "") + "/" + Mth.ceil(max), 42, 4, 0xFFFFFFFF, true);
        g.drawString(mc.font, "Ki " + ClientState.own.ki() + "/" + GameRules.MAX_KI, 42, 15, 0xFFFFFFFF, true);
        g.drawString(mc.font, "St " + ClientState.fight.stamina(), 42, 25, 0xFFFFFFFF, true);

        // Moldura do retrato: pulsa em vermelho com pouca vida e clareia com o poder solto.
        boolean danger = life / max <= 0.25f;
        int aura = ClientState.custom.aura().primary().value(), beat = (int) (50 + 50 * Mth.sin(now % 100000 / 130f));
        int edge = danger ? 0xFF000000 | ModelBrush.mix(0x5A1410, 0xFF4A32, beat) : ClientState.fight.release() > ExperimentalNumbers.RELEASE_NORMAL ? 0xFF000000 | ModelBrush.mix(accent & 0xFFFFFF, 0xFFFFFF, beat / 2) : accent;
        g.fill(1, -1, 35, 37, 0xB0000000); g.fill(-1, 1, 37, 35, 0xB0000000);
        g.fill(1, 0, 35, 36, edge); g.fill(0, 1, 36, 35, edge);
        g.fillGradient(2, 2, 34, 34, 0xFF000000 | ModelBrush.mix(aura, 0x0C0F16, 78), 0xFF000000 | ModelBrush.mix(aura, 0x0C0F16, 30));
        Matrix4f at = g.pose().last().pose();
        float s = at.m00();
        g.enableScissor(Math.round(at.m30() + 2 * s), Math.round(at.m31() + 2 * s), Math.round(at.m30() + 34 * s), Math.round(at.m31() + 34 * s));
        boolean drawn;
        try { drawn = TraitLayer.portrait(g, p, 18, 28, 36); } finally { g.disableScissor(); }
        if (!drawn) Icon.PERSON.draw(g, 14, 14, accent);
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
        int w = Math.max(150, Math.max(mc.font.width(name), mc.font.width(power)) + 10), x = cx - w / 2, y = 34;
        // Desce quando o painel do jogador chega ao meio da tela.
        for (int[] o : TAKEN) if (x < o[2] + 2 && x + w > o[0] && y < o[3] + 2 && y + 31 > o[1]) y = o[3] + 5;
        Ui.plate(g, x, y, w, 31, c.panel);
        g.fill(x + 1, y, x + w - 1, y + 2, LIFE);
        g.drawString(mc.font, name, cx - mc.font.width(name) / 2, y + 3, c.text, false);
        Ui.slant(g, x + 6, y + 13, w - 14, 5, foe.getHealth() / Math.max(1, foe.getMaxHealth()), 0, LIFE, 0xFF000000 | ModelBrush.mix(c.panel & 0xFFFFFF, 0, 45));
        g.drawString(mc.font, power, cx - mc.font.width(power) / 2, y + 20, c.text, false);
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
