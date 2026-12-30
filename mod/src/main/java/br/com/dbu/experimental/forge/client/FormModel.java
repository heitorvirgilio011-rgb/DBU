package br.com.dbu.experimental.forge.client;

import br.com.dbu.experimental.core.form.FormLook;
import br.com.dbu.experimental.core.form.FormShape;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.player.AbstractClientPlayer;

import static br.com.dbu.experimental.forge.client.ModelBrush.dark;
import static br.com.dbu.experimental.forge.client.ModelBrush.light;

/** Volume das formas: músculos (os próprios membros engrossam, e a roupa vai junto) e as peças que só existem transformado. */
final class FormModel {
    private FormModel() {}

    /** Chamado antes de desenhar cada jogador; null devolve o corpo ao normal. */
    static void muscles(PlayerModel<?> m, FormLook f) {
        float k = f == null ? 0 : f.muscle() / 100f;
        for (ModelPart arm : new ModelPart[]{m.rightArm, m.leftArm}) { arm.xScale = 1 + k; arm.zScale = 1 + k; }
        m.body.xScale = 1 + k * 0.4f; m.body.zScale = 1 + k * 0.6f;
        // As pernas só engrossam para a frente: para os lados uma entraria na outra.
        for (ModelPart leg : new ModelPart[]{m.rightLeg, m.leftLeg}) leg.zScale = 1 + k * 0.35f;
    }
    /** Tentáculo da cabeça dos Majins: fino no Mau, comprido no Super, curto e virado para trás no Puro. */
    private static void tentacle(ModelBrush b, FormShape shape, int c) {
        b.at(0, -7.2f, -0.4f);
        // Um pouco de lado, para a curva aparecer também de frente.
        b.rotate(-14, 0, 13);
        switch (shape) {
            case MAJIN_MAU -> b.tendril(13, 1.7f, 1.9f, 0.3f, 184, c, dark(c, 84), -6, -10, -18, -25, -28, -24, -14, -6, 2, 8);
            case SUPER_MAJIN -> b.tendril(16, 1.9f, 2.5f, 0.4f, 186, c, dark(c, 84), -6, -10, -17, -23, -26, -22, -14, -6, 4, 9, 10);
            default -> b.tendril(12, 1.75f, 2.3f, 0.35f, 182, c, dark(c, 84), -4, -12, -27, -33, -31, -20, -8, 6, 11);
        }
        b.end();
    }
    /** Cabeça da forma quando ela troca o traço da raça. */
    static void head(ModelBrush b, FormShape shape, int shell, int trait) { b.grain = Grain.SHELL; if (shape == FormShape.QUINTA_FORMA) crown(b, shell, trait); else tentacle(b, shape, trait); b.grain = Grain.PLAIN; }

    /** Coroa e máscara da Quinta Forma, no lugar do que a raça tem na cabeça. */
    private static void crown(ModelBrush b, int shell, int gem) {
        b.box(-4.4f, -8.8f, -4.4f, 8.8f, 3, 8.8f, shell);
        b.box(-2.4f, -9.2f, -4.7f, 4.8f, 2.6f, 5, gem);
        b.box(-1.6f, -9.35f, -4.2f, 1.2f, 0.3f, 2, light(gem));
        for (int s = -1; s <= 1; s += 2) {
            // Um par alto que abre para fora e um par menor, mais atrás.
            b.at(s * 3.4f, -7.6f, -1.6f); b.rotate(0, 0, s * 30); b.chain(5, 1.9f, 1.5f, 0.35f, 184, false, 0, shell, dark(shell, 82), -4, -4, 6, 8); b.end();
            b.at(s * 3.2f, -7.2f, 2.2f); b.rotate(0, 0, s * 44); b.chain(4, 1.7f, 1.3f, 0.3f, 168, false, 0, shell, dark(shell, 82), -4); b.end();
            b.box(s < 0 ? -4.6f : 3.9f, -5.8f, -4.4f, 0.7f, 5.6f, 6, shell);
        }
        // Placa que fecha a boca, com a quina no meio.
        b.box(-4.2f, -2.2f, -4.6f, 8.4f, 2.3f, 0.8f, shell);
        b.box(-0.9f, -2.5f, -4.9f, 1.8f, 2.6f, 0.6f, dark(shell, 90));
    }
    /** Esporões nos antebraços e pontas nos ombros. */
    static void blades(ModelBrush b, ModelParts on, PlayerModel<AbstractClientPlayer> m, int shell) {
        for (int s = -1; s <= 1; s += 2) {
            int side = s;
            on.on(s < 0 ? m.rightArm : m.leftArm, () -> {
                b.at(side * 1.6f, -1.8f, 0); b.rotate(0, 0, side * -128); b.taper(1.5f, 1.9f, 1.1f, 1.4f, 0, 2, shell); b.taper(0.8f, 1, 0.4f, 0.5f, 2, 4, dark(shell, 88)); b.end();
                b.at(side * 2.9f, 8, 0); b.rotate(0, 0, side * -155); b.taper(0.6f, 1.5f, 0.3f, 0.5f, 0, 4.4f, shell); b.end();
            });
        }
    }
    static boolean hidesTrait(FormLook f) { 
        return f != null && switch (f.shape()) { case QUINTA_FORMA, MAJIN_MAU, SUPER_MAJIN, MAJIN_PURO -> true; default -> false; };
    }
}
