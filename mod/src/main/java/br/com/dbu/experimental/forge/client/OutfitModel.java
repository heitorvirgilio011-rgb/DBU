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
/** Só a roupa em relevo: gola, mangas, faixa, calça, botas, armadura e capa. A parte pintada fica em OutfitPaint. */
final class OutfitModel extends ModelParts {
    private final OutfitStyle o;
    private final int c1, c2;
    OutfitModel(ModelBrush b, PlayerModel<AbstractClientPlayer> m, Appearance a, OutfitStyle o) {
        super(b, m);
        this.o = o; c1 = a.outfitPrimary().value(); c2 = a.outfitSecondary().value();
    }
    /** Peças do tronco e dos braços. */
    void torso(float walk) {
        if (o == OutfitStyle.ARMADURA_DE_BATALHA) on(m.body, () -> {
            for (int s = -1; s <= 1; s += 2) {
                b.at(s * 3.2f, 0.2f, 0);
                b.rotate(0, 0, s * -82);
                b.taper(1.2f, 2.9f, 1, 3.1f, 0, 4.2f, c2); b.taper(1, 3.1f, 0.5f, 2.6f, 4.2f, 6.4f, dark(c2, 86));
                b.end();
            }
            for (int s = -1; s <= 1; s += 2) {
                b.shade(s < 0 ? -3.8f : 0.12f, 0.9f, -2.95f, 3.68f, 3.7f, 0.95f, light(c2), dark(c2, 90));
                b.box(s * 2.9f - 0.9f, -0.35f, -2.5f, 1.8f, 1.3f, 5, dark(c2, 94));
                // Placa do quadril, aberta para fora.
                b.at(s * 3.9f, 8.8f, 0); b.rotate(0, 0, s * -16); b.blend(0.4f, 1.9f, 0.4f, 1.3f, 0, 3.6f, c2, dark(c2, 76)); b.end();
            }
            for (int i = 0; i < 3; i++) b.shade(-3.4f + i * 0.35f, 4.9f + i * 1.35f, -2.65f + i * 0.08f, 6.8f - i * 0.7f, 1.1f, 0.65f, dark(c2, 90), dark(c2, 68));
            b.shade(-3.7f, 0.9f, 2, 7.4f, 7.6f, 0.75f, c2, dark(c2, 78));
        });
        if (o == OutfitStyle.ARMADURA_COM_BORDA) { on(m.body, this::trimmed); for (int s = -1; s <= 1; s += 2) {
            ModelPart arm = s < 0 ? m.rightArm : m.leftArm;
            ring(arm, s, 4.7f, 5.4f, 2.4f, 2.4f, TRIM, TRIM); ring(arm, s, 5.4f, 8.6f, 2.22f, 2.22f, c1, dark(c1, 84)); ring(arm, s, 8.6f, 9.3f, 2.4f, 2.4f, TRIM, TRIM);
        } }
        else if (o == OutfitStyle.ARMADURA_DE_BATALHA) for (int s = -1; s <= 1; s += 2) {
            ModelPart arm = s < 0 ? m.rightArm : m.leftArm;
            ring(arm, s, 4.4f, 6, 2.55f, 2.25f, light(c2), c2); ring(arm, s, 6, 9.4f, 2.18f, 2.18f, c2, dark(c2, 84));
        }
        else if (kimono(o)) for (int s = -1; s <= 1; s += 2) {
            ModelPart arm = s < 0 ? m.rightArm : m.leftArm;
            ring(arm, s, -2.12f, 1.9f, 2.12f, 2.6f, c1, dark(c1, 80)); ring(arm, s, 5.9f, 8.6f, 2.1f, 2.1f, dark(c2, 92), dark(c2, 70));
        }
        else if (o == OutfitStyle.CALCA_E_BRACELETES) for (int s = -1; s <= 1; s += 2) {
            ModelPart arm = s < 0 ? m.rightArm : m.leftArm;
            ring(arm, s, 4.5f, 5.2f, 2.35f, 2.35f, 0xE0A02E, 0xB87E20); ring(arm, s, 5.2f, 8.2f, 2.2f, 2.2f, c2, c2); ring(arm, s, 8.2f, 8.9f, 2.35f, 2.35f, 0xE0A02E, 0xB87E20);
        }
        else if (o == OutfitStyle.OMBREIRAS_DE_GOMOS) {
            for (int s = -1; s <= 1; s += 2) ring(s < 0 ? m.rightArm : m.leftArm, s, 5, 8.6f, 2.25f, 2.25f, c2, dark(c2, 74));
            on(m.body, () -> pads(b, c2, c2));
        }
        else if (o == OutfitStyle.COLETE_ABERTO) for (int s = -1; s <= 1; s += 2) ring(s < 0 ? m.rightArm : m.leftArm, s, 5.9f, 8.6f, 2.1f, 2.1f, dark(c2, 92), dark(c2, 70));
        // Gola cruzada do quimono e frentes do colete, em relevo.
        if (kimono(o)) on(m.body, () -> {
            for (int s = -1; s <= 1; s += 2) { b.at(s * 3, -0.15f, -2.2f); b.rotate(0, 0, s * 29); b.blend(0.62f, 0.32f, 0.5f, 0.32f, 0, 6.3f, dark(c1, 84), dark(c1, 62)); b.end(); }
        });
        else if (o == OutfitStyle.COLETE_ABERTO) on(m.body, () -> {
            b.shade(-4.3f, -0.2f, 1.9f, 8.6f, 7.7f, 0.5f, c2, dark(c2, 76));
            for (int s = -1; s <= 1; s += 2) {
                b.shade(s < 0 ? -4.3f : 2.4f, -0.2f, -2.4f, 1.9f, 7.7f, 0.5f, c2, dark(c2, 76));
                b.box(s < 0 ? -4.3f : 2.4f, -0.3f, -2, 1.9f, 0.5f, 4, dark(c2, 92));
            }
        });
        if (o == OutfitStyle.CAPA_COM_OMBREIRAS) on(m.body, () -> {
            b.box(-4.4f, -1.2f, -3, 8.8f, 2.2f, 6, c2);
            for (int s = -1; s <= 1; s += 2) { b.at(s * 4, 0, 0); b.rotate(0, 0, s * -80); b.taper(1.3f, 3.2f, 1.2f, 3.3f, 0, 3.6f, c2); b.taper(1.2f, 3.3f, 0.6f, 2.4f, 3.6f, 5.8f, dark(c2, 90)); b.end(); }
            b.at(0, 0.4f, 2.7f);
            for (int i = 0; i < 6; i++) { b.rotate(i == 0 ? 5 + walk * 34 : -walk * 3, 0, 0); b.blend(4.4f + i * 0.35f, 0.3f, 4.75f + i * 0.35f, 0.3f, 0, 3.3f, dark(c2, 100 - i * 5), dark(c2, 95 - i * 5)); b.pose.translate(0, 3.2f / 16, 0); }
            b.end();
        });
    }
    static final int TRIM = 0xE9EDF3, STONE = 0x2FB45C, CLOTH = 0x86BE4E;
    /** Peitoral com borda branca, alças que passam do ombro, pedra no meio e pano amarrado na cintura. */
    private void trimmed() {
        b.shade(-4.4f, 0, -2.75f, 8.8f, 7.4f, 5.5f, light(c1), dark(c1, 84));
        b.box(-4.6f, 7.3f, -2.95f, 9.2f, 0.75f, 5.9f, TRIM);
        for (int s = -1; s <= 1; s += 2) {
            b.box(s < 0 ? -5.5f : 2.5f, -0.9f, -2.95f, 3, 1.9f, 5.9f, c1); b.box(s < 0 ? -6.1f : 5.5f, -1.05f, -3.1f, 0.6f, 2.3f, 6.2f, TRIM);
            b.box(s < 0 ? -2.7f : 2.1f, -0.7f, -3.1f, 0.6f, 2.5f, 0.6f, TRIM);
            b.box(s < 0 ? -3.7f : 1.5f, 2.6f, -3, 2.2f, 1.6f, 0.4f, light(light(c1)));
        }
        b.box(-2.7f, 1.3f, -3.1f, 5.4f, 0.6f, 0.6f, TRIM);
        b.box(-1.4f, 3.4f, -3.25f, 2.8f, 1.6f, 0.7f, STONE); b.box(-0.9f, 2.8f, -3.2f, 1.8f, 2.8f, 0.7f, dark(STONE, 84)); b.box(-0.9f, 3.6f, -3.45f, 0.9f, 0.8f, 0.3f, light(light(STONE)));
        b.shade(-4.45f, 8.1f, -2.6f, 8.9f, 2.6f, 5.2f, CLOTH, dark(CLOTH, 80));
        b.box(-1.9f, 9.9f, -2.95f, 1.8f, 3.4f, 0.5f, dark(CLOTH, 92)); b.box(0.2f, 9.9f, -2.9f, 1.5f, 2.5f, 0.5f, CLOTH);
    }
    /** Ombreiras largas: gola e quatro gomos por lado, que descem para fora. */
    static void pads(ModelBrush b, int collar, int rib) {
        b.box(-3.5f, -0.7f, -3.1f, 7, 1.2f, 6.2f, collar);
        for (int s = -1; s <= 1; s += 2) for (int i = 0; i < 4; i++) {
            float x = 4.3f + i * 1.9f, deep = (i % 2 == 0 ? 4 : 3.6f) - i * 0.2f;
            b.box(s < 0 ? -x - 1.9f : x, (i % 2 == 0 ? -2.9f : -2.5f) + i * 0.28f, -deep, 1.9f, (i % 2 == 0 ? 4 : 3.3f) - i * 0.25f, deep * 2, i % 2 == 0 ? rib : dark(rib, 72));
        }
    }
    /** Faixa da cintura, com nó e pontas que acompanham o passo. */
    void sash(float walk, boolean covered) {
        if (o == OutfitStyle.ARMADURA_DE_BATALHA || o == OutfitStyle.ARMADURA_COM_BORDA) return;
        boolean old = o.code() <= 5;
        int c = old ? dark(c2, 84) : c2;
        on(m.body, () -> {
            if (!covered) b.shade(-4.3f, 8.6f, -2.35f, 8.6f, 1.6f, 4.7f, c, dark(c, 78));
            if (!kimono(o)) return;
            b.shade(-1.9f, 8.3f, -3, 1.8f, 2, 0.8f, light(c), dark(c, 84));
            for (int i = 0; i < 2; i++) {
                b.at(-1.4f + i * 0.9f, 9.9f, -2.7f);
                b.rotate(-4 - walk * 16 + b.sway(i, 3), 0, i == 0 ? 9 : -7);
                b.blend(0.5f, 0.22f, 0.75f, 0.22f, 0, 3.6f + i, c, dark(c, 74));
                b.end();
            }
        });
    }
    void legs(boolean cloth, boolean boots) {
        for (int s = -1; s <= 1; s += 2) {
            ModelPart leg = s < 0 ? m.rightLeg : m.leftLeg;
            if (kimono(o)) {
                if (cloth) trouser(leg, s, 3.5f, 8.9f, 2.04f, 2.45f, c1, dark(c1, 78));
                if (boots) boot(leg, 8.6f, dark(c2, 84));
            } else if (o == OutfitStyle.ARMADURA_COM_BORDA) {
                if (cloth) trouser(leg, s, 1.5f, 9.4f, 2.04f, 2.45f, c2, dark(c2, 80));
                if (boots) { ring(leg, 0, 8.9f, 9.7f, 2.5f, 2.5f, TRIM, TRIM); boot(leg, 9.6f, dark(c1, 88)); }
            } else if (o == OutfitStyle.OMBREIRAS_DE_GOMOS) {
                if (boots) { ring(leg, 0, 7.8f, 10, 2.3f, 2.3f, c2, dark(c2, 80)); boot(leg, 9.9f, dark(c2, 66)); }
            } else if (o == OutfitStyle.COLETE_ABERTO || o == OutfitStyle.CALCA_E_BRACELETES) {
                // Calça bufante presa no tornozelo.
                if (cloth) { trouser(leg, s, 1.5f, 7.6f, 2.04f, 2.7f, c1, dark(c1, 90)); trouser(leg, s, 7.6f, 9.6f, 2.7f, 2.2f, dark(c1, 90), dark(c1, 68)); }
                if (boots) { ring(leg, 0, 9.5f, 10.4f, 2.3f, 2.3f, c2, dark(c2, 84)); boot(leg, 10.4f, dark(c2, 66)); }
            } else if (o == OutfitStyle.ARMADURA_DE_BATALHA) {
                if (boots) { ring(leg, 0, 7.3f, 8.3f, 2.5f, 2.3f, light(c2), c2); boot(leg, 8.3f, dark(c2, 92)); }
            } else if (boots) boot(leg, 9.9f, dark(c2, 58));
        }
    }
    /** Cano, bico e sola. */
    private void boot(ModelPart leg, float from, int c) {
        ring(leg, 0, from, 11.3f, 2.2f, 2.15f, c, dark(c, 84));
        on(leg, () -> {
            b.shade(-1.95f, 10.2f, -3, 3.9f, 1.2f, 1.2f, light(c), dark(c, 88));
            b.box(-2.2f, 11.3f, -3.1f, 4.4f, 0.72f, 5.3f, dark(c, 48));
        });
    }
    /** Perna de calça larga: abre só para fora, com a costura de dentro escura para as duas pernas não virarem saia. */
    private void trouser(ModelPart leg, int side, float from, float to, float w0, float w1, int c, int end) {
        on(leg, () -> {
            b.at(side * 0.38f, 0, 0);
            b.blend(w0 - 0.3f, w0, w1 - 0.38f, w1, from, to, c, end);
            b.end();
            b.at(side * -1.72f, 0, 0);
            b.blend(0.2f, w0 + 0.05f, 0.2f, w1 + 0.05f, from, to, dark(c, 66), dark(end, 60));
            b.end();
        });
    }
    private static boolean kimono(OutfitStyle o) { return o == OutfitStyle.QUIMONO_DE_TREINO || o == OutfitStyle.CAPA_COM_OMBREIRAS; }
}
