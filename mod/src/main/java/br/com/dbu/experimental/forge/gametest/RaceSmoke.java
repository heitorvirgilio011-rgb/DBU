package br.com.dbu.experimental.forge.gametest;

import br.com.dbu.experimental.core.PlayerProfile;
import br.com.dbu.experimental.core.RaceId;
import br.com.dbu.experimental.core.custom.StarterLooks;
import br.com.dbu.experimental.forge.DbuExperimentalMod;
import br.com.dbu.experimental.forge.DbuMenuScreen;
import br.com.dbu.experimental.forge.ProfileStore;
import br.com.dbu.experimental.forge.client.ClientConfig;
import br.com.dbu.experimental.forge.client.ClientState;
import br.com.dbu.experimental.forge.client.CharacterScreen;
import br.com.dbu.experimental.forge.client.CustomizeScreen;
import br.com.dbu.experimental.forge.client.MissionScreen;
import br.com.dbu.experimental.forge.client.SkillsScreen;
import br.com.dbu.experimental.forge.client.TrainingScreen;
import br.com.dbu.experimental.forge.net.DbuNet;
import com.mojang.logging.LogUtils;
import net.minecraft.client.CameraType;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Screenshot;
import net.minecraft.client.gui.components.AbstractButton;
import net.minecraft.client.gui.screens.ConfirmScreen;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/** Passa pelas seis raças no cliente real, salva pela rede, troca de raça, tira fotos e fecha. Só roda com -Ddbu.racas=true. */
@Mod.EventBusSubscriber(modid = DbuExperimentalMod.MODID, value = Dist.CLIENT)
public final class RaceSmoke {
    private static final boolean ON = Boolean.getBoolean("dbu.racas");
    private static final int START = 60, EACH = 50, END = START + EACH * RaceId.values().length;
    private static int t;
    private RaceSmoke() {}

    private static void log(String what) { LogUtils.getLogger().info("DBU_RACAS {}", what); }
    private static void photo(Minecraft mc, String name) { Screenshot.grab(mc.gameDirectory, name + ".png", mc.getMainRenderTarget(), m -> { }); }
    private static void press(Minecraft mc, String text) {
        if (mc.screen != null) for (var w : mc.screen.children()) if (w instanceof AbstractButton b && b.active && b.getMessage().getString().startsWith(text)) { b.onPress(); return; }
        log("ERRO botao ausente ou desligado: " + text);
    }
    private static void server(Minecraft mc, RaceId race, long tp) {
        var server = mc.getSingleplayerServer();
        var id = mc.player.getUUID();
        if (server != null) server.execute(() -> {
            var p = server.getPlayerList().getPlayer(id);
            if (p == null) return;
            // Mundo de laboratório: visitas anteriores não podem segurar a troca de raça.
            p.getPersistentData().getCompound(net.minecraft.world.entity.player.Player.PERSISTED_NBT_TAG).remove("dbu2_race_v1");
            ProfileStore.write(p, PlayerProfile.restore(race.id(), tp, 100, 0, -1, -1, -1, "COMPLETED", true, false, true, true, 0, 0, 0, "minecraft:overworld"));
            DbuNet.sendAll(p);
            var s = p.createCommandSourceStack().withPermission(2).withSuppressedOutput();
            for (String c : new String[]{"time set noon", "weather clear", "tp @s 0.5 150 0.5 0 0", "fill -5 149 -6 5 149 26 grass_block"}) server.getCommands().performPrefixedCommand(s, c);
        });
    }

    @SubscribeEvent public static void tick(TickEvent.ClientTickEvent e) {
        Minecraft mc = Minecraft.getInstance();
        if (!ON || e.phase != TickEvent.Phase.END || mc.player == null) return;
        t++;
        // Como o mod sai de fábrica: com o visual da raça ligado, mesmo com a opção antiga gravada como false.
        if (t == 20) { log("pele por codigo ao abrir=" + ClientConfig.GENERATED_SKIN.get()); mc.setScreen(new CustomizeScreen()); }
        if (t == 30) { photo(mc, "0-padrao-de-fabrica"); mc.screen.onClose(); }
        // Tela de quem ainda não tem personagem; a criação de verdade é coberta pelos GameTests.
        if (t == 32) { var real = ClientState.own; ClientState.own = DbuNet.OwnState.NONE; mc.setScreen(new DbuMenuScreen()); press(mc, "Arcosiano"); press(mc, "Virar"); ClientState.own = real; }
        if (t == 38) { photo(mc, "0-criar-personagem"); mc.setScreen(null); }
        if (t >= START && t < END) race(mc, RaceId.values()[(t - START) / EACH], (t - START) % EACH);
        switch (t - END) {
            // Troca real de raça, pelos botões, com o traço da raça anterior salvo.
            case 0 -> server(mc, RaceId.BIOANDROIDE, 5000);
            case 10 -> mc.setScreen(new DbuMenuScreen());
            case 14 -> photo(mc, "7-raca-atual");
            case 15 -> press(mc, "Namekuseijin");
            case 20 -> { photo(mc, "7-escolha-namekuseijin"); press(mc, "Trocar"); }
            case 88 -> { if (mc.screen instanceof ConfirmScreen) press(mc, mc.screen.children().get(0) instanceof AbstractButton b ? b.getMessage().getString() : "?"); else log("ERRO sem confirmacao"); }
            case 105 -> { log("troca raca=" + ClientState.own.race() + " tp=" + ClientState.own.tp() + " traco salvo=" + ClientState.custom.appearance().trait().id()); mc.options.setCameraType(CameraType.THIRD_PERSON_BACK); }
            case 110 -> { photo(mc, "8-no-mundo-costas"); mc.options.setCameraType(CameraType.THIRD_PERSON_FRONT); }
            case 115 -> { photo(mc, "8-no-mundo-frente"); mc.options.setCameraType(CameraType.FIRST_PERSON); mc.setScreen(new CustomizeScreen()); press(mc, "Aura"); }
            case 119 -> { photo(mc, "9-aba-aura"); press(mc, "Menu"); }
            case 123 -> { photo(mc, "9-aba-menu"); mc.setScreen(new CharacterScreen()); }
            case 127 -> { photo(mc, "9-personagem"); press(mc, "x5"); press(mc, "+5"); }
            case 135 -> { photo(mc, "9-personagem-lote"); log("lote tp=" + ClientState.own.tp() + " atributos=" + ClientState.fight.attributes()); mc.setScreen(new TrainingScreen()); press(mc, "Começar ("); }
            case 155 -> { photo(mc, "9-treino-mental"); press(mc, "Respirar"); }
            case 175 -> { photo(mc, "9-treino-passo"); log("mental passo=" + ClientState.own.training().step()); press(mc, "Cancelar"); }
            case 195 -> { mc.setScreen(new TrainingScreen()); press(mc, "Começar"); }
            case 205 -> { var server = mc.getSingleplayerServer(); var id = mc.player.getUUID(); server.execute(() -> {
                var p = server.getPlayerList().getPlayer(id); var s = ProfileStore.read(p).profile(); s.earnCombatTp(20); ProfileStore.write(p, s); }); }
            case 215 -> { photo(mc, "9-hud-ganho"); mc.setScreen(new SkillsScreen()); }
            case 219 -> { photo(mc, "9-tecnicas"); mc.setScreen(new MissionScreen()); }
            case 223 -> { photo(mc, "9-missoes"); mc.setScreen(new CustomizeScreen()); press(mc, "Visual"); }
            case 230 -> { photo(mc, "9-minha-skin"); log("pele devolvida=" + !((net.minecraft.client.player.AbstractClientPlayer) mc.player).getSkinTextureLocation().getNamespace().equals(DbuExperimentalMod.MODID) + " braco devolvido=" + ((net.minecraft.client.player.AbstractClientPlayer) mc.player).getModelName().equals(net.minecraft.client.resources.DefaultPlayerSkin.getSkinModelName(mc.player.getUUID())) + " (" + ((net.minecraft.client.player.AbstractClientPlayer) mc.player).getModelName() + ")"); mc.setScreen(null); }
            case 235 -> { log("fim"); mc.stop(); }
            default -> { }
        }
    }

    private static void race(Minecraft mc, RaceId race, int step) {
        String name = (race.ordinal() + 1) + "-" + race.id();
        switch (step) {
            case 0 -> { mc.setScreen(null); server(mc, race, 0); }
            case 10 -> mc.setScreen(new CustomizeScreen());
            case 12, 20, 28 -> { press(mc, "Modelo"); if (step > 12) press(mc, "Virar"); }
            case 16, 24, 32 -> { photo(mc, name + "-" + (step - 8) / 8 + "-frente"); press(mc, "Virar"); }
            case 19, 27, 35 -> { photo(mc, name + "-" + (step - 11) / 8 + "-costas"); if (step == 35) press(mc, "Salvar"); }
            case 45 -> {
                boolean known = StarterLooks.models(race).stream().anyMatch(m -> m.appearance().equals(ClientState.custom.appearance()));
                log(race.id() + " estado=" + ClientState.own.race() + " traco=" + ClientState.custom.appearance().trait().id() + " modeloSalvo=" + known);
                mc.screen.onClose();
            }
            default -> { }
        }
    }
}
