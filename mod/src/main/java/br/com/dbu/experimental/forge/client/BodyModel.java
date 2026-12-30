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
    /** kind null: transformado, sem a couraça da primeira forma. */
    void plates(RaceId race, int c1, int c2, RaceTrait kind) {
        if (race == RaceId.BIOANDROIDE) {
            // Casca do peito em gomos e ombros arredondados.
            on(m.body, () -> {
                for (int i = 0; i < 3; i++) b.shade(-3 + i * 0.25f, 0.5f + i * 2.3f, -2.6f + i * 0.12f, 6 - i * 0.5f, 2.05f, 0.7f, mix(c1, 0xFFFFFF, 16), dark(c1, 74));
            });
            for (int s = -1; s <= 1; s += 2) { ModelPart arm = s < 0 ? m.rightArm : m.leftArm; ring(arm, s, -2.7f, -1.4f, 1.7f, 2.4f, light(c1), c1); ring(arm, s, -1.4f, 0.1f, 2.4f, 2.2f, c1, dark(c1, 78)); }
        } else if (kind == RaceTrait.COURACA_E_CHIFRES) {
            armor(c1, c2);
        } else if (race == RaceId.CLA_FREEZA) {
            // Só os ombros saltam; peito, costas e canelas estão pintados em BodyPaint.
            arm(m.rightArm, -1, c1); arm(m.leftArm, 1, c1);
        }
    }

    void head(RaceTrait t, int c, int skin) {
        b.grain = Grain.SHELL;
        for (int s = -1; s <= 1; s += 2) switch (t) {
            case FAIXA_NA_TESTA -> {
                // Pontas de pano que voam atrás da cabeça.
                b.grain = Grain.PLAIN;
                b.at(s * 0.7f, -5.6f, 5);
                b.rotate(0, 0, s * -16);
                for (int i = 0; i < 5; i++) { b.rotate(i == 0 ? 24 + Math.max(0, -b.nod()) * 3 : -4 + b.sway(i, 4), 0, b.tilt() / 4 + b.sway(i + s, 5)); b.shade(-0.95f, 0, -0.18f, 1.9f, 1.7f, 0.36f, i % 2 == 0 ? c : dark(c, 90), dark(c, 84)); b.pose.translate(0, 1.6f / 16, 0); }
                b.end();
            }
            case ANTENAS_CURTAS -> { antenna(s, c, 0.95f, 206, 10, 16, 20, 20); ear(s, skin); }
            case ANTENAS_LONGAS -> { antenna(s, c, 1.4f, 202, -2, -8, -13, -17, -18, -18, -16); ear(s, skin); }
            case COURACA_E_CHIFRES -> {
                // Chifres curtos e retos, um degrau mais fino na ponta.
                b.at(s * 3.3f, -7.6f, -0.6f); b.rotate(0, 0, s * 12);
                b.box(-1.35f, -3.4f, -1.35f, 2.7f, 3.4f, 2.7f, 0x1B191F); b.box(-0.95f + s * -0.3f, -5.6f, -0.95f, 1.9f, 2.3f, 1.9f, 0x2A2730);
                b.end();
            }
            case CHIFRES_LATERAIS -> {
                b.at(s * 3.4f, -5.8f, -0.4f);
                b.chain(7, 1.4f, 1.45f, 0.12f, s * -98, true, 0, c, light(c), s * -6, s * -14, s * -18, s * -16, s * -10, s * -6);
                b.end();
            }
            case PENDAO_DUPLO -> { b.at(s * 2, -7.4f, 1); b.rotate(0, 0, s * 14); b.tendril(9, 1.5f, 1.25f, 0.4f, 182, c, dark(c, 88), -12, -20, -24, -24, -16); b.end(); }
            case CRISTA_E_ASAS, FERRAO -> {
                // Coroa em V: duas pontas altas que saem da testa e abrem para fora.
                b.at(s * 2.2f, -7, -1.8f);
                b.rotate(0, 0, s * 16);
                b.chain(6, 1.45f, 1.8f, 0.2f, 186, false, 0, c, dark(c, 60), -5, -5, 4, 6);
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
            case CHIFRES_LATERAIS -> dome(mix(skin, c, 40), 0.2f);
            case COURACA_E_CHIFRES -> dome(c, 0.1f);
            case CUPULA_LISA -> {
                dome(c, 0.5f);
                for (int s = -1; s <= 1; s += 2) { b.at(s * 3.9f, -3.7f, 0.2f); b.rotate(0, 0, s * -90); b.loft(dark(c, 84), light(c), 0, 1.3f, 1.3f, 0.45f, 1.25f, 1.25f, 0.8f, 0.7f, 0.7f, 0.85f, 0, 0); b.end(); }
            }
            case CRISTA_DE_PLACAS -> {
                dome(dark(c, 88), 0.2f);
                for (int i = 0; i < 5; i++) b.lock(0, -8.6f, -3 + i * 1.7f, 0, 14 + i * 14, 0.8f, 1.3f, 2.8f + i * 0.6f, 14, i % 2 == 0 ? c : dark(c, 88));
            }
            case CORPO_FORTE -> {
                b.at(0, -7.2f, -0.2f); b.rotate(-10, 0, 10); b.tendril(8, 1.5f, 2.1f, 0.6f, 184, c, dark(c, 88), -8, -20, -30, -30, -22, -10, 4); b.end();
                for (int s = -1; s <= 1; s += 2) smallEar(s, skin);
            }
            case TOPETE_E_ORELHAS -> {
                b.grain = Grain.PLAIN;
                // Cobre o alto, as laterais e a nuca, em degraus de tom.
                b.box(-4.5f, -9, -4.5f, 9, 2, 9, dark(c, 92)); b.box(-4.55f, -7.1f, 0.4f, 9.1f, 5.6f, 4.2f, dark(c, 82));
                for (int s = -1; s <= 1; s += 2) { b.box(s < 0 ? -4.6f : 3.7f, -7.1f, -4.4f, 0.9f, 3, 4.9f, dark(c, 88)); b.box(s < 0 ? -4.6f : 3.7f, -4.1f, -3, 0.9f, 2.2f, 3.5f, dark(c, 78)); }
                // Mechas grandes: uma cai na frente do rosto, as outras pendem dos lados e levantam atrás.
                b.lock(-0.3f, -9.2f, -4.7f, 166, -7, 1.3f, 0.9f, 4.9f, 0, mix(c, 0xFFFFFF, 34), 0, 0.2f);
                b.lock(-2.4f, -9.2f, -4.2f, 228, -5, 1.7f, 1.1f, 6.2f, 0, mix(c, 0xFFFFFF, 12), 0, 0.2f);
                b.lock(-3.4f, -9, 0.4f, -50, 0, 2.1f, 2, 8.4f, 0, c, 165, 0.25f); b.lock(3.2f, -9, -0.6f, 40, -4, 2.1f, 2, 9, 0, mix(c, 0xFFFFFF, 22), 175, 0.25f);
                b.lock(-0.6f, -9, 0.6f, -12, 4, 2.3f, 2, 5.6f, 0, mix(c, 0xFFFFFF, 26), 40, 0.3f); b.lock(1.2f, -8.8f, 2.6f, 10, 44, 2.6f, 2, 8, 95, dark(c, 92), 0, 0.3f); b.lock(-2.4f, -7.6f, 3.6f, -14, 78, 2.2f, 1.7f, 6.4f, 26, dark(c, 86), 0, 0.3f);
                b.grain = Grain.SHELL;
                for (int s = -1; s <= 1; s += 2) smallEar(s, skin);
            }
            case PENDAO -> { b.at(0, -7.2f, -0.6f); b.tendril(13, 1.6f, 2.5f, 0.55f, 186, c, dark(c, 90), -8, -13, -18, -22, -24, -22, -17, -11, -5, 2, 8, 10); b.end(); }
            case CRISTA_E_ASAS, FERRAO -> { b.box(-2.2f, -8.5f, -4.4f, 4.4f, 1.6f, 7, dark(c, 88)); b.box(-0.8f, -7.4f, -4.5f, 1.6f, 1.8f, 0.6f, dark(c, 78)); }
            default -> { }
        }
        b.grain = Grain.PLAIN;
    }

    /** Placa arredondada e brilhante que cobre o alto da cabeça. */
    private void dome(int c, float rise) {
        b.loft(dark(c, 88), mix(c, 0xFFFFFF, 14), -6.1f, 4.4f, 4.4f, -7.3f, 4.5f, 4.5f, -8.2f - rise * 0.4f, 4.3f, 4.3f, -8.8f - rise, 3.7f, 3.7f, -9.2f - rise, 2.6f, 2.6f, -9.4f - rise, 1.2f, 1.2f, -9.42f - rise, 0, 0);
    }
    /** Haste fina que nasce na testa, curva e termina em botão; balança com o passo e com o giro da cabeça. */
    private void antenna(int side, int c, float length, float start, float... bends) {
        int n = bends.length + 1;
        float[] back = new float[n], out = new float[n];
        for (int i = 0; i < n; i++) { back[i] = (i == 0 ? start : bends[i - 1]) - b.nod() * 1.6f / n; out[i] = (i == 0 ? side * 17 : side * -2) + b.tilt() * 1.4f / n; }
        b.at(side * 1.6f, -7, -3.7f);
        b.tube(length, back, out, s -> 0.62f - 0.22f * Math.min(1, s * 2.5f), dark(c, 94), light(c),
            () -> b.loft(c, light(c), -0.5f, 0.35f, 0.35f, 0, 0.72f, 0.72f, 0.6f, 0.85f, 0.85f, 1.1f, 0.6f, 0.6f, 1.35f, 0, 0));
        b.end();
    }
    /** Orelha comprida em ponta, com a parte de dentro rosada. */
    private void ear(int side, int c) {
        b.grain = Grain.PLAIN;
        b.at(side * 3.7f, -3.4f, 0.2f);
        b.rotate(18, 0, side * -122);
        b.leaf(1.5f, 0.55f, 5, -16, c, dark(c, 94));
        b.at(0, 0.6f, -0.42f); b.leaf(0.8f, 0.24f, 3.1f, -10, mix(c, 0xC9707A, 55), mix(c, 0xC9707A, 30)); b.end();
        b.end();
        b.grain = Grain.SHELL;
    }

    private void smallEar(int side, int c) {
        b.at(side * 3.8f, -3.6f, 0.4f); b.rotate(14, 0, side * -128); b.leaf(1.6f, 0.5f, 4.6f, -10, mix(c, 0xFFFFFF, 14), mix(c, 0xFFFFFF, 26)); b.end();
    }
    /** Couraça da primeira forma do Arcosiano: peito branco com emblema e ombros largos em gomos. */
    private void armor(int emblem, int rib) {
        on(m.body, () -> {
            b.box(-4.4f, 0.1f, -2.7f, 8.8f, 5.4f, 5.4f, 0xEDEAF2);
            b.box(-3.6f, 0.9f, -3, 2.4f, 1.5f, 0.5f, emblem); b.box(1.2f, 0.9f, -3, 2.4f, 1.5f, 0.5f, emblem);
            b.box(-1.9f, 2.6f, -3, 3.8f, 1.5f, 0.5f, emblem); b.box(-1, 4.1f, -3, 2, 1.2f, 0.5f, emblem);
            OutfitModel.pads(b, 0xD9D5E2, rib);
        });
    }

    /** No tronco, y vai de 0 (ombros) a 12 (quadril) e z positivo é as costas. */
    void body(RaceTrait t, int c, int skin, boolean elytra, boolean cape) {
        switch (t) {
            case CAUDA_SOLTA, CAUDA_CURTA -> {
                b.grain = Grain.FUR;
                float puff = b.sway == null ? 1 : b.sway.puff();
                b.at(0, 10.4f, 1.7f);
                // Tufo de pelo na raiz, para a cauda não parecer encaixada.
                b.box(-1.7f, -1.3f, -0.5f, 3.4f, 2.6f, 1.3f, dark(c, 78));
                boolean half = t == RaceTrait.CAUDA_CURTA;
                float thick = half ? puff * 0.86f : puff;
                tail(Sway.Tail.PELUDA, half ? 12 : 18, 1.5f, s -> thick * (1 + 0.22f * Mth.sin(Mth.PI * s)), c, dark(c, 74), this::fur, () -> brushTip(1.05f * thick, dark(c, 74)));
                b.end();
            }
            case CAUDA_NA_CINTURA, CAUDA_PRESA -> {
                b.grain = Grain.FUR;
                b.loft(c, dark(c, 84), 9, 4.15f, 2.15f, 9.35f, 4.75f, 2.75f, 10.1f, 4.98f, 2.98f, 10.85f, 4.75f, 2.75f, 11.2f, 4.15f, 2.15f);
                b.at(2.6f, 10.3f, -2.7f);
                tail(Sway.Tail.CINTURA, 8, 1.1f, s -> 0.95f, c, dark(c, 74), this::fur, () -> brushTip(0.85f, dark(c, 74)));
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
            case CHIFRES_LATERAIS, COURACA_E_CHIFRES, CUPULA_LISA, CRISTA_DE_PLACAS -> {
                b.grain = Grain.SHELL;
                b.at(0, 10, 1);
                tail(Sway.Tail.GROSSA, 16, 1.75f, s -> 2.15f * (float) Math.pow(1 - s, 0.8) + 0.34f, skin, t == RaceTrait.CUPULA_LISA ? skin : dark(skin, 82),
                    // Gomos: anel saliente em cada junta e uma placa por cima que vai sumindo; quem tem couraça usa a cor dela.
                    (i, s, r, len, tone) -> {
                        b.taper(r + 0.22f, r + 0.22f, r + 0.22f, r + 0.22f, len - 0.75f, len, dark(tone, 86));
                        if (s < 0.75f && t != RaceTrait.CUPULA_LISA) b.box(-r * 0.55f, 0.35f, r - 0.1f, r * 1.1f, len - 1.4f, 0.5f, c);
                    }, () -> { int e = t == RaceTrait.CUPULA_LISA ? skin : dark(skin, 82); b.taper(0.42f, 0.42f, 0.42f, 0.42f, -0.2f, 1.1f, e); b.taper(0.22f, 0.22f, 0.22f, 0.22f, 1, 2, e); });
                b.end();
            }
            case FERRAO -> {
                b.grain = Grain.SHELL;
                b.at(0, 10, 1.4f);
                tail(Sway.Tail.FERRAO, 14, 1.6f, s -> 1.75f - 0.85f * s, skin, 0x2B2622,
                    (i, s, r, len, tone) -> {
                        b.taper(r + 0.2f, r + 0.2f, r + 0.2f, r + 0.2f, len - 0.7f, len, dark(tone, 72));
                        // Pintas do corpo continuam na cauda, trocando de lado.
                        if (s < 0.8f) { b.box(i % 2 == 0 ? -r * 0.7f : 0.1f, 0.5f, r - 0.1f, r * 0.7f, 1, 0.25f, dark(c, 80)); b.box(i % 2 == 0 ? r - 0.1f : -r - 0.15f, 1.1f, -r * 0.5f, 0.25f, 1, r * 0.8f, dark(c, 80)); }
                    },
                    // Bulbo em degraus e agulha comprida.
                    () -> {
                        b.taper(1.15f, 1.15f, 1.15f, 1.15f, -0.4f, 0.6f, 0x3A332C); b.taper(1.6f, 1.6f, 1.6f, 1.6f, 0.5f, 2.3f, 0x2B2622); b.taper(1.1f, 1.1f, 1.1f, 1.1f, 2.2f, 3.3f, 0x231E1A);
                        b.taper(0.65f, 0.65f, 0.65f, 0.65f, 3.2f, 4.7f, 0x17130F); b.taper(0.3f, 0.3f, 0.3f, 0.3f, 4.6f, 6.6f, 0x4A4038);
                    });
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
        b.grain = Grain.PLAIN;
    }
    /** Ombreira redonda do Arcosiano. */
    private void arm(ModelPart part, int side, int c) {
        on(part, () -> {
            b.grain = Grain.SHELL;
            b.at(side, 0, 0);
            b.loft(dark(c, 84), light(c), 0.5f, 2.2f, 2.2f, 0.1f, 2.7f, 2.7f, -1.3f, 2.75f, 2.75f, -2.3f, 2.35f, 2.35f, -2.8f, 1.4f, 1.4f, -2.9f, 0, 0);
            b.end();
            b.grain = Grain.PLAIN;
        });
    }
    /** Pelo: em cada bloco, tufos que passam da borda para trás e para os lados, alternados. */
    private void fur(int i, float s, float r, float len, int c) {
        // Tufos baixos e alternados: quebram a borda reta sem parecer uma placa.
        float out = 0.24f, w = r * 0.5f;
        int soft = dark(c, 94);
        if (i % 2 == 0) { b.box(-w * 1.3f, len * 0.4f, r - 0.1f, w * 1.6f, len * 0.5f, out + 0.1f, soft); b.box(-r - out, len * 0.55f, -w, out + 0.1f, len * 0.5f, w * 1.6f, soft); }
        else { b.box(-w * 0.3f, len * 0.4f, -r - out, w * 1.6f, len * 0.5f, out + 0.1f, soft); b.box(r - 0.1f, len * 0.55f, -w * 0.6f, out + 0.1f, len * 0.5f, w * 1.6f, soft); }
    }
    /** Ponta da cauda peluda: engorda um pouco e fecha em bico. */
    private void brushTip(float r, int c) {
        b.taper(r * 1.12f, r * 1.12f, r * 1.12f, r * 1.12f, -0.6f, 1.2f, c); b.taper(r * 0.8f, r * 0.8f, r * 0.8f, r * 0.8f, 1.1f, 2.3f, dark(c, 92)); b.taper(r * 0.42f, r * 0.42f, r * 0.42f, r * 0.42f, 2.2f, 3.3f, dark(c, 84));
    }
    private void tail(Sway.Tail kind, int parts, float length, ModelBrush.Along radius, int c, int tip, ModelBrush.Dress dress, Runnable end) {
        float[][] turn = b.sway == null ? new float[2][parts] : b.sway.curve(kind, parts);
        b.tube(length, turn[0], turn[1], radius, c, tip, dress, end);
    }
}
