package br.com.dbu.experimental.core.world;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

/** Plantas das construções do céu, em Java puro: posição relativa ao centro do piso (y=0) e a letra do material. */
public final class SkyBuild {
    public record Spot(int x, int y, int z) {}
    /** Onde o jogador aparece: em pé sobre o piso, olhando para o norte (z negativo). */
    public record Plan(String id, String label, Map<Spot, Character> blocks, Spot arrival) {}
    /*
     * W branco   A amarelo   V vermelho   C ciano   Q pilar   L luz   G verde   T tronco   F folhas   D terra   B tijolo   P rosa
     * N nuvem amarela   '.' ar (abre porta e interior)
     */
    private final Map<Spot, Character> out = new LinkedHashMap<>();
    private SkyBuild() {}

    public static Plan find(String id) {
        return switch (id) { case "mirante" -> lookout(); case "alem" -> beyond(); default -> null; };
    }
    private void set(int x, int y, int z, char c) { if (c == '.') out.remove(new Spot(x, y, z)); else out.put(new Spot(x, y, z), c); }
    private void box(int x0, int y0, int z0, int x1, int y1, int z1, char c) {
        for (int y = y0; y <= y1; y++) for (int x = x0; x <= x1; x++) for (int z = z0; z <= z1; z++) set(x, y, z, c);
    }
    /** Disco cheio, ou só o anel de fora com a espessura dada. */
    private void disc(int cx, int y, int cz, double r, double thick, char c) {
        int n = (int) Math.ceil(r);
        for (int x = -n; x <= n; x++) for (int z = -n; z <= n; z++) {
            double d = Math.sqrt(x * x + z * z);
            if (d <= r && d > r - thick) set(cx + x, y, cz + z, c);
        }
    }
    private void dome(int cx, int y, int cz, int r, char c) {
        for (int h = 0; h <= r; h++) disc(cx, y + h, cz, Math.sqrt(r * r - h * h) + 0.4, 99, c);
    }
    private Plan plan(String id, String label, Spot arrival) { return new Plan(id, label, Collections.unmodifiableMap(out), arrival); }

    // ---- Mirante do Céu: disco branco com casco listrado, templo de três andares, pinheiros e postes ----
    private static Plan lookout() {
        SkyBuild b = new SkyBuild();
        int r = 34, deep = 15;
        b.disc(0, 0, 0, r, 99, 'W');
        b.disc(0, 0, 0, r, 1.6, 'A');
        for (int d = 1; d <= deep; d++) {
            double here = hull(r, deep, d - 1), below = d == deep ? 0 : hull(r, deep, d);
            int n = (int) Math.ceil(here);
            for (int x = -n; x <= n; x++) for (int z = -n; z <= n; z++) {
                double dist = Math.sqrt(x * x + z * z);
                if (dist > here || dist < below - 1.5) continue;
                double band = d + 1.4 * Math.sin(Math.atan2(z, x) * 7);
                b.set(x, -d, z, band < 3 ? 'A' : band < 7 ? 'V' : band < 12 ? 'A' : band < 14 ? 'C' : 'W');
            }
        }
        // Templo: três andares redondos.
        int z = -13;
        drum(b, 0, 1, z, 10, 7); drum(b, 0, 9, z, 7, 5);
        b.disc(0, 15, z, 5.4, 99, 'A');
        for (int a = 0; a < 8; a++) { int px = (int) Math.round(4 * Math.cos(a * Math.PI / 4)), pz = (int) Math.round(4 * Math.sin(a * Math.PI / 4)); for (int y = 16; y <= 18; y++) b.set(px, y, z + pz, 'Q'); }
        b.set(0, 16, z, 'L');
        b.disc(0, 19, z, 5.4, 99, 'W'); b.dome(0, 20, z, 5, 'A'); b.set(0, 26, z, 'A');
        b.box(-1, 1, z + 9, 1, 3, z + 11, '.');
        b.box(-2, 4, z + 10, 2, 4, z + 12, 'P'); b.box(-2, 1, z + 12, -2, 3, z + 12, 'Q'); b.box(2, 1, z + 12, 2, 3, z + 12, 'Q');
        b.set(0, 7, z, 'L'); b.set(0, 13, z, 'L');
        for (int s = -1; s <= 1; s += 2) {
            drum(b, s * 16, 1, z, 4, 6); b.dome(s * 16, 9, z, 3, 'A'); b.set(s * 16, 13, z, 'A');
            b.box(s * 16 - 0, 1, z + 3, s * 16, 2, z + 5, '.'); b.set(s * 16, 6, z, 'L');
            // Canteiros com pinheiros ao longo do caminho, perto do templo e na borda.
            planter(b, s * 11, 5, 23); for (int t = 7; t <= 22; t += 5) pine(b, s * 11, t, 8);
            for (int t = -4; t <= 12; t += 4) { int edge = (int) Math.round(Math.sqrt(29 * 29 - t * t)); b.box(s * edge - 1, 1, t - 1, s * edge + 1, 1, t + 1, 'B'); pine(b, s * edge, t, 10); }
            lamp(b, s * 20, -22, 17); lamp(b, s * 25, -13, 14);
        }
        return b.plan("mirante", "Mirante do Céu", new Spot(0, 1, 27));
    }
    private static double hull(int r, int deep, int d) { double k = d / (double) deep; return r * Math.sqrt(1 - k * k); }
    /** Andar redondo oco: parede branca, janelas, forro branco e beiral amarelo. */
    private static void drum(SkyBuild b, int cx, int y, int cz, int r, int h) {
        for (int i = 0; i < h; i++) b.disc(cx, y + i, cz, r, 1.5, 'W');
        for (int a = 0; a < 8; a++) {
            double turn = (a + 0.5) * Math.PI / 4;
            for (int i = 2; i < h - 2; i++) for (double d = r - 2; d <= r; d += 0.5) b.set(cx + (int) Math.round(d * Math.cos(turn)), y + i, cz + (int) Math.round(d * Math.sin(turn)), '.');
        }
        b.disc(cx, y + h - 1, cz, r + 1, 99, 'A');
        b.disc(cx, y + h, cz, r, 99, 'W');
    }
    private static void planter(SkyBuild b, int x, int z0, int z1) { b.box(x - 2, 1, z0, x + 2, 1, z1, 'B'); b.box(x - 1, 1, z0 + 1, x + 1, 1, z1 - 1, 'D'); }
    /** Pinheiro alto e estreito, em cima de um canteiro. */
    private static void pine(SkyBuild b, int x, int z, int h) {
        for (int i = 0; i < h; i++) {
            double r = i < 2 ? 0 : i == h - 1 ? 0.6 : i % 2 == 0 ? 2.1 : 1.5;
            if (r > 0) b.disc(x, 2 + i, z, r, 99, 'F');
            if (i < h - 1) b.set(x, 2 + i, z, 'T');
        }
        b.set(x, 2 + h, z, 'F');
    }
    private static void lamp(SkyBuild b, int x, int z, int h) {
        b.box(x, 1, z, x, h, z, 'Q');
        for (int i = -3; i <= 3; i++) b.disc(x, h + 3 + i, z, Math.sqrt(12 - i * i) + 0.2, 99, i % 2 == 0 ? 'W' : 'L');
    }

    // ---- Palácio do Além: pátio murado sobre nuvens amarelas, torres vermelhas e brancas e telhados verdes ----
    private static Plan beyond() {
        SkyBuild b = new SkyBuild();
        for (int x = -44; x <= 44; x++) for (int z = -44; z <= 44; z++) {
            double wave = 41.5 + 1.8 * Math.sin(x * 0.45) + 1.8 * Math.cos(z * 0.38), d = Math.pow(Math.pow(Math.abs(x), 6) + Math.pow(Math.abs(z), 6), 1 / 6.0);
            if (d > wave) continue;
            b.set(x, 0, z, 'N');
            if (d < wave - 2) b.set(x, -1, z, 'N');
            if (d < wave - 5 && Math.sin(x * 0.3) + Math.cos(z * 0.27) > 0.1) b.set(x, -2, z, 'N');
        }
        int w = 35;
        b.box(-w, 1, -w, w, 4, -w, 'V'); b.box(-w, 1, w, w, 4, w, 'V'); b.box(-w, 1, -w, -w, 4, w, 'V'); b.box(w, 1, -w, w, 4, w, 'V');
        // Caminho: praça branca, portão e a trilha comprida que termina em um disco.
        b.box(-2, 0, -8, 2, 0, w + 4, 'W'); b.box(-13, 0, -8, 13, 0, -3, 'W'); b.box(-16, 0, w + 1, 16, 0, w + 4, 'W');
        b.box(-1, 0, w + 5, 1, 0, 66, 'G'); b.disc(0, 0, 68, 4.3, 99, 'V'); b.disc(0, 0, 68, 2.6, 99, 'G');
        b.box(-6, 1, w - 3, 6, 5, w + 3, 'W'); b.box(-5, 1, w - 2, 5, 5, w + 2, '.'); b.box(-6, 5, w - 3, 6, 5, w + 3, 'V');
        b.box(-2, 1, w - 3, 2, 4, w + 3, '.'); b.set(0, 5, w, 'L');
        roof(b, 0, 6, w, 9, 6, 5);
        // Salão de dois andares.
        hall(b, 0, 1, -18, 12, 8, 6); roof(b, 0, 7, -18, 15, 11, 4);
        hall(b, 0, 11, -18, 8, 5, 5); roof(b, 0, 16, -18, 11, 8, 7);
        b.box(-2, 1, -10, 2, 4, -10, '.'); b.set(0, 6, -18, 'L'); b.set(0, 15, -18, 'L');
        for (int s = -1; s <= 1; s += 2) {
            hall(b, s * 28, 1, -14, 4, 9, 5); roof(b, s * 28, 6, -14, 6, 11, 5);
            b.box(s * 24, 1, -15, s * 24, 3, -13, '.'); b.set(s * 28, 5, -14, 'L');
            tower(b, s * 24, 16); tower(b, s * 20, -30);
        }
        return b.plan("alem", "Palácio do Além", new Spot(0, 1, 28));
    }
    /** Sala retangular oca: paredes brancas com faixa vermelha embaixo e em cima, e forro. */
    private static void hall(SkyBuild b, int cx, int y, int cz, int hx, int hz, int h) {
        b.box(cx - hx, y, cz - hz, cx + hx, y + h - 1, cz + hz, 'W');
        b.box(cx - hx, y, cz - hz, cx + hx, y, cz + hz, 'V'); b.box(cx - hx, y + h - 1, cz - hz, cx + hx, y + h - 1, cz + hz, 'V');
        b.box(cx - hx + 1, y, cz - hz + 1, cx + hx - 1, y + h - 2, cz + hz - 1, '.');
        if (y > 1) b.box(cx - hx + 1, y - 1, cz - hz + 1, cx + hx - 1, y - 1, cz + hz - 1, 'W');
        for (int x = -hx + 3; x <= hx - 3; x += 3) if (Math.abs(x) > 2) b.set(cx + x, y + 2, cz + hz, '.');
    }
    /** Telhado verde de quatro águas que encolhe a cada camada, com pontas brancas nos cantos e cumeeira vermelha. */
    private static void roof(SkyBuild b, int cx, int y, int cz, int hx, int hz, int layers) {
        for (int i = 0; i < layers && hx - i >= 0 && hz - i >= 0; i++) b.box(cx - hx + i, y + i, cz - hz + i, cx + hx - i, y + i, cz + hz - i, 'G');
        for (int sx = -1; sx <= 1; sx += 2) for (int sz = -1; sz <= 1; sz += 2) { b.set(cx + sx * hx, y + 1, cz + sz * hz, 'W'); b.set(cx + sx * (hx + 1), y + 2, cz + sz * (hz + 1), 'W'); b.set(cx + sx * hx, y + 2, cz + sz * hz, 'W'); }
        int top = Math.min(layers, Math.min(hx, hz) + 1);
        b.box(cx - Math.max(0, hx - top), y + top, cz, cx + Math.max(0, hx - top), y + top, cz, 'V');
    }
    private static void tower(SkyBuild b, int x, int z) {
        b.disc(x, 1, z, 5.4, 99, 'W');
        for (int i = 0; i < 3; i++) b.disc(x, 2 + i, z, 5.4 - i * 0.8, 99, 'G');
        for (int y = 5; y <= 21; y++) for (int dx = -3; dx <= 3; dx++) for (int dz = -3; dz <= 3; dz++) {
            double d = Math.sqrt(dx * dx + dz * dz);
            if (d > 3.3 || d < 2) continue;
            // Faixas vermelhas com cruzes entre elas.
            int turn = Math.floorMod((int) Math.round(Math.atan2(dz, dx) / (Math.PI / 6)), 3), row = y % 6;
            b.set(x + dx, y, z + dz, row == 0 || turn == 0 && row >= 2 && row <= 4 || row == 3 ? 'V' : 'W');
        }
        for (int i = 0; i < 5; i++) b.disc(x, 22 + i, z, 5.2 - i, 99, 'G');
        b.box(x, 27, z, x, 30, z, 'W');
    }
}
