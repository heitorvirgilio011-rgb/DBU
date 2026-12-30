package br.com.dbu.experimental.forge.gametest;

import br.com.dbu.experimental.core.PlayerProfile;
import br.com.dbu.experimental.core.RaceId;
import br.com.dbu.experimental.core.custom.*;
import br.com.dbu.experimental.forge.DbuExperimentalMod;
import br.com.dbu.experimental.forge.ProfileStore;
import br.com.dbu.experimental.forge.client.ClientState;
import br.com.dbu.experimental.forge.net.DbuNet;
import com.mojang.logging.LogUtils;
import br.com.dbu.experimental.forge.client.LockOn;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Screenshot;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.util.List;

/** Fotos da HUD em cada situação. Só roda com -Ddbu.hud=true, em mundo de laboratório. */
@Mod.EventBusSubscriber(modid = DbuExperimentalMod.MODID, value = Dist.CLIENT)
public final class HudSmoke {
    private static final boolean ON = Boolean.getBoolean("dbu.hud");
    private static final String[] NAMES = {"cheia", "ferido", "perigo", "poder-maximo", "recarga", "veneno-e-extra", "estreita", "estreita-perigo", "trocada", "papel", "escala-maior", "missao", "missao-estreita", "nadando"};
    private static final int START = 70, EACH = 24;
    private static int t, release = 50, cooldown;
    private static String shot;
    private HudSmoke() {}

    private static void server(Minecraft mc, RaceId race, String... commands) {
        var server = mc.getSingleplayerServer();
        var id = mc.player.getUUID();
        server.execute(() -> {
            var p = server.getPlayerList().getPlayer(id);
            ProfileStore.write(p, PlayerProfile.restore(race.id(), 5000, 100, 0, -1, -1, -1, "COMPLETED", true, false, true, true, 0, 0, 0, "minecraft:overworld"));
            DbuNet.sendAll(p);
            var s = p.createCommandSourceStack().withPermission(2).withSuppressedOutput();
            for (String c : commands) server.getCommands().performPrefixedCommand(s, c);
        });
    }
    private static void menu(MenuTheme theme, int scale, HudAnchor panel) {
        MenuConfig m = new MenuConfig(theme, ClientState.custom.menu().accent(), scale, MenuConfig.DEFAULT.positions());
        ClientState.custom = ClientState.custom.with(m.withPosition(HudElement.KI_BAR, new HudPosition(panel, 8, 8)));
    }
    /** Só a cópia do cliente muda: o servidor segue com os números dele. */
    private static void fake() {
        DbuNet.Fight f = ClientState.fight;
        ClientState.fight = new DbuNet.Fight(f.selected(), cooldown, f.fatigue(), f.guarding(), f.flying(), NAMES[Math.min(NAMES.length - 1, (t - START) / EACH)].startsWith("missao") ? List.of("fagulha_errante", "lanca_da_mare_alta", "kamehameha", "dobre_do_sino_fundo", "semente_do_meio_dia", "taiyoken", "galick_ho", "kienzan", "genki_dama", "voo") : f.learned(), f.form(), f.formState(), f.strain(), f.stamina(), f.maxStamina(),
            f.attributes(), release, release == 50 ? f.power() : 3663428, f.mastery(), f.formMastery(), f.exhaustion(), f.mind(), f.maxKi(), f.fighterClass());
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
        if (t == 20) server(mc, RaceId.SAIYAJIN, "gamemode survival @s", "difficulty peaceful", "gamerule naturalRegeneration false", "time set noon", "weather clear", "kill @e[type=!player]", "effect clear @s", "tp @s 0.5 150 0.5 0 0", "fill -9 149 -9 9 149 30 grass_block", "fill -9 150 -9 9 156 30 air", "effect give @s instant_health 1 6");
        if (t < START) return;
        int n = (t - START) / EACH, at = (t - START) % EACH;
        if (n >= NAMES.length) { if (at == 0) { LogUtils.getLogger().info("DBU_ROTEIRO FINAL"); mc.stop(); } return; }
        RaceId race = RaceId.PLAYABLE.get(n % RaceId.PLAYABLE.size());
        if (at == 0) {
            release = 50; cooldown = 0;
            switch (NAMES[n]) {
                case "cheia" -> server(mc, race);
                case "ferido" -> server(mc, race, "damage @s 9 generic");
                case "perigo" -> server(mc, race, "damage @s 7 generic");
                case "poder-maximo" -> server(mc, race, "effect give @s instant_health 1 6");
                case "recarga" -> { cooldown = 95; server(mc, race); }
                case "veneno-e-extra" -> server(mc, race, "effect give @s absorption 60 1", "effect give @s poison 60 0");
                case "estreita" -> { mc.getWindow().setWindowed(640, 480); server(mc, race, "effect clear @s", "effect give @s instant_health 1 6"); }
                case "estreita-perigo" -> server(mc, race, "damage @s 16 generic");
                case "trocada" -> { mc.getWindow().setWindowed(854, 480); server(mc, race, "effect give @s instant_health 1 6"); }
                case "missao-estreita" -> { mc.getWindow().setWindowed(640, 480); server(mc, race); }
                case "missao" -> server(mc, race, "summon cow 0.5 150 5.5 {NoAI:1b}");
                case "nadando" -> { mc.getWindow().setWindowed(854, 480); server(mc, race, "fill -3 149 -3 3 153 12 water", "tp @s 0.5 150 0.5 0 0"); mc.options.keyUp.setDown(true); mc.options.keySprint.setDown(true); }
                default -> server(mc, race);
            }
        }
        if (at == 16 && NAMES[n].equals("poder-maximo")) release = 100;
        if (at == 8 && NAMES[n].equals("missao")) LockOn.toggle(mc);
        if (at >= 12) {
            fake();
            ClientState.preview(StarterLooks.forRace(race), race);
            if (NAMES[n].startsWith("missao")) ClientState.story = new DbuNet.Story("x", "BATTLE", "", List.of(), List.of("Vença o rival no planalto antes do pôr do sol"), 0, "", 1, 3, true, 40, 60, false, List.of(), List.of());
            switch (NAMES[n]) {
                case "trocada" -> menu(MenuTheme.CLAY, 100, HudAnchor.TOP_RIGHT);
                case "papel" -> menu(MenuTheme.PAPER, 100, HudAnchor.TOP_LEFT);
                case "escala-maior" -> menu(MenuTheme.HIGH_CONTRAST, 130, HudAnchor.TOP_LEFT);
                default -> menu(MenuTheme.SLATE, 100, HudAnchor.TOP_LEFT);
            }
        }
        if (at == 21) { shot = (n + 10) + "-" + NAMES[n]; LogUtils.getLogger().info("DBU_ROTEIRO {} vida {} raca {}", NAMES[n], mc.player.getHealth(), ClientState.own.race()); }
    }
}
