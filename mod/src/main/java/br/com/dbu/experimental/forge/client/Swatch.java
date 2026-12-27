package br.com.dbu.experimental.forge.client;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractButton;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.network.chat.Component;
import br.com.dbu.experimental.core.custom.Rgb;

import java.util.function.BooleanSupplier;

/** Quadradinho de cor pronta. A borda branca marca a cor em uso. */
final class Swatch extends AbstractButton {
    private final int color;
    private final BooleanSupplier used;
    private final Runnable pick;

    Swatch(int x, int y, int w, int h, Rgb color, BooleanSupplier used, Runnable pick) {
        super(x, y, w, h, Component.literal("Cor " + color.hex()));
        this.color = 0xFF000000 | color.value(); this.used = used; this.pick = pick;
        setTooltip(Tooltip.create(getMessage()));
    }
    @Override public void onPress() { pick.run(); }
    @Override protected void renderWidget(GuiGraphics g, int mouseX, int mouseY, float partial) {
        int border = used.getAsBoolean() ? 0xFFFFFFFF : isHoveredOrFocused() ? 0xFFB0B0B0 : 0xFF202020;
        g.fill(getX(), getY(), getX() + width, getY() + height, border);
        g.fillGradient(getX() + 2, getY() + 2, getX() + width - 2, getY() + height - 2, 0xFF000000 | ModelBrush.mix(color, 0xFFFFFF, 12), 0xFF000000 | ModelBrush.dark(color, 88));
    }
    @Override protected void updateWidgetNarration(NarrationElementOutput out) { defaultButtonNarrationText(out); }
}
