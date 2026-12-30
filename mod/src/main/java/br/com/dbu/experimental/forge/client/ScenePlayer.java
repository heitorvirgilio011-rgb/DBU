package br.com.dbu.experimental.forge.client;

import br.com.dbu.experimental.core.custom.StoryPace;
import br.com.dbu.experimental.forge.DbuExperimentalMod;
import br.com.dbu.experimental.forge.net.DbuNet;
import net.minecraft.client.CameraType;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RegisterGuiOverlaysEvent;
import net.minecraftforge.client.event.RenderHandEvent;
import net.minecraftforge.client.event.RenderGuiOverlayEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import br.com.dbu.experimental.core.RaceId;
import br.com.dbu.experimental.core.form.FormCatalog;
import br.com.dbu.experimental.core.form.FormDefinition;

import java.util.List;
import java.util.Map;

/** Cenas com o próprio personagem: câmera em volta dele, faixas pretas e legendas. */
public final class ScenePlayer {
    /** Câmera em um instante. angle em graus a partir da frente do jogador; alturas em blocos acima dos pés. */
    private record Shot(int tick, float angle, float distance, float height, float lookHeight) {}
    private record Script(int length, List<Shot> shots, int[] captions) {}
    /** Dois pontos no mesmo instante são um corte seco. */
    private static final Map<String, Script> SCRIPTS = Map.of(
        "despertar_raiz_de_basalto", new Script(120, List.of(
            new Shot(0, 25, 1.6f, 0.25f, 0.2f), new Shot(35, 5, 1.9f, 0.3f, 0.5f),
            new Shot(35, -60, 2.2f, 1.7f, 1.5f), new Shot(75, -20, 1.6f, 1.6f, 1.6f),
            new Shot(75, 0, 5.5f, 0.5f, 1.1f), new Shot(120, 40, 4.2f, 0.9f, 1.1f)), new int[]{4, 38, 78}),
        "despertar_veu_de_moncao", new Script(120, List.of(
            new Shot(0, 170, 2.0f, 2.6f, 1.5f), new Shot(40, 100, 2.0f, 1.8f, 1.5f),
            new Shot(40, 15, 1.4f, 1.6f, 1.6f), new Shot(70, -10, 1.7f, 1.6f, 1.6f),
            new Shot(70, -30, 3.0f, 0.4f, 1.2f), new Shot(120, -200, 5.0f, 2.8f, 1.2f)), new int[]{4, 43, 73}));

    /** Serve às formas de raça: mãos, rosto e o corpo inteiro na hora em que o poder solta. */
    private static final Script LINE = new Script(120, List.of(
        new Shot(0, -35, 1.7f, 0.7f, 0.8f), new Shot(38, 0, 1.6f, 1.1f, 1.2f),
        new Shot(38, 35, 1.5f, 1.7f, 1.6f), new Shot(76, 10, 1.3f, 1.6f, 1.6f),
        new Shot(76, -10, 4.0f, 0.5f, 1.2f), new Shot(120, 30, 5.2f, 1.4f, 1.1f)), new int[]{4, 41, 79});
    /** Forma de raça da cena atual, ou null. */
    private static FormDefinition form(String scene) {
        return FormCatalog.find(scene.replaceFirst("^despertar_", "")).filter(f -> f.race() != null).orElse(null);
    }
    private static String opening(RaceId race) {
        return switch (race) {
            case SAIYAJIN -> "O sangue ferve antes do pensamento.";
            case HIBRIDO -> "Dois sangues respondem ao mesmo chamado.";
            case HUMANO -> "Você respira fundo. O mundo espera.";
            case NAMEKUSEIJIN -> "A terra chama pelo seu nome.";
            case CLA_FREEZA -> "O silêncio pesa. As placas se movem.";
            case MAJIN -> "Alguma coisa ri aí dentro.";
            case BIOANDROIDE -> "O corpo decide sozinho que já é hora.";
        };
    }

    private static String id;
    private static Script script;
    private static int tick;
    private static float yaw;
    private static Entity camera;
    /** Vista que o jogador usava antes da cena. */
    private static CameraType view;
    private static boolean jumpHeld;
    private ScenePlayer() {}

    public static boolean playing() { return script != null; }
    /** Instante da cena, para o roteiro de teste conferir que ela anda. */
    public static int frame() { return tick; }

    public static void start(String scene) {
        Minecraft mc = Minecraft.getInstance();
        Script s = form(scene) != null ? LINE : SCRIPTS.get(scene);
        if (s == null || mc.player == null || ClientState.custom.story().pace() == StoryPace.SKIP) { DbuNet.sendAct(DbuNet.Act.SCENE_END); return; }
        stop(false);
        id = scene; script = s; yaw = mc.player.getYRot();
        // Ritmo resumido começa direto no último plano.
        tick = ClientState.custom.story().pace() == StoryPace.SHORT ? s.captions[2] : 0;
        camera = new ArmorStand(mc.level, mc.player.getX(), mc.player.getY(), mc.player.getZ());
        place(mc.player, true);
        mc.setScreen(null);
        mc.setCameraEntity(camera);
        jumpHeld = true;
        // Em terceira pessoa o jogo afastaria a câmera da cena mais alguns blocos.
        view = mc.options.getCameraType();
        mc.options.setCameraType(CameraType.FIRST_PERSON);
    }

    /** Sempre devolve a câmera, seja qual for o motivo do fim. */
    static void stop(boolean tellServer) {
        if (script == null) return;
        script = null; camera = null;
        Minecraft mc = Minecraft.getInstance();
        if (mc.player != null) mc.setCameraEntity(mc.player);
        mc.options.setCameraType(view);
        if (tellServer) DbuNet.sendAct(DbuNet.Act.SCENE_END);
    }

    private static void place(LocalPlayer p, boolean cut) {
        Shot a = script.shots.get(0), b = a;
        for (int i = 0; i + 1 < script.shots.size(); i++) {
            if (script.shots.get(i).tick <= tick && tick < script.shots.get(i + 1).tick) { a = script.shots.get(i); b = script.shots.get(i + 1); }
        }
        float t = b.tick == a.tick ? 0 : (tick - a.tick) / (float) (b.tick - a.tick);
        t = t * t * (3 - 2 * t);
        double angle = Math.toRadians(yaw + 90 + Mth.lerp(t, a.angle, b.angle));
        double distance = Mth.lerp(t, a.distance, b.distance);
        Vec3 look = p.position().add(0, Mth.lerp(t, a.lookHeight, b.lookHeight), 0);
        Vec3 at = p.position().add(Math.cos(angle) * distance, Mth.lerp(t, a.height, b.height), Math.sin(angle) * distance);
        HitResult wall = p.level().clip(new ClipContext(look, at, ClipContext.Block.VISUAL, ClipContext.Fluid.NONE, p));
        if (wall.getType() != HitResult.Type.MISS) at = look.lerp(wall.getLocation(), 0.85);
        if (!cut) { camera.xo = camera.getX(); camera.yo = camera.getY(); camera.zo = camera.getZ(); camera.yRotO = camera.getYRot(); camera.xRotO = camera.getXRot(); }
        Vec3 d = look.subtract(at);
        float newYaw = (float) Math.toDegrees(Math.atan2(-d.x, d.z)), pitch = (float) -Math.toDegrees(Math.atan2(d.y, d.horizontalDistance()));
        camera.setPos(at.x, at.y - camera.getEyeHeight(), at.z);
        camera.setYRot(cut ? newYaw : camera.yRotO + Mth.wrapDegrees(newYaw - camera.yRotO));
        camera.setXRot(pitch);
        camera.setYHeadRot(camera.getYRot());
        if (cut) { camera.xo = camera.getX(); camera.yo = camera.getY(); camera.zo = camera.getZ(); camera.yRotO = camera.getYRot(); camera.xRotO = pitch; }
        ((ArmorStand) camera).yHeadRotO = camera.yRotO;
    }

    @Mod.EventBusSubscriber(modid = DbuExperimentalMod.MODID, value = Dist.CLIENT)
    /** O nome curto precisa ser único no pacote: o Forge troca ouvintes de classes, métodos e eventos de mesmo nome. */
    public static final class SceneEvents {
        @SubscribeEvent public static void tick(TickEvent.ClientTickEvent e) {
            Minecraft mc = Minecraft.getInstance();
            if (e.phase != TickEvent.Phase.END || script == null || mc.isPaused()) return;
            if (mc.player == null || !mc.player.isAlive() || mc.level != camera.level()) { stop(true); return; }
            // Só um aperto novo pula: quem já vinha segurando o pulo não perde a cena.
            boolean down = mc.options.keyJump.isDown(), skip = mc.screen == null && down && !jumpHeld && tick > 5;
            jumpHeld = down;
            if (skip || ++tick >= script.length) { stop(true); return; }
            boolean cut = script.shots.stream().filter(s -> s.tick == tick).count() > 1;
            mc.options.setCameraType(CameraType.FIRST_PERSON);
            place(mc.player, cut);
        }
        /** O braço e o item em primeira pessoa não entram na cena. */
        @SubscribeEvent public static void hand(RenderHandEvent e) { if (script != null) e.setCanceled(true); }
        /** Só a cena na tela: nem mira, nem barras. */
        @SubscribeEvent public static void hide(RenderGuiOverlayEvent.Pre e) {
            if (script != null && !e.getOverlay().id().getPath().equals("scene") && !e.getOverlay().id().getPath().equals("chat_panel")) e.setCanceled(true);
        }
    }

    @Mod.EventBusSubscriber(modid = DbuExperimentalMod.MODID, value = Dist.CLIENT, bus = Mod.EventBusSubscriber.Bus.MOD)
    public static final class ModEvents {
        @SubscribeEvent public static void overlay(RegisterGuiOverlaysEvent e) {
            e.registerAboveAll("scene", (gui, g, partial, w, h) -> {
                if (script == null) return;
                var font = Minecraft.getInstance().font;
                int bar = h / 8;
                g.fill(0, 0, w, bar, 0xFF000000);
                g.fill(0, h - bar, w, h, 0xFF000000);
                int n = 0;
                for (int i = 0; i < 3; i++) if (tick >= script.captions[i]) n = i + 1;
                if (n > 0) {
                    FormDefinition form = form(id);
                    Component text = form == null ? Component.translatable("scene.dbuexperimental." + id + "." + n)
                        : Component.literal(n == 1 ? opening(form.race()) : n == 2 ? form.concept() : form.displayName());
                    if (n < 3) g.drawCenteredString(font, text, w / 2, h - bar / 2 - 4, 0xFFFFFF);
                    else {
                        g.pose().pushPose();
                        g.pose().translate(w / 2f, h - bar - 28, 0);
                        g.pose().scale(2, 2, 1);
                        g.drawCenteredString(font, text, 0, 0, 0xFFFFFF);
                        g.pose().popPose();
                    }
                }
                Component skip = Component.translatable("scene.dbuexperimental.skip", Minecraft.getInstance().options.keyJump.getTranslatedKeyMessage());
                g.drawString(font, skip, w - font.width(skip) - 6, bar / 2 - 4, 0xFF9A9A9A, false);
            });
        }
    }
}
