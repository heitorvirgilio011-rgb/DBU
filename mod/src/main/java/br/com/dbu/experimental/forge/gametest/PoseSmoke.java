package br.com.dbu.experimental.forge.gametest;

import br.com.dbu.experimental.core.PlayerProfile;
import br.com.dbu.experimental.forge.ClientHooks;
import br.com.dbu.experimental.forge.DbuExperimentalMod;
import br.com.dbu.experimental.forge.ProfileStore;
import br.com.dbu.experimental.forge.client.BodyMotion;
import br.com.dbu.experimental.forge.client.ClientState;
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

/** Faz cada pose pelo caminho real (tecla, servidor, rede), fotografa de fora e fecha. Só roda com -Ddbu.poses=true. */
@Mod.EventBusSubscriber(modid = DbuExperimentalMod.MODID, value = Dist.CLIENT)
public final class PoseSmoke {
    private static final boolean ON = Boolean.getBoolean("dbu.poses");
    private static int t, shotAt = -1;
    private static String shot;
    private static double top;
    private static float dash;
    /** Maior velocidade e maior força da pose de esquiva desde a última medida. */
    private static void measure(String name) { LogUtils.getLogger().info("DBU_ROTEIRO medida {} velocidade={} esquiva={}", name, top, dash); top = 0; dash = 0; }
    private PoseSmoke() {}

    private static void server(Minecraft mc, boolean profile, String... commands) {
        var server = mc.getSingleplayerServer();
        var id = mc.player.getUUID();
        server.execute(() -> {
            var p = server.getPlayerList().getPlayer(id);
            if (profile) {
                // Mundo de laboratório: recarga de visita anterior não pode segurar o roteiro.
                var kept = p.getPersistentData().getCompound(net.minecraft.world.entity.player.Player.PERSISTED_NBT_TAG).getCompound("dbu2_fight_v1");
                if (kept.getCompound("cooldowns").size() > 0) LogUtils.getLogger().info("DBU_ROTEIRO recarga antiga {}", kept.getCompound("cooldowns"));
                ProfileStore.write(p, PlayerProfile.restore("saiyajin", 5000, 100, 0, -1, -1, -1, "COMPLETED", true, false, true, true, 0, 0, 0, "minecraft:overworld"));
                DbuNet.sendAll(p);
            }
            var s = p.createCommandSourceStack().withPermission(2).withSuppressedOutput();
            for (String c : commands) server.getCommands().performPrefixedCommand(s, c);
        });
    }
    private static void ki(Minecraft mc, int ki) {
        var server = mc.getSingleplayerServer();
        var id = mc.player.getUUID();
        server.execute(() -> { var p = server.getPlayerList().getPlayer(id); ProfileStore.write(p, PlayerProfile.restore("saiyajin", 5000, ki, 0, -1, -1, -1, "COMPLETED", true, false, true, true, 0, 0, 0, "minecraft:overworld")); });
    }
    /** Câmera parada ao lado (ou na frente) do jogador por um instante; ela não existe no servidor. */
    private static void shoot(Minecraft mc, String name, float around, double away) {
        ArmorStand eye = new ArmorStand(mc.level, 0, 0, 0);
        float yaw = (mc.player.getYRot() + around) * Mth.DEG_TO_RAD;
        double x = mc.player.getX() - Mth.sin(yaw) * away, y = mc.player.getY() + 0.1, z = mc.player.getZ() + Mth.cos(yaw) * away;
        eye.moveTo(x, y, z, mc.player.getYRot() + around + 180, 14);
        eye.xo = eye.xOld = x; eye.yo = eye.yOld = y; eye.zo = eye.zOld = z; eye.yRotO = eye.getYRot(); eye.xRotO = 14; eye.yHeadRot = eye.yHeadRotO = eye.getYRot();
        mc.setCameraEntity(eye);
        shot = name; shotAt = t + 1;
        LogUtils.getLogger().info("DBU_ROTEIRO {} pose={} ki={} golem={}", name, BodyMotion.shown(mc.player.getUUID()), ClientState.own.ki(),
            mc.level.getEntitiesOfClass(IronGolem.class, mc.player.getBoundingBox().inflate(40)).stream().map(IronGolem::getHealth).toList());
    }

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
        ++t;
        double dx = mc.player.getX() - mc.player.xo, dz = mc.player.getZ() - mc.player.zo;
        if (t > 550) { top = Math.max(top, Math.hypot(dx, dz) < 4 ? Math.hypot(dx, dz) : 0); dash = Math.max(dash, BodyMotion.dashing(mc.player.getUUID())); }
        if (t >= 820 && t < 850) mc.player.setYRot(mc.player.getYRot() + 6);
        switch (t) {
            case 40 -> { mc.options.hideGui = true; mc.options.setCameraType(CameraType.FIRST_PERSON);
                server(mc, true, "kill @e[type=!player]", "gamemode survival @s", "time set noon", "weather clear", "tp @s 0.5 150 0.5 0 0", "fill -9 149 -9 9 149 40 grass_block", "fill -9 150 -9 9 156 40 air",
                    "summon iron_golem 0.5 150 2.6 {NoAI:1b,Rotation:[180f,0f]}"); }
            case 70 -> { DbuNet.sendAct(DbuNet.Act.LEARN, "kamehameha", 0, 0); DbuNet.sendAct(DbuNet.Act.LEARN, "voo", 0, 0); DbuNet.sendAct(DbuNet.Act.LEARN, "lanca_da_mare_alta", 0, 0); DbuNet.sendAct(DbuNet.Act.SELECT, "kamehameha", 0, 0); }
            case 80 -> shoot(mc, "00-parado", 35, 3);
            case 85 -> ClientHooks.GUARD.setDown(true);
            case 95 -> shoot(mc, "01-defesa-frente", 35, 3);
            case 98 -> shoot(mc, "02-defesa-lado", 90, 3);
            case 102 -> ClientHooks.GUARD.setDown(false);
            case 110, 120, 130, 141 -> { var golem = mc.level.getEntitiesOfClass(IronGolem.class, mc.player.getBoundingBox().inflate(6)); if (golem.isEmpty()) LogUtils.getLogger().info("DBU_ROTEIRO ERRO sem golem"); else { mc.gameMode.attack(mc.player, golem.get(0)); mc.player.swing(net.minecraft.world.InteractionHand.MAIN_HAND); } }
            case 112 -> shoot(mc, "03-golpe1", 90, 3);
            case 122 -> shoot(mc, "04-golpe2", -90, 3);
            case 132 -> shoot(mc, "05-golpe3", 90, 3);
            case 143 -> shoot(mc, "06-chute", 90, 3);
            case 160 -> { server(mc, false, "kill @e[type=iron_golem]", "summon iron_golem 0.5 150 14.5 {NoAI:1b,Rotation:[180f,0f]}"); ClientHooks.BLAST.setDown(true); }
            case 185 -> shoot(mc, "07-kame-carga-frente", 0, 3);
            case 190 -> shoot(mc, "08-kame-carga-lado", 90, 3);
            case 195 -> shoot(mc, "09-kame-carga-diagonal", -45, 3);
            case 215 -> ClientHooks.BLAST.setDown(false);
            case 222 -> shoot(mc, "10-kame-disparo-lado", 90, 4);
            case 228 -> shoot(mc, "11-kame-disparo-diagonal", 40, 4);
            case 234 -> shoot(mc, "12-kame-disparo-costas", 150, 4);
            case 255 -> ki(mc, 20);
            case 262, 272, 282, 292, 302 -> mc.player.connection.sendCommand("dbu ki carregar");
            case 285 -> shoot(mc, "13-carregando-ki-frente", 20, 4);
            case 290 -> shoot(mc, "14-carregando-ki-costas", 160, 4);
            case 325 -> { ki(mc, 100); DbuNet.sendAct(DbuNet.Act.SELECT, "lanca_da_mare_alta", 0, 0); }
            case 330 -> ClientHooks.BLAST.setDown(true);
            case 350 -> shoot(mc, "15-lanca-carga", 50, 3);
            case 385 -> ClientHooks.BLAST.setDown(false);
            case 400 -> { ki(mc, 100); server(mc, false, "tp @s 0.5 150 -6 0 0"); }
            case 405 -> DbuNet.sendAct(DbuNet.Act.FLIGHT);
            case 435 -> shoot(mc, "16-voo-parado-lado", 90, 4);
            case 440 -> shoot(mc, "17-voo-parado-frente", 25, 4);
            case 445 -> { mc.options.keyUp.setDown(true); mc.options.keySprint.setDown(true); }
            case 470 -> shoot(mc, "18-voo-rapido-lado", 90, 2.5);
            case 475 -> shoot(mc, "19-voo-rapido-costas", 140, 3);
            case 482 -> { mc.options.keyUp.setDown(false); mc.options.keySprint.setDown(false); DbuNet.sendAct(DbuNet.Act.GUARD_ON); }
            case 500 -> shoot(mc, "20-voo-defesa", 60, 4);
            case 506 -> { DbuNet.sendAct(DbuNet.Act.GUARD_OFF); DbuNet.sendAct(DbuNet.Act.FLIGHT); }
            case 540, 625, 665, 705, 745 -> server(mc, false, "tp @s 0.5 150 " + (t == 705 ? 8 : -8) + " 0 0");
            case 555 -> { measure("inicio"); mc.options.keyUp.setDown(true); mc.options.keySprint.setDown(true); }
            case 578 -> { shoot(mc, "21-correndo-lado", 90, 3); measure("correndo"); }
            case 582 -> mc.options.keyJump.setDown(true);
            case 600 -> shoot(mc, "22-correndo-pulando", 90, 3);
            case 615 -> { mc.options.keyUp.setDown(false); mc.options.keySprint.setDown(false); mc.options.keyJump.setDown(false); measure("correndo-pulando"); }
            case 640 -> { measure("volta"); DbuNet.sendAct(DbuNet.Act.DODGE, "", 0, 1); }
            case 643 -> shoot(mc, "23-esquiva-frente", 90, 4);
            case 660 -> measure("esquiva-frente");
            case 680 -> { measure("volta"); DbuNet.sendAct(DbuNet.Act.DODGE, "", 1, 0); }
            case 683 -> shoot(mc, "24-esquiva-lado", 20, 5);
            case 700 -> measure("esquiva-lado");
            case 720 -> { measure("volta"); DbuNet.sendAct(DbuNet.Act.DODGE, "", 0, -1); }
            case 723 -> shoot(mc, "25-esquiva-tras", 90, 4);
            case 740 -> { measure("esquiva-tras"); mc.options.keyShift.setDown(true); }
            case 760 -> shoot(mc, "26-agachado", 60, 3);
            case 765 -> { mc.options.keyShift.setDown(false); ki(mc, 100); }
            case 775 -> DbuNet.sendAct(DbuNet.Act.FLIGHT);
            case 805 -> { mc.options.keyUp.setDown(true); mc.options.keySprint.setDown(true); }
            case 838 -> shoot(mc, "27-voo-curva-costas", 180, 4);
            case 845 -> shoot(mc, "28-voo-curva-frente", 0, 4);
            case 852 -> { mc.options.keyUp.setDown(false); mc.options.keySprint.setDown(false); }
            case 860 -> { mc.options.hideGui = false; LogUtils.getLogger().info("DBU_ROTEIRO fim pose={}", BodyMotion.shown(mc.player.getUUID())); mc.stop(); }
            default -> { }
        }
    }
}