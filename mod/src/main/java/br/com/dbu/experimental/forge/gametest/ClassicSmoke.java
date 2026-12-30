package br.com.dbu.experimental.forge.gametest;

import br.com.dbu.experimental.core.PlayerProfile;
import br.com.dbu.experimental.core.RaceId;
import br.com.dbu.experimental.core.custom.HairStyle;
import br.com.dbu.experimental.core.custom.StarterLooks;
import br.com.dbu.experimental.forge.DbuExperimentalMod;
import br.com.dbu.experimental.forge.ProfileStore;
import br.com.dbu.experimental.forge.client.ClientState;
import br.com.dbu.experimental.forge.client.CustomizeScreen;
import br.com.dbu.experimental.forge.net.DbuNet;
import com.mojang.logging.LogUtils;
import net.minecraft.client.CameraType;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Screenshot;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/** Fotos do estilo clássico: raças, cabelos, HUD e construções do céu. Só roda com -Ddbu.classico=true, em mundo de laboratório. */
@Mod.EventBusSubscriber(modid = DbuExperimentalMod.MODID, value = Dist.CLIENT)
public final class ClassicSmoke {
    private static final boolean ON = Boolean.getBoolean("dbu.classico");
    private static final int RACES = 110, EACH = 24, HAIRS = RACES + EACH * RaceId.values().length, SKY = HAIRS + 8 * 6 + 10;
    private static int t;
    private static String shot;
    private ClassicSmoke() {}

    private static void server(Minecraft mc, RaceId race, String... commands) {
        var server = mc.getSingleplayerServer();
        var id = mc.player.getUUID();
        server.execute(() -> {
            var p = server.getPlayerList().getPlayer(id);
            if (race != null) { ProfileStore.write(p, PlayerProfile.restore(race.id(), 5000, 100, 0, -1, -1, -1, "COMPLETED", true, false, true, true, 0, 0, 0, "minecraft:overworld")); DbuNet.sendAll(p); }
            var s = p.createCommandSourceStack().withPermission(2).withSuppressedOutput();
            for (String c : commands) server.getCommands().performPrefixedCommand(s, c);
        });
    }
    private static void check(Minecraft mc, String name) {
        var server = mc.getSingleplayerServer();
        var id = mc.player.getUUID();
        server.execute(() -> {
            var p = server.getPlayerList().getPlayer(id);
            boolean floor = !p.level().isEmptyBlock(p.blockPosition().below());
            // De novo no mesmo lugar: tem de recusar, sem trocar bloco nenhum.
            String again = br.com.dbu.experimental.forge.SkyPlaces.build(p, name);
            LogUtils.getLogger().info("DBU_ROTEIRO {} repetir: {}", again.startsWith("Já existe") ? "certo" : "ERRO", again);
            LogUtils.getLogger().info("DBU_ROTEIRO {} {} em {}", floor && p.getY() > 200 ? "certo" : "ERRO", name, p.blockPosition());
        });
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
        t++;
        if (t == 20) { mc.options.renderDistance().set(12); server(mc, RaceId.SAIYAJIN, "gamemode creative @s", "time set noon", "weather clear", "tp @s 0.5 150 0.5 0 0", "fill -9 149 -9 9 149 30 grass_block", "fill -9 150 -9 9 156 30 air"); }
        if (t >= RACES && t < HAIRS) {
            RaceId race = RaceId.values()[(t - RACES) / EACH];
            String name = "1-" + (race.ordinal() + 1) + "-" + race.id();
            switch ((t - RACES) % EACH) {
                case 0 -> server(mc, race);
                case 5 -> { ClientState.preview(StarterLooks.forRace(race), race); mc.options.setCameraType(CameraType.THIRD_PERSON_FRONT); }
                case 11 -> shot = name + "-frente";
                case 13 -> mc.options.setCameraType(CameraType.THIRD_PERSON_BACK);
                case 17 -> shot = name + "-costas";
                case 19 -> { ClientState.preview(null); mc.setScreen(new CustomizeScreen()); }
                case 22 -> shot = name + "-tela";
                case 23 -> mc.setScreen(null);
                default -> { }
            }
        }
        if (t == HAIRS) { server(mc, RaceId.SAIYAJIN); mc.options.setCameraType(CameraType.THIRD_PERSON_FRONT); }
        int h = t - HAIRS - 6;
        if (h >= 0 && h < 6 * 7) {
            HairStyle style = HairStyle.values()[6 + h / 7];
            if (h % 7 == 0) { var look = StarterLooks.forRace(RaceId.SAIYAJIN); ClientState.preview(look.with(look.appearance().withHair(style, look.appearance().hairColor())), RaceId.SAIYAJIN); }
            if (h % 7 == 5) shot = "2-cabelo-" + style.id();
        }
        switch (t - SKY) {
            case 0 -> { ClientState.preview(null); mc.options.setCameraType(CameraType.FIRST_PERSON); server(mc, null, "gamemode spectator @s", "tp @s 3000.5 200 1000.5 180 0"); }
            case 60 -> server(mc, null, "dbu estrutura mirante");
            case 120 -> { check(mc, "mirante"); shot = "3-hud-e-mirante"; }
            case 125 -> server(mc, null, "tp @s 3000.5 250 1062.5 180 32");
            case 160 -> { mc.options.hideGui = true; shot = "4-mirante-de-cima"; }
            case 165 -> server(mc, null, "tp @s 3045.5 212 1045.5 135 -2");
            case 195 -> shot = "4-mirante-de-lado";
            case 200 -> server(mc, null, "tp @s 3400.5 200 1000.5 180 0");
            case 260 -> server(mc, null, "dbu estrutura alem");
            case 320 -> { check(mc, "alem"); shot = "5-alem-no-patio"; }
            case 325 -> server(mc, null, "tp @s 3400.5 268 1078.5 180 38");
            case 360 -> shot = "5-alem-de-cima";
            case 366 -> { mc.options.hideGui = false; LogUtils.getLogger().info("DBU_ROTEIRO FINAL"); mc.stop(); }
            default -> { }
        }
    }
}
