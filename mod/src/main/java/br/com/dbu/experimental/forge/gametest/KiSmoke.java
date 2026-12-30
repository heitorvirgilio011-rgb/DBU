package br.com.dbu.experimental.forge.gametest;

import br.com.dbu.experimental.core.PlayerProfile;
import br.com.dbu.experimental.forge.ClientHooks;
import br.com.dbu.experimental.forge.DbuExperimentalMod;
import br.com.dbu.experimental.forge.ProfileStore;
import br.com.dbu.experimental.forge.net.DbuNet;
import com.mojang.logging.LogUtils;
import net.minecraft.client.CameraType;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Screenshot;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.animal.IronGolem;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/** Usa todas as técnicas pelo caminho real e fotografa carga, disparo e estouro. Só roda com -Ddbu.ki=true. */
@Mod.EventBusSubscriber(modid = DbuExperimentalMod.MODID, value = Dist.CLIENT)
public final class KiSmoke {
    private static final boolean ON = Boolean.getBoolean("dbu.ki");
    private static final String[] IDS = {"fagulha_errante", "lanca_da_mare_alta", "kamehameha", "dobre_do_sino_fundo", "semente_do_meio_dia", "galick_ho", "kienzan", "taiyoken", "genki_dama"};
    private static final int STEP = 200;
    /** -Pcena=8 fotografa só a oitava técnica e as que vêm depois. */
    private static final int FIRST = Integer.getInteger("dbu.cena", 1) - 1;
    private static int t, shotAt = -1;
    private static float health;
    private static String shot;
    private KiSmoke() {}

    private static void server(Minecraft mc, String... commands) {
        var server = mc.getSingleplayerServer();
        var id = mc.player.getUUID();
        server.execute(() -> {
            var p = server.getPlayerList().getPlayer(id);
            ProfileStore.write(p, PlayerProfile.restore("saiyajin", 5000, 100, 0, -1, -1, -1, "COMPLETED", true, false, true, true, 0, 0, 0, "minecraft:overworld"));
            DbuNet.sendAll(p);
            var s = p.createCommandSourceStack().withPermission(2).withSuppressedOutput();
            for (String c : commands) server.getCommands().performPrefixedCommand(s, c);
        });
    }
    private static void shoot(Minecraft mc, String name, float around, double away, double high) {
        shot = name; shotAt = t + 1;
        if (away <= 0) return;
        ArmorStand eye = new ArmorStand(mc.level, 0, 0, 0);
        float yaw = (mc.player.getYRot() + around) * Mth.DEG_TO_RAD, pitch = (float) (10 + high * 9);
        double x = mc.player.getX() - Mth.sin(yaw) * away, y = mc.player.getY() + 0.1 + high, z = mc.player.getZ() + Mth.cos(yaw) * away;
        eye.moveTo(x, y, z, mc.player.getYRot() + around + 180, pitch);
        eye.xo = eye.xOld = x; eye.yo = eye.yOld = y; eye.zo = eye.zOld = z; eye.yRotO = eye.getYRot(); eye.xRotO = pitch; eye.yHeadRot = eye.yHeadRotO = eye.getYRot();
        mc.setCameraEntity(eye);
    }
    private static float golem(Minecraft mc) { return (float) mc.level.getEntitiesOfClass(IronGolem.class, mc.player.getBoundingBox().inflate(40)).stream().mapToDouble(IronGolem::getHealth).sum(); }

    @SubscribeEvent public static void frame(TickEvent.RenderTickEvent e) {
        Minecraft mc = Minecraft.getInstance();
        if (!ON || e.phase != TickEvent.Phase.END || shotAt < 0 || t < shotAt || mc.player == null) return;
        Screenshot.grab(mc.gameDirectory, shot + ".png", mc.getMainRenderTarget(), m -> { });
        shotAt = -1;
        mc.setCameraEntity(mc.player);
    }

    @SubscribeEvent public static void tick(TickEvent.ClientTickEvent e) {
        Minecraft mc = Minecraft.getInstance();
        if (!ON || e.phase != TickEvent.Phase.END || mc.player == null) return;
        t++;
        if (t == 30) { mc.options.hideGui = true; mc.options.setCameraType(CameraType.FIRST_PERSON); server(mc, "kill @e[type=!player]", "gamemode survival @s", "time set 13500", "weather clear", "tp @s 0.5 150 0.5 0 0", "fill -9 149 -9 9 149 30 grass_block", "fill -9 150 -9 9 156 30 air"); }
        if (t == 61) t += FIRST * STEP + 19;
        if (t == 60) for (int i = 1; i < IDS.length; i++) DbuNet.sendAct(DbuNet.Act.LEARN, IDS[i], 0, 0);
        int n = (t - 80) / STEP, at = (t - 80) % STEP;
        if (t < 80) return;
        if (n >= IDS.length) {
            // A tela de golpes no começo, no fim da lista e numa janela pequena; depois a HUD com tudo aprendido.
            int end = t - 80 - IDS.length * STEP;
            if (end == 0) { mc.options.hideGui = false; mc.setScreen(new br.com.dbu.experimental.forge.client.SkillsScreen()); }
            if (end == 10) shoot(mc, "x-tela-1", 0, 0, 0);
            if (end == 14 && mc.screen != null) for (int i = 0; i < 12; i++) mc.screen.mouseScrolled(100, 100, -1);
            if (end == 20) shoot(mc, "x-tela-2", 0, 0, 0);
            if (end == 24) mc.getWindow().setWindowed(854, 480);
            if (end == 40) shoot(mc, "x-tela-3-pequena", 0, 0, 0);
            if (end == 44) mc.setScreen(null);
            if (end == 56) shoot(mc, "x-hud-pequena", 0, 0, 0);
            if (end > 64) { LogUtils.getLogger().info("DBU_ROTEIRO FINAL"); mc.stop(); }
            return;
        }
        String id = IDS[n], name = (n + 1) + "-" + id;
        int fire = switch (n) { case 0 -> 40; case 2, 5 -> 80; case 8 -> 126; default -> 75; };
        boolean wide = n == 8;
        if (at == 0) { server(mc, "kill @e[type=iron_golem]", "summon iron_golem 0.5 150 " + (n == 3 || n == 7 ? "4.5 {" : n == 4 ? "8.5 {NoAI:1b," : "10.5 {NoAI:1b,") + "Rotation:[180f,0f],Attributes:[{Name:\"generic.movement_speed\",Base:0d}]}"); DbuNet.sendAct(DbuNet.Act.SELECT, id, 0, 0); mc.player.setXRot(n == 4 ? 14 : 0); }
        if (at == 20) { health = golem(mc); ClientHooks.BLAST.setDown(true); }
        if (at == (n == 0 ? 24 : n == 7 ? 36 : wide ? 118 : 50)) shoot(mc, name + "-a-carga", n == 2 || n == 5 ? 70 : 40, wide ? 9 : n == 6 ? 4 : 2.6, wide ? 1 : 0);
        if (at == (n == 0 ? 26 : n == 7 ? 40 : wide ? 122 : 56)) shoot(mc, name + "-b-carga-1a-pessoa", 0, 0, 0);
        if (at == fire) ClientHooks.BLAST.setDown(false);
        int[] when = switch (n) { case 0 -> new int[]{3, 5, 7}; case 1 -> new int[]{2, 4, 6}; case 2, 5 -> new int[]{7, 11, 15}; case 6 -> new int[]{3, 5, 7}; case 7 -> new int[]{3, 5, 8}; case 8 -> new int[]{5, 9, 15}; case 3 -> new int[]{3, 6, 9}; default -> new int[]{8, 22, 0}; };
        if (at == fire + when[0]) shoot(mc, name + "-c-solto", n == 3 ? 150 : wide ? 80 : 40, wide ? 14 : 8, n == 3 ? 3 : 1);
        if (at == fire + when[1]) shoot(mc, name + "-d-1a-pessoa", 0, 0, 0);
        if (when[2] > 0 && at == fire + when[2]) shoot(mc, name + "-e-fim", n == 3 ? 150 : wide ? 80 : 40, wide ? 14 : 8, n == 3 ? 3 : 1);
        if (n == 4 && at > fire + 22 && at < fire + 46 && at % 3 == 0) shoot(mc, name + "-e-" + (at - fire), 0, 0, 0);
        if (at == STEP - 2) LogUtils.getLogger().info("DBU_ROTEIRO {} {} golem {} -> {}", golem(mc) < health ? "certo" : "ERRO", id, health, golem(mc));
    }
}