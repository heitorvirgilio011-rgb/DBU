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
    /** Giro do jogador por tick, em graus, durante o voo em curva do roteiro. */
    private static float curve;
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
        if (curve != 0) { mc.player.setYRot(mc.player.getYRot() + curve); mc.player.yHeadRot = mc.player.getYRot(); }
        switch (++t) {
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
            // Piso maior e pouso para o bloco de movimento.
            case 510 -> { ki(mc, 100); server(mc, false, "kill @e[type=iron_golem]", "fill -9 149 -9 9 149 70 grass_block", "tp @s 0.5 150 2.5 0 0"); }
            // Andar: duas fotos de lado em meias passadas diferentes e uma de frente.
            case 515 -> mc.options.keyUp.setDown(true);
            case 526 -> shoot(mc, "21-andar-lado-a", 90, 3);
            case 532 -> shoot(mc, "22-andar-lado-b", 90, 3);
            case 538 -> shoot(mc, "23-andar-frente", 20, 3.5);
            // Correr: mesmo par de lados e uma de frente, com o corpo mais inclinado.
            case 540 -> mc.options.keySprint.setDown(true);
            case 552 -> shoot(mc, "24-correr-lado-a", 90, 3);
            case 558 -> shoot(mc, "25-correr-lado-b", 90, 3);
            case 564 -> shoot(mc, "26-correr-frente", 20, 3.5);
            case 570 -> { mc.options.keyUp.setDown(false); mc.options.keySprint.setDown(false); }
            // Agachar: frente e lado.
            case 578 -> mc.options.keyShift.setDown(true);
            case 590 -> shoot(mc, "27-agachar-frente", 25, 3.5);
            case 596 -> shoot(mc, "28-agachar-lado", 90, 3);
            case 600 -> { mc.options.keyShift.setDown(false); server(mc, false, "tp @s 0.5 150 30 0 0"); }
            // Esquiva: um pico de velocidade para cada lado; o corpo acompanha o impulso.
            case 605 -> DbuNet.sendAct(DbuNet.Act.DODGE, "", 1, 0);
            case 607 -> shoot(mc, "29-esquiva-direita-frente", 0, 3.5);
            case 640 -> DbuNet.sendAct(DbuNet.Act.DODGE, "", -1, 0);
            case 642 -> shoot(mc, "30-esquiva-esquerda-frente", 0, 3.5);
            case 675 -> DbuNet.sendAct(DbuNet.Act.DODGE, "", 0, -1);
            case 677 -> shoot(mc, "31-esquiva-tras-lado", 90, 3.5);
            // Voo em curva: o corpo deita para o lado da virada, para a direita e para a esquerda.
            case 700 -> { ki(mc, 100); server(mc, false, "tp @s 0.5 158 20 0 0"); }
            case 705 -> DbuNet.sendAct(DbuNet.Act.FLIGHT);
            case 712 -> { mc.options.keyUp.setDown(true); curve = 2.5f; }
            case 735 -> shoot(mc, "32-voo-curva-direita-frente", 15, 4.5);
            case 741 -> shoot(mc, "33-voo-curva-direita-lado", 90, 4);
            case 745 -> curve = -2.5f;
            case 768 -> shoot(mc, "34-voo-curva-esquerda-frente", 15, 4.5);
            case 774 -> shoot(mc, "35-voo-curva-esquerda-lado", 90, 4);
            case 778 -> { curve = 0; mc.options.keyUp.setDown(false); DbuNet.sendAct(DbuNet.Act.FLIGHT); }
            case 800 -> { mc.options.hideGui = false; LogUtils.getLogger().info("DBU_ROTEIRO fim pose={}", BodyMotion.shown(mc.player.getUUID())); mc.stop(); }
            default -> { }
        }
    }
}