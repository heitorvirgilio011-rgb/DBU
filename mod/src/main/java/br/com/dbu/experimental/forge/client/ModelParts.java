package br.com.dbu.experimental.forge.client;

import br.com.dbu.experimental.core.RaceId;
import br.com.dbu.experimental.core.custom.*;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.util.Mth;

import static br.com.dbu.experimental.forge.client.ModelBrush.dark;
import static br.com.dbu.experimental.forge.client.ModelBrush.light;
import static br.com.dbu.experimental.forge.client.ModelBrush.mix;
/** Base das peças em relevo: prende cada uma na parte do corpo que a carrega. */
abstract class ModelParts {
    final ModelBrush b;
    final PlayerModel<AbstractClientPlayer> m;
    ModelParts(ModelBrush b, PlayerModel<AbstractClientPlayer> m) { this.b = b; this.m = m; }
    final void on(ModelPart part, Runnable draw) { b.pose.pushPose(); part.translateAndRotate(b.pose); draw.run(); b.pose.popPose(); }
    /** Peça em volta do braço ou da perna. side é o lado do braço (0 na perna). */
    final void ring(ModelPart part, int side, float from, float to, float w0, float w1, int c, int end) {
        on(part, () -> { b.at(side, 0, 0); b.blend(w0, w0, w1, w1, from, to, c, end); b.end(); });
    }
}
