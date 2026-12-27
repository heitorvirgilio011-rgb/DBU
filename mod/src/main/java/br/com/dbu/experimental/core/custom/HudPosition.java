package br.com.dbu.experimental.core.custom;

/** Posição medida do canto para dentro, em pixels da interface. */
public record HudPosition(HudAnchor anchor, int offsetX, int offsetY) {
    public static final int MAX_OFFSET = 400;
    public record Point(int x, int y) {}
    public HudPosition {
        Checks.present(anchor);
        Checks.range("Distância horizontal", offsetX, 0, MAX_OFFSET);
        Checks.range("Distância vertical", offsetY, 0, MAX_OFFSET);
    }
    /** Canto superior esquerdo do elemento, sempre dentro da tela quando ele cabe nela. */
    public Point resolve(int screenW, int screenH, int width, int height) {
        return new Point(axis(anchor.right(), offsetX, screenW - width), axis(anchor.bottom(), offsetY, screenH - height));
    }
    private static int axis(boolean fromEnd, int offset, int free) {
        return Math.max(0, Math.min(fromEnd ? free - offset : offset, Math.max(0, free)));
    }
}
