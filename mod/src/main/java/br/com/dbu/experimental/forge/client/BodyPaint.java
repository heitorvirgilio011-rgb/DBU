package br.com.dbu.experimental.forge.client;

import br.com.dbu.experimental.core.RaceId;
import br.com.dbu.experimental.core.custom.*;
import com.mojang.blaze3d.platform.NativeImage;

import static br.com.dbu.experimental.forge.client.ModelBrush.dark;
import static br.com.dbu.experimental.forge.client.ModelBrush.light;
import static br.com.dbu.experimental.forge.client.ModelBrush.mix;
/** Corpo de cada raça em pixels grandes, um por pixel do Minecraft. natural: sem roupa por cima, então as cores da roupa pintam short e placas. */
final class BodyPaint extends LookPaper {
    /*
     * Tronco: 12 linhas da borda até o meio (o outro lado é o espelho). Braço e perna: 4 colunas inteiras.
     * s, l, d, k, O e m são pele (o relevo é traço de InkArt)   R faixa
     * h short   H cinto   P placa   Q detalhe da placa   e barriga clara   E risco da barriga
     */
    private static final String[] MUSCLE = {"sssd", "ssss", "slld", "slld", "dddd", "sdls", "sdsd", "sdls", "sdsd", "HHHH", "hhhh", "hhhh"};
    private static final String[] BACK = {"sssd", "slld", "slld", "sddd", "sssd", "dssd", "sssd", "sssd", "ssdd", "HHHH", "hhhh", "hhhh"};
    private static final String[] MUSCLE_ARM = {"ssss", "slls", "slls", "sssd", "dssd", "sdds", "ssss", "slls", "slss", "dssd", "ssss", "sdsd"};
    private static final String[] MUSCLE_LEG = {"hhhh", "hhhh", "hhhh", "ssss", "slls", "slls", "sdds", "ssss", "slss", "dssd", "ssss", "sdsd"};

    private static final String[] NAMEK = {"OOss", "mOss", "mOsl", "mOll", "OOds", "sssO", "ssOO", "sOOm", "sOmm", "sOmm", "hhhh", "hhhh"};
    private static final String[] NAMEK_ARM = {"OOOO", "OmmO", "OmmO", "sOOs", "ssss", "slls", "slls", "dssd", "ssss", "OOOO", "ssss", "ssds"};
    private static final String[] NAMEK_LEG = {"hhhh", "hhhh", "sOOs", "OmmO", "OmmO", "sOOs", "slls", "slls", "ssds", "ssss", "OOOO", "ssss"};

    private static final String[] ARCO = {"sssd", "sssd", "slls", "slsP", "ddPP", "ssPP", "sssP", "slls", "slls", "ssdd", "ssss", "dsss"};
    private static final String[] ARCO_BACK = {"sssP", "sssP", "slsP", "sldP", "sddP", "sssP", "dssd", "sssd", "sssd", "ssdd", "dsss", "ddss"};
    private static final String[] ARCO_ARM = {"PPPP", "PPPP", "ssss", "slls", "slls", "dddd", "ssss", "sPPs", "sPPs", "ssss", "dddd", "sdsd"};
    private static final String[] ARCO_LEG = {"ssss", "slls", "slls", "slls", "ssss", "sdds", "ssss", "sPPs", "sPPs", "sPPs", "dssd", "sdsd"};

    private static final String[] BIO = {"sPPP", "QPPP", "QPPP", "QPPP", "sQQQ", "ssee", "ssEe", "ssee", "ssEe", "sQQQ", "sPPP", "ssPP"};
    private static final String[] BIO_BACK = {"ssPP", "ssPP", "ssPP", "ssPP", "sssP", "ssss", "sssd", "sssd", "ssss", "sQQQ", "sPPP", "ssPP"};
    private static final String[] BIO_ARM = {"PPPP", "PPPP", "QQQQ", "ssss", "ssss", "sdds", "ssss", "ssss", "QQQQ", "eeee", "eeee", "EeeE"};
    private static final String[] BIO_LEG = {"ssss", "ssss", "slls", "ssss", "sdds", "ssss", "ssss", "QQQQ", "PPPP", "PPPP", "PPPP", "EPPE"};

    /** Primeira forma do Arcosiano. w branco   b short preto   r gomo escuro da pele */
    private static final String[] ARCO_1 = {"wwww", "wwww", "wwww", "wwww", "wwww", "wwPP", "wwwP", "rwww", "srrr", "bbbb", "bbbb", "bbbb"};
    private static final String[] ARCO_1_ARM = {"wwww", "ssss", "slls", "slls", "dssd", "rrrr", "wwww", "wQQw", "wQQw", "wwww", "ssss", "srsr"};
    private static final String[] ARCO_1_LEG = {"bbbb", "bbbb", "ssss", "slls", "slls", "dssd", "wwww", "wQQw", "wQQw", "wQQw", "wwww", "wrwr"};
    /** Majin de corpo nu: peitoral, barriga e braços só com três tons da pele. */
    private static final String[] BARE = {"dsss", "slls", "slll", "dsll", "dddd", "ssld", "slls", "sdss", "ssdd", "hhhh", "hhhh", "hhhh"};
    private static final String[] BARE_BACK = {"dsss", "slls", "dsls", "ddsd", "ssdd", "slsd", "sssd", "dssd", "ssss", "hhhh", "hhhh", "hhhh"};
    private static final String[] BARE_ARM = {"slls", "slls", "dlls", "ddss", "ssds", "dssd", "slls", "slls", "dsls", "dsss", "ssss", "sdsd"};
    private static final String[] BARE_LEG = {"hhhh", "hhhh", "ssls", "slls", "slls", "dsss", "sdds", "ssls", "slls", "dsls", "ssss", "sdsd"};
    private static final String[] MAJIN = {"ssss", "ssss", "slls", "slls", "ddds", "ssss", "ssss", "sssk", "ssss", "HHHH", "hhhh", "hhhh"};
    private static final String[] MAJIN_ARM = {"ssss", "slls", "slls", "ssss", "ssss", "dssd", "skks", "ssss", "skks", "ssss", "ssss", "sdsd"};

    private static final int SHORTS = 0x2C313A;
    private final int p, q;
    BodyPaint(NativeImage img, Appearance a, RaceId race, boolean natural) {
        super(img, a, race);
        // Com roupa por cima, as cores dela não podem vazar para o corpo.
        boolean plates = race == RaceId.CLA_FREEZA || race == RaceId.BIOANDROIDE;
        p = natural ? c1 : plates ? trait : SHORTS;
        q = natural ? c2 : plates ? dark(trait, 60) : light(SHORTS);
    }

    @Override void paint() {
        String[] front = switch (race) { case NAMEKUSEIJIN -> NAMEK; case CLA_FREEZA -> ARCO; case BIOANDROIDE -> BIO; case MAJIN -> MAJIN; default -> MUSCLE; };
        String[] back = switch (race) { case CLA_FREEZA -> ARCO_BACK; case BIOANDROIDE -> BIO_BACK; default -> BACK; };
        String[] arm = switch (race) { case NAMEKUSEIJIN -> NAMEK_ARM; case CLA_FREEZA -> ARCO_ARM; case BIOANDROIDE -> BIO_ARM; case MAJIN -> MAJIN_ARM; default -> MUSCLE_ARM; };
        String[] leg = switch (race) { case NAMEKUSEIJIN -> NAMEK_LEG; case CLA_FREEZA -> ARCO_LEG; case BIOANDROIDE -> BIO_LEG; default -> MUSCLE_LEG; };
        if (kind == RaceTrait.COURACA_E_CHIFRES) { front = back = ARCO_1; arm = ARCO_1_ARM; leg = ARCO_1_LEG; }
        if (race == RaceId.MAJIN && flat()) { front = BARE; back = BARE_BACK; arm = BARE_ARM; leg = BARE_LEG; }
        body(front, back, arm, leg);
    }
    private void body(String[] front, String[] back, String[] arm, String[] leg) {
        blocks(16, 16, 8, (f, x, y) -> {
            if (f == Face.TOP) return skin;
            if (f == Face.BOTTOM) return color(front[11].charAt(2), f, x, y);
            if (f == Face.LEFT || f == Face.RIGHT) return color(front[y].charAt(0), f, x, y);
            return color((f == Face.BACK ? back : front)[y].charAt(Math.min(x, 7 - x)), f, x, y);
        });
        for (int[] at : new int[][]{{40, 16}, {32, 48}}) blocks(at[0], at[1], 4, (f, x, y) -> limb(arm, f, x, y));
        for (int[] at : new int[][]{{0, 16}, {16, 48}}) blocks(at[0], at[1], 4, (f, x, y) -> limb(leg, f, x, y));
    }
    private void blocks(int u, int v, int w, Paint paint) { ultra(u, v, w, 12, 4, (f, x, y) -> paint.at(f, x / 4, y / 4)); }
    private int limb(String[] map, Face f, int x, int y) {
        if (f == Face.TOP) return color(map[0].charAt(1), f, x, 0);
        if (f == Face.BOTTOM) return dark(color(map[11].charAt(1), f, x, 11), 80);
        return color(map[y].charAt(x), f, x, y);
    }
    private int color(char c, Face f, int x, int y) {
        // Sem traço por cima, cada pixel do Minecraft tem o seu tom; nas outras raças a cor é chapada e o relevo é traço de InkArt.
        int speck = Math.floorMod((x + f.ordinal() * 5) * 73 + y * 151 + x * y * 37, 7);
        if (flat()) switch (c) {
            case 's': return speck < 2 ? dark(skin, 94) : speck == 6 ? mix(skin, 0xFFFFFF, 5) : skin;
            case 'l': return mix(skin, 0xFFFFFF, speck < 3 ? 10 : 15);
            case 'd': return dark(skin, speck < 3 ? 80 : 86);
            case 'r': return dark(skin, 72);
            case 'O': return speck < 2 ? 0x7E141C : 0x8F1A22;
            case 'm': return kind == RaceTrait.ANTENAS_LONGAS ? speck < 3 ? 0xD9921E : 0xEBAA32 : speck < 3 ? 0xB9576A : 0xC96C7D;
            case 'w': return speck < 2 ? 0xDAD6E2 : 0xEDEAF2;
            case 'b': return 0x17161A;
            default: break;
        }
        return switch (c) {
            case 'R' -> 0xA32420;
            case 'h', 'P' -> p;
            case 'H', 'Q' -> q;
            case 'e' -> mix(skin, 0xF1EBD8, 65);
            case 'E' -> mix(skin, 0xF1EBD8, 65);
            default -> skin;
        };
    }
}
