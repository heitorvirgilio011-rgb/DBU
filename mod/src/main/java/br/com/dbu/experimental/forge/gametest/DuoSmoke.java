package br.com.dbu.experimental.forge.gametest;

import br.com.dbu.experimental.core.PlayerProfile;
import br.com.dbu.experimental.forge.ClientHooks;
import br.com.dbu.experimental.forge.DbuExperimentalMod;
import br.com.dbu.experimental.forge.ProfileStore;
import br.com.dbu.experimental.forge.client.ClientState;
import br.com.dbu.experimental.forge.net.DbuNet;
import com.mojang.logging.LogUtils;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Screenshot;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.net.InetAddress;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * Dois clientes reais: "anfitriao" abre o mundo local e "visita" entra por 127.0.0.1. Só roda com -Ddbu.duo.
 * A porta escuta apenas nesta máquina e não é anunciada na rede.
 */
@Mod.EventBusSubscriber(modid = DbuExperimentalMod.MODID, value = Dist.CLIENT)
public final class DuoSmoke {
    private static final String ROLE = System.getProperty("dbu.duo", "");
    static final int PORT = 25599;
    private static int t, solo, seen = -1;
    private static float health = -1;
    private DuoSmoke() {}

    private static void log(String when) {
        Minecraft mc = Minecraft.getInstance();
        LogUtils.getLogger().info("DBU_DUO {} {} raca={} tp={} ki={} recarga={} sabe={} vida={} z={} jogadores={}", ROLE, when, ClientState.own.race(), ClientState.own.tp(), ClientState.own.ki(),
            ClientState.fight.cooldown(), ClientState.fight.learned(), mc.player.getHealth(), String.format("%.1f", mc.player.getZ()), mc.level.players().size());
    }
    private static void photo(String name) { Minecraft mc = Minecraft.getInstance(); Screenshot.grab(mc.gameDirectory, name + ".png", mc.getMainRenderTarget(), x -> { }); }
    private static void commands(MinecraftServer server, ServerPlayer p, String... all) {
        for (String c : all) server.getCommands().performPrefixedCommand(p.createCommandSourceStack().withPermission(2).withSuppressedOutput(), c);
    }
    private static void open(MinecraftServer server) {
        try {
            server.setUsesAuthentication(false);
            server.getConnection().startTcpServerListener(InetAddress.getByName("127.0.0.1"), PORT);
            Files.writeString(Path.of(System.getProperty("dbu.duo.pronto")), "1");
        } catch (IOException ex) { throw new UncheckedIOException(ex); }
    }
    private static void profile(ServerPlayer p, String race, long tp) {
        ProfileStore.write(p, PlayerProfile.restore(race, tp, 100, 0, -1, -1, -1, "COMPLETED", true, false, true, true, 0, 0, 0, "minecraft:overworld"));
    }

    @SubscribeEvent public static void tick(TickEvent.ClientTickEvent e) {
        Minecraft mc = Minecraft.getInstance();
        if (ROLE.isEmpty() || e.phase != TickEvent.Phase.END || mc.player == null) return;
        if (ROLE.equals("visita")) guest(mc); else host(mc);
    }

    private static void host(Minecraft mc) {
        MinecraftServer server = mc.getSingleplayerServer();
        if (server == null) return;
        String me = mc.player.getScoreboardName();
        if (++solo == 40) server.execute(() -> {
            ServerPlayer p = server.getPlayerList().getPlayerByName(me);
            commands(server, p, "kill @e[type=!player]", "gamerule doMobSpawning false", "gamerule naturalRegeneration false", "time set noon", "weather clear",
                "tp @s 0.5 150 0.5 0 0", "fill -9 149 -6 9 149 40 grass_block", "fill -9 150 -6 9 156 40 air", "fill -5 150 40 5 156 40 stone");
            open(server);
        });
        if (server.getPlayerList().getPlayerCount() < 2) { if (t > 0) { log("a visita saiu"); mc.stop(); t = -100000; } return; }
        if (t == 150 && ClientState.fight.cooldown() > 0) return;
        switch (++t) {
            case 60 -> server.execute(() -> { for (ServerPlayer p : server.getPlayerList().getPlayers()) {
                boolean host = p.getScoreboardName().equals(me);
                profile(p, host ? "saiyajin" : "humano", host ? 180 : 77);
                p.setHealth(p.getMaxHealth());
                commands(server, p, "gamemode survival @s", host ? "tp @s 0.5 150 0.5 0 0" : "tp @s 7.5 150 7.5 90 0");
            } });
            case 80 -> { log("antes"); DbuNet.sendAct(DbuNet.Act.LEARN, "kamehameha", 0, 0); DbuNet.sendAct(DbuNet.Act.SELECT, "kamehameha", 0, 0); }
            case 90 -> ClientHooks.BLAST.setDown(true);
            case 145 -> ClientHooks.BLAST.setDown(false);
            case 148 -> log("disparou de lado");
            case 155 -> server.execute(() -> { for (ServerPlayer p : server.getPlayerList().getPlayers()) if (!p.getScoreboardName().equals(me)) commands(server, p, "tp @s 0.5 150 6.5 180 0"); });
            case 170 -> { photo("1-anfitriao-ve-visita"); ClientHooks.BLAST.setDown(true); }
            case 225 -> ClientHooks.BLAST.setDown(false);
            case 232 -> photo("2-anfitriao-atira");
            case 265 -> log("fim");
            default -> { }
        }
    }

    private static void guest(Minecraft mc) {
        // O mundo de teste é reaproveitado: quem morreu numa rodada anterior volta antes de começar.
        if (mc.player.isDeadOrDying()) { if (solo++ % 20 == 0) mc.player.respawn(); return; }
        if (mc.player.getHealth() != health) { health = mc.player.getHealth(); log("vida mudou"); }
        boolean front = Math.abs(mc.player.getX() - 0.5) < 0.3 && mc.player.getZ() > 6;
        if (front) ClientHooks.GUARD.setDown(true);
        String pose = front ? "4-visita-na-frente" : "3-visita-de-lado";
        if (mc.level.players().stream().anyMatch(o -> o != mc.player && br.com.dbu.experimental.forge.client.BeamRenderer.active(o.getUUID()))) { if (++seen == 5) { photo(pose); log("viu o feixe"); } }
        else { if (seen > 5) log("feixe acabou"); seen = 0; }
        if (front && ++t == 180) { log("fim"); mc.stop(); }
    }
}