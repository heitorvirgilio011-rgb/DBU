package br.com.dbu.experimental.forge.client;

import br.com.dbu.experimental.core.custom.HairStyle;
import br.com.dbu.experimental.core.form.FormShape;

import static br.com.dbu.experimental.forge.client.ModelBrush.dark;
import static br.com.dbu.experimental.forge.client.ModelBrush.mix;

/** Cabelos 3D presos à cabeça: y vai de -8 (topo) a 0 (pescoço), z negativo é o rosto e x negativo é a direita do personagem. */
final class HairModel {
    private HairModel() {}
    /** Mechas por alvo: raiz x, y, z; ponta x, y, z; meia-largura e meia-profundidade na raiz; quanto o meio foge da reta em x, y, z. */
    /** Picos grandes que sobem e caem para os lados, um lado diferente do outro, com três mechas na testa. */
    private static final float[][] LOOSE = {
        {1.2f, -7.4f, 0.4f, 8.4f, -17.4f, 1.6f, 3.5f, 3.2f, -2.6f, -1, 0},
        {3, -6.4f, 0.8f, 10.6f, -11, 1.6f, 2.8f, 2.8f, -0.8f, -1.4f, 0},
        {3.4f, -4.4f, 1.2f, 9.2f, -5, 2, 2.2f, 2.4f, 0, -1.2f, 0},
        {3.4f, -2.8f, 1.8f, 6.8f, -0.4f, 3, 1.7f, 1.9f, 0.4f, -0.6f, 0},
        {-1.8f, -7.6f, 0.3f, -5.4f, -15, 1.2f, 3.1f, 3, -1.4f, -0.2f, 0},
        {-3, -6.6f, 0.6f, -10.2f, -10.6f, 1.6f, 2.8f, 2.8f, -0.2f, -1.6f, 0},
        {-3.4f, -4.8f, 1, -9.6f, -5, 2, 2.4f, 2.4f, 0, -1.4f, 0},
        {-3.4f, -3, 1.6f, -7, -0.6f, 2.8f, 1.8f, 2, -0.4f, -0.6f, 0},
        {0.4f, -7.2f, 2.6f, 1.4f, -13.4f, 8, 3.3f, 2.6f, 0, -1.2f, 0},
        {-2.2f, -5.6f, 3.2f, -5, -7.4f, 9.4f, 2.8f, 2.4f, 0, -0.8f, 0.4f},
        {2.2f, -5.4f, 3.2f, 5, -6.4f, 9.2f, 2.8f, 2.4f, 0, -0.8f, 0.4f},
        {0, -3.4f, 3.8f, 0, -0.6f, 7.6f, 2.9f, 1.9f, 0, -0.4f, 0.6f},
        {-2.4f, -8.2f, -4.4f, -4.8f, -3.4f, -5.2f, 1.7f, 0.9f, -0.5f, 0, -1},
        {0, -8.4f, -4.5f, -1.2f, -4.9f, -5.6f, 1.6f, 0.9f, 0, 0, -1},
        {2.4f, -8.2f, -4.4f, 3.8f, -4.2f, -5.2f, 1.7f, 0.9f, 0.6f, 0, -1}};
    /** Tudo para cima, em chama, com o bico no meio da testa. */
    private static final float[][] FLAME = {
        {0, -7.4f, 1.8f, 0, -19.5f, 5.4f, 2.9f, 2.3f, 0, 1, 0.8f}, {-2.6f, -6.8f, 1.8f, -4.8f, -16.6f, 5.2f, 2.2f, 2.2f, -1, 1.4f, 0.8f}, {2.6f, -6.8f, 1.8f, 4.8f, -16.6f, 5.2f, 2.2f, 2.2f, 1, 1.4f, 0.8f},
        {0, -7.6f, -0.5f, 0, -21, 2.5f, 3, 2.8f, 0, 0, -1},
        {-2.2f, -7.6f, -0.5f, -4.2f, -18.5f, 2.6f, 2.6f, 2.6f, -1.2f, 1, -1}, {2.2f, -7.6f, -0.5f, 4.2f, -18.5f, 2.6f, 2.6f, 2.6f, 1.2f, 1, -1},
        {-3.6f, -6.8f, 0, -7.2f, -15, 2.6f, 2, 2.5f, -1.2f, 1.5f, 0}, {3.6f, -6.8f, 0, 7.2f, -15, 2.6f, 2, 2.5f, 1.2f, 1.5f, 0},
        {-4, -5.2f, 1, -7.6f, -10.5f, 3.4f, 1.4f, 2, -0.8f, 1, 0}, {4, -5.2f, 1, 7.6f, -10.5f, 3.4f, 1.4f, 2, 0.8f, 1, 0},
        {0, -7.8f, -3.6f, 0, -16.5f, -2.4f, 2, 1.4f, 0, 1, -1.6f},
        {-2.6f, -7.8f, -3.5f, -3.8f, -14.5f, -2.4f, 1.8f, 1.4f, -0.8f, 1, -1.4f}, {2.6f, -7.8f, -3.5f, 3.8f, -14.5f, -2.4f, 1.8f, 1.4f, 0.8f, 1, -1.4f},
        {0, -6, 3.2f, 0, -17, 7.5f, 2.9f, 2, 0, 2, 2.4f},
        {-2.7f, -5.4f, 3.2f, -4.4f, -14, 7.4f, 2.2f, 1.9f, -0.6f, 2, 2}, {2.7f, -5.4f, 3.2f, 4.4f, -14, 7.4f, 2.2f, 1.9f, 0.6f, 2, 2},
        {0, -3.2f, 4, 0, -8.5f, 7.8f, 2.8f, 1.4f, 0, 1, 1.6f},
        {0, -8.6f, -4.5f, 0, -5.8f, -4.8f, 1.5f, 0.6f, 0, 0, 0}};
    /** Topo penteado para trás e camadas compridas que chegam à cintura. */
    private static final float[][] MANE = {
        {0, -6, 3.6f, 0, 11, 8, 3.4f, 2.4f, 0, -3, 6},
        {-2.8f, -5.5f, 3.2f, -5, 9, 7, 2.8f, 2.2f, -1, -2, 5}, {2.8f, -5.5f, 3.2f, 5, 9, 7, 2.8f, 2.2f, 1, -2, 5},
        {-4, -4.5f, 2, -8, 5, 5, 2.2f, 2, -1.8f, -1.5f, 2.5f}, {4, -4.5f, 2, 8, 5, 5, 2.2f, 2, 1.8f, -1.5f, 2.5f},
        {0, -7.6f, 2.6f, 0, 3, 11, 3, 2, 0, -3, 5},
        {-2.6f, -7.4f, 2, -6.4f, 0, 9.5f, 2.5f, 2, -1, -3, 3.5f}, {2.6f, -7.4f, 2, 6.4f, 0, 9.5f, 2.5f, 2, 1, -3, 3.5f},
        {-4, -6.6f, 0, -8.6f, -2.4f, 3, 1.8f, 2.2f, -1, -2, 1}, {4, -6.6f, 0, 8.6f, -2.4f, 3, 1.8f, 2.2f, 1, -2, 1},
        {0, -8, -1.6f, 0, -13.6f, 3.4f, 2.4f, 2.2f, 0, -1, -2},
        {-1.9f, -8, -1, -4.6f, -12.6f, 4, 2.4f, 2.2f, 0, -1, -1.5f}, {1.9f, -8, -1, 4.6f, -12.6f, 4, 2.4f, 2.2f, 0, -1, -1.5f},
        {-3.8f, -8, -4, -4.6f, -0.5f, -4.6f, 1, 1, -0.6f, 0, -0.8f}, {3.8f, -8, -4, 4.6f, -0.5f, -4.6f, 1, 1, 0.6f, 0, -0.8f},
        {-1.4f, -8.3f, -4.5f, -2.8f, -4.6f, -5.4f, 1.2f, 0.7f, -0.3f, 0, -0.8f},
        {1.3f, -8.3f, -4.5f, 2.4f, -5, -5.4f, 1.2f, 0.7f, 0.3f, 0, -0.8f}};
    /** Pontas curtas e separadas, para cima. */
    private static final float[][] SHORT = {
        {0, -8.6f, -3.2f, 0, -13, -5, 1.7f, 1.5f, 0, 0, 0},
        {-2.8f, -8.5f, -3, -4.4f, -12.4f, -4.6f, 1.6f, 1.5f, 0, 0, 0}, {2.8f, -8.5f, -3, 4.4f, -12.4f, -4.6f, 1.6f, 1.5f, 0, 0, 0},
        {0, -8.8f, 0.2f, 0.6f, -14, 0, 1.8f, 1.7f, 0, 0, 0},
        {-2.9f, -8.6f, 0, -5.8f, -13, 0.2f, 1.7f, 1.7f, 0, 0, 0}, {2.9f, -8.6f, 0, 5.8f, -13, 0.2f, 1.7f, 1.7f, 0, 0, 0},
        {0, -8.4f, 3, 0, -12.5f, 6, 1.7f, 1.6f, 0, 0, 0},
        {-2.8f, -8.2f, 3, -5, -11.6f, 5.8f, 1.6f, 1.6f, 0, 0, 0}, {2.8f, -8.2f, 3, 5, -11.6f, 5.8f, 1.6f, 1.6f, 0, 0, 0},
        {-4.3f, -7.4f, -1, -6.6f, -9.8f, -1.2f, 1.5f, 1, 0, 0, 0}, {4.3f, -7.4f, -1, 6.6f, -9.8f, -1.2f, 1.5f, 1, 0, 0, 0},
        {-4.3f, -7, 2, -6.8f, -8.4f, 3.4f, 1.5f, 1, 0, 0, 0}, {4.3f, -7, 2, 6.8f, -8.4f, 3.4f, 1.5f, 1, 0, 0, 0},
        {0, -6, 4.2f, 0, -6.6f, 6.8f, 2.4f, 1.2f, 0, 0, 0}};
    /** Franja jogada para um lado e mechas retas até o queixo. */
    private static final float[][] SWEPT = {
        {2.6f, -8.9f, -4.5f, -4.9f, -4.4f, -4.9f, 1.7f, 0.8f, -1, -1.6f, -1.2f},
        {1.6f, -8.6f, -4.6f, -3.2f, -4.6f, -5.6f, 1.5f, 0.7f, -0.8f, -1, -0.8f},
        {3, -8.8f, -4.5f, 5, -2.4f, -4.8f, 1.2f, 0.8f, 1.2f, -0.4f, -0.6f},
        {-4.6f, -8.4f, -2.4f, -5, 1, -2.6f, 1.6f, 0.8f, -0.5f, 0, 0}, {4.6f, -8.4f, -2.4f, 5, 1, -2.6f, 1.6f, 0.8f, 0.5f, 0, 0},
        {-4.6f, -8.4f, 1.2f, -5.2f, 1.4f, 1.4f, 2, 0.8f, -0.5f, 0, 0}, {4.6f, -8.4f, 1.2f, 5.2f, 1.4f, 1.4f, 2, 0.8f, 0.5f, 0, 0},
        {-3.2f, -8.6f, 4.5f, -3.8f, 1.6f, 5, 1.7f, 0.8f, -0.2f, 0, 0.5f}, {3.2f, -8.6f, 4.5f, 3.8f, 1.6f, 5, 1.7f, 0.8f, 0.2f, 0, 0.5f},
        {0, -8.8f, 4.6f, 0, 2.2f, 5.2f, 1.8f, 0.9f, 0, 0, 0.6f},
        {-1.7f, -9, 4.2f, -2, -2.6f, 5.9f, 1.6f, 0.8f, 0, -0.6f, 0.8f}, {1.7f, -9, 4.2f, 2, -2.6f, 5.9f, 1.6f, 0.8f, 0, -0.6f, 0.8f}};
    /** Mechas soltas na frente de quem prende o cabelo. */
    private static final float[][] TIED = {
        {-3.6f, -8.2f, -4.3f, -4.4f, -1.6f, -4.6f, 0.9f, 0.7f, -0.5f, 0, -0.4f}, {3.6f, -8.2f, -4.3f, 4.4f, -1.6f, -4.6f, 0.9f, 0.7f, 0.5f, 0, -0.4f},
        {-1, -8.4f, -4.5f, -2.6f, -4.8f, -5.4f, 1.1f, 0.6f, 0, 0, -0.6f},
        {1, -8.4f, -4.5f, 2.4f, -5.2f, -5.4f, 1.1f, 0.6f, 0, 0, -0.6f}};
    /** O rabo: sai do nó, sobe, vira e cai pelas costas. */
    private static final float[][] PONY = {
        {0, -9.4f, 4.6f, 0, 3, 9.5f, 2.3f, 2, 0, -8, 5},
        {-1.2f, -9.4f, 4.6f, -3.4f, 0, 9, 1.5f, 1.5f, -0.8f, -7, 4.6f}, {1.2f, -9.4f, 4.6f, 3.4f, 0, 9, 1.5f, 1.5f, 0.8f, -7, 4.6f},
        {0, -9, 4.4f, 0, -1.4f, 7, 1.9f, 1.4f, 0, -5, 3.4f}};
    /** Super Saiyajin: tudo para cima e aberto para os lados, com três mechas na testa. */
    private static final float[][] SUPER = {
        {0, -7.4f, 1.8f, 0.4f, -18.2f, 5.6f, 2.9f, 2.3f, 0, 1, 0.8f}, {-2.8f, -6.6f, 2, -7.4f, -14.6f, 6, 2.2f, 2.2f, -1, 1.4f, 0.8f}, {2.8f, -6.6f, 2, 7.8f, -14, 6, 2.2f, 2.2f, 1, 1.4f, 0.8f},
        {0.6f, -7.6f, 0, 1.6f, -20, 1.5f, 3, 2.7f, -0.5f, 0, -0.6f},
        {-2.2f, -7.4f, 0, -5.4f, -18, 1.6f, 2.6f, 2.6f, -1.4f, 1, 0},
        {2.8f, -7.2f, 0, 7, -17.4f, 1.6f, 2.6f, 2.6f, 1.6f, 1, 0},
        {-3.5f, -6.4f, 0.6f, -9.4f, -14, 2, 2.1f, 2.4f, -1.6f, 1.4f, 0},
        {3.7f, -6.2f, 0.6f, 10.2f, -12.6f, 2, 2.1f, 2.4f, 1.6f, 1.4f, 0},
        {-4, -4.6f, 1.4f, -9, -8, 3, 1.5f, 2, -1.2f, 1.2f, 0}, {4, -4.6f, 1.4f, 9, -8, 3, 1.5f, 2, 1.2f, 1.2f, 0},
        {-1.4f, -7.8f, -3.2f, -3.2f, -15.4f, -4, 1.9f, 1.5f, -0.6f, 0.6f, -1.2f},
        {1.8f, -7.8f, -3.2f, 3.6f, -14, -4, 1.8f, 1.5f, 0.6f, 0.6f, -1.2f},
        {0, -6.4f, 3.2f, 0, -15.4f, 9, 2.8f, 2, 0, 1.4f, 1.6f},
        {-2.6f, -5.4f, 3.2f, -5, -11.6f, 9, 2.2f, 1.9f, -0.6f, 1.2f, 1.6f}, {2.6f, -5.4f, 3.2f, 5, -11.6f, 9, 2.2f, 1.9f, 0.6f, 1.2f, 1.6f},
        {0, -3.4f, 4, 0, -6, 9, 2.7f, 1.5f, 0, 1.2f, 1},
        {-2.4f, -8.2f, -4.4f, -4.6f, -3.8f, -5.2f, 1.3f, 0.8f, -0.5f, 0, -1},
        {0, -8.4f, -4.5f, -0.8f, -5, -5.6f, 1.2f, 0.8f, 0, 0, -1},
        {2.4f, -8.2f, -4.4f, 4, -4.4f, -5.2f, 1.3f, 0.8f, 0.6f, 0, -1}};
    /** Super Saiyajin 2: mais alto, fino e separado, com uma só mecha caindo na testa. */
    private static final float[][] SUPER_2 = {
        {0, -7.4f, 1.8f, 0.2f, -22, 5.2f, 2.4f, 2.1f, 0, 1.4f, 0.8f}, {-2.6f, -6.8f, 1.8f, -6.2f, -18, 5.6f, 2, 2.1f, -1, 1.8f, 0.8f}, {2.6f, -6.8f, 1.8f, 6.2f, -18, 5.6f, 2, 2.1f, 1, 1.8f, 0.8f},
        {0, -7.6f, 0, 0.6f, -24, 1.4f, 2.5f, 2.4f, 0, 0, 0},
        {-2.2f, -7.5f, 0, -4.6f, -21.5f, 1.8f, 2.2f, 2.3f, -1, 1.4f, 0}, {2.2f, -7.5f, 0, 4.6f, -21.5f, 1.8f, 2.2f, 2.3f, 1, 1.4f, 0},
        {-3.5f, -6.8f, 0.4f, -8.2f, -17.6f, 2.2f, 1.8f, 2.1f, -1.6f, 2, 0}, {3.5f, -6.8f, 0.4f, 8.2f, -17.6f, 2.2f, 1.8f, 2.1f, 1.6f, 2, 0},
        {-4, -5.4f, 1, -9.6f, -12.6f, 3, 1.4f, 1.9f, -1.6f, 1.8f, 0}, {4, -5.4f, 1, 9.6f, -12.6f, 3, 1.4f, 1.9f, 1.6f, 1.8f, 0},
        {-4, -3.8f, 1.8f, -8, -7, 4, 1.1f, 1.6f, -1, 1.2f, 0}, {4, -3.8f, 1.8f, 8, -7, 4, 1.1f, 1.6f, 1, 1.2f, 0},
        {0, -7.8f, -3.2f, 0, -18.6f, -4, 1.7f, 1.4f, 0, 1, -1.4f},
        {-2.6f, -7.8f, -3.1f, -4.6f, -16, -3.8f, 1.6f, 1.4f, -0.8f, 1, -1.2f}, {2.6f, -7.8f, -3.1f, 4.6f, -16, -3.8f, 1.6f, 1.4f, 0.8f, 1, -1.2f},
        {0, -6.4f, 3.2f, 0, -19, 8, 2.4f, 1.9f, 0, 2, 2},
        {-2.6f, -5.6f, 3.2f, -4.8f, -15, 8.4f, 2, 1.8f, -0.6f, 1.8f, 2}, {2.6f, -5.6f, 3.2f, 4.8f, -15, 8.4f, 2, 1.8f, 0.6f, 1.8f, 2},
        {0, -3.6f, 4, 0, -9, 9, 2.4f, 1.5f, 0, 1.6f, 1.4f},
        {1.2f, -8.4f, -4.5f, 0.2f, -3.8f, -5.8f, 1, 0.7f, 0.6f, 0, -1.2f}};
    /** Super Saiyajin 3: topo para trás e três camadas de juba, a mais longa até os joelhos. */
    private static final float[][] SUPER_3 = {
        {0, -6, 3.8f, 0, 19, 9, 3.6f, 2.6f, 0, -6, 7},
        {-2.8f, -5.6f, 3.4f, -4.6f, 17, 8.4f, 3.2f, 2.4f, -1.6f, -5, 6}, {2.8f, -5.6f, 3.4f, 4.6f, 17, 8.4f, 3.2f, 2.4f, 1.6f, -5, 6},
        {-4, -4.6f, 2.4f, -8.4f, 13, 6.6f, 2.6f, 2.2f, -2.6f, -4, 4}, {4, -4.6f, 2.4f, 8.4f, 13, 6.6f, 2.6f, 2.2f, 2.6f, -4, 4},
        {0, -7.6f, 2.8f, 0, 11, 13, 3.2f, 2.2f, 0, -5, 6.5f},
        {-2.6f, -7.2f, 2.2f, -6.2f, 8, 11.6f, 2.8f, 2.1f, -1.6f, -5, 5}, {2.6f, -7.2f, 2.2f, 6.2f, 8, 11.6f, 2.8f, 2.1f, 1.6f, -5, 5},
        {-4, -6.2f, 1, -9.6f, 3, 7.6f, 2.2f, 2.2f, -2.2f, -4.5f, 3}, {4, -6.2f, 1, 9.6f, 3, 7.6f, 2.2f, 2.2f, 2.2f, -4.5f, 3},
        {0, -8, 1.4f, 0, -1, 13, 2.8f, 2, 0, -5, 4},
        {-3, -7.6f, 1, -8.6f, -3.4f, 8.8f, 2.2f, 2.2f, -1.4f, -3.6f, 2}, {3, -7.6f, 1, 8.6f, -3.4f, 8.8f, 2.2f, 2.2f, 1.4f, -3.6f, 2},
        {0, -8, -2, 0, -15.6f, 3, 2.4f, 2, 0, -0.6f, -2.4f},
        {-2.2f, -7.9f, -1.8f, -5.6f, -14, 3.4f, 2.2f, 2, -0.6f, -0.6f, -2}, {2.2f, -7.9f, -1.8f, 5.6f, -14, 3.4f, 2.2f, 2, 0.6f, -0.6f, -2},
        {-4, -8, -3.8f, -5.2f, 0, -4.4f, 1.1f, 1.1f, -0.9f, 0, -0.8f}, {4, -8, -3.8f, 5.2f, 0, -4.4f, 1.1f, 1.1f, 0.9f, 0, -0.8f},
        {-1.8f, -8.2f, -4.4f, -3.6f, -5, -5.4f, 1, 0.7f, -0.6f, -0.4f, -1}, {1.8f, -8.2f, -4.4f, 3.6f, -5, -5.4f, 1, 0.7f, 0.6f, -0.4f, -1}};
    /** Blocos grossos de grossura quase igual: x, y, z, lado, para trás, meia-largura, meia-profundidade, comprimento, curva, arco. */
    /** Volume para todo lado: poucos blocos, bem grossos. */
    private static final float[][] FULL = {
        {-1.8f, -8, -2, -34, -14, 2.7f, 2, 11.6f, 0, 150}, {1.8f, -8, -2, 34, -14, 2.7f, 2, 11.6f, 0, 150},
        {-1.8f, -8.4f, 1, -24, 6, 2.9f, 2.4f, 12.6f, 0, 156}, {1.8f, -8.4f, 1, 24, 6, 2.9f, 2.4f, 12.6f, 0, 156},
        {0, -8.2f, -0.6f, 4, -8, 2.6f, 2.4f, 5.4f, 0, 0}, {0, -8, 2.4f, 0, 24, 3, 2.2f, 10, 100},
        {-3.4f, -6.6f, 0, -80, 2, 2.2f, 2.6f, 7.6f, 0, 110}, {3.4f, -6.6f, 0, 80, 2, 2.2f, 2.6f, 7.6f, 0, 110},
        {-2.6f, -6.8f, 3, -40, 46, 2.5f, 2.2f, 9, 80}, {2.6f, -6.8f, 3, 40, 46, 2.5f, 2.2f, 9, 80}, {0, -4.4f, 3.6f, 0, 110, 3.2f, 1.9f, 5, 30},
        {-2.7f, -8.4f, -4.3f, 202, 2, 1.7f, 0.9f, 3.8f, 0}, {2.7f, -8.4f, -4.3f, 158, 2, 1.7f, 0.9f, 3.8f, 0}, {0, -8.5f, -4.5f, 180, 2, 1.2f, 0.8f, 2.4f, 0}};
    /** Camadas que caem em volta: franja, laterais e nuca, com uma segunda camada mais curta por cima. */
    private static final float[][] FALLEN = {
        {-3.4f, -8.6f, -4.5f, 188, 3, 1.5f, 0.7f, 5.4f, 0}, {-0.8f, -8.7f, -4.7f, 196, 4, 1.5f, 0.7f, 3.4f, 0}, {1.3f, -8.7f, -4.7f, 166, 4, 1.5f, 0.7f, 3.4f, 0}, {3.7f, -8.6f, -4.5f, 172, 3, 1.2f, 0.7f, 6.4f, 0},
        {-4.7f, -8.2f, -1.9f, 184, 0, 0.7f, 1.9f, 8, 0}, {-4.7f, -8.2f, 1.9f, 185, -2, 0.7f, 1.9f, 9, 0}, {4.7f, -8.2f, -1.9f, 176, 0, 0.7f, 1.9f, 8, 0}, {4.7f, -8.2f, 1.9f, 175, -2, 0.7f, 1.9f, 9, 0},
        {-2.6f, -8.2f, 4.6f, 183, 3, 2.1f, 0.7f, 8.8f, 0}, {2.2f, -8.2f, 4.7f, 178, 3, 2.3f, 0.7f, 9.4f, 0},
        {-4.4f, -9.2f, -2.6f, 202, 4, 0.9f, 1.6f, 4.4f, 0}, {-4.5f, -9.2f, 0.8f, 204, -2, 0.9f, 1.7f, 5, 0}, {4.4f, -9.2f, -2.6f, 158, 4, 0.9f, 1.6f, 4.4f, 0}, {4.5f, -9.2f, 0.8f, 156, -2, 0.9f, 1.7f, 5, 0},
        {-2, -9.2f, 4.4f, 184, 15, 2, 0.9f, 4.8f, 0}, {2, -9.2f, 4.4f, 176, 15, 2, 0.9f, 4.8f, 0},
        {-2.3f, -9.5f, -1.4f, 258, 0, 1, 2.2f, 3, 0}, {2.3f, -9.5f, -1.4f, 102, 0, 1, 2.2f, 3, 0}, {0, -9.5f, 1.6f, 0, 92, 2.8f, 1, 3.6f, 0}};

    static void form(ModelBrush b, FormShape shape, int c) {
        b.grain = Grain.HAIR;
        ModelBrush lit = shape == FormShape.POTENCIAL_LIBERADO ? b : b.lit();
        switch (shape) {
            case SUPER_SAIYAJIN_2 -> { cap(lit, c, -4.4f, -2.6f); strands(lit, SUPER_2, c, 1, 1.15f); }
            // O mesmo corte, curto: levanta sem virar cabelo de Saiyajin.
            case POTENCIAL_LIBERADO -> { cap(lit, c, -4.4f, -2.6f); strands(lit, SUPER_2, c, 0.6f, 1.15f); }
            case SUPER_SAIYAJIN_3 -> { cap(lit, c, -2.6f, 0); strands(lit, SUPER_3, c, 1, 2.4f); }
            default -> { cap(lit, c, -4, -2.4f); strands(lit, SUPER, c, 1, 1.15f); }
        }
    }
    /** Mechas que afinam até a ponta; vizinhas alternam o tom para não virarem uma massa só. length encurta todas; late maior segura a grossura por mais tempo. */
    private static void strands(ModelBrush b, float[][] all, int c, float length, float late) {
        for (int i = 0; i < all.length; i++) {
            float[] v = all[i];
            b.strand(v[0], v[1], v[2], (v[3] - v[0]) * length, (v[4] - v[1]) * length, (v[5] - v[2]) * length, v[6], v[7], v[8] * length, v[9] * length, v[10] * length, late,
                i % 3 == 0 ? c : i % 3 == 1 ? mix(c, 0xFFFFFF, 11) : dark(c, 88));
        }
    }

    static void draw(ModelBrush b, HairStyle style, int c) {
        b.grain = Grain.HAIR;
        switch (style) {
            case PICOS_SOLTOS -> { cap(b, c, -3.6f, -1.6f); strands(b, LOOSE, c, 1, 1.35f); }
            case CHAMA_ALTA -> { cap(b, c, -4, -2.4f); strands(b, FLAME, c, 1, 1.15f); }
            case JUBA_LONGA -> { cap(b, c, -2.6f, 0); strands(b, MANE, c, 1, 2.2f); }
            case MECHAS_CAIDAS -> { cap(b, c, -1, 0); spikes(b, FALLEN, c); }
            case JUBA_CHEIA -> { cap(b, c, -3, -1.2f); spikes(b, FULL, c); }
            case ESPETADO_CURTO -> { cap(b, c, -4.4f, -2.6f); strands(b, SHORT, c, 1, 1.1f); }
            case FRANJA_LATERAL -> { cap(b, c, -0.6f, 0.6f); strands(b, SWEPT, c, 1, 3); }
            case RABO_ALTO -> {
                cap(b, c, -3.4f, -1.8f); strands(b, TIED, c, 1, 1.8f);
                b.at(0, -8.2f, 3.2f); b.rotate(140, 0, 0);
                b.taper(1.9f, 1.7f, 1.5f, 1.4f, -0.6f, 1, dark(c, 90)); b.taper(1.7f, 1.6f, 1.7f, 1.6f, 1, 2, dark(c, 50));
                b.end();
                strands(b, PONY, c, 1, 2);
            }
            default -> { }
        }
    }

    /** Touca que cobre o couro cabeludo; side e back dizem até onde os lados e a nuca descem. */
    private static void cap(ModelBrush b, int c, float side, float back) {
        b.loft(c, shine(c), -7.7f, 4.62f, 4.62f, -8.5f, 4.6f, 4.6f, -9.1f, 4, 4, -9.5f, 2.6f, 2.6f, -9.65f, 0, 0);
        b.box(-4.6f, -7.8f, -4.6f, 9.2f, 0.9f, 0.9f, c);
        for (int s = -1; s <= 1; s += 2) {
            b.box(s < 0 ? -4.6f : 3.8f, -7.8f, -4.2f, 0.8f, 2.6f, 2.2f, c);
            b.shade(s < 0 ? -4.6f : 3.8f, -7.8f, -2, 0.8f, side + 7.8f, 6.5f, c, dark(c, 76));
        }
        b.shade(-4.6f, -7.8f, 3.8f, 9.2f, back + 7.8f, 0.8f, dark(c, 94), dark(c, 72));
    }
    private static int shine(int c) { return mix(c, 0xFFFFFF, 9); }
    /** Cobre o cabelo da skin comum, deixando o rosto, nas raças sem cabelo. */
    static void bald(ModelBrush b, int skin) {
        b.box(-4.6f, -8.6f, -4.6f, 9.2f, 1.9f, 9.2f, skin);
        for (int s = -1; s <= 1; s += 2) b.box(s < 0 ? -4.6f : 3.8f, -6.8f, -4.2f, 0.8f, 6.8f, 8.8f, dark(skin, 95));
        b.box(-4.6f, -6.8f, 3.8f, 9.2f, 6.8f, 0.8f, dark(skin, 97));
    }
    private static void spikes(ModelBrush b, float[][] all, int c) {
        for (int i = 0; i < all.length; i++) {
            float[] v = all[i];
            b.lock(v[0], v[1], v[2], v[3], v[4], v[5] * 1.1f, v[6] * 1.1f, v[7] * 1.08f, v[8] * 1.2f, i % 3 == 0 ? c : i % 3 == 1 ? mix(c, 0xFFFFFF, 16) : dark(c, 84), v.length > 9 ? v[9] : 0, all == FALLEN ? 0.3f : 0.46f);
        }
    }
}
