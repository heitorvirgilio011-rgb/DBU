package br.com.dbu.experimental.forge.client;

import br.com.dbu.experimental.core.RaceId;
import br.com.dbu.experimental.core.custom.*;
import br.com.dbu.experimental.core.form.FormCatalog;
import br.com.dbu.experimental.core.form.FormLook;
import br.com.dbu.experimental.forge.DbuExperimentalMod;
import br.com.dbu.experimental.forge.net.DbuNet;
import com.mojang.authlib.minecraft.MinecraftProfileTexture;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.PlayerInfo;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.Blocks;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.ClientPlayerNetworkEvent;
import net.minecraftforge.client.event.RenderPlayerEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.util.ObfuscationReflectionHelper;
import org.joml.Vector3f;

import java.lang.reflect.Field;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

/** Cópia do que o servidor mandou, mais o desenho dos personagens. Nada aqui decide regra de jogo. */
public final class ClientState {
    private static final int AURA_TICKS = 60;
    public static DbuNet.OwnState own = DbuNet.OwnState.NONE;
    private static final DbuNet.Fight NO_FIGHT = new DbuNet.Fight("", 0, 0, false, false, java.util.List.of(), "", "", 0, 0, 0, java.util.List.of(), 50, 0, java.util.List.of(), java.util.List.of(), 0, 0, br.com.dbu.experimental.core.GameRules.MAX_KI, "");
    public static DbuNet.Fight fight = NO_FIGHT;
    public static Customization custom = Customization.DEFAULT;
    public static DbuNet.Story story = DbuNet.Story.NONE;
    /** race vem do servidor e decide qual traço aparece. */
    record Shown(LookCode.Look look, RaceId race, LookPart part, FormLook form) {
        Shown(LookCode.Look look, RaceId race) { this(look, race, LookPart.ALL); }
        Shown(LookCode.Look look, RaceId race, LookPart part) { this(look, race, part, null); }
        /** Tamanho desenhado: o do personagem vezes o da forma. */
        float tall() { return look.appearance().height() / 100f * (form == null ? 1 : form.tall() / 100f); }
        float wide() { return look.appearance().build() / 100f * (form == null ? 1 : form.wide() / 100f); }
        /** Roupa que aparece agora; null = nenhuma. */
        br.com.dbu.experimental.core.custom.OutfitStyle outfit() { return part.outfit(look.appearance(), race); }
    }
    /** Parte escolhida na tela de personalização; vale só para a prévia. */
    public static LookPart part = LookPart.ALL;
    private static final Map<UUID, Shown> LOOKS = new HashMap<>();
    private static final Map<UUID, Integer> AURAS = new HashMap<>();
    private record Skin(Appearance look, RaceId race, String form, LookPart part) {
        Skin(Shown s, String form) { this(s.look().appearance(), s.race(), form, s.part()); }
    }
    /** Pele que o jogador tinha antes do desenho do mod; null = a padrão do Minecraft. */
    private static final Map<UUID, ResourceLocation> ORIGINAL = new HashMap<>();
    static final int GAIN_TICKS = 50;
    /** Aviso de TP ganho no HUD: soma o que entra enquanto o aviso anterior ainda aparece. */
    static long gain;
    static int gainLeft;
    private static long ownAt;
    private static final Map<UUID, String> FORMS = new HashMap<>();
    private static final Map<Skin, ResourceLocation> TEXTURES = new HashMap<>();
    private static Shown preview;
    private static int nextTexture;
    private ClientState() {}

    private static long clock() { return Minecraft.getInstance().level == null ? 0 : Minecraft.getInstance().level.getGameTime(); }
    public static void onState(DbuNet.OwnState s) {
        if (own.created() && s.tp() > own.tp()) { gain = (gainLeft > 0 ? gain : 0) + s.tp() - own.tp(); gainLeft = GAIN_TICKS; }
        own = s; ownAt = clock();
    }
    static int physicalWait() { return (int) Math.max(0, own.training().physicalWait() - (clock() - ownAt)); }
    static int mentalWait() { return (int) Math.max(0, own.training().mentalWait() - (clock() - ownAt)); }
    public static void onStory(DbuNet.Story s) {
        story = s;
        if (Minecraft.getInstance().screen instanceof SagaScreen screen) screen.changed();
    }
    public static void onCustom(DbuNet.OwnCustom m) {
        custom = CustomizationCodec.decode(m.values()).customization();
        if (Minecraft.getInstance().screen instanceof CustomizeScreen s) s.serverAnswer(m.accepted(), custom);
    }
    public static void onLook(DbuNet.Look m) {
        LookCode.Result r = LookCode.decode(m.code());
        if (r.ok()) LOOKS.put(m.player(), new Shown(r.look(), RaceId.parse(m.race()).orElse(null)));
    }
    public static void onForm(DbuNet.FormLook m) { if (m.id().isEmpty()) FORMS.remove(m.player()); else FORMS.put(m.player(), m.id()); }
    public static void onAura(DbuNet.AuraPulse m) { AURAS.put(m.player(), AURA_TICKS); }

    /** Mostra o rascunho só no próprio jogador e só nesta tela. */
    public static void preview(Customization c) { preview(c, RaceId.parse(own.race()).orElse(null)); }
    public static void preview(Customization c, RaceId race) { preview = c == null ? null : new Shown(new LookCode.Look(c.appearance(), c.aura()), race, part); }

    /** Jogadores com aura acesa agora, com quantos ticks faltam. */
    static Map<UUID, Integer> auras() { return AURAS; }

    static Shown shown(Player p) {
        if (p instanceof BossActors.Actor a) return a.shown;
        // Na tela de personalização vale o rascunho como ele é, mesmo transformado.
        return preview != null && p == Minecraft.getInstance().player ? preview : formed(p.getUUID(), LOOKS.get(p.getUUID()));
    }
    private record Formed(Shown base, String form, Shown result) {}
    private static final Map<UUID, Formed> FORMED = new HashMap<>();
    /** Aparência com a forma ligada por cima; guardada para não refazer a conta a cada quadro. */
    private static Shown formed(UUID id, Shown base) {
        String form = FORMS.getOrDefault(id, "");
        var look = base == null || base.race() == null ? null : FormCatalog.find(form).map(f -> f.look()).orElse(null);
        if (look == null) return base;
        Formed old = FORMED.get(id);
        if (old != null && old.base() == base && old.form().equals(form)) return old.result();
        Shown now = new Shown(new LookCode.Look(look.apply(base.look().appearance(), base.race()), look.apply(base.look().aura())), base.race(), base.part(), look);
        FORMED.put(id, new Formed(base, form, now));
        return now;
    }
    private static LookCode.Look look(Player p) { Shown s = shown(p); return s == null ? null : s.look(); }

    static ResourceLocation texture(Shown s) { return texture(new Skin(s, "")); }
    /** Textura de agora, sem esperar o corpo ser desenhado (em primeira pessoa ele pode nunca ser). */
    static ResourceLocation skin(Player p, Shown s) { return texture(new Skin(s, FORMS.getOrDefault(p.getUUID(), ""))); }
    private static ResourceLocation texture(Skin a) {
        return TEXTURES.computeIfAbsent(a, k -> {
            ResourceLocation id = new ResourceLocation(DbuExperimentalMod.MODID, "look/" + nextTexture++);
            Minecraft.getInstance().getTextureManager().register(id, new DynamicTexture(LookTexture.paint(k.look(), k.race(), k.form(), k.part())));
            return id;
        });
    }
    /** Arrastar um controle cria muitas texturas; libera as que ninguém usa. */
    private static void dropUnused() {
        Set<Skin> used = new HashSet<>();
        LOOKS.forEach((id, l) -> used.add(new Skin(formed(id, l), FORMS.getOrDefault(id, ""))));
        for (BossActors.Actor a : BossActors.all()) used.add(new Skin(a.shown, ""));
        if (preview != null) used.add(new Skin(preview, FORMS.getOrDefault(Minecraft.getInstance().player.getUUID(), "")));
        if (used.containsAll(TEXTURES.keySet())) return;
        // Quem não foi desenhado desde a troca (o próprio jogador em primeira pessoa) ainda aponta para a textura que vai sair.
        Minecraft mc = Minecraft.getInstance();
        if (mc.level != null) for (AbstractClientPlayer p : mc.level.players()) { Shown s = shown(p); if (s != null) applySkin(p, s); }
        TEXTURES.entrySet().removeIf(e -> {
            if (used.contains(e.getKey())) return false;
            // release só solta o id da placa; a imagem em memória é fechada aqui.
            if (Minecraft.getInstance().getTextureManager().getTexture(e.getValue()) instanceof DynamicTexture t) t.close();
            Minecraft.getInstance().getTextureManager().release(e.getValue());
            return true;
        });
    }

    /** Mapa de texturas do PlayerInfo, procurado uma vez só; findField aceita o nome SRG em desenvolvimento e no JAR. */
    private static final Field SKINS = ObfuscationReflectionHelper.findField(PlayerInfo.class, "f_105299_");

    /** Nome do modelo de braço ("default" ou "slim"; null = sorteado pelo Minecraft) e o que cada jogador tinha antes. */
    private static final Field MODEL = ObfuscationReflectionHelper.findField(PlayerInfo.class, "f_105303_");
    private static final Map<UUID, String> MODELS = new HashMap<>();

    /** O mod pinta braços de 4 pontos: no modelo fino a textura da mão sairia deslocada. */
    private static void arms(UUID id, PlayerInfo info, boolean on) {
        try {
            String now = (String) MODEL.get(info);
            if (on && !"default".equals(now)) { MODELS.put(id, now); MODEL.set(info, "default"); }
            else if (!on && MODELS.containsKey(id)) MODEL.set(info, MODELS.remove(id));
        } catch (IllegalAccessException e) {
            throw new IllegalStateException(e);
        }
    }

    @SuppressWarnings("unchecked")
    private static Map<MinecraftProfileTexture.Type, ResourceLocation> textures(PlayerInfo info) {
        try {
            return (Map<MinecraftProfileTexture.Type, ResourceLocation>) SKINS.get(info);
        } catch (IllegalAccessException e) {
            throw new IllegalStateException(e);
        }
    }

    private static void applySkin(AbstractClientPlayer p, Shown shown) {
        boolean on = ClientConfig.GENERATED_SKIN.get();
        if (!on && !ORIGINAL.containsKey(p.getUUID())) return;
        if (Minecraft.getInstance().getConnection() == null) return;
        PlayerInfo info = Minecraft.getInstance().getConnection().getPlayerInfo(p.getUUID());
        if (info == null) return;
        info.getSkinLocation(); // inicia a busca normal antes, para ela não escrever por cima depois
        Map<MinecraftProfileTexture.Type, ResourceLocation> textures = textures(info);
        if (textures == null) return;
        arms(p.getUUID(), info, on);
        ResourceLocation now = textures.get(MinecraftProfileTexture.Type.SKIN);
        boolean ours = now != null && now.getNamespace().equals(DbuExperimentalMod.MODID);
        if (on) {
            if (!ours) ORIGINAL.put(p.getUUID(), now);
            textures.put(MinecraftProfileTexture.Type.SKIN, texture(new Skin(shown, FORMS.getOrDefault(p.getUUID(), ""))));
        } else {
            ResourceLocation old = ORIGINAL.remove(p.getUUID());
            if (!ours) return;
            if (old == null) textures.remove(MinecraftProfileTexture.Type.SKIN); else textures.put(MinecraftProfileTexture.Type.SKIN, old);
        }
    }

    @Mod.EventBusSubscriber(modid = DbuExperimentalMod.MODID, value = Dist.CLIENT)
    public static final class Events {
        @SubscribeEvent public static void logout(ClientPlayerNetworkEvent.LoggingOut e) {
            own = DbuNet.OwnState.NONE; ownAt = 0; gain = 0; gainLeft = 0; ORIGINAL.clear(); MODELS.clear();
            custom = Customization.DEFAULT;
            fight = NO_FIGHT; story = DbuNet.Story.NONE;
            preview = null; LOOKS.clear(); AURAS.clear(); FORMS.clear(); FORMED.clear(); BodyMotion.clear(); BossActors.clear(); ScenePlayer.stop(false); dropUnused();
        }

        @SubscribeEvent(priority = EventPriority.LOWEST) public static void before(RenderPlayerEvent.Pre e) {
            Shown shown = shown(e.getEntity());
            e.getPoseStack().pushPose();
            FormModel.muscles(e.getRenderer().getModel(), shown == null ? null : shown.form());
            if (shown == null) return;
            if (e.getEntity() instanceof AbstractClientPlayer p) applySkin(p, shown);
            e.getPoseStack().scale(shown.wide(), shown.tall(), shown.wide());
            BodyMotion.drawing(e.getEntity(), e.getPoseStack());
        }
        @SubscribeEvent public static void after(RenderPlayerEvent.Post e) { BodyMotion.drawing(null, null); FormModel.muscles(e.getRenderer().getModel(), null); e.getPoseStack().popPose(); }

        @SubscribeEvent public static void tick(TickEvent.ClientTickEvent e) {
            Minecraft mc = Minecraft.getInstance();
            if (e.phase != TickEvent.Phase.END || mc.level == null || mc.isPaused()) return;
            if (mc.level.getGameTime() % 100 == 0) dropUnused();
            if (gainLeft > 0) gainLeft--;
            BodyMotion.tick(mc);
            BossActors.tick(mc);
            AURAS.replaceAll((id, left) -> left - 1);
            AURAS.values().removeIf(left -> left <= 0);
            FORMS.forEach((id, form) -> {
                Player p = mc.level.getPlayerByUUID(id);
                if (p != null) form(mc, p, form);
            });
            for (UUID id : AURAS.keySet()) {
                Player p = mc.level.getPlayerByUUID(id);
                LookCode.Look look = p == null ? null : look(p);
                if (look != null) aura(mc, p, look.aura(), shown(p).form() != null);
            }
        }

        /** Basalto levanta pó rente ao chão; Monção tem gotas que sobem do ombro esquerdo; as de raça com raios soltam faíscas. */
        private static void form(Minecraft mc, Player p, String id) {
            var random = mc.level.random;
            if (id.equals(FormCatalog.RAIZ_DE_BASALTO.id())) {
                double a = random.nextDouble() * Mth.TWO_PI, r = 0.6 + random.nextDouble() * 0.6;
                mc.level.addParticle(new BlockParticleOption(ParticleTypes.BLOCK, Blocks.BASALT.defaultBlockState()),
                    p.getX() + Math.cos(a) * r, p.getY() + 0.1, p.getZ() + Math.sin(a) * r, 0, 0.05, 0);
            } else if (!id.equals(FormCatalog.VEU_DE_MONCAO.id())) {
                if (random.nextInt(4) != 0 || !FormCatalog.find(id).filter(f -> f.look() != null && f.look().shape().lightning()).isPresent()) return;
                mc.level.addParticle(ParticleTypes.ELECTRIC_SPARK, p.getX() + random.nextGaussian() * 0.45, p.getY() + random.nextDouble() * 1.9, p.getZ() + random.nextGaussian() * 0.45,
                    random.nextGaussian() * 0.4, random.nextDouble() * 0.5, random.nextGaussian() * 0.4);
            } else {
                double yaw = Math.toRadians(p.yBodyRot), back = random.nextDouble() * 0.9;
                mc.level.addParticle(random.nextInt(3) == 0 ? ParticleTypes.CLOUD : ParticleTypes.SPLASH,
                    p.getX() + Math.cos(yaw) * 0.35 + Math.sin(yaw) * back, p.getY() + 1.35 - back * 0.4, p.getZ() + Math.sin(yaw) * 0.35 - Math.cos(yaw) * back, 0, 0.08, 0);
            }
        }

        private static void aura(Minecraft mc, Player p, AuraConfig a, boolean formed) {
            // Em primeira pessoa a aura do próprio jogador não pode cobrir a luta.
            boolean self = p == mc.player && mc.options.getCameraType().isFirstPerson();
            // Transformado, FormAura já tem as próprias centelhas; os pontos tapariam o corpo.
            int amount = Math.round(a.intensity() / (self ? 25f : 20f));
            if (formed && !self) return;
            double t = p.tickCount;
            DustParticleOptions main = dust(a.primary().value()), accent = dust(a.secondary().value());
            for (int i = 0; i < amount; i++) {
                double turn = Mth.TWO_PI * i / amount, x, y, z, r;
                switch (a.shape()) {
                    case ANEIS_DE_ECO -> { r = 0.85; y = (t * 0.06 + (i % 2) * 1.1) % 2.2; }
                    case FOLHAS_EM_GIRO -> { r = 0.95; turn += t * 0.25; y = 0.95 + 0.15 * Math.sin(turn * 3); }
                    case POEIRA_DE_MOSAICO -> { r = 0.7 + 0.25 * (i % 3); y = Math.floor(mc.level.random.nextInt(8)) * 0.28; turn = Math.floor(turn * 2 + mc.level.random.nextInt(8)) / 1.3; }
                    case FIOS_DE_TEAR -> { r = 0.8; y = (i / (double) amount * 2.2 + t * 0.03) % 2.2; turn = y * 4 * (i % 2 == 0 ? 1 : -1) + t * 0.05; }
                    default -> { r = 1.0; y = 0.3 + (i * 0.37) % 1.7; turn = i * 2.4 + Math.sin(t * 0.4 + i) * 0.05; }
                }
                x = p.getX() + Math.cos(turn) * r; z = p.getZ() + Math.sin(turn) * r;
                mc.level.addParticle(i % 3 == 0 ? accent : main, x, p.getY() + y, z, 0, 0, 0);
            }
        }
        private static DustParticleOptions dust(int c) { return new DustParticleOptions(new Vector3f((c >> 16 & 255) / 255f, (c >> 8 & 255) / 255f, (c & 255) / 255f), 0.8f); }
    }
}
