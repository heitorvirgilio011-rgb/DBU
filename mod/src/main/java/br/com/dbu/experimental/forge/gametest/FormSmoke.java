package br.com.dbu.experimental.forge.gametest;

import br.com.dbu.experimental.core.PlayerProfile;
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

/** Desperta e usa as formas pelos botões e pela tecla, confere e fotografa. Só roda com -Ddbu.formas=true. */
@Mod.EventBusSubscriber(modid = DbuExperimentalMod.MODID, value = Dist.CLIENT)
public final class FormSmoke {
    private static final boolean ON = Boolean.getBoolean("dbu.formas");
    private static int t;
    private static String shot;
    private FormSmoke() {}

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
        if (t == 150) check(ScenePlayer.playing() && ScenePlayer.frame() > 10, "cena anda: quadro " + ScenePlayer.frame());
        if (t == 285 || t == 495) check(!ScenePlayer.playing() && mc.getCameraEntity() == mc.player, "cena acabou e devolveu a camera");
        switch (++t) {
            case 40 -> { mc.options.hideGui = false; mc.options.setCameraType(CameraType.FIRST_PERSON);
                server(mc, 1, 20, "kill @e[type=!player]", "gamemode survival @s", "time set noon", "weather clear", "tp @s 0.5 150 0.5 0 0", "fill -9 149 -9 9 149 40 grass_block", "fill -9 150 -9 9 156 40 air"); }
            case 70 -> mc.setScreen(new SkillsScreen());
            case 74 -> click(mc, "Formas", 0);
            case 78 -> { AbstractWidget b = button(mc, "Despertar", 3); check(b != null && !b.active, "sem requisito o botao fica apagado"); shot = "01-falta"; }
            case 80 -> server(mc, 10, 500);
            case 90 -> { check(ClientState.fight.mind() == 10, "treino mental na tela: " + ClientState.fight.mind()); shot = "02-liberado"; }
            case 92 -> click(mc, "Despertar", 4);
            case 100 -> click(mc, "Despertar", 3);
            case 110 -> { check(ClientState.fight.learned().contains("raiz_de_basalto") && ClientState.fight.learned().contains("veu_de_moncao"), "despertou as duas"); check(ClientState.fight.form().equals("raiz_de_basalto"), "escolhida " + state()); shot = "03-despertas"; }
            case 114 -> { mc.setScreen(null); mc.options.setCameraType(CameraType.THIRD_PERSON_FRONT); }
            case 118 -> shot = "04-normal";
            case 120 -> KeyMapping.click(ClientHooks.FORM.getKey());
            case 150 -> { shot = "05-cena"; }
            // A cena do primeiro despertar dura 130 ticks no servidor.
            case 280 -> { check(ClientState.fight.formState().equals("ATIVA"), "ligou: " + state()); mc.options.setCameraType(CameraType.THIRD_PERSON_FRONT); }
            case 290 -> shot = "06-basalto";
            case 294 -> mc.options.setCameraType(CameraType.FIRST_PERSON);
            case 298 -> { shot = "07-basalto-eu"; }
            case 300 -> mc.setScreen(new SkillsScreen());
            case 303 -> click(mc, "Formas", 0);
            case 306 -> { AbstractWidget b = button(mc, "Usar", 0); check(b != null && !b.active, "transformado nao troca"); shot = "08-tela-ativa"; DbuNet.sendAct(DbuNet.Act.SELECT, "veu_de_moncao", 0, 0); }
            case 316 -> { check(state().equals("raiz_de_basalto ATIVA"), "pedido forcado recusado: " + state()); mc.setScreen(null); }
            case 318 -> KeyMapping.click(ClientHooks.FORM.getKey());
            case 330 -> { check(state().equals("raiz_de_basalto DISPONIVEL"), "voltou ao normal: " + state()); server(mc, 10, 500); DbuNet.sendAct(DbuNet.Act.SELECT, "veu_de_moncao", 0, 0); }
            case 336 -> KeyMapping.click(ClientHooks.FORM.getKey());
            case 490 -> { check(state().equals("veu_de_moncao ATIVA"), "moncao ligou: " + state()); mc.options.setCameraType(CameraType.THIRD_PERSON_FRONT); }
            case 500 -> shot = "09-moncao";
            case 504 -> mc.options.setCameraType(CameraType.THIRD_PERSON_BACK);
            case 510 -> shot = "10-moncao-costas";
            case 514 -> mc.options.setCameraType(CameraType.FIRST_PERSON);
            // 100 de Ki, menos 20 da entrada, a 4 por segundo: acaba em cerca de 20 s.
            case 860 -> { check(state().equals("veu_de_moncao EXAUSTA") && ClientState.fight.exhaustion() > 0, "sem Ki cansou: " + state() + " " + ClientState.fight.exhaustion() + "s, ki " + ClientState.own.ki()); shot = "11-exausto"; }
            case 866 -> { LogUtils.getLogger().info("DBU_ROTEIRO FINAL"); mc.stop(); }
            default -> { }
        }
    }
}