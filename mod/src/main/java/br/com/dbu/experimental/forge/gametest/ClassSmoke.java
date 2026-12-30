package br.com.dbu.experimental.forge.gametest;

import br.com.dbu.experimental.core.progression.Attribute;
import br.com.dbu.experimental.forge.DbuExperimentalMod;
import br.com.dbu.experimental.forge.client.CharacterScreen;
import br.com.dbu.experimental.forge.client.ClassScreen;
import br.com.dbu.experimental.forge.client.ClientState;
import br.com.dbu.experimental.forge.net.DbuNet;
import com.mojang.logging.LogUtils;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Screenshot;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.Difficulty;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.LevelSettings;
import net.minecraft.world.level.WorldDataConfiguration;
import net.minecraft.world.level.levelgen.WorldOptions;
import net.minecraft.world.level.levelgen.presets.WorldPresets;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/** Mundo plano novo: escolhe a classe clicando, sobe Vida e Ki, troca de classe, morre e renasce. Só roda com -Ddbu.classes=true. */
@Mod.EventBusSubscriber(modid = DbuExperimentalMod.MODID, value = Dist.CLIENT)
public final class ClassSmoke {
    private static final boolean ON = Boolean.getBoolean("dbu.classes");
    private static boolean created;
    private static int t;
    private static String shot;
    private ClassSmoke() {}

    private static void check(boolean ok, String what) { LogUtils.getLogger().info("DBU_ROTEIRO {} {}", ok ? "certo" : "ERRO", what); }
    private static void click(Minecraft mc, String text, int index) {
        var all = mc.screen == null ? java.util.List.<AbstractWidget>of() : mc.screen.children().stream().filter(c -> c instanceof AbstractWidget w && w.active && w.getMessage().getString().equals(text)).map(c -> (AbstractWidget) c).toList();
        check(all.size() > index, "botao " + text);
        if (all.size() > index) mc.screen.mouseClicked(all.get(index).getX() + 5, all.get(index).getY() + 5, 0);
    }
    private static void state(Minecraft mc, String fighter, int health, int maxHealth, int ki, int maxKi) {
        String got = ClientState.fight.fighterClass() + " " + mc.player.getHealth() + "/" + mc.player.getMaxHealth() + " " + ClientState.own.ki() + "/" + ClientState.fight.maxKi();
        check(got.equals(fighter + " " + (float) health + "/" + (float) maxHealth + " " + ki + "/" + maxKi), "estado na tela: " + got);
    }

    @SubscribeEvent public static void frame(TickEvent.RenderTickEvent e) {
        if (!ON || e.phase != TickEvent.Phase.END || shot == null) return;
        Minecraft mc = Minecraft.getInstance();
        Screenshot.grab(mc.gameDirectory, shot + ".png", mc.getMainRenderTarget(), m -> { });
        shot = null;
    }
    @SubscribeEvent public static void tick(TickEvent.ClientTickEvent e) {
        Minecraft mc = Minecraft.getInstance();
        if (!ON || e.phase != TickEvent.Phase.END) return;
        if (!created) {
            if (!(mc.screen instanceof TitleScreen)) return;
            created = true;
            mc.createWorldOpenFlows().createFreshLevel("tx182-" + System.currentTimeMillis(), new LevelSettings("TX182", GameType.SURVIVAL, false, Difficulty.PEACEFUL, true, new GameRules(), WorldDataConfiguration.DEFAULT),
                new WorldOptions(182L, false, false), r -> r.registryOrThrow(Registries.WORLD_PRESET).getHolderOrThrow(WorldPresets.FLAT).value().createWorldDimensions());
            return;
        }
        if (mc.player == null || shot != null) return; // a foto sai antes do passo seguinte
        switch (++t) {
            case 40 -> { mc.player.connection.sendCommand("dbu criar humano"); mc.player.connection.sendCommand("dbu tp 5000"); }
            case 60 -> mc.setScreen(new CharacterScreen());
            case 66 -> { state(mc, "", 20, 20, 100, 100); shot = "1-status-sem-classe"; }
            case 70 -> click(mc, "Classe...", 0);
            case 76 -> { check(mc.screen instanceof ClassScreen, "tela de classes aberta"); shot = "2-classes"; }
            case 80 -> click(mc, "Escolher", 0);
            case 92 -> { state(mc, "guerreiro", 28, 28, 90, 90); shot = "3-guerreiro"; }
            case 96 -> click(mc, "Voltar", 0);
            case 98 -> { DbuNet.sendAct(DbuNet.Act.ATTRIBUTE, Attribute.VIDA.id(), 0, 10); DbuNet.sendAct(DbuNet.Act.ATTRIBUTE, Attribute.KI.id(), 0, 10); }
            case 112 -> { state(mc, "guerreiro", 48, 48, 190, 190); shot = "4-status-crescido"; }
            case 116 -> mc.setScreen(null);
            case 122 -> shot = "5-hud";
            case 126 -> mc.setScreen(new ClassScreen());
            case 130 -> click(mc, "200 TP", 1);
            case 134 -> shot = "6-confirmar";
            case 138 -> click(mc, "Confirmar", 0);
            case 150 -> { state(mc, "espiritualista", 40, 40, 190, 240); mc.setScreen(null); mc.player.connection.sendCommand("kill @s"); }
            case 175 -> { check(mc.player.isDeadOrDying(), "morreu"); mc.player.respawn(); }
            case 205 -> { state(mc, "espiritualista", 40, 40, 190, 240); mc.setScreen(new CharacterScreen()); }
            case 212 -> shot = "7-depois-de-renascer";
            case 216 -> { mc.options.guiScale().set(2); mc.getWindow().setWindowed(640, 480); }
            case 226 -> shot = "8-status-estreito";
            case 230 -> mc.setScreen(new ClassScreen());
            case 236 -> shot = "9-classes-estreito";
            case 242 -> { LogUtils.getLogger().info("DBU_ROTEIRO FINAL"); mc.stop(); }
            default -> { }
        }
    }
}
