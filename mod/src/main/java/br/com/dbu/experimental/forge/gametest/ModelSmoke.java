package br.com.dbu.experimental.forge.gametest;

import br.com.dbu.experimental.core.RaceId;
import br.com.dbu.experimental.core.custom.OutfitStyle;
import br.com.dbu.experimental.core.custom.StarterLooks;
import br.com.dbu.experimental.forge.DbuExperimentalMod;
import br.com.dbu.experimental.forge.client.*;
import com.mojang.logging.LogUtils;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Screenshot;
import net.minecraft.client.gui.components.AbstractButton;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/** Fotografa corpo, roupa e os dois juntos, e grava as texturas separadas. Só roda com -Ddbu.modelos=true. */
@Mod.EventBusSubscriber(modid = DbuExperimentalMod.MODID, value = Dist.CLIENT)
public final class ModelSmoke {
    private static final boolean ON = Boolean.getBoolean("dbu.modelos");
    private static final int START = 50, RACES = RaceId.values().length * 3, CLOTHES = OutfitStyle.values().length - 1;
    private static int t;
    private ModelSmoke() {}

    private static void photo(Minecraft mc, String name) { Screenshot.grab(mc.gameDirectory, name + ".png", mc.getMainRenderTarget(), m -> { }); }
    private static boolean press(Minecraft mc, String text) {
        for (var w : mc.screen.children()) if (w instanceof AbstractButton b && b.active && b.getMessage().getString().equals(text)) { b.onPress(); return true; }
        LogUtils.getLogger().info("DBU_ROTEIRO ERRO botao {}", text);
        return false;
    }
    @SubscribeEvent public static void tick(TickEvent.ClientTickEvent e) {
        Minecraft mc = Minecraft.getInstance();
        if (!ON || e.phase != TickEvent.Phase.END || mc.player == null) return;
        t++;
        if (t == 40) mc.setScreen(new CustomizeScreen());
        int n = (t - START) / 4, step = Math.floorMod(t - START, 4);
        if (t < START) return;
        if (n < RACES) {
            RaceId race = RaceId.values()[n / 3];
            LookPart part = LookPart.values()[n % 3];
            if (step == 0) { ClientState.part = part; ClientState.preview(ClientState.custom.with(StarterLooks.models(race).get(0).appearance()), race); }
            if (step == 3) photo(mc, "corpo-" + (race.ordinal() + 1) + "-" + race.id() + "-" + n % 3);
        } else if (n < RACES + CLOTHES) {
            OutfitStyle o = OutfitStyle.values()[n - RACES];
            if (step == 0) { ClientState.part = LookPart.OUTFIT; ClientState.preview(ClientState.custom.with(LookExport.dressed(o)), RaceId.HUMANO); }
            if (step == 3) photo(mc, "roupa-" + o.code() + "-" + o.id());
        } else switch (t - START - (RACES + CLOTHES) * 4) {
            case 0 -> { ClientState.part = LookPart.ALL; mc.setScreen(new CustomizeScreen()); press(mc, "Tudo"); }
            case 4 -> { photo(mc, "tela-so-corpo"); press(mc, "Só corpo"); }
            case 8 -> { photo(mc, "tela-so-roupa"); press(mc, "Só roupa"); press(mc, "Tudo"); mc.screen.onClose(); }
            case 10 -> {
                try { LogUtils.getLogger().info("DBU_ROTEIRO {} texturas {}, volta a ser tudo: {}", ClientState.part == LookPart.ALL ? "certo" : "ERRO", LookExport.write(mc.gameDirectory.toPath().resolve("modelos")), ClientState.part); }
                catch (java.io.IOException x) { LogUtils.getLogger().info("DBU_ROTEIRO ERRO", x); }
            }
            case 12 -> LogUtils.getLogger().info("DBU_ROTEIRO {} braco normal com o visual da raca", ((net.minecraft.client.player.AbstractClientPlayer) mc.player).getModelName().equals("default") ? "certo" : "ERRO");
            case 14 -> { LogUtils.getLogger().info("DBU_ROTEIRO FINAL"); mc.stop(); }
            default -> { }
        }
    }
}