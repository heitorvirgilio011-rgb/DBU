package br.com.dbu.experimental.core.custom;

import java.util.Locale;
import java.util.Optional;

/** Cor opaca de 24 bits. */
public record Rgb(int value) {
    public Rgb {
        if (value < 0 || value > 0xFFFFFF) throw new IllegalArgumentException("Cor fora do limite.");
    }
    public String hex() { return String.format(Locale.ROOT, "#%06X", value); }
    /** Aceita somente #RRGGBB. */
    public static Optional<Rgb> parse(String s) {
        if (s == null || !s.matches("#[0-9A-Fa-f]{6}")) return Optional.empty();
        return Optional.of(new Rgb(Integer.parseInt(s.substring(1), 16)));
    }
}
