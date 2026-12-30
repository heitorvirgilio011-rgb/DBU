package br.com.dbu.experimental.forge.gametest;

import br.com.dbu.experimental.core.PlayerProfile;
import br.com.dbu.experimental.core.RaceId;
import br.com.dbu.experimental.core.custom.StarterLooks;
import br.com.dbu.experimental.core.form.FormCatalog;
import br.com.dbu.experimental.forge.CustomStore;
import br.com.dbu.experimental.forge.ClientHooks;
import br.com.dbu.experimental.forge.DbuExperimentalMod;
import br.com.dbu.experimental.forge.ProfileStore;
import br.com.dbu.experimental.forge.client.ClientState;
import br.com.dbu.experimental.forge.client.ScenePlayer;
import br.com.dbu.experimental.forge.client.SkillsScreen;
import br.com.dbu.experimental.forge.net.DbuNet;
import com.mojang.logging.LogUtils;
import net.minecraft.client.CameraType;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Screenshot;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/** Desperta a primeira forma da linha com a cena e fotografa as 18 formas de raça. Só roda com -Ddbu.linhas=true. */
@Mod.EventBusSubscriber(modid = DbuExperimentalMod.MODID, value = Dist.CLIENT)
public final class LineSmoke {
    private static final boolean ON = Boolean.getBoolean("dbu.linhas");
    private static int t;
    private static String shot;
    private LineSmoke() {}

    private static void server(Minecraft mc, int mind, int tp, String... commands) {
        var server = mc.getSingleplayerServer();
        var id = mc.player.getUUID();
        server.execute(() -> {
            var p = server.getPlayerList().getPlayer(id);
            if (mind >= 0) {
                ProfileStore.write(p, PlayerProfile.restore("saiyajin", tp, 100, mind, -1, -1, -1, "COMPLETED", true, false, true, true, 0, 0, 0, "minecraft:overworld"));
                DbuNet.sendAll(p);
            }
            var s = p.createCommandSourceStack().withPermission(2).withSuppressedOutput();
            for (String c : commands) server.getCommands().performPrefixedCommand(s, c);
        });
    }
    private static void check(boolean ok, String what) { LogUtils.getLogger().info("DBU_ROTEIRO {} {}", ok ? "certo" : "ERRO", what); }
    /** O n-ésimo botão com este texto, na ordem da tela. */
    private static AbstractWidget button(Minecraft mc, String text, int n) {
        if (mc.screen != null) for (var w : mc.screen.children()) if (w instanceof AbstractWidget b && b.getMessage().getString().equals(text) && n-- == 0) return b;
        return null;
    }
    private static void click(Minecraft mc, String text, int n) {
        AbstractWidget b = button(mc, text, n);
        if (b == null) { check(false, "botao sumiu: " + text); return; }
        mc.screen.mouseClicked(b.getX() + b.getWidth() / 2.0, b.getY() + b.getHeight() / 2.0, 0);
    }
    private static String state() { return ClientState.fight.form() + " " + ClientState.fight.formState(); }

    @SubscribeEvent public static void frame(TickEvent.RenderTickEvent e) {
        Minecraft mc = Minecraft.getInstance();
        if (!ON || e.phase != TickEvent.Phase.END || shot == null || mc.player == null) return;
        Screenshot.grab(mc.gameDirectory, shot + ".png", mc.getMainRenderTarget(), m -> { });
        shot = null;
    }

    @SubscribeEvent public static void tick(TickEvent.ClientTickEvent e) {
        Minecraft mc = Minecraft.getInstance();
        if (!ON || e.phase != TickEvent.Phase.END || mc.player == null) return;
        if (shot != null) return; // a foto sai antes de o roteiro andar
        if (t >= 460 && t < 460 + 30 * STEP) { gallery(mc, t++ - 460); return; }
        switch (++t) {
            case 40 -> { mc.options.hideGui = false; mc.options.setCameraType(CameraType.THIRD_PERSON_FRONT);
                server(mc, 10, 500, "kill @e[type=!player]", "gamemode survival @s", "time set noon", "weather clear", "clear @s", "fill -9 149 -9 9 149 40 grass_block", "fill -9 150 -9 9 156 40 air", "tp @s 0.5 150 0.5 0 0"); dress(mc, RaceId.SAIYAJIN); }
            case 80 -> mc.setScreen(new SkillsScreen());
            case 84 -> click(mc, "Formas", 0);
            case 88 -> { AbstractWidget b = button(mc, "Despertar", 1); check(b != null && !b.active, "segunda forma espera o dominio"); shot = "00-linha"; }
            case 90 -> click(mc, "Despertar", 0);
            case 100 -> { check(ClientState.fight.form().equals("brasa_dourada"), "despertou: " + state()); shot = "00-linha-desperta"; }
            case 102 -> mc.getWindow().setWindowed(640, 480);
            case 112 -> shot = "00-linha-640";
            case 114 -> { mc.getWindow().setWindowed(1280, 720); mc.setScreen(null); }
            case 124 -> KeyMapping.click(ClientHooks.FORM.getKey());
            case 150 -> { check(ScenePlayer.playing(), "cena da forma de raca"); shot = "00-cena-1"; }
            case 190 -> shot = "00-cena-2";
            case 232 -> shot = "00-cena-3";
            case 300 -> { check(state().equals("brasa_dourada ATIVA") && !ScenePlayer.playing(), "ligou: " + state()); mc.options.setCameraType(CameraType.THIRD_PERSON_FRONT); }
            case 310 -> shot = "00-ativa";
            case 312 -> KeyMapping.click(ClientHooks.FORM.getKey());
            case 330 -> check(state().equals("brasa_dourada DISPONIVEL"), "voltou ao normal: " + state());
            case 460 + 30 * STEP + 1 -> { LogUtils.getLogger().info("DBU_ROTEIRO FINAL"); mc.stop(); }
            default -> { if (t > 335 && t < 455) t = 455; }
        }
    }
    private static final int STEP = 24;
    /** Cada raça no normal, nas três formas e na terceira de costas. É só o visual: a forma é mostrada direto na tela, sem passar pelo servidor. */
    private static void gallery(Minecraft mc, int k) {
        RaceId race = RaceId.values()[k / STEP / 5];
        int i = k / STEP % 5; // 4 é a terceira forma de costas
        String form = i == 0 ? "" : FormCatalog.options(race).get(Math.min(i, 3) - 1).id();
        if (k % STEP == 0 && i == 0) dress(mc, race);
        if (k % STEP == 0) mc.options.setCameraType(i == 4 ? CameraType.THIRD_PERSON_BACK : CameraType.THIRD_PERSON_FRONT);
        if (k % STEP == 6) ClientState.onForm(new DbuNet.FormLook(mc.player.getUUID(), form));
        if (i > 0 && k % STEP == 8) ClientState.onAura(new DbuNet.AuraPulse(mc.player.getUUID()));
        if (k % STEP == STEP - 2) shot = race.id() + "-" + i + (i == 0 ? "" : "-" + form);
    }
    private static void dress(Minecraft mc, RaceId race) {
        var server = mc.getSingleplayerServer();
        var id = mc.player.getUUID();
        server.execute(() -> {
            var p = server.getPlayerList().getPlayer(id);
            ProfileStore.write(p, PlayerProfile.restore(race.id(), 500, 100, 10, -1, -1, -1, "COMPLETED", true, false, true, true, 0, 0, 0, "minecraft:overworld"));
            CustomStore.write(p, StarterLooks.forRace(race));
            DbuNet.sendAll(p);
        });
    }
}
