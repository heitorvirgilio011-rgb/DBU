package br.com.dbu.experimental.forge.client;

import net.minecraft.Util;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import org.joml.Quaternionf;

/** Prévia do personagem que gira ao arrastar: cauda e asas ficam nas costas. */
public final class LookPreview {
    /** Duração da virada de lado, em milissegundos. */
    private static final float TURN_MS = 280;
    private float spin = 20, from = 20, to = 20;
    private long turnAt;

    /** Vira até o outro lado com calma, partindo de onde o giro estiver, em vez de saltar. */
    public void flip() {
        long now = Util.getMillis();
        from = spin(now);
        float side = Math.abs(Mth.wrapDegrees(to)) < 90 ? 160 : 20;
        // O caminho mais curto até o lado pedido.
        to = from + Mth.wrapDegrees(side - from);
        turnAt = now;
    }
    public void drag(double dx) {
        float now = spin(Util.getMillis());
        spin = from = to = Mth.wrapDegrees(now - (float) dx * 2);
        turnAt = Util.getMillis();
    }
    /** Giro de agora: sai de from e chega em to com aceleração e freio suaves. */
    private float spin(long now) {
        float t = Mth.clamp((now - turnAt) / TURN_MS, 0, 1);
        t = t * t * (3 - 2 * t);
        spin = Mth.lerp(t, from, to);
        return spin;
    }

    /** Rosto de perto dentro do quadro. tall é a altura do personagem em %; o resto do corpo fica cortado. */
    public void face(GuiGraphics g, int x, int y, int w, int h, int tall) {
        int scale = w * 5 / 4;
        g.enableScissor(x, y, x + w, y + h);
        g.pose().pushPose();
        g.pose().translate(0, 0, 200); // a nuca não pode entrar no painel
        draw(g, x + w / 2, y + h / 2 + Math.round(1.6f * scale * tall / 100f), scale);
        g.pose().popPose();
        g.disableScissor();
    }

    /** x é o centro e feet é a linha dos pés. O jogador volta exatamente como estava. */
    public void draw(GuiGraphics g, int x, int feet, int scale) {
        Player p = Minecraft.getInstance().player;
        if (p == null) return;
        float body = p.yBodyRot, yaw = p.getYRot(), pitch = p.getXRot(), head = p.yHeadRot, headOld = p.yHeadRotO;
        float turn = spin(Util.getMillis());
        p.yBodyRot = 180 + turn; p.setYRot(180 + turn); p.setXRot(0); p.yHeadRot = p.getYRot(); p.yHeadRotO = p.getYRot();
        // Mãos vazias só durante este desenho, para mostrar as luvas e a pose.
        Inventory bag = p.getInventory();
        ItemStack main = bag.items.get(bag.selected), off = bag.offhand.get(0);
        bag.items.set(bag.selected, ItemStack.EMPTY); bag.offhand.set(0, ItemStack.EMPTY);
        try { InventoryScreen.renderEntityInInventory(g, x, feet, scale, new Quaternionf().rotateZ(Mth.PI).rotateX(-0.12f), null, p); }
        finally { bag.items.set(bag.selected, main); bag.offhand.set(0, off); }
        p.yBodyRot = body; p.setYRot(yaw); p.setXRot(pitch); p.yHeadRot = head; p.yHeadRotO = headOld;
    }
}
