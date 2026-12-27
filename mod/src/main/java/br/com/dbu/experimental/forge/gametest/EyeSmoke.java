package br.com.dbu.experimental.forge.gametest;

import br.com.dbu.experimental.core.RaceId;
import br.com.dbu.experimental.core.custom.EyeStyle;
import br.com.dbu.experimental.core.custom.StarterLooks;
import br.com.dbu.experimental.forge.DbuExperimentalMod;
import br.com.dbu.experimental.forge.client.*;
import com.mojang.logging.LogUtils;
import net.minecraft.client.CameraType;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Screenshot;
import net.minecraft.client.gui.components.AbstractButton;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/** Fotografa cada estilo de olho em cada raça, troca e salva pelos botões e confere a volta do servidor. Só roda com -Ddbu.olhos=true. */
@Mod.EventBusSubscriber(modid = DbuExperimentalMod.MODID, value = Dist.CLIENT)
public final class EyeSmoke {
    private static final boolean ON = Boolean.getBoolean("dbu.olhos");
    private static final int START = 50, STYLES = EyeStyle.values().length, ALL = RaceId.values().length * STYLES;
    private static int t;
    private static EyeStyle before;
    private static long last;
    private EyeSmoke() {}

    private static void photo(Minecraft mc, String name) { Screenshot.grab(mc.gameDirectory, name + ".png", mc.getMainRenderTarget(), m -> { }); }
    private static void say(boolean ok, String what) { LogUtils.getLogger().info("DBU_ROTEIRO {} {}", ok ? "certo" : "ERRO", what); }
    private static void press(Minecraft mc, String text, boolean whole) {
        if (mc.screen != null) for (var w : mc.screen.children()) if (w instanceof AbstractButton b && b.active) {
            String s = b.getMessage().getString();
            if (whole ? s.equals(text) : s.startsWith(text)) { b.onPress(); return; }
        }
        say(false, "botao ausente " + text);
    }
    @SubscribeEvent public static void tick(TickEvent.ClientTickEvent e) {
        Minecraft mc = Minecraft.getInstance();
        if (!ON || e.phase != TickEvent.Phase.END || mc.player == null) return;
        // Depois de um engasgo o jogo roda vários ticks de uma vez: o roteiro só anda no tempo real, como um jogador.
        long clock = System.nanoTime();
        if (clock - last < 45_000_000L) return;
        last = clock;
        t++;
        if (t == 40) { mc.setScreen(new CustomizeScreen()); photo(mc, "tela-0"); }
        if (t == 44) press(mc, "Olhos", true);
        if (t < START) return;
        int n = (t - START) / 4, step = (t - START) % 4;
        if (n < ALL) {
            RaceId race = RaceId.values()[n / STYLES];
            EyeStyle eye = EyeStyle.values()[n % STYLES];
            if (step == 0) ClientState.preview(ClientState.custom.with(StarterLooks.models(race).get(0).appearance().withEyeStyle(eye)), race);
            if (step == 3) photo(mc, "olho-" + (race.ordinal() + 1) + race.id() + "-" + eye.code() + eye.id());
            return;
        }
        switch (t - START - ALL * 4) {
            case 0 -> { mc.setScreen(new CustomizeScreen()); before = ClientState.custom.appearance().eyeStyle(); }
            case 3 -> { photo(mc, "tela-1-antes"); press(mc, "Olhos: ", false); }
            case 7 -> { photo(mc, "tela-2-escolhido"); press(mc, "Salvar", true); }
            case 30 -> {
                EyeStyle now = ClientState.custom.appearance().eyeStyle();
                say(now == EyeStyle.values()[(before.ordinal() + 1) % STYLES], "servidor guardou os olhos: " + before + " para " + now);
                press(mc, "Virar", true);
            }
            case 33 -> { photo(mc, "tela-3-virar"); mc.screen.onClose(); say(mc.screen == null, "fechou sem pedir para salvar"); mc.options.setCameraType(CameraType.THIRD_PERSON_FRONT); }
            case 40 -> { photo(mc, "mundo-frente"); mc.options.setCameraType(CameraType.FIRST_PERSON); }
            case 42 -> { mc.setScreen(new CustomizeScreen()); press(mc, "Olhos", true); }
            case 47 -> { photo(mc, "tela-4-cor"); mc.setScreen(null); }
            case 50 -> { LogUtils.getLogger().info("DBU_ROTEIRO FINAL"); mc.stop(); }
            default -> { }
        }
    }
}