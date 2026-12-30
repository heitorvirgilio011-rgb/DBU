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
/** Partes do corpo de cada raça em relevo: chifres, antenas, orelhas, caudas, asas e placas. Nada de roupa aqui. */
final class BodyModel extends ModelParts {
    BodyModel(ModelBrush b, PlayerModel<AbstractClientPlayer> m) { super(b, m); }
    /** Pálpebra fecha e abre em quatro ticks, em ritmo próprio de cada um; age já traz a parte do quadro. */
    void blink(AbstractClientPlayer p, float age, int skin, EyeStyle style) {
        // Contínuo a cada quadro: a pálpebra desce e sobe em vez de estalar de tick em tick.
        float cycle = age + Math.floorMod(p.getUUID().hashCode(), 87);
        float at = cycle - 87 * (float) Math.floor(cycle / 87);
        // Um em cada quatro pisca duas vezes seguidas, como quem pisca para limpar o olho.
        boolean twice = Math.floorMod(p.getUUID().hashCode(), 4) == 0;
        if (at >= 4 && !(twice && at >= 7 && at < 10)) return;
        float closed = at < 1 ? at : at < 2.5f ? 1 : (4 - at) / 1.5f;
        if (twice && at >= 7 && at < 10) closed = at < 8 ? at - 7 : at < 9 ? 1 : 10 - at;
        closed = closed * closed * (3 - 2 * closed);
        if (closed <= 0.01f) return;
        for (int s = -1; s <= 1; s += 2) {
            // Olhos altos pedem pálpebra maior, senão sobra contorno em volta.
            boolean tall = style == EyeStyle.VIVO || style == EyeStyle.AFIADO;
            float w = tall ? 2.8f : 2.5f, x = s < 0 ? -3.05f : 3.05f - w, top = tall ? -5.05f : -4.55f;
            b.box(x, top, -4.08f, w, (-2.2f - top) * closed, 0.1f, dark(skin, 90));
            b.box(x, -2.75f, -4.12f, w, 0.4f, 0.1f, dark(skin, 40));
        }
    }

    /** Casca do Bioandroide e placas do Arcosiano. */
    void plates(RaceId race, int c1) {
        if (race == RaceId.BIOANDROIDE) {
            // Casca do peito em gomos e ombros arredondados.
            on(m.body, () -> {
                for (int i = 0; i < 3; i++) b.shade(-3 + i * 0.25f, 0.5f + i * 2.3f, -2.6f + i * 0.12f, 6 - i * 0.5f, 2.05f, 0.7f, mix(c1, 0xFFFFFF, 16), dark(c1, 74));
            });
            for (int s = -1; s <= 1; s += 2) { ModelPart arm = s < 0 ? m.rightArm : m.leftArm; ring(arm, s, -2.7f, -1.4f, 1.7f, 2.4f, light(c1), c1); ring(arm, s, -1.4f, 0.1f, 2.4f, 2.2f, c1, dark(c1, 78)); }
        } else if (race == RaceId.CLA_FREEZA) {
            // Ombros, antebraços e canelas com placas salientes. No braço, x=0 fica na articulação.
            arm(m.rightArm, -1, c1); arm(m.leftArm, 1, c1);
            on(m.body, () -> {
                plate(-3, 1, 6, 3.5f, c1); plate(-2, 5.5f, 4, 4, c1);
                b.shade(-1.1f, 0.4f, 1.9f, 2.2f, 7.6f, 0.6f, light(c1), dark(c1, 76));
            });
            for (ModelPart leg : new ModelPart[]{m.rightLeg, m.leftLeg}) on(leg, () -> b.box(-1.7f, 4.6f, -2.5f, 3.4f, 5, 0.7f, c1));
        }
    }

    void head(RaceTrait t, int c, int skin) {
        for (int s = -1; s <= 1; s += 2) switch (t) {
            case FAIXA_NA_TESTA -> {
                b.at(s * 0.7f, -5.6f, 5);
                b.rotate(0, 0, s * -16);
                b.chain(4, 1.8f, 0.8f, 0.6f, 22, false, 5, c, dark(c, 80), -6);
                b.end();
            }
            case ANTENAS_CURTAS -> { antenna(s, 3, 1.5f, 200, 22, c); ear(s, skin); }
            case ANTENAS_LONGAS -> { antenna(s, 6, 1.5f, 188, 17, c); ear(s, skin); }
            case CHIFRES_LATERAIS -> {
                b.at(s * 3.4f, -5.8f, -0.4f);
                b.chain(7, 1.4f, 1.3f, 0.12f, s * -98, true, 0, c, light(c), s * -6, s * -14, s * -18, s * -16, s * -10, s * -6);
                b.end();
            }
            case PENDAO_DUPLO -> {
                b.at(s * 2, -7.4f, 1);
                b.rotate(0, 0, s * 14);
                b.chain(8, 1.6f, 1.1f, 0.4f, 182, false, 3, c, dark(c, 90), -14, -22, -26);
                b.end();
            }
            case CRISTA_E_ASAS, FERRAO -> {
                // Coroa em V: duas pontas altas que saem da testa e abrem para fora.
                b.at(s * 2.2f, -7, -1.8f);
                b.rotate(0, 0, s * 16);
                b.chain(6, 1.4f, 1.7f, 0.25f, 186, false, 0, c, dark(c, 60), -5, -5, 4, 6);
                b.end();
                b.box(s < 0 ? -4.5f : 3.7f, -7, -2.6f, 0.8f, 5.4f, 4.6f, dark(c, 78));
            }
            default -> { }
        }
        switch (t) {
            case FAIXA_NA_TESTA -> {
                b.box(-4.75f, -6.9f, -4.8f, 9.5f, 1.5f, 0.6f, c); b.box(-4.75f, -6.9f, 4.2f, 9.5f, 1.5f, 0.6f, c);
                b.box(-4.8f, -6.9f, -4.75f, 0.6f, 1.5f, 9.5f, c); b.box(4.2f, -6.9f, -4.75f, 0.6f, 1.5f, 9.5f, c);
                b.box(-1, -7.1f, 4.6f, 2, 1.9f, 0.8f, dark(c, 78));
            }
            case CHIFRES_LATERAIS -> dome(mix(skin, c, 40), 0.35f);
            case CUPULA_LISA -> {
                dome(c, 0.5f);
                for (int s = -1; s <= 1; s += 2) { b.box(s < 0 ? -4.5f : 4, -4.8f, -0.9f, 0.5f, 2.2f, 2.2f, dark(c, 80)); b.box(s < 0 ? -4.6f : 4.1f, -4.3f, -0.4f, 0.5f, 1.2f, 1.2f, light(c)); }
            }
            case CRISTA_DE_PLACAS -> {
                dome(dark(c, 88), 0.3f);
                for (int i = 0; i < 5; i++) b.spike(0, -8, -3 + i * 1.7f, 0, 14 + i * 14, 0.7f, 1.2f, 2.6f + i * 0.55f, 8, i % 2 == 0 ? c : dark(c, 84));
            }
            case PENDAO -> {
                b.at(0, -7.2f, -0.6f);
                b.taper(2.4f, 2.4f, 2.4f, 2.4f, -1.4f, 0, c);
                b.chain(10, 1.9f, 2.1f, 0.6f, 186, false, 2.5f, c, dark(c, 92), -14, -20, -26, -26, -20, -12, -6, 4, 10);
                b.end();
            }
            case CRISTA_E_ASAS, FERRAO -> { b.box(-2.2f, -8.5f, -4.4f, 4.4f, 1.6f, 7, dark(c, 88)); b.box(-0.8f, -7.4f, -4.5f, 1.6f, 1.8f, 0.6f, dark(c, 78)); }
            default -> { }
        }
    }

    /** Placa brilhante no alto da cabeça, em dois degraus para parecer arredondada. */
    private void dome(int c, float rise) {
        b.box(-3.6f, -8.2f - rise, -4.3f, 7.2f, 2.2f + rise, 8.6f, c);
        b.box(-4.3f, -8.2f - rise, -3.4f, 8.6f, 2.2f + rise, 7, c);
        b.box(-2.8f, -8.7f - rise, -3, 5.6f, 0.6f, 6.2f, light(c));
        b.box(-2.2f, -8.8f - rise, -2.4f, 1.6f, 0.2f, 2.2f, mix(c, 0xFFFFFF, 60));
    }
    private void antenna(int side, int parts, float length, float start, float bend, int c) {
        b.at(side * 1.7f, -7.2f, -3.8f);
        b.rotate(0, 0, side * 9);
        b.taper(0.75f, 0.6f, 0.75f, 0.6f, -0.7f, 0.7f, dark(c, 90));
        b.chain(parts, length, 0.5f, 0.36f, start, false, 2, c, c, bend);
        // A ponta redonda refaz o caminho da haste para ficar no fim dela.
        for (int i = 0; i < parts; i++) { b.rotate(i == 0 ? start : bend, 0, b.sway(i, 2)); b.pose.translate(0, length / 16, 0); }
        b.taper(0.5f, 0.5f, 0.9f, 0.9f, -0.5f, 0.2f, light(c)); b.taper(0.9f, 0.9f, 0.5f, 0.5f, 0.2f, 1.2f, light(c));
        b.end();
    }
    /** Orelha comprida em ponta, com a parte de dentro mais escura. */
    private void ear(int side, int c) {
        b.at(side * 3.8f, -3.6f, 0.2f);
        b.rotate(18, 0, side * -122);
        b.taper(1.5f, 0.55f, 1.1f, 0.45f, 0, 2.2f, c); b.taper(1.1f, 0.45f, 0.1f, 0.1f, 2.2f, 5, dark(c, 94));
        b.box(-0.6f, 0.3f, -0.7f, 1.2f, 2.2f, 0.3f, mix(c, 0xC9707A, 45));
        b.end();
    }

    /** No tronco, y vai de 0 (ombros) a 12 (quadril) e z positivo é as costas. */
    void body(RaceTrait t, int c, int skin, boolean elytra, boolean cape) {
        switch (t) {
            case CAUDA_SOLTA -> {
                b.at(0, 10.6f, 1.8f);
                b.chain(13, 1.55f, 0.95f, 0.75f, 52, false, 4, c, dark(c, 76), 6, 8, 10, 12, 12, 10, 4, -8, -16, -20, -20, -14);
                b.end();
            }
            case CAUDA_NA_CINTURA -> {
                b.box(-4.7f, 9.3f, -2.9f, 9.4f, 1.9f, 0.9f, c); b.box(-4.7f, 9.3f, 2, 9.4f, 1.9f, 0.9f, c);
                b.box(-4.9f, 9.3f, -2.8f, 0.9f, 1.9f, 5.6f, dark(c, 92)); b.box(4, 9.3f, -2.8f, 0.9f, 1.9f, 5.6f, dark(c, 92));
                b.at(2.6f, 10.4f, -2.8f);
                b.chain(4, 1.2f, 0.9f, 0.5f, -14, false, 4, c, dark(c, 78), 10);
                b.end();
            }
            case CACHECOL -> {
                b.box(-4.5f, -1, -3.2f, 9, 2.4f, 1.2f, c); b.box(-4.5f, -1, 2, 9, 2.4f, 1.2f, c);
                b.box(-4.6f, -0.9f, -3, 1.1f, 1.6f, 6, dark(c, 90)); b.box(3.5f, -0.9f, -3, 1.1f, 1.6f, 6, dark(c, 90));
                // A capa balança por onde a ponta cairia: fica só a volta no pescoço.
                if (cape) return;
                b.at(2, 0.8f, 3);
                for (int i = 0; i < 6; i++) { b.rotate(i == 0 ? 14 : 4, 0, b.sway(i, 4)); b.box(-1.3f, 0, -0.3f, 2.6f, 2.1f, 0.6f, i % 2 == 0 ? c : dark(c, 90)); b.pose.translate(0, 2 / 16f, 0); }
                b.end();
            }
            case CHIFRES_LATERAIS, CUPULA_LISA, CRISTA_DE_PLACAS -> {
                b.at(0, 10.2f, 1.2f);
                b.chain(14, 1.9f, 2, 0.35f, 44, false, 3, skin, t == RaceTrait.CUPULA_LISA ? skin : dark(skin, 82), 8, 8, 7, 7, 6, 6, 6, 8, 10, 10);
                b.end();
            }
            case FERRAO -> {
                float[] turn = {46, 8, 10, 12, 14, 12, 8, 0, -10};
                b.at(0, 10.2f, 1.6f);
                b.chain(9, 1.9f, 1.5f, 0.8f, 46, false, 3, skin, 0x2B2622, 8, 10, 12, 14, 12, 8, 0, -10);
                for (int i = 0; i < turn.length; i++) { b.rotate(turn[i], 0, b.sway(i, 3)); b.pose.translate(0, 1.9f / 16, 0); }
                b.taper(1, 1, 0.05f, 0.05f, -0.2f, 3.4f, 0x2B2622);
                b.end();
            }
            case CRISTA_E_ASAS -> {
                if (elytra || cape) return;
                for (int s = -1; s <= 1; s += 2) {
                    // Asas de inseto: uma lâmina por lado, com nervura.
                    b.at(s * 1.2f, 1, 2.3f);
                    b.rotate(9, s * -16, s * (-12 - 2 * Mth.sin(b.time * 0.07f)));
                    b.at(s * 1.6f, 0, 0); b.taper(1.2f, 0.2f, 2.6f, 0.2f, 0, 7, 0x2F3130); b.taper(2.6f, 0.2f, 0.4f, 0.15f, 7, 17, 0x3B3E3C); b.end();
                    b.at(s * 1.2f, 0.4f, 0.25f); b.taper(0.3f, 0.2f, 0.15f, 0.1f, 0, 14, mix(c, 0x3B3E3C, 35)); b.end();
                    b.end();
                }
            }
            default -> { }
        }
    }
    /** Placa do peito em dois degraus, com o miolo mais claro. */
    private void plate(float x, float y, float w, float h, int c) {
        b.box(x, y, -2.3f, w, h, 0.4f, dark(c, 62));
        b.shade(x + 0.4f, y + 0.4f, -2.6f, w - 0.8f, h - 0.8f, 0.5f, mix(c, 0xFFFFFF, 32), dark(c, 86));
    }
    private void arm(ModelPart part, int side, int c) {
        on(part, () -> {
            b.at(side, 0, 0);
            b.taper(1.8f, 1.9f, 2.5f, 2.5f, -2.9f, -1.4f, light(c)); b.taper(2.5f, 2.5f, 2.35f, 2.4f, -1.4f, 1, c);
            b.box(side < 0 ? -2.5f : 1.9f, 4.4f, -1.7f, 0.6f, 4, 3.4f, c);
            b.end();
        });
    }
}
