package br.com.dbu.experimental.forge.gametest;

import br.com.dbu.experimental.core.PlayerProfile;
import br.com.dbu.experimental.forge.DbuExperimentalMod;
import br.com.dbu.experimental.forge.ProfileStore;
import br.com.dbu.experimental.forge.client.ClientState;
import br.com.dbu.experimental.forge.client.Ui;
import br.com.dbu.experimental.forge.net.DbuNet;
import br.com.dbu.experimental.forge.story.Saga;
import com.mojang.logging.LogUtils;
import net.minecraft.client.CameraType;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Screenshot;
import net.minecraft.client.gui.components.AbstractButton;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.util.function.Consumer;

/** Joga a saga no cliente real, pelos botões da tela, até um final. Só roda com -Ddbu.historia=true. */
@Mod.EventBusSubscriber(modid = DbuExperimentalMod.MODID, value = Dist.CLIENT)
public final class SagaSmoke {
    private static final boolean ON = Boolean.getBoolean("dbu.historia");
    /** Com -Ddbu.luta=true os chefes são vencidos a socos, sem defender nem esquivar, e o registro diz tempo e dano sofrido. */
    private static final boolean FIGHT = Boolean.getBoolean("dbu.luta");
    private static float lost, life;
    private static int t, wait, steps;
    private static String last = "";
    private static final java.util.Set<String> SEEN = new java.util.HashSet<>();
    private SagaSmoke() {}

    private static void log(String what) { LogUtils.getLogger().info("DBU_ROTEIRO {} no={} objetivo={} {}/{} tp={} ki={}", what, ClientState.story.node(), ClientState.story.goalKind(), ClientState.story.done(), ClientState.story.total(), ClientState.own.tp(), ClientState.own.ki()); }
    private static void photo(Minecraft mc, String name) { Screenshot.grab(mc.gameDirectory, name + ".png", mc.getMainRenderTarget(), m -> { }); }
    private static void server(Minecraft mc, Consumer<ServerPlayer> work) {
        var server = mc.getSingleplayerServer();
        var id = mc.player.getUUID();
        server.execute(() -> work.accept(server.getPlayerList().getPlayer(id)));
    }
    private static void press(Minecraft mc, String text) {
        for (var w : mc.screen.children()) if (w instanceof AbstractButton b && b.active && b.getMessage().getString().startsWith(text)) { b.onPress(); return; }
        log("ERRO botao ausente ou desligado: " + text);
    }

    private static void punch(Minecraft mc) {
        net.minecraft.world.entity.Mob foe = null;
        for (var e : mc.level.entitiesForRendering()) if (e instanceof net.minecraft.world.entity.Mob m && m.isAlive() && m.hasCustomName() && (foe == null || m.distanceTo(mc.player) < foe.distanceTo(mc.player))) foe = m;
        float now = mc.player.getHealth();
        if (wait == 2) { lost = 0; life = now; }
        if (now < life) lost += life - now;
        life = now;
        if (foe == null) { mc.options.keyUp.setDown(false); return; }
        if (wait % 20 == 0) log("luta " + foe.getName().getString() + " t=" + wait / 20 + "s vida=" + foe.getHealth() + " danoSofrido=" + lost);
        var to = foe.getEyePosition().subtract(0, foe.getBbHeight() * 0.3, 0).subtract(mc.player.getEyePosition());
        mc.player.setYRot((float) Math.toDegrees(Math.atan2(-to.x, to.z)));
        mc.player.setXRot((float) -Math.toDegrees(Math.atan2(to.y, Math.hypot(to.x, to.z))));
        mc.options.keyUp.setDown(foe.distanceTo(mc.player) > 2.2);
        int beat = wait % 50;
        if (foe.distanceTo(mc.player) < 3.4 && (beat == 0 || beat == 8 || beat == 16 || beat == 26)) net.minecraft.client.KeyMapping.click(mc.options.keyAttack.getKey());
    }

    @SubscribeEvent public static void tick(TickEvent.ClientTickEvent e) {
        Minecraft mc = Minecraft.getInstance();
        if (!ON || e.phase != TickEvent.Phase.END || mc.player == null) return;
        if (++t == 40) server(mc, p -> {
            p.getPersistentData().getCompound(net.minecraft.world.entity.player.Player.PERSISTED_NBT_TAG).remove("dbu2_story_v1");
            Saga.onLogout(new net.minecraftforge.event.entity.player.PlayerEvent.PlayerLoggedOutEvent(p)); // esquece a saga carregada na entrada
            ProfileStore.write(p, PlayerProfile.restore("saiyajin", 0, 100, 0, -1, -1, -1, "COMPLETED", true, false, true, true, 0, 0, 0, "minecraft:overworld"));
            var s = p.createCommandSourceStack().withPermission(2).withSuppressedOutput();
            for (String c : new String[]{"effect clear @s", "attribute @s generic.max_health base set 20", "kill @e[type=!player]", FIGHT ? "difficulty normal" : "difficulty easy", "gamemode survival @s", "time set noon", "weather clear", "gamerule doMobSpawning false", "gamerule naturalRegeneration true",
                "fill -30 149 -30 30 149 0 grass_block", "fill -30 149 1 30 149 30 grass_block", "tp @s 0.5 150 0.5 0 0", FIGHT ? "attribute @s generic.max_health base set 1000" : "effect give @s resistance 600 4 true"}) p.server.getCommands().performPrefixedCommand(s, c);
            if (FIGHT) p.setHealth(1000);
        });
        if (t == 44) server(mc, p -> {
            var s = p.createCommandSourceStack().withPermission(2).withSuppressedOutput();
            for (String c : new String[]{"dbu mestre", "summon zombie ~3 ~ ~1.8 {NoAI:1b,Rotation:[100f,0f],CustomName:'{\"text\":\"Batedor do Vale\"}',CustomNameVisible:1b,ForgeData:{dbu_exp_quest_owner:\"foto\"}}"}) p.server.getCommands().performPrefixedCommand(s, c);
        });
        if (t == 50) { mc.gui.getChat().clearMessages(false); mc.player.setYRot(-75); mc.player.setXRot(8); }
        if (t == 57) photo(mc, "40-mestre-e-batedor");
        if (t == 58) server(mc, p -> { p.server.getCommands().performPrefixedCommand(p.createCommandSourceStack().withPermission(2).withSuppressedOutput(), "kill @e[type=!player]"); });
        if (t == 59) { mc.player.setYRot(0); mc.player.setXRot(0); }
        if (t < 60) return;
        if (t < 60 + 1 && !ClientState.story.node().equals("poco_baixo")) log("ERRO nao recomecou");
        if (!ClientState.story.open()) { if (t == 100) { log("ERRO saga nao abriu"); mc.stop(); } return; }
        DbuNet.Story s = ClientState.story;
        String at = s.node() + "/" + s.goalsDone() + "/" + s.done() + "/" + s.fighting();
        if (!at.equals(last)) { last = at; wait = 0; log("passo"); }
        if (++wait > (FIGHT ? 1600 : 120) || t > (FIGHT ? 6000 : 1600)) { log("ERRO parado"); photo(mc, "99-parado"); mc.stop(); return; }
        String name = String.format("%02d-%s", steps, s.node());
        if (s.kind().equals("ENDING")) {
            if (wait == 5) mc.setScreen(Ui.missions());
            if (wait == 9) { photo(mc, "90-final"); log("FINAL"); server(mc, p -> { p.server.getCommands().performPrefixedCommand(p.createCommandSourceStack().withPermission(2).withSuppressedOutput(), "attribute @s generic.max_health base set 20"); p.setHealth(20); }); } if (wait == 14) { mc.stop(); }
            return;
        }
        // A tela de cada capítulo e decisão é fotografada uma vez, ao chegar.
        if (wait == 3 && SEEN.add(s.node())) { steps++; mc.setScreen(Ui.missions()); wait = -3; return; }
        if (wait == 0) { photo(mc, name); }
        if (wait < 2) return;
        if (s.kind().equals("DECISION")) {
            if (wait == 2 && mc.screen == null) mc.setScreen(Ui.missions());
            if (wait == 5) press(mc, Boolean.getBoolean("dbu.ramo") ? switch (s.node()) { case "comporta_pequena" -> "Quebrar"; case "chave_de_bento" -> "Pegar a chave"; default -> "Fazer a mar"; } : switch (s.node()) { case "comporta_pequena" -> "Deixar fechada"; case "chave_de_bento" -> "Pedir que ele"; default -> "Trocar o muro"; });
            return;
        }
        switch (s.goalKind()) {
            case "MARCAS" -> {
                if (mc.screen != null) mc.setScreen(null);
                if (!s.marked()) return;
                // O primeiro ponto de cada objetivo é fotografado com o cenário; nos outros o jogador vai direto.
                boolean show = s.done() == 0;
                if (wait == 12 && show) { double dx = s.x() - mc.player.getX(), dz = s.z() - mc.player.getZ(); mc.player.setYRot((float) Math.toDegrees(Math.atan2(-dx, dz)) + 20); }
                if (wait == 22 && show) photo(mc, "5" + steps + "-cenario-" + s.node() + "-" + s.goalsDone());
                if (wait == (show ? 25 : 8)) server(mc, p -> { p.teleportTo(s.x(), 150, s.z()); p.server.execute(() -> { }); });
            }
            case "CONVERSA" -> {
                if (!s.marked()) return;
                if (wait == 4) server(mc, p -> p.teleportTo(s.x(), 150, s.z() + (s.z() > 0 ? -2.5 : 2.5)));
                if (wait == 6) { if (mc.screen != null) mc.setScreen(null); mc.player.setYRot(s.z() > 0 ? 0 : 180); mc.player.setXRot(5); }
                if (wait == 16) photo(mc, "3" + steps + "-conversa-" + s.node());
                if (wait == 18) mc.setScreen(Ui.missions());
                if (wait == 21) press(mc, "Conversar");
            }
            default -> {
                if (!s.fighting()) {
                    // Volta ao centro da plataforma antes de chamar o chefe.
                    if (wait == 4) server(mc, p -> p.teleportTo(0.5, 150, 0.5));
                    if (wait == 12) mc.setScreen(Ui.missions());
                    if (wait == 15) press(mc, "Enfrentar");
                } else {
                    if (mc.screen != null) mc.setScreen(null);
                    if (wait == 8) mc.gui.getChat().clearMessages(false);
                    if (wait == 10) photo(mc, "7" + steps + "-de-frente-" + s.node() + "-" + s.goalKind());
                    if (wait == 11) mc.options.setCameraType(CameraType.THIRD_PERSON_BACK);
                    if (wait == 16) { photo(mc, "6" + steps + "-chefe-" + s.node() + "-" + s.goalKind()); mc.options.setCameraType(CameraType.FIRST_PERSON); }
                    if (FIGHT && s.goalKind().equals("CHEFE")) { punch(mc); if (wait == 76 || wait == 86) photo(mc, "8" + steps + "-aviso-" + s.node() + "-" + wait); return; }
                    if (s.goalKind().equals("RESISTIR")) { if (wait == 20) server(mc, p -> { PlayerProfile f = ProfileStore.read(p).profile(); f.consumeKi(Math.max(0, f.ki() - 6)); ProfileStore.write(p, f); }); }
                    else if (wait == 18) server(mc, p -> { for (var m : Saga.bosses(p)) { log("chefe " + m.getName().getString() + " vida=" + m.getHealth() + " distancia=" + String.format("%.1f", m.distanceTo(p)) + " vidaJogador=" + p.getHealth()); m.invulnerableTime = 0; m.hurt(p.damageSources().playerAttack(p), 1000); } });
                }
            }
        }
    }
}