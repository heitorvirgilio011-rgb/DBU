package br.com.dbu.experimental.forge.client;

import br.com.dbu.experimental.core.RaceId;
import br.com.dbu.experimental.core.custom.Appearance;
import br.com.dbu.experimental.core.custom.HairStyle;
import br.com.dbu.experimental.core.custom.OutfitStyle;
import br.com.dbu.experimental.core.custom.RaceTrait;
import br.com.dbu.experimental.core.form.FormShape;
import br.com.dbu.experimental.forge.DbuExperimentalMod;
import com.mojang.blaze3d.platform.Lighting;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.entity.player.PlayerRenderer;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ElytraItem;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.joml.Matrix4f;


/** Desenha o relevo por cima do corpo do Minecraft: BodyModel (raça), HairModel (cabelo) e OutfitModel (roupa). A textura das peças é Grain. */
public final class TraitLayer extends RenderLayer<AbstractClientPlayer, PlayerModel<AbstractClientPlayer>> {
    private static final ResourceLocation GRAIN = new ResourceLocation(DbuExperimentalMod.MODID, "trait_grain");
    private static boolean grainReady;
    /** Qualquer uma serve para o retrato: a cabeça é igual nos dois tipos de corpo. */
    private static TraitLayer last;

    private TraitLayer(RenderLayerParent<AbstractClientPlayer, PlayerModel<AbstractClientPlayer>> parent) { super(parent); }

    @Mod.EventBusSubscriber(modid = DbuExperimentalMod.MODID, value = Dist.CLIENT, bus = Mod.EventBusSubscriber.Bus.MOD)
    public static final class Register {
        @SubscribeEvent public static void layers(EntityRenderersEvent.AddLayers e) {
            for (String skin : e.getSkins()) if (e.getSkin(skin) instanceof PlayerRenderer r) { TraitLayer t = new TraitLayer(r); r.addLayer(t); if (last == null || skin.equals("default")) last = t; }
        }
    }

    static RenderType type() { ready(); return RenderType.entityCutoutNoCull(GRAIN); }
    private static void ready() {
        if (grainReady) return;
        Minecraft.getInstance().getTextureManager().register(GRAIN, new DynamicTexture(Grain.paint()));
        grainReady = true;
    }

    @Override public void render(PoseStack p, MultiBufferSource buffers, int packedLight, AbstractClientPlayer player, float limbSwing, float limbAmount,
                                 float partial, float age, float headYaw, float headPitch) {
        ClientState.Shown shown = ClientState.shown(player);
        if (shown == null || shown.race() == null || player.isInvisible()) return;
        RaceId race = shown.race();
        Appearance a = shown.look().appearance();
        RaceTrait trait = a.trait().resolve(race);
        PlayerModel<AbstractClientPlayer> m = getParentModel();
        ModelBrush b = new ModelBrush(p, buffers.getBuffer(type()), packedLight, LivingEntityRenderer.getOverlayCoords(player, 0), age);
        b.moving(Sway.of(player, age));
        boolean bodyless = shown.part() == LookPart.OUTFIT, chest = player.getItemBySlot(EquipmentSlot.CHEST).isEmpty();
        // As peças da roupa só fazem sentido junto com a roupa pintada pelo mod.
        OutfitStyle o = painted(player) ? shown.outfit() : null;
        boolean natural = o == OutfitStyle.CORPO_NATURAL;
        if (!bodyless) {
            // Capacete e elytra ocupam o mesmo lugar: o que ficaria atravessado some.
            if (player.getItemBySlot(EquipmentSlot.HEAD).isEmpty()) head(b, m, player, shown, age);
            BodyModel body = new BodyModel(b, m);
            boolean elytra = player.getItemBySlot(EquipmentSlot.CHEST).getItem() instanceof ElytraItem, cape = chest && o == OutfitStyle.CAPA_COM_OMBREIRAS;
            body.on(m.body, () -> body.body(trait, a.shownTraitColor(race).value(), a.skin().value(), elytra, cape));
            if (natural && chest) body.plates(race, a.outfitPrimary().value(), a.outfitSecondary().value(), shown.form() == null ? trait : null);
            if (shown.form() != null && shown.form().shape() == FormShape.QUINTA_FORMA && chest) FormModel.blades(b, body, m, a.outfitPrimary().value());
        }
        if (o == null || natural) return;
        OutfitModel outfit = new OutfitModel(b, m, a, o);
        float walk = Math.min(1, limbAmount);
        if (chest) { outfit.torso(walk); outfit.sash(walk, !bodyless && (trait == RaceTrait.CAUDA_NA_CINTURA || trait == RaceTrait.CAUDA_PRESA)); }
        // Calça ou bota vestida ocupa o lugar da perna de pano.
        outfit.legs(player.getItemBySlot(EquipmentSlot.LEGS).isEmpty(), player.getItemBySlot(EquipmentSlot.FEET).isEmpty());
    }
    private static boolean painted(AbstractClientPlayer p) { return ClientConfig.GENERATED_SKIN.get() || p instanceof BossActors.Actor; }

    /** Cabelo, pálpebras e o que a raça tem na cabeça. */
    private static void head(ModelBrush b, PlayerModel<AbstractClientPlayer> m, AbstractClientPlayer player, ClientState.Shown shown, float age) {
        RaceId race = shown.race();
        Appearance a = shown.look().appearance();
        HairStyle hair = a.shownHair(race);
        int skin = a.skin().value();
        BodyModel body = new BodyModel(b, m);
        body.on(m.head, () -> {
            boolean own = shown.form() != null && shown.form().shape().ownHair() && hair != HairStyle.SEIXO;
            if (own) HairModel.form(b, shown.form().shape(), a.hairColor().value());
            else if (hair.modeled()) HairModel.draw(b, hair, a.hairColor().value());
            b.grain = Grain.PLAIN;
            if (!HairStyle.grows(race) && !painted(player)) HairModel.bald(b, skin);
            if (painted(player)) body.blink(player, age, skin, a.eyeStyle());
            if (FormModel.hidesTrait(shown.form())) FormModel.head(b, shown.form().shape(), a.outfitPrimary().value(), a.shownTraitColor(race).value());
            else body.head(a.trait().resolve(race), a.shownTraitColor(race).value(), skin);
        });
    }
    /** Tronco do busto: a roupa ou, sem ela, as placas do corpo. */
    private static Runnable clothes(ModelBrush b, PlayerModel<AbstractClientPlayer> m, ClientState.Shown shown, OutfitStyle o) {
        Appearance a = shown.look().appearance();
        return o == OutfitStyle.CORPO_NATURAL ? () -> new BodyModel(b, m).plates(shown.race(), a.outfitPrimary().value(), a.outfitSecondary().value(), shown.form() == null ? a.trait().resolve(shown.race()) : null) : () -> new OutfitModel(b, m, a, o).torso(0);
    }
    /** Busto do jogador para o HUD: não segue a pose do corpo, então não treme nem sai do quadro. x é o centro e neck a linha do pescoço. */
    static boolean portrait(GuiGraphics g, AbstractClientPlayer player, float x, float neck, float scale) {
        ClientState.Shown shown = ClientState.shown(player);
        if (last == null || shown == null || shown.race() == null) return false;
        PlayerModel<AbstractClientPlayer> m = last.getParentModel();
        ModelPart[] parts = {m.head, m.hat, m.body, m.rightArm, m.leftArm};
        PartPose[] old = new PartPose[parts.length];
        boolean[] seen = new boolean[parts.length];
        for (int i = 0; i < parts.length; i++) { old[i] = parts[i].storePose(); seen[i] = parts[i].visible; parts[i].resetPose(); parts[i].visible = true; }
        PoseStack p = g.pose();
        p.pushPose();
        try {
            p.translate(x, neck, 60);
            p.mulPoseMatrix(new Matrix4f().scaling(scale, scale, -scale));
            p.mulPose(Axis.YP.rotationDegrees(-24));
            Lighting.setupForEntityInInventory();
            int overlay = LivingEntityRenderer.getOverlayCoords(player, 0);
            VertexConsumer skin = g.bufferSource().getBuffer(RenderType.entityCutoutNoCull(painted(player) ? ClientState.skin(player, shown) : player.getSkinTextureLocation()));
            for (ModelPart part : parts) part.render(p, skin, LightTexture.FULL_BRIGHT, overlay);
            // Tempo contínuo por quadro: o balanço do cabelo e a pálpebra não esperam o tick do mundo.
            float time = (net.minecraft.Util.getMillis() % 600000) / 50f;
            ModelBrush b = new ModelBrush(p, g.bufferSource().getBuffer(type()), LightTexture.FULL_BRIGHT, overlay, time);
            head(b, m, player, shown, time);
            OutfitStyle o = shown.outfit();
            if (painted(player) && o != null) clothes(b, m, shown, o).run();
            g.flush();
        } finally {
            Lighting.setupFor3DItems();
            p.popPose();
            for (int i = 0; i < parts.length; i++) { parts[i].loadPose(old[i]); parts[i].visible = seen[i]; }
        }
        return true;
    }
}
