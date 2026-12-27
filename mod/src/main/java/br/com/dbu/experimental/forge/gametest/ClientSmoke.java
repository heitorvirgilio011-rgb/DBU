package br.com.dbu.experimental.forge.gametest;

import br.com.dbu.experimental.core.MissionStage;
import br.com.dbu.experimental.core.PlayerProfile;
import br.com.dbu.experimental.forge.ClientHooks;
import br.com.dbu.experimental.forge.DbuExperimentalMod;
import br.com.dbu.experimental.forge.ProfileStore;
import br.com.dbu.experimental.forge.client.ClientState;
import br.com.dbu.experimental.forge.client.SkillsScreen;
import com.mojang.logging.LogUtils;
import net.minecraft.client.CameraType;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Screenshot;
import net.minecraft.client.gui.components.AbstractButton;
import net.minecraft.world.entity.animal.IronGolem;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/** Joga um roteiro curto no cliente real, pela rede real, tira fotos e fecha. Só roda com -Ddbu.fotos=true. */
@Mod.EventBusSubscriber(modid = DbuExperimentalMod.MODID, value = Dist.CLIENT)
public final class ClientSmoke {
    private static final boolean ON = Boolean.getBoolean("dbu.fotos");
    private static int t;
    private ClientSmoke() {}

    private static void log(String when) {
        LogUtils.getLogger().info("DBU_ROTEIRO {} tp={} ki={} recarga={} usa={} sabe={} atributos={} golem={}", when, ClientState.own.tp(), ClientState.own.ki(),
            ClientState.fight.cooldown(), ClientState.fight.selected(), ClientState.fight.learned(), ClientState.fight.attributes(), golem());
    }
    private static String golem() {
        Minecraft mc = Minecraft.getInstance();
        return mc.level.getEntitiesOfClass(IronGolem.class, mc.player.getBoundingBox().inflate(40)).stream().map(g -> String.valueOf(g.getHealth())).toList().toString();
    }
    private static void photo(Minecraft mc, String name) { Screenshot.grab(mc.gameDirectory, name + ".png", mc.getMainRenderTarget(), m -> { }); }
    /** Aperta um botão da tela aberta pelo texto, como o jogador faria. */
    private static void press(Minecraft mc, String text) {
        for (var w : mc.screen.children()) if (w instanceof AbstractButton b && b.getMessage().getString().startsWith(text) && b.active) { b.onPress(); return; }
        LogUtils.getLogger().info("DBU_ROTEIRO botao ausente ou desligado: {}", text);
    }

    /** Só no mundo descartável: limpa um corredor, põe um alvo parado e deixa a primeira missão concluída com o TP dela. */
    private static void stage(Minecraft mc) {
        var server = mc.getSingleplayerServer();
        var id = mc.player.getUUID();
        if (server != null) server.execute(() -> {
            var p = server.getPlayerList().getPlayer(id);
            if (p == null) return;
            var s = p.createCommandSourceStack().withPermission(2).withSuppressedOutput();
            if (ProfileStore.read(p).profile().stage() != MissionStage.COMPLETED)
                ProfileStore.write(p, PlayerProfile.restore("saiyajin", 180, 100, 0, -1, -1, -1, "COMPLETED", true, false, true, true, 0, 0, 0, "minecraft:overworld"));
            for (String c : new String[]{"kill @e[type=!player]", "time set noon", "weather clear", "tp @s 0.5 150 0.5 0 0", "fill -5 149 -6 5 149 26 grass_block",
                "fill -5 150 -6 5 156 26 air", "fill -5 150 26 5 156 26 stone", "summon iron_golem 0.5 150 12.5 {NoAI:1b,Rotation:[180f,0f]}"})
                server.getCommands().performPrefixedCommand(s, c);
        });
    }

    @SubscribeEvent public static void tick(TickEvent.ClientTickEvent e) {
        Minecraft mc = Minecraft.getInstance();
        if (!ON || e.phase != TickEvent.Phase.END || mc.player == null) return;
        if (t == 117 && ClientState.fight.cooldown() > 0) return; // a recarga da visita anterior continua valendo
        switch (++t) {
            case 40 -> { log("entrada"); stage(mc); }
            case 90 -> mc.setScreen(new SkillsScreen());
            case 95 -> { photo(mc, "0-tecnicas-antes"); press(mc, "Aprender: 180 TP"); }
            case 110 -> { log("aprendeu"); photo(mc, "1-tecnicas-depois"); mc.setScreen(null); }
            case 118 -> ClientHooks.BLAST.setDown(true);
            case 150 -> { log("carregando"); photo(mc, "2-carga"); mc.options.setCameraType(CameraType.THIRD_PERSON_BACK); }
            case 165 -> { photo(mc, "2b-carga-de-fora"); mc.options.setCameraType(CameraType.FIRST_PERSON); }
            case 175 -> ClientHooks.BLAST.setDown(false);
            case 181 -> photo(mc, "3-feixe");
            case 184 -> { mc.options.setCameraType(CameraType.THIRD_PERSON_BACK); mc.player.setYRot(12); }
            case 194 -> photo(mc, "4-feixe-de-fora");
            case 215 -> { mc.options.setCameraType(CameraType.FIRST_PERSON); log("disparou"); }
            case 220 -> photo(mc, "5-recarga");
            case 235 -> { log("fim"); mc.stop(); }
            default -> { }
        }
    }
}
