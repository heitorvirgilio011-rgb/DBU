package br.com.dbu.experimental.forge.client;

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
    private float spin = 20;

    public void flip() { spin = Math.abs(Mth.wrapDegrees(spin)) < 90 ? 160 : 20; }
    public void drag(double dx) { spin = Mth.wrapDegrees(spin - (float) dx * 2); }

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
        p.yBodyRot = 180 + spin; p.setYRot(180 + spin); p.setXRot(0); p.yHeadRot = p.getYRot(); p.yHeadRotO = p.getYRot();
        // Mãos vazias só durante este desenho, para mostrar as luvas e a pose.
        Inventory bag = p.getInventory();
        ItemStack main = bag.items.get(bag.selected), off = bag.offhand.get(0);
        bag.items.set(bag.selected, ItemStack.EMPTY); bag.offhand.set(0, ItemStack.EMPTY);
        try { InventoryScreen.renderEntityInInventory(g, x, feet, scale, new Quaternionf().rotateZ(Mth.PI).rotateX(-0.12f), null, p); }
        finally { bag.items.set(bag.selected, main); bag.offhand.set(0, off); }
        p.yBodyRot = body; p.setYRot(yaw); p.setXRot(pitch); p.yHeadRot = head; p.yHeadRotO = headOld;
    }
}
