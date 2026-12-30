package br.com.dbu.experimental.forge.client;

import br.com.dbu.experimental.core.RaceId;
import br.com.dbu.experimental.core.custom.*;
import com.mojang.blaze3d.platform.NativeImage;

import static br.com.dbu.experimental.forge.client.ModelBrush.dark;
import static br.com.dbu.experimental.forge.client.ModelBrush.light;
import static br.com.dbu.experimental.forge.client.ModelBrush.mix;
/** Rosto: 32x32 pontos na frente. Cada raça tem o próprio desenho de olho, ponto a ponto, e o jogador pode trocar por um estilo de EyeStyle. */
final class FacePaint extends LookPaper {
    /** Linha e coluna do primeiro ponto dos desenhos: coluna 3 a partir da borda do rosto, linha 8 a partir do alto da cabeça. */
    private static final int EYE_X = 3, EYE_Y = 8;
    /*
     * Um olho, da ponta de fora (esquerda) até o nariz (direita); o outro é o espelho.
     * # contorno   w branco   s branco na sombra   d íris escura   i íris   l íris clara   p pupila   B fundo negro
     * * e + brilho (um em cada olho, para a luz vir do mesmo lado)   b sobrancelha   r osso da testa   k dobra da pele   t risco da raça
     * i, g e G íris acesa, da cor pura à mais clara   h luz na pele
     */
    /** Olhos da raça em pixels grandes: 16 pontos de largura, da borda do rosto (esquerda) ao meio (direita), a partir da linha CLASSIC_Y. */
    private static final int CLASSIC_Y = 6;
    private static final String[] SAIYAJIN = {".bbb....", ".bbbbbb.", "..wwii..", "..wwii..", "..wwii..", "..kkkk.."};
    private static final String[] HUMANO = {"..bbbb..", "..####..", "..wiiw..", "..wiiw..", "..wiiw.."};
    private static final String[] NAMEKUSEIJIN = {"rrrr....", ".rrrrrr.", "..wwii..", "..wwii..", "..rrrr.."};
    private static final String[] ARCOSIANO = {"........", "..####..", "..wwii..", "..wiiw..", ".t####..", ".tt.....", ".t......"};
    private static final String[] MAJIN = {"..rrrr..", "........", "..BBBB..", "..BiiB..", "..BBBB.."};
    private static final String[] BIOANDROIDE = {".rrr....", "..rrrr..", "..##ii..", "..#iii..", "..iii..."};

    // Estilos que servem em qualquer raça.
    private static final String[] FEROZ = {
        ".............", "bb...........", "bbbb.........", ".bbbbbb......", "...bbbbbbb...", ".....bbbbbbb.", "#.....bbbbbbb",
        "###......bbbb", ".#####....bb.", "..#ws######..", "...#wwd*pd##.", "....##wdpd#..", "......####...", ".......kkk..."};
    private static final String[] SERENO = {
        ".............", ".............", "..bbbbbbbb...", ".bbbbbbbbbb..", ".............", "...kkkkkkk...", "..k.......k..",
        ".............", ".###########.", "..##sdppds##.", "..#wwd*+dww#.", "...wwwiiiww..", "....kkkkkk..."};
    private static final String[] VIVO = {
        ".............", ".....bbbbb...", "...bbb...bb..", ".............", "....######...", "..##########.", ".###ssssss##.",
        ".##wddddddw#.", "..#wd**p+dw#.", "..#wd**ppdw#.", "..#wdpppidw#.", "..#wiipiilw#.", "...#willlw#..", "....######..."};
    private static final String[] AFIADO = {
        ".............", "....bbbbbb...", "..bbb....bbb.", ".b...........", "#..#.........", "##..######...", ".###########.",
        "#####sssss##.", "..##wdd*+dw#.", "...#wdppidw..", "....#wiillw..", ".....######..", ".......kk...."};
    private static final String[] ACESO = {
        ".............", ".bb..........", ".bbbbb.......", "..bbbbbbb....", "....bbbbbbb..", "hh....bbbbbb.", "####h....bb..",
        ".######hhh...", ".h#iggg####h.", ".hh#iGGGgi#h.", "..hh#iGGgi#h.", "...hh##ii##h.", "....hhh##hh..", "......hhhh..."};

    /** Super Saiyajin 3: sem sobrancelha, só o osso da testa marcado. */
    boolean browless;
    /** Cabelo que brilha: a sobrancelha precisa ser mais escura para aparecer na pele. */
    boolean golden;
    FacePaint(NativeImage img, Appearance a, RaceId race) { super(img, a, race); }
    @Override void paint() {
        // O rosto da raça é traço de InkArt sobre cor chapada; os outros estilos continuam em pontos.
        if (classic()) ultra(0, 0, 8, 8, 8, (f, x, y) -> race == RaceId.CLA_FREEZA && (f == Face.TOP || f != Face.FRONT && f != Face.BOTTOM && y < 6) ? trait : skin);
        else ultra(0, 0, 8, 8, 8, this::head);
    }

    private String[] eye() {
        return switch (eyeStyle) { case FEROZ -> FEROZ; case SERENO -> SERENO; case VIVO -> VIVO; case AFIADO -> AFIADO; case ACESO -> ACESO; case DA_RACA, CICATRIZ -> natural(); };
    }
    private String[] natural() {
        return switch (race) { case SAIYAJIN -> SAIYAJIN; case NAMEKUSEIJIN -> NAMEKUSEIJIN; case CLA_FREEZA -> ARCOSIANO; case MAJIN -> MAJIN; case BIOANDROIDE -> BIOANDROIDE; default -> HUMANO; };
    }
    private boolean classic() { return eyeStyle == EyeStyle.DA_RACA || eyeStyle == EyeStyle.CICATRIZ; }
    /** Letra do desenho no ponto; '.' onde é só pele. */
    private char glyph(int px, int py) {
        String[] map = eye();
        int half = Math.min(px, 31 - px), col = classic() ? half / 2 : half - EYE_X, row = classic() ? py / 2 - CLASSIC_Y : py - EYE_Y;
        return row < 0 || row >= map.length || col < 0 || col >= map[row].length() ? '.' : map[row].charAt(col);
    }
    /** Cor do ponto do olho ou da sobrancelha; -1 onde é só pele. */
    private int eye(int px, int py, boolean noHair) {
        char c = glyph(px, py);
        if (c == '*' || c == '+') {
            if (c == '*' == px < 16) return 0xFFFFFF;
            c = 'p';
        }
        return switch (c) {
            case '#' -> race == RaceId.MAJIN ? dark(skin, 30) : 0x15110F;
            case 'w' -> 0xFBFAF6;
            case 's' -> 0xC4C2C6;
            case 'd' -> dark(eyes, 52);
            case 'i' -> eyeStyle == EyeStyle.ACESO ? bright(eyes) : eyes;
            case 'l' -> mix(eyes, 0xFFFFFF, 40);
            case 'p' -> dark(eyes, 16);
            case 'B' -> 0x16111A;
            case 'g' -> mix(bright(eyes), 0xFFFFFF, 25);
            case 'G' -> mix(bright(eyes), 0xFFFFFF, 80);
            case 'h' -> mix(skin, bright(eyes), 40);
            case 'b' -> noHair ? dark(skin, 60) : dark(hairColor, golden ? 60 : 84);
            case 'r' -> dark(skin, 62);
            case 'k' -> dark(skin, 68);
            case 't' -> dark(trait, 74);
            default -> -1;
        };
    }
    /** A mesma cor com a luz no máximo: olho aceso brilha até quando a cor escolhida é escura. */
    private static int bright(int c) {
        int r = c >> 16 & 255, g = c >> 8 & 255, b = c & 255, top = Math.max(1, Math.max(r, Math.max(g, b)));
        return r * 255 / top << 16 | g * 255 / top << 8 | b * 255 / top;
    }
    /** Corte antigo num lado só: atravessa sobrancelha, pálpebra e bochecha, mas passa por trás do globo do olho. */
    private int scar(int px, int py) {
        if (eyeStyle != EyeStyle.CICATRIZ || py < 5 || py > 26) return -1;
        int at = px - 10 + (py - 5) / 6;
        if (at < 0 || at > 1 || "wsdilpB*+".indexOf(glyph(px, py)) >= 0) return -1;
        return at == 0 ? mix(dark(skin, 70), 0x8E2F2A, 50) : mix(skin, 0xFFFFFF, 30);
    }
    private int head(Face f, int px, int py) {
        int x = px / 2, y = py / 2, base = skinAt(f, x, y, 16);
        if (f != Face.FRONT) {
            if (race == RaceId.CLA_FREEZA && (f == Face.TOP || y < 5)) return mix(skin, trait, 45);
            if (race == RaceId.MAJIN && (f == Face.LEFT || f == Face.RIGHT) && (y == 8 || y == 9) && (x == 7 || x == 8)) return dark(skin, 45);
            return base;
        }
        int m = Math.min(x, 15 - x); // metade do rosto: 0 é a borda, 7 é o meio
        boolean noHair = !HairStyle.grows(race) || hair == HairStyle.SEIXO, black = race == RaceId.MAJIN;
        int pm = Math.min(px, 31 - px), drawn = eye(px, py, noHair || browless); // pm: 0 é a borda, 15 é o meio
        int cut = scar(px, py);
        if (cut >= 0) return cut;
        if (drawn >= 0) return drawn;
        // Nariz e boca em pixels grandes.
        if (y == 11 && (x == 7 || x == 8)) return dark(skin, 86);
        if (y == 13 && x >= 6 && x <= 9 && !black) return race == RaceId.CLA_FREEZA ? 0x1E1420 : dark(skin, 52);
        switch (race) {
            case MAJIN -> {
                if (y == 13 && x >= 5 && x <= 10) return dark(skin, 45);
                if (y == 12 && (x == 4 || x == 11)) return dark(skin, 55);
                if ((y == 2 || y == 3) && (m == 3 || m == 4)) return dark(skin, y == 2 ? 50 : 62); // poros de vapor
            }
            case CLA_FREEZA -> {
                if (m == 3 && y >= 11 && y <= 14) return mix(skin, trait, 75); // risco do olho ao queixo
                if (y < 4) return mix(skin, trait, 45);
            }
            case BIOANDROIDE -> {
                if (m <= 1 || y < 3) return mix(dark(skin, 80), trait, 40);
                if (y >= 10 && m == 2) return c2;
                return mix(skin, 0xF1EBD8, 55);
            }
            case NAMEKUSEIJIN -> {
                if (y == 2 && m >= 4 || y == 0 && m >= 5) return dark(skin, 84); // rugas da testa
                if (y >= 11 && y <= 13 && m == 2) return dark(skin, 86);
            }
            default -> { }
        }
        // Queixo e têmporas arredondados pela sombra.
        if (py >= 29 && pm <= 32 - py || pm == 0) return dark(base, 86);
        return py < 7 && !noHair ? dark(base, 90) : base;
    }
}
