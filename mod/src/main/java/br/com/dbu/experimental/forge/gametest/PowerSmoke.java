package br.com.dbu.experimental.forge.gametest;

import br.com.dbu.experimental.core.PlayerProfile;
import br.com.dbu.experimental.forge.ClientHooks;
import br.com.dbu.experimental.forge.DbuExperimentalMod;
import br.com.dbu.experimental.forge.ProfileStore;
import br.com.dbu.experimental.forge.client.CharacterScreen;
import br.com.dbu.experimental.forge.client.ClientState;
import br.com.dbu.experimental.forge.client.LockOn;
import br.com.dbu.experimental.forge.client.SkillsScreen;
import br.com.dbu.experimental.forge.net.DbuNet;
import com.mojang.logging.LogUtils;
import net.minecraft.client.CameraType;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Screenshot;
import net.minecraft.util.Mth;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/** Trava, segue, solta o poder e dispara pelo caminho real (tecla, servidor, rede), confere e fotografa. Só roda com -Ddbu.poder=true. */
@Mod.EventBusSubscriber(modid = DbuExperimentalMod.MODID, value = Dist.CLIENT)
public final class PowerSmoke {
    private static final boolean ON = Boolean.getBoolean("dbu.poder");
    private static int t, calm;
    private static String shot;
    private static long last;
    private PowerSmoke() {}

    private static void server(Minecraft mc, boolean profile, String... commands) {
        var server = mc.getSingleplayerServer();
        var id = mc.player.getUUID();
        server.execute(() -> {
            var p = server.getPlayerList().getPlayer(id);
            if (profile) {
                ProfileStore.write(p, PlayerProfile.restore("saiyajin", 5000, 100, 0, -1, -1, -1, "COMPLETED", true, false, true, true, 0, 0, 0, "minecraft:overworld"));
                DbuNet.sendAll(p);
            }
            var s = p.createCommandSourceStack().withPermission(2).withSuppressedOutput();
            for (String c : commands) server.getCommands().performPrefixedCommand(s, c);
        });
    }
    private static void check(boolean ok, String what) { LogUtils.getLogger().info("DBU_ROTEIRO {} {}", ok ? "certo" : "ERRO", what); }
    /** Quantos graus a mira está longe do alvo. */
    private static double off(Minecraft mc) {
        var e = LockOn.target();
        if (e == null) return 999;
        double yaw = Math.toDegrees(Math.atan2(mc.player.getX() - e.getX(), e.getZ() - mc.player.getZ()));
        return Math.abs(Mth.wrapDegrees(yaw - mc.player.getYRot()));
    }

    @SubscribeEvent public static void frame(TickEvent.RenderTickEvent e) {
        Minecraft mc = Minecraft.getInstance();
        if (!ON || e.phase != TickEvent.Phase.END || shot == null || mc.player == null) return;
        Screenshot.grab(mc.gameDirectory, shot + ".png", mc.getMainRenderTarget(), m -> { });
        shot = null;
    }

    @SubscribeEvent public static void tick(TickEvent.ClientTickEvent e) {
        Minecraft mc = Minecraft.getInstance();
        if (!ON || e.phase != TickEvent.Phase.END || mc.player == null) return;
        // Depois de um engasgo o jogo roda vários ticks de uma vez: o roteiro só anda no tempo real, como um jogador.
        long now = System.nanoTime();
        if (now - last < 45_000_000L) return;
        last = now;
        switch (++t) {
            case 40 -> { mc.options.hideGui = false; mc.options.setCameraType(CameraType.FIRST_PERSON);
                server(mc, true, "kill @e[type=!player]", "gamemode survival @s", "time set noon", "weather clear", "tp @s 0.5 150 0.5 0 0", "fill -9 149 -9 9 149 40 grass_block", "fill -9 150 -9 9 156 40 air",
                    "summon iron_golem 3.5 150 9.5 {NoAI:1b,Rotation:[180f,0f]}"); }
            case 80 -> KeyMapping.click(ClientHooks.LOCK.getKey());
            case 110 -> { check(LockOn.target() != null, "travou no golem"); check(off(mc) < 3, "mira no alvo, desvio " + off(mc)); shot = "01-trava"; }
            case 112 -> server(mc, false, "tp @e[type=iron_golem] -4.5 150 7.5");
            case 135 -> { check(off(mc) < 3, "seguiu o alvo, desvio " + off(mc)); shot = "02-seguiu"; }
            case 140 -> { calm = ClientState.fight.power(); ClientHooks.RAISE.setDown(true); }
            case 165 -> shot = "03-subindo";
            case 200 -> { check(ClientState.fight.release() == 100, "poder no maximo: " + ClientState.fight.release()); check(Math.abs(ClientState.fight.power() - calm * 1.3) <= 1.2, "nivel de poder de " + calm + " para " + ClientState.fight.power() + ", atributos " + ClientState.fight.attributes()); shot = "04-maximo"; }
            case 202 -> { ClientHooks.RAISE.setDown(false); DbuNet.sendAct(DbuNet.Act.SELECT, "fagulha_errante", 0, 0); }
            case 206 -> ClientHooks.BLAST.setDown(true);
            case 214 -> ClientHooks.BLAST.setDown(false);
            case 235 -> { check(!ClientState.fight.mastery().isEmpty() && ClientState.fight.mastery().get(0) > 0, "dominio " + ClientState.fight.mastery());
                check(LockOn.target() != null && LockOn.target().getHealth() < 100, "fagulha acertou o alvo travado"); shot = "05-acertou"; }
            case 240 -> { mc.options.setCameraType(CameraType.THIRD_PERSON_BACK); }
            case 250 -> shot = "06-de-fora";
            case 255 -> { mc.options.setCameraType(CameraType.FIRST_PERSON); ClientHooks.LOWER.setDown(true); }
            case 350 -> { check(ClientState.fight.release() == 10, "poder no minimo: " + ClientState.fight.release()); shot = "07-minimo"; ClientHooks.LOWER.setDown(false); }
            case 351 -> mc.getWindow().setWindowed(640, 480);
            case 354 -> shot = "07-estreita";
            case 356 -> { mc.getWindow().setWindowed(854, 480); mc.setScreen(new SkillsScreen()); }
            case 365 -> shot = "08-tecnicas";
            case 370 -> mc.setScreen(new CharacterScreen());
            case 380 -> shot = "09-personagem";
            case 385 -> { mc.setScreen(null); server(mc, false, "kill @e[type=iron_golem]"); }
            case 420 -> { check(LockOn.target() == null, "alvo morto solta a trava"); LogUtils.getLogger().info("DBU_ROTEIRO FINAL"); mc.stop(); }
            default -> { }
        }
    }
}
