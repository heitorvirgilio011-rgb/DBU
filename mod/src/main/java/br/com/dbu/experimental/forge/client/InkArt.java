package br.com.dbu.experimental.forge.client;

import br.com.dbu.experimental.core.RaceId;
import br.com.dbu.experimental.core.custom.*;
import br.com.dbu.experimental.core.form.FormShape;
import com.mojang.blaze3d.platform.NativeImage;

import static br.com.dbu.experimental.forge.client.InkCanvas.oval;
import static br.com.dbu.experimental.forge.client.ModelBrush.dark;
import static br.com.dbu.experimental.forge.client.ModelBrush.mix;

/** Traço de anime do corpo e do rosto, por cima da cor chapada de BodyPaint e FacePaint. Desenho próprio do mod. shape null = sem forma. */
final class InkArt extends LookPaper {
    private final FormShape shape;
    InkArt(NativeImage img, Appearance a, RaceId race, FormShape shape) { super(img, a, race); this.shape = shape; }
    @Override void paint() { if (!flat()) body(); if (eyeStyle == EyeStyle.DA_RACA || eyeStyle == EyeStyle.CICATRIZ) face(); }

    // ---- corpo ----

    /** As quatro faces de um membro: de fora, frente, de dentro e costas. O lado esquerdo é o espelho do direito. */
    private InkCanvas[] limb(int u, int v, boolean left) {
        int[] at = left ? new int[]{8, 4, 0, 12} : new int[]{0, 4, 8, 12};
        InkCanvas[] c = new InkCanvas[4];
        for (int i = 0; i < 4; i++) c[i] = new InkCanvas(img, u + at[i], v + 4, 4, 12, left);
        for (InkCanvas f : c) { f.weight = 0.62f; f.soft = true; }
        return c;
    }
    private void body() {
        boolean soft = race == RaceId.MAJIN && shape == null && kind == RaceTrait.PENDAO_DUPLO, shell = race == RaceId.BIOANDROIDE;
        InkCanvas front = new InkCanvas(img, 20, 20, 8, 12, false), back = new InkCanvas(img, 32, 20, 8, 12, false);
        front.weight = back.weight = 0.68f; front.soft = back.soft = true;
        if (race == RaceId.NAMEKUSEIJIN) front.fill(mix(0xD9877C, skin, 12), 0.1f, 1.5f, 5.2f, 4, 4.9f, 6.5f, 5.2f, 6.1f, 7, 6.2f, 9, 1.8f, 9, 1.9f, 7);
        if (race == RaceId.CLA_FREEZA) front.fill(plate(), 0.12f, 2.7f, 5.1f, 4, 4.8f, 5.3f, 5.1f, 5.6f, 6, 4.7f, 7, 3.3f, 7, 2.4f, 6);
        if (shell) { spots(front, 3); spots(back, 5); }
        front.borders(); back.borders();
        if (soft) belly(front); else if (!shell) chest(front);
        if (race != RaceId.CLA_FREEZA) abs(front, soft);
        if (!shell) spine(back);
        front.done(); back.done();
        for (int s = 0; s < 2; s++) { arm(limb(s == 0 ? 40 : 32, s == 0 ? 16 : 48, s == 1), soft); leg(limb(s == 0 ? 0 : 16, s == 0 ? 16 : 48, s == 1)); }
    }
    /** Cor das placas do Arcosiano como BodyPaint as pintou: vem do próprio desenho, sob a gema do peito. */
    private int plate() { return new InkCanvas(img, 20, 20, 8, 12, false).get(4 * S, 5 * S + S / 2); }

    private void chest(InkCanvas c) {
        // Clavícula, peitoral em duas placas com luz em cima e sombra embaixo.
        c.lightPair(0.5f, 1.7f, 1.6f, 1.25f, 3, 1.5f, 3.5f, 2, 3.3f, 2.9f, 2, 3.3f, 0.8f, 3);
        c.tonePair(0, 3.7f, 0.8f, 4.35f, 2, 4.55f, 3.3f, 4.35f, 4, 3.9f, 4, 4.7f, 3.2f, 5.1f, 1.9f, 5.25f, 0.6f, 5, 0, 4.6f);
        c.pair(0.12f, 0.3f, 0.3f, 0.95f, 1.7f, 0.7f, 3.2f, 1.05f);
        c.line(0.15f, 0, 4, 1.7f, 4.02f, 2.8f, 4, 4.2f);
        c.pair(0.18f, 0, 0, 3.4f, 0.6f, 4.35f, 2, 4.8f, 3.3f, 4.6f, 4, 4.1f);
    }
    private void belly(InkCanvas c) {
        c.pair(0.13f, -0.6f, 0.4f, 3.7f, 1.6f, 4.5f, 3, 4.4f, 3.9f, 3.9f);
        c.line(0.12f, -0.9f, 0.6f, 7.6f, 2.4f, 8.6f, 5.6f, 8.6f, 7.4f, 7.6f);
        c.line(0.16f, 0, 3.85f, 7.1f, 4, 7.35f, 4.15f, 7.1f);
    }
    private void abs(InkCanvas c, boolean soft) {
        if (soft) return;
        for (float y : new float[]{5.75f, 7, 8.15f}) c.lightPair(2.75f, y, 3.7f, y - 0.05f, 3.65f, y + 0.6f, 2.8f, y + 0.65f);
        c.tonePair(0, 5.4f, 0.7f, 5.8f, 1.2f, 7.2f, 1.5f, 9, 0, 9);
        c.line(0.13f, 0, 4, 5.3f, 4, 8.9f);
        c.pair(0.14f, 0.35f, 2.5f, 5.7f, 2.15f, 6.9f, 2.4f, 7.8f, 2.3f, 8.9f);
        c.pair(0.11f, -0.25f, 2.5f, 6.65f, 3.2f, 6.85f, 3.9f, 6.7f); c.pair(0.11f, -0.25f, 2.5f, 7.85f, 3.2f, 8.05f, 3.9f, 7.9f);
    }
    private void spine(InkCanvas c) {
        c.lightPair(0.6f, 0.9f, 2, 0.8f, 2.7f, 1.9f, 2.1f, 2.7f, 1, 2.5f); c.lightPair(1.3f, 4.6f, 2.8f, 4.4f, 3, 6, 2.6f, 7, 1.7f, 6);
        c.tonePair(3.4f, 0.8f, 4, 0.8f, 4, 9, 3.3f, 9, 3.6f, 5);
        c.line(0.14f, 0, 4, 0.8f, 4.03f, 5, 4, 8.9f);
        c.pair(0.15f, -0.5f, 0.3f, 2, 0.9f, 3.1f, 2.1f, 3.6f, 3.2f, 2.9f);
        c.pair(0.13f, -0.6f, 0, 4.4f, 0.9f, 6, 2.2f, 7.2f, 3.3f, 8.8f);
    }
    private void arm(InkCanvas[] c, boolean soft) {
        InkCanvas out = c[0], front = c[1], in = c[2], back = c[3];
        if (race == RaceId.NAMEKUSEIJIN) for (InkCanvas f : new InkCanvas[]{out, front, back}) for (float y : new float[]{3.1f, 7.6f}) band(f, y);
        if (race == RaceId.CLA_FREEZA) out.fill(plate(), 0.12f, oval(2, 7.9f, 1.05f, 1.55f));
        if (race == RaceId.BIOANDROIDE) for (int i = 0; i < 4; i++) spots(c[i], 11 + i * 4);
        for (InkCanvas f : c) f.borders();
        if (race == RaceId.MAJIN) for (float y : new float[]{5.2f, 6.7f, 8.2f}) { out.fill(dark(skin, 30), 0.1f, oval(2, y, 0.42f, 0.26f)); out.line(0.08f, 0, 1.3f, y - 0.3f, 2, y - 0.55f, 2.7f, y - 0.3f); }
        // As placas rosadas do Namekuseijin já desenham o braço; linha de músculo por cima vira borrão em pixel.
        if (soft || race == RaceId.NAMEKUSEIJIN) { front.line(0.12f, -0.5f, 0.4f, 9.2f, 2, 9.7f, 3.6f, 9.2f); fingers(front); fingers(back); for (InkCanvas f : c) f.done(); return; }
        // Ombro em gota, bíceps, tríceps e antebraço: poucas linhas, o volume vem da luz e da sombra.
        out.light(0.7f, 0.8f, 2, 0.4f, 3.2f, 0.9f, 3, 2.6f, 2, 3.3f, 1, 2.4f); out.light(1.2f, 7, 2, 6.8f, 2.3f, 8.2f, 1.7f, 9);
        out.tone(0, 3.2f, 0.9f, 4.3f, 2.1f, 4.8f, 3.3f, 4.2f, 4, 3, 4, 4.4f, 3, 5.4f, 1.6f, 5.6f, 0, 4.8f);
        out.line(0.16f, 0, 0.1f, 2.8f, 0.9f, 4.1f, 2.1f, 4.6f, 3.2f, 4, 3.9f, 2.7f); out.line(0.13f, 0.4f, 3.3f, 6.2f, 3.4f, 7.6f, 2.7f, 9.3f);
        front.light(0.5f, 0.7f, 2, 0.6f, 2.4f, 1.8f, 1.5f, 2.8f, 0.5f, 2.5f); front.light(1.3f, 4.4f, 2.6f, 4.2f, 2.8f, 5.2f, 1.9f, 5.8f); front.light(1.4f, 7.3f, 2.4f, 7.2f, 2.3f, 8.6f, 1.8f, 9.2f);
        front.tone(3.3f, 0, 4, 0, 4, 10, 3.2f, 9.8f, 3.6f, 7, 3.2f, 5.6f, 3.6f, 3.4f);
        front.line(0.15f, -0.5f, 0, 3.4f, 1.3f, 3.9f, 2.6f, 3.2f, 3.3f, 1.8f);
        front.line(0.14f, -0.5f, 0.6f, 5.4f, 1.4f, 6.3f, 2.6f, 6.2f, 3.2f, 5.1f);
        front.line(0.13f, 0.4f, 0.9f, 7, 0.6f, 8.3f, 1.1f, 9.8f);
        back.light(1, 4.3f, 2.4f, 4.4f, 2.4f, 5.6f, 1.5f, 5.8f); back.tone(0, 0, 0.6f, 0, 0.4f, 4, 0.7f, 10, 0, 10);
        back.line(0.15f, -0.5f, 0.2f, 2.4f, 1.2f, 3.6f, 2.6f, 3.8f, 3.8f, 2.9f); back.line(0.13f, 0.4f, 2.9f, 4.4f, 3.1f, 5.4f, 2.4f, 6.5f);
        in.tone(0, 0, 4, 0, 4, 2.5f, 2.8f, 5, 2.4f, 9, 0, 10);
        fingers(front); fingers(back);
        for (InkCanvas f : c) f.done();
    }
    private void band(InkCanvas f, float y) {
        int pink = mix(0xD9877C, skin, 12);
        f.fill(pink, 0.12f, 0, y - 1.1f, 1.2f, y - 1.4f, 2.8f, y - 1.4f, 4, y - 1.1f, 4, y + 1, 2.8f, y + 1.35f, 1.2f, y + 1.35f, 0, y + 1);
        f.light(0.6f, y - 0.9f, 3.2f, y - 1.05f, 3, y - 0.55f, 0.8f, y - 0.4f);
        for (float k = -0.25f; k < 1; k += 0.75f) f.line(0.1f, 0.25f, 0.4f, y + k, 2, y + k + 0.2f, 3.6f, y + k);
    }
    private void fingers(InkCanvas f) {
        f.line(0.1f, 0.3f, 0.5f, 10.5f, 2, 10.3f, 3.5f, 10.5f);
        for (int i = 1; i < 4; i++) f.line(0.12f, 0, i, 11, i + 0.03f, 12);
    }
    private void leg(InkCanvas[] c) {
        InkCanvas out = c[0], front = c[1], in = c[2], back = c[3];
        if (race == RaceId.NAMEKUSEIJIN) for (InkCanvas f : new InkCanvas[]{out, front}) band(f, 4.6f);
        if (race == RaceId.CLA_FREEZA) front.fill(plate(), 0.12f, oval(2, 8.8f, 1.1f, 1.7f));
        if (race == RaceId.BIOANDROIDE) for (int i = 0; i < 4; i++) spots(c[i], 31 + i * 4);
        for (InkCanvas f : c) f.borders();
        // Coxa, joelho, canela e panturrilha.
        front.light(0.7f, 3.4f, 1.7f, 3.3f, 1.8f, 5, 1.2f, 5.8f, 0.6f, 5); front.light(2.5f, 3.4f, 3.2f, 3.4f, 3.2f, 4.8f, 2.7f, 5.4f); front.light(1.4f, 7.8f, 2.2f, 7.7f, 2.2f, 9.4f, 1.7f, 9.8f);
        front.line(0.13f, 0.3f, 1.9f, 2.6f, 2.1f, 4, 1.9f, 5.4f);
        front.line(0.12f, 0.35f, 1.1f, 7, 2, 7.4f, 2.9f, 7);
        if (race != RaceId.CLA_FREEZA) front.line(0.12f, -0.5f, 3.1f, 7.8f, 3.2f, 9.2f, 2.6f, 10.4f);
        out.light(1.4f, 3.4f, 2.6f, 3.4f, 2.8f, 5, 2, 5.8f); out.tone(0, 3, 0.7f, 3, 0.9f, 6.5f, 0.6f, 10.6f, 0, 10.6f);
        out.line(0.14f, 0, 1, 3.4f, 1.3f, 5, 2.4f, 6.5f); out.line(0.13f, -0.4f, 3.3f, 7.2f, 3.5f, 8.6f, 2.8f, 10);
        in.tone(0, 0, 4, 0, 4, 11, 0, 11);
        back.light(1, 7.6f, 1.8f, 7.6f, 1.8f, 8.9f, 1.2f, 9); back.light(2.3f, 7.6f, 3, 7.6f, 2.9f, 9, 2.3f, 8.9f);
        back.line(0.13f, 0.3f, 0.7f, 6.6f, 2, 6.9f, 3.3f, 6.6f); back.line(0.14f, -0.5f, 0.5f, 7.6f, 0.9f, 9.2f, 1.9f, 9.5f, 3, 9.2f, 3.5f, 7.6f);
        front.line(0.1f, 0.3f, 0.3f, 11, 2, 10.75f, 3.7f, 11);
        for (int i = 1; i < 4; i++) front.line(0.12f, 0, i, 11.4f, i, 12);
        for (InkCanvas f : c) f.done();
    }
    /** Pintas do Bioandroide: só caem na pele, nunca nas placas. */
    private void spots(InkCanvas c, int seed) {
        java.util.Random r = new java.util.Random(seed);
        for (int i = 0; i < 30; i++) {
            float x = r.nextFloat() * 8, y = r.nextFloat() * 12, a = 0.12f + r.nextFloat() * 0.24f, b = 0.12f + r.nextFloat() * 0.2f;
            c.tint(skin, dark(skin, 55), oval(x, y, a, b));
        }
    }

    // ---- rosto ----

    /*
     * Meio rosto em pixels, da borda (esquerda) ao meio (direita); o outro lado é o espelho. Dois pontos por pixel do Minecraft, 16 linhas.
     * b sobrancelha   k linha preta   w branco do olho   g íris clara   i íris   p pupila   B fundo negro   d sombra da pele
     * t placa da cabeça   f máscara clara   s risco da raça   l lábio   h furo
     */
    private static final String[] BRAVO = {"", "", "", "", "", ".bb.....", ".bbbbb..", ".kkkbbb.", ".kwwkkd.", "..wwgp..", "..wwip..", "...kkk..", ".......d", "", ".....kkk", "......dd"};
    private static final String[] CALMO = {"", "", "", "", "", "..bbbb..", ".bb.....", "..kkkkk.", ".kwwgpw.", "..wwipw.", "..wwipw.", "...ddd..", ".......d", "", "......kk", ""};
    private static final String[] NAMEK = {"", "", "", "", ".dd.....", "dLLdd...", "..LLLdd.", "...dddd.", "..wwpp..", "..wwpp..", "..wwpp..", "", ".......d", "......dd", ".....ddd", ""};
    private static final String[] ARCO = {"tttttttt", "tttttttt", "tttttttt", ".....ttt", ".......t", "", ".kk.....", ".kkkk...", "..wwkkk.", "..wwgp..", "...wip..", "..tkkk..", "..t....d", "..t.....", "..t..kkk", "..t....."};
    private static final String[] MAJIN = {"", "", ".....h..", ".....h..", "", ".dd.....", "..ddd...", ".BB.dd..", ".BBBB.d.", "..BgiBB.", "...BBBB.", ".....BB.", "......dd", "", "......kk", ".....k.."};
    /** Majin de corpo nu, Majin de topete e a primeira forma do Arcosiano. */
    private static final String[] MAJIN_SLIT = {"", "", "", ".....d..", ".....d..", "", ".DD.....", ".DDDD...", "..DiiDD.", "....DDD.", "", "", "......dd", "", "....DDDD", ""};
    private static final String[] MAJIN_PALE = {"", "", "", "", "", "ffff....", "ffffff..", "ffffffff", "ffwwwpff", ".fwwwpf.", "..fwwpf.", "...fff..", "......dd", "", ".....DDD", ""};
    private static final String[] ARCO_1 = {"tttttttt", "tttttttt", "tttttttt", "tttttttt", "fftttttt", "fffftttt", "MkkfffMt", "MMkkkfMM", "MMwwkkMM", "MMwwiiMM", "MMwwiiMM", "MMMffMqq", "MMMMMqqq", "MMMMMqqq", "MMMMqkkk", "qMMMqqqq"};
    private static final String[] BIO = {"", "", "", "", "", "..ff..ff", ".ddfffff", ".kkkddff", ".kkkkkdf", ".fwwgkkf", ".ffwwpff", ".fffkkff", ".ssffffd", ".ssfffff", ".ssffkkk", "..sfffff"};
    private static final String[] BICO = {".ssfllll", ".ssfkkkk", "..sfllll"};

    private void face() {
        boolean saiyan = race == RaceId.SAIYAJIN || race == RaceId.HIBRIDO, grows = HairStyle.grows(race);
        String[] map = switch (race) { case NAMEKUSEIJIN -> NAMEK; case CLA_FREEZA -> ARCO; case MAJIN -> MAJIN; case BIOANDROIDE -> BIO; case HUMANO, HIBRIDO -> shape == null ? CALMO : BRAVO; default -> BRAVO; };
        if (kind == RaceTrait.CORPO_FORTE) map = MAJIN_SLIT; else if (kind == RaceTrait.TOPETE_E_ORELHAS) map = MAJIN_PALE; else if (kind == RaceTrait.COURACA_E_CHIFRES && shape == null) map = ARCO_1;
        boolean hairy = grows && hair != HairStyle.SEIXO && shape != FormShape.SUPER_SAIYAJIN_3, perfect = shape == FormShape.PERFEITA || shape == FormShape.SUPERPERFEITA;
        int brow = !hairy ? InkCanvas.shadow(skin) : dark(hairColor, shape != null && saiyan ? 78 : 90), mask = race == RaceId.CLA_FREEZA ? 0xEDEAF2 : race == RaceId.MAJIN ? mix(skin, 0xE8E4EE, 68) : mix(skin, 0xF6EEDF, perfect ? 88 : 45);
        for (int row = 0; row < 16; row++) {
            String line = shape == FormShape.SEMIPERFEITA && row > 12 ? BICO[row - 13] : map[row];
            for (int col = 0; col < line.length(); col++) {
                int c = switch (line.charAt(col)) {
                    case 'b' -> brow;
                    case 'k' -> dark(skin, 14);
                    case 'w' -> 0xF8F7F2;
                    case 'g' -> mix(eyes, 0xFFFFFF, 38);
                    case 'i' -> eyes;
                    case 'p' -> dark(eyes, 22);
                    case 'B' -> 0x17121A;
                    case 'd' -> InkCanvas.shadow(skin);
                    case 't' -> trait;
                    case 'f' -> mask;
                    case 's' -> race == RaceId.BIOANDROIDE && perfect ? 0x9A62B8 : c2;
                    case 'l' -> 0xC9A878;
                    case 'h' -> dark(skin, 38);
                    case 'L' -> mix(skin, 0xFFFFFF, 13);
                    case 'D' -> dark(skin, 46);
                    case 'M' -> mix(skin, 0xB4124E, 72);
                    case 'q' -> skin;
                    default -> -1;
                };
                if (c >= 0) { dot(8, col, row, c); dot(8, 15 - col, row, c); }
            }
        }
        // Corte antigo por cima do olho esquerdo de quem olha.
        if (eyeStyle == EyeStyle.CICATRIZ) for (int row = 4; row < 13; row++) dot(8, row < 8 ? 3 : 4, row, mix(skin, 0x7A2A2A, 62));
        // Orelha nas laterais: contorno de sombra com o miolo da pele.
        if (grows && race != RaceId.BIOANDROIDE) for (int u : new int[]{0, 16}) for (int row = 8; row < 12; row++) for (int col = 7; col < 10; col++)
            if (row == 8 || row == 11 || col == (u == 0 ? 7 : 9)) dot(u, col, row, InkCanvas.shadow(skin));
    }
    /** Um quadrado de meio pixel do Minecraft na cabeça; u é a coluna onde a face começa na textura. */
    private void dot(int u, int col, int row, int c) {
        int n = S / 2;
        for (int y = 0; y < n; y++) for (int x = 0; x < n; x++) img.setPixelRGBA(u * S + col * n + x, 8 * S + row * n + y, 0xFF000000 | (c & 0xFF) << 16 | c & 0xFF00 | c >> 16 & 0xFF);
    }
}
