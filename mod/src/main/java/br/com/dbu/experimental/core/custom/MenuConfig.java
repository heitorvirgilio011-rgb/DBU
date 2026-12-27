package br.com.dbu.experimental.core.custom;

import java.util.Collections;
import java.util.EnumMap;
import java.util.Map;

/** Menu e tela. O mapa sempre tem todos os elementos; os ausentes recebem a posição padrão. */
public record MenuConfig(MenuTheme theme, Rgb accent, int scale, Map<HudElement, HudPosition> positions) {
    public static final int MIN_SCALE = 75, MAX_SCALE = 150;
    private static final Map<HudElement, HudPosition> DEFAULT_POSITIONS = Map.of(
        HudElement.KI_BAR, new HudPosition(HudAnchor.TOP_LEFT, 8, 8),
        HudElement.TP_COUNTER, new HudPosition(HudAnchor.TOP_LEFT, 8, 28),
        HudElement.MISSION, new HudPosition(HudAnchor.TOP_RIGHT, 8, 8),
        HudElement.TIPS, new HudPosition(HudAnchor.BOTTOM_RIGHT, 8, 48));
    public static final MenuConfig DEFAULT = new MenuConfig(MenuTheme.SLATE, new Rgb(0xE0A458), 100, Map.of());

    public MenuConfig {
        Checks.present(theme, accent, positions);
        Checks.range("Escala", scale, MIN_SCALE, MAX_SCALE);
        EnumMap<HudElement, HudPosition> all = new EnumMap<>(DEFAULT_POSITIONS);
        for (Map.Entry<HudElement, HudPosition> e : positions.entrySet()) {
            Checks.present(e.getKey(), e.getValue());
            all.put(e.getKey(), e.getValue());
        }
        positions = Collections.unmodifiableMap(all);
    }
    public HudPosition position(HudElement element) { return positions.get(element); }
    public MenuConfig withPosition(HudElement element, HudPosition position) {
        Checks.present(element, position);
        EnumMap<HudElement, HudPosition> copy = new EnumMap<>(positions);
        copy.put(element, position);
        return new MenuConfig(theme, accent, scale, copy);
    }
}
