package br.com.dbu.experimental.forge.gametest;

import br.com.dbu.experimental.core.PlayerProfile;
import br.com.dbu.experimental.core.custom.MenuConfig;
import br.com.dbu.experimental.core.custom.MenuTheme;
import br.com.dbu.experimental.forge.DbuExperimentalMod;
import br.com.dbu.experimental.forge.DbuMenuScreen;
import br.com.dbu.experimental.forge.ProfileStore;
import br.com.dbu.experimental.forge.client.*;
import br.com.dbu.experimental.forge.net.DbuNet;
import com.mojang.logging.LogUtils;
import net.minecraft.client.CameraType;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Screenshot;
import net.minecraft.client.gui.screens.Screen;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.util.List;
import java.util.function.Supplier;

/** Telas nos quatro temas e em janela estreita, e a barra que entra no lugar dos corações. Só roda com -Ddbu.visual=true. */
@Mod.EventBusSubscriber(modid = DbuExperimentalMod.MODID, value = Dist.CLIENT)
public final class VisualSmoke {
    private static final boolean ON = Boolean.getBoolean("dbu.visual");
    private static final List<Supplier<Screen>> SCREENS = List.of(CharacterScreen::new, SkillsScreen::new, TrainingScreen::new, CustomizeScreen::new, DbuMenuScreen::new, MissionScreen::new);
    private static final int THEMES = 60, NARROW = THEMES + MenuTheme.values().length * 12, LIFE = NARROW + 10 + SCREENS.size() * 6;
    private static int t;
    private static String shot;
    private VisualSmoke() {}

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
    private static void theme(MenuTheme theme) {
        MenuConfig m = ClientState.custom.menu();
        ClientState.custom = ClientState.custom.with(new MenuConfig(theme, m.accent(), m.scale(), m.positions()));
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
        if (t == 30) server(mc, "gamemode survival @s", "time set noon", "weather clear", "kill @e[type=!player]", "tp @s 0.5 150 0.5 0 0", "fill -9 149 -9 9 149 30 grass_block", "fill -9 150 -9 9 156 30 air");
        if (t >= THEMES && t < NARROW) {
            MenuTheme theme = MenuTheme.values()[(t - THEMES) / 12];
            switch ((t - THEMES) % 12) {
                case 0 -> { theme(theme); mc.setScreen(new CharacterScreen()); }
                case 2 -> shot = "1-" + theme.name() + "-status";
                case 4 -> mc.setScreen(new SkillsScreen());
                case 6 -> shot = "1-" + theme.name() + "-tecnicas";
                case 8 -> mc.setScreen(null);
                case 10 -> shot = "1-" + theme.name() + "-hud";
                default -> { }
            }
        }
        if (t == NARROW) { theme(MenuTheme.SLATE); mc.getWindow().setWindowed(640, 480); }
        int n = t - NARROW - 10;
        if (n >= 0 && n < SCREENS.size() * 6) {
            if (n % 6 == 0) mc.setScreen(SCREENS.get(n / 6).get());
            if (n % 6 == 3) shot = "2-estreita-" + n / 6;
        }
        switch (t - LIFE) {
            case 0 -> { mc.setScreen(null); mc.getWindow().setWindowed(854, 480); server(mc, "attribute @s minecraft:generic.max_health base set 400", "effect give @s instant_health 1 6", "effect give @s absorption 60 9", "item replace entity @s armor.chest with iron_chestplate"); }
            case 30 -> { LogUtils.getLogger().info("DBU_ROTEIRO {} vida {}/{}", mc.player.getMaxHealth() == 400 ? "certo" : "ERRO", mc.player.getHealth(), mc.player.getMaxHealth()); shot = "3-vida-alta"; }
            case 33 -> server(mc, "effect clear @s", "effect give @s poison 30 0", "item replace entity @s armor.chest with air");
            case 50 -> shot = "3-veneno";
            case 53 -> { server(mc, "effect clear @s", "attribute @s minecraft:generic.max_health base set 20"); mc.options.setCameraType(CameraType.THIRD_PERSON_FRONT); mc.options.keyUp.setDown(true); }
            case 66 -> shot = "4-andando-frente";
            case 68 -> mc.options.setCameraType(CameraType.THIRD_PERSON_BACK);
            case 74 -> shot = "4-andando-costas";
            case 76 -> { mc.options.keyUp.setDown(false); mc.options.setCameraType(CameraType.FIRST_PERSON); }
            case 80 -> shot = "3-coracoes-normais";
            case 84 -> { LogUtils.getLogger().info("DBU_ROTEIRO FINAL"); mc.stop(); }
            default -> { }
        }
    }
}
