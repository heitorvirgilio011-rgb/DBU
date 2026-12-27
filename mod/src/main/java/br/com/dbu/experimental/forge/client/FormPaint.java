package br.com.dbu.experimental.forge.client;

import br.com.dbu.experimental.core.RaceId;
import br.com.dbu.experimental.core.custom.*;
import br.com.dbu.experimental.core.form.FormCatalog;
import com.mojang.blaze3d.platform.NativeImage;

import static br.com.dbu.experimental.forge.client.ModelBrush.dark;
import static br.com.dbu.experimental.forge.client.ModelBrush.light;
import static br.com.dbu.experimental.forge.client.ModelBrush.mix;
/** Marcas das formas de poder, por cima de tudo. */
final class FormPaint extends LookPaper {
    private final String form;
    FormPaint(NativeImage img, Appearance a, RaceId race, String form) { super(img, a, race); this.form = form; }
    @Override void paint() {
        if (form.equals(FormCatalog.RAIZ_DE_BASALTO.id())) basalt();
        if (form.equals(FormCatalog.VEU_DE_MONCAO.id())) monsoon();
    }
    /** Placas irregulares nos antebraços e canelas; o ombro direito é coberto, o esquerdo não. */
    private void basalt() {
        Paint plates = (f, x, y) -> f == Face.TOP || f == Face.BOTTOM || y < 5 || (x * 5 + y * 3 + f.ordinal()) % 7 == 0 ? -1
            : (x + y) % 5 == 0 ? 0xB5552E : (x + y * 2) % 3 == 0 ? 0x2B2A2E : 0x3D3B40;
        coarse(40, 32, 4, 12, 4, (f, x, y) -> f == Face.TOP || y < 3 && f != Face.BOTTOM ? 0x3D3B40 : plates.at(f, x, y));
        coarse(48, 48, 4, 12, 4, plates);
        coarse(0, 32, 4, 12, 4, plates); coarse(0, 48, 4, 12, 4, plates);
    }
    /** Faixa única de névoa, do ombro esquerdo ao quadril direito. */
    private void monsoon() {
        coarse(16, 32, 8, 12, 4, (f, x, y) -> {
            if (f == Face.TOP) return x > 4 ? 0xDDEBEE : -1;
            int d = f == Face.FRONT ? 7 - x - y * 2 / 3 : f == Face.BACK ? x - y * 2 / 3 : 9;
            return Math.abs(d) <= 1 ? (y % 3 == 0 ? 0xA9C8D2 : 0xDDEBEE) : -1;
        });
        coarse(48, 48, 4, 12, 4, (f, x, y) -> f == Face.TOP || y < 2 && f != Face.BOTTOM ? 0xDDEBEE : -1);
    }
}
