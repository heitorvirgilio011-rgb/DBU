package br.com.dbu.experimental.forge.gametest;

import br.com.dbu.experimental.core.PlayerProfile;
import br.com.dbu.experimental.core.RaceId;
import br.com.dbu.experimental.core.combat.BodyPose;
import br.com.dbu.experimental.core.custom.HairStyle;
import br.com.dbu.experimental.core.custom.OutfitStyle;
import br.com.dbu.experimental.core.custom.RaceTrait;
import br.com.dbu.experimental.core.custom.Rgb;
import br.com.dbu.experimental.core.custom.StarterLooks;
import br.com.dbu.experimental.core.form.FormCatalog;
import br.com.dbu.experimental.forge.CustomStore;
import br.com.dbu.experimental.forge.DbuExperimentalMod;
import br.com.dbu.experimental.forge.ProfileStore;
import br.com.dbu.experimental.forge.client.BodyMotion;
import br.com.dbu.experimental.forge.client.ClientState;
import br.com.dbu.experimental.forge.net.DbuNet;
import com.mojang.logging.LogUtils;
import net.minecraft.client.CameraType;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Screenshot;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/** Fotografa de perto os três modelos de cada raça, as caudas em movimento e a aura. Só roda com -Ddbu.persona=true. */
@Mod.EventBusSubscriber(modid = DbuExperimentalMod.MODID, value = Dist.CLIENT)
public final class PersonaSmoke {
    private static final boolean ON = Boolean.getBoolean("dbu.persona");
    private static final int BODIES = 18 * 2 * 8, FILM = 3 * 6 * 24, AURA = 5 * 22;
    /** Pedaço do roteiro a fotografar; vazio faz tudo. */
    private static final String SCENE = System.getProperty("dbu.cena", "");
    private static int t;
    private static float turn;
    private static boolean pin;
    private static String shot;
    private PersonaSmoke() {}

    @SubscribeEvent public static void frame(TickEvent.RenderTickEvent e) {
        Minecraft mc = Minecraft.getInstance();
        if (!ON || mc.player == null) return;
        if (e.phase == TickEvent.Phase.START) { if (pin) { mc.player.yBodyRot = mc.player.yBodyRotO = turn; mc.player.yHeadRot = mc.player.yHeadRotO = turn; } return; }
        if (shot == null) return;
        Screenshot.grab(mc.gameDirectory, shot + ".png", mc.getMainRenderTarget(), m -> { });
        shot = null;
    }
    private static void dress(Minecraft mc, RaceId race, int model) {
        var server = mc.getSingleplayerServer();
        var id = mc.player.getUUID();
        server.execute(() -> {
            var p = server.getPlayerList().getPlayer(id);
            ProfileStore.write(p, PlayerProfile.restore(race.id(), 500, 100, 10, -1, -1, -1, "COMPLETED", true, false, true, true, 0, 0, 0, "minecraft:overworld"));
            CustomStore.write(p, StarterLooks.models(race).get(model));
            DbuNet.sendAll(p);
        });
    }
    private static void pose(Minecraft mc, BodyPose pose, boolean flying) { BodyMotion.onPose(new DbuNet.Pose(mc.player.getUUID(), pose, flying)); }

    @SubscribeEvent public static void tick(TickEvent.ClientTickEvent e) {
        Minecraft mc = Minecraft.getInstance();
        if (!ON || e.phase != TickEvent.Phase.END || mc.player == null || shot != null) return;
        t++;
        if (t == 40) {
            mc.options.hideGui = true; mc.options.fov().set(38); mc.options.setCameraType(CameraType.THIRD_PERSON_FRONT);
            var server = mc.getSingleplayerServer(); var id = mc.player.getUUID();
            server.execute(() -> { var s = server.getPlayerList().getPlayer(id).createCommandSourceStack().withPermission(2).withSuppressedOutput();
                for (String c : new String[]{"kill @e[type=!player]", "gamemode creative @s", "time set 2000", "weather clear", "clear @s", "fill -9 149 -60 9 149 60 smooth_stone", "fill -9 150 -60 9 156 60 air", "tp @s 0.5 150 0.5 0 4"}) server.getCommands().performPrefixedCommand(s, c); });
        }
        int k = t - 70;
        if (k < 0) return;
        if (SCENE.equals("penteados")) {
            // Tecla de quem usa o computador não anda com o boneco nem abre tela no meio da foto.
            net.minecraft.client.KeyMapping.releaseAll();
            if (mc.screen != null && !(mc.screen instanceof br.com.dbu.experimental.forge.DbuMenuScreen)) mc.setScreen(null);
            mc.player.setPos(0.5, 150, 0.5);
        }
        if (SCENE.equals("penteados")) {
            // Três lados de cada peça: oito cabelos, as formas do Saiyajin, a última do Humano e as caudas de cada raça.
            HairStyle[] hairs = HairStyle.values();
            int item = k / 27, s = k % 27, side = s / 9, hair = 6 + item, form = item - 8, tail = item - 12;
            RaceTrait[] tails = {RaceTrait.CAUDA_SOLTA, RaceTrait.CAUDA_NA_CINTURA, RaceTrait.CAUDA_CURTA, RaceTrait.CAUDA_PRESA};
            int half = item - 16;
            if (tail < tails.length) {
                mc.player.setYRot(0); mc.player.setXRot(4); pin = true; turn = new float[]{tail < 0 ? 20 : 60, 90, tail < 0 ? 180 : 140}[side];
                if (s == 0) {
                    if (k == 0) mc.options.fov().set(44);
                    if (form == 0) dress(mc, RaceId.SAIYAJIN, 1);
                    if (form == 3) dress(mc, RaceId.HUMANO, 0);
                    if (item < 8) { var look = StarterLooks.models(RaceId.SAIYAJIN).get(1); ClientState.preview(look.with(look.appearance().withHair(hairs[hair], look.appearance().hairColor())), RaceId.SAIYAJIN); }
                    else if (tail < 0) ClientState.preview(null, null);
                    else {
                        RaceTrait t = tails[tail]; RaceId race = java.util.Arrays.stream(RaceId.values()).filter(t::fits).findFirst().orElseThrow();
                        var look = StarterLooks.models(race).get(0);
                        ClientState.onForm(new DbuNet.FormLook(mc.player.getUUID(), ""));
                        ClientState.preview(look.with(look.appearance().withTrait(t, t.color())), race);
                    }
                }
                if (s == 3 && form >= 0 && tail < 0) ClientState.onForm(new DbuNet.FormLook(mc.player.getUUID(), FormCatalog.options(form < 3 ? RaceId.SAIYAJIN : RaceId.HUMANO).get(form < 3 ? form : 2).id()));
                if (s % 9 == 8) shot = "n-" + (char) ('a' + item) + side;
                return;
            }
            // Híbrido: três visuais, três formas e a tela de raças.
            if (half < 7) {
                pin = true; turn = new float[]{20, 90, 180}[side];
                if (s == 0 && half < 3) ClientState.preview(StarterLooks.models(RaceId.HIBRIDO).get(half), RaceId.HIBRIDO);
                if (s == 0 && half == 3) { ClientState.preview(null, null); dress(mc, RaceId.HIBRIDO, 0); }
                if (s == 3 && half >= 3 && half < 6) ClientState.onForm(new DbuNet.FormLook(mc.player.getUUID(), FormCatalog.options(RaceId.HIBRIDO).get(half - 3).id()));
                if (half == 6 && s == 0) mc.setScreen(new br.com.dbu.experimental.forge.DbuMenuScreen());
                if (half < 6 ? s % 9 == 8 : s == 12) shot = half < 6 ? "n-" + (char) ('a' + item) + side : "tela-racas";
                return;
            }
            k = BODIES + FILM + AURA;
        }
        if (SCENE.equals("cabelos")) {
            HairStyle[] all = HairStyle.values();
            int n = 6 + k / 16;
            // Depois dos cabelos, as roupas em relevo, no corpo do terceiro Saiyajin.
            int cloth = n - all.length + 5;
            if (n >= all.length && cloth < OutfitStyle.values().length) {
                pin = true; turn = mc.player.getYRot() + (k / 8 % 2 == 0 ? 28 : 148);
                if (k % 16 == 0) { var look = StarterLooks.models(RaceId.SAIYAJIN).get(2); ClientState.preview(look.with(look.appearance().withOutfit(OutfitStyle.values()[cloth], new Rgb(0x262F55), new Rgb(0x5B2E96))), RaceId.SAIYAJIN); }
                if (k % 8 == 7) shot = "r-" + (char) ('a' + cloth) + (k / 8 % 2 == 0 ? "a" : "b");
                return;
            }
            if (n >= all.length) k = BODIES + FILM + AURA;
            else {
                pin = true; turn = mc.player.getYRot() + (k / 8 % 2 == 0 ? 28 : 148);
                if (k % 16 == 0) { var look = StarterLooks.models(RaceId.SAIYAJIN).get(1); ClientState.preview(look.with(look.appearance().withHair(all[n], look.appearance().hairColor())), RaceId.SAIYAJIN); }
                if (k % 8 == 7) shot = "h-" + (char) ('a' + n) + (k / 8 % 2 == 0 ? "a" : "b");
                return;
            }
        }
        if (SCENE.equals("vitrine")) {
            pin = k >= 90; turn = 0;
            if (k == 0) { dress(mc, RaceId.HUMANO, 2); mc.options.hideGui = true; }
            switch (k) {
                case 6 -> { mc.options.setCameraType(CameraType.FIRST_PERSON); mc.options.fov().set(70); br.com.dbu.experimental.forge.client.Showcase.dragon(); }
                case 20, 50, 80 -> shot = "v-dragao-" + k;
                case 90 -> { br.com.dbu.experimental.forge.client.Showcase.clear(); mc.options.fov().set(105); mc.options.setCameraType(CameraType.THIRD_PERSON_FRONT); br.com.dbu.experimental.forge.client.Showcase.ball(); ClientState.onAura(new DbuNet.AuraPulse(mc.player.getUUID())); }
                case 100 -> shot = "v-bola-1";
                case 104 -> { mc.options.setCameraType(CameraType.THIRD_PERSON_BACK); ClientState.onAura(new DbuNet.AuraPulse(mc.player.getUUID())); }
                case 112 -> shot = "v-bola-2";
                default -> { }
            }
            // Três lados do dragão: a câmera anda em volta dele.
            if (k > 6 && k < 90) { double w = (k - 6) / 30 * 1.6 + 0.3; double cx = 0.5, cz = 12.5; mc.player.setPos(cx + Math.sin(w) * 14, 155, cz - Math.cos(w) * 14); mc.player.getAbilities().flying = true; mc.player.setYRot((float) Math.toDegrees(w)); mc.player.setXRot(8); }
            else if (k >= 90) { mc.player.setPos(0.5, k < 90 ? 155 : 151, 0.5); mc.player.setYRot(0); mc.player.setXRot(k < 104 ? -14 : -4); }
            if (k < 116) return;
            k = BODIES + FILM + AURA;
        }
        if (SCENE.equals("formas")) {
            // As três formas de cada raça, com o corpo do primeiro modelo.
            if (k >= 18 * 14) k = BODIES + FILM + AURA;
            else {
                RaceId race = RaceId.values()[k / 42]; int form = k / 14 % 3;
                pin = true; turn = mc.player.getYRot() + 28;
                if (k == 0) mc.options.fov().set(48);
                if (k % 42 == 0) dress(mc, race, 0);
                if (k % 14 == 3) ClientState.onForm(new DbuNet.FormLook(mc.player.getUUID(), FormCatalog.options(race).get(form).id()));
                if (k % 14 == 13) shot = "f-" + (race.ordinal() + 1) + "-" + form;
                return;
            }
        }
        if (SCENE.equals("caudas")) k += BODIES;
        if (SCENE.equals("aura")) k += BODIES + FILM;
        if (SCENE.equals("corpos") && k >= BODIES || SCENE.equals("caudas") && k >= BODIES + FILM) k = BODIES + FILM + AURA;
        // Mouse de quem usa o computador não pode girar a foto.
        if (!SCENE.equals("caudas") && !SCENE.isEmpty()) { mc.player.setYRot(0); mc.player.setXRot(4); }
        if (k < BODIES) {
            RaceId race = RaceId.values()[k / 48]; int model = k / 16 % 3, back = k / 8 % 2;
            pin = true; turn = mc.player.getYRot() + (back == 0 ? 28 : 148);
            if (k % 16 == 0) dress(mc, race, model);
            if (k % 8 == 7) shot = "p-" + (race.ordinal() + 1) + race.id() + "-" + model + (back == 0 ? "a" : "b");
            return;
        }
        k -= BODIES;
        if (k < FILM) { film(mc, k); return; }
        k -= FILM;
        if (k < AURA) {
            int i = k / 22, s = k % 22;
            RaceId race = new RaceId[]{RaceId.SAIYAJIN, RaceId.SAIYAJIN, RaceId.NAMEKUSEIJIN, RaceId.CLA_FREEZA, RaceId.HUMANO}[i];
            if (s == 0) { mc.options.fov().set(62); pin = false; mc.options.setCameraType(CameraType.THIRD_PERSON_FRONT); dress(mc, race, 0); pose(mc, BodyPose.NORMAL, false); }
            if (s == 5) ClientState.onForm(new DbuNet.FormLook(mc.player.getUUID(), i == 0 || i == 4 ? "" : FormCatalog.options(race).get(i == 1 ? 1 : 2).id()));
            if (s == 7) ClientState.onAura(new DbuNet.AuraPulse(mc.player.getUUID()));
            // Uma foto de frente e outra de lado e de cima: a aura tem de continuar no corpo.
            mc.player.setYRot(s > 15 ? 50 : 0); mc.player.setXRot(s > 15 ? 28 : 4);
            if (s == 15 || s == 19) shot = "a-" + i + race.id() + "-" + s;
            return;
        }
        LogUtils.getLogger().info("DBU_ROTEIRO FINAL");
        mc.options.fov().set(70);
        mc.stop();
    }
    /** Seis situações para cada cauda: parada, andando, voando, concentrando, golpe e giro. Quatro fotos de cada. */
    private static void film(Minecraft mc, int k) {
        int tail = k / 144, act = k / 24 % 6, s = k % 24;
        RaceId race = new RaceId[]{RaceId.SAIYAJIN, RaceId.CLA_FREEZA, RaceId.BIOANDROIDE}[tail];
        if (k % 144 == 0) { dress(mc, race, race == RaceId.BIOANDROIDE ? 1 : 0); mc.options.fov().set(60); }
        if (s == 0) {
            pose(mc, act == 3 ? BodyPose.CONCENTRANDO : BodyPose.NORMAL, act == 2);
            mc.options.keyUp.setDown(act == 1 || act == 2);
            mc.player.setPos(0.5, act == 2 ? 151 : 150, act == 1 || act == 2 ? -40 : 0.5);
            mc.player.getAbilities().flying = act == 2; mc.player.setSprinting(act == 2);
        }
        pin = act != 5;
        // De lado: a câmera olha de frente e só o corpo gira; andando, a câmera vai atrás.
        mc.options.setCameraType(act == 1 || act == 2 ? CameraType.THIRD_PERSON_BACK : CameraType.THIRD_PERSON_FRONT);
        turn = act == 1 || act == 2 ? mc.player.getYRot() : mc.player.getYRot() + 100;
        if (act == 5) { mc.player.setYRot(mc.player.getYRot() + (s < 16 ? 18 : 0)); }
        if (act == 4 && s % 6 == 1) BodyMotion.onBlow(new DbuNet.Blow(mc.player.getUUID(), s / 6 + 1));
        int gap = act == 0 ? 5 : 3, from = act == 0 ? 6 : 12;
        if (act == 4 ? s % 6 == 4 : s >= from && (s - from) % gap == 0 && (s - from) / gap < 4) shot = "c-" + tail + "-" + act + "-" + (act == 4 ? s / 6 : (s - from) / gap);
        if (s == 23) { mc.options.keyUp.setDown(false); mc.player.setYRot(0); }
    }
}
