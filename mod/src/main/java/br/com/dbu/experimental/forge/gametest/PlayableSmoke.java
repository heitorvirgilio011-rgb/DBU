package br.com.dbu.experimental.forge.gametest;

import br.com.dbu.experimental.core.PlayerProfile;
import br.com.dbu.experimental.forge.ClientHooks;
import br.com.dbu.experimental.forge.DbuExperimentalMod;
import br.com.dbu.experimental.forge.ProfileStore;
import br.com.dbu.experimental.forge.client.ClientState;
import br.com.dbu.experimental.forge.client.Ui;
import com.mojang.logging.LogUtils;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Screenshot;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.screens.DisconnectedScreen;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.world.Difficulty;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.npc.Villager;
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

/** Mundo novo, sobrevivência, sem trapaças: cria o personagem, chama o Mestre e segura a tecla de Ki. Só roda com -Ddbu.jogavel=true. */
@Mod.EventBusSubscriber(modid = DbuExperimentalMod.MODID, value = Dist.CLIENT)
public final class PlayableSmoke {
    private static final boolean ON = Boolean.getBoolean("dbu.jogavel");
    private static boolean created;
    private static int t;
    private static String shot;
    private PlayableSmoke() {}

    private static void check(boolean ok, String what) { LogUtils.getLogger().info("DBU_ROTEIRO {} {}", ok ? "certo" : "ERRO", what); }
    private static Villager master(Minecraft mc) {
        var all = mc.level.getEntitiesOfClass(Villager.class, mc.player.getBoundingBox().inflate(12), v -> v.hasCustomName() && v.getCustomName().getString().equals("Mestre do Vale"));
        return all.size() == 1 ? all.get(0) : null;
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
            mc.createWorldOpenFlows().createFreshLevel("tx180-" + System.currentTimeMillis(), new LevelSettings("TX180", GameType.SURVIVAL, false, Difficulty.EASY, false, new GameRules(), WorldDataConfiguration.DEFAULT),
                new WorldOptions(180L, true, false), WorldPresets::createNormalWorldDimensions);
            return;
        }
        if (t == 0 && mc.player == null) return;
        t++;
        if (t > 320) {
            if (t < 420 && !(mc.screen instanceof DisconnectedScreen)) return;
            check(mc.screen instanceof DisconnectedScreen, "controle: o jeito antigo (15 comandos) desconecta");
            LogUtils.getLogger().info("DBU_ROTEIRO FINAL");
            mc.stop();
            return;
        }
        if (mc.player == null) { check(false, "desconectado no tick " + t); mc.stop(); return; }
        switch (t) {
            case 60 -> { check(!mc.getSingleplayerServer().getWorldData().getAllowCommands(), "mundo sem trapacas"); mc.player.connection.sendCommand("dbu criar saiyajin"); }
            case 80 -> { check(ClientState.own.created(), "personagem criado"); mc.setScreen(Ui.missions()); }
            case 88 -> shot = "1-missoes";
            case 95 -> {
                AbstractWidget b = (AbstractWidget) mc.screen.children().stream().filter(c -> c instanceof AbstractWidget w && w.getMessage().getString().equals("Chamar o Mestre")).findFirst().orElse(null);
                check(b != null, "botao de chamar o Mestre");
                if (b != null) mc.screen.mouseClicked(b.getX() + 5, b.getY() + 5, 0);
            }
            case 120 -> {
                Villager m = master(mc);
                check(m != null, "um Mestre por perto");
                if (m == null) return;
                double x = m.getX(), y = m.getY(), z = m.getZ() + 2;
                var server = mc.getSingleplayerServer(); var id = mc.player.getUUID();
                server.execute(() -> {
                    var p = server.getPlayerList().getPlayer(id);
                    p.teleportTo(p.serverLevel(), x, y, z, 180, 5);
                    PlayerProfile s = ProfileStore.read(p).profile();
                    s.consumeKi(s.ki());
                    ProfileStore.write(p, s);
                });
            }
            case 140 -> { shot = "2-mestre"; Villager m = master(mc); if (m != null) mc.gameMode.interact(mc.player, m, InteractionHand.MAIN_HAND); }
            case 160 -> { check(ClientState.own.stage().equals("EXPLORE"), "missao aceita: " + ClientState.own.stage()); check(ClientState.own.ki() == 0, "Ki zerado"); }
            case 230 -> shot = "3-carga";
            case 290 -> { ClientHooks.CHARGE.setDown(false); check(ClientState.own.ki() == 30, "6 s segurando a tecla, sem expulsao; Ki " + ClientState.own.ki()); }
            case 320 -> { for (int i = 0; i < 15; i++) mc.player.connection.sendCommand("dbu ki carregar"); }
            default -> { }
        }
        // Como o teclado: tecla baixa e um clique por repetição.
        if (t >= 165 && t < 290) { ClientHooks.CHARGE.setDown(true); KeyMapping.click(ClientHooks.CHARGE.getKey()); }
    }
}
