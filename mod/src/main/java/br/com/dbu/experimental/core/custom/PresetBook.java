package br.com.dbu.experimental.core.custom;

import java.text.Normalizer;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Optional;

/** Até 5 predefinições, com nomes únicos sem diferenciar maiúsculas. Imutável. */
public final class PresetBook {
    public static final int MAX_PRESETS = 5, MAX_NAME = 24;
    public static final PresetBook EMPTY = new PresetBook(List.of());
    public record Preset(String name, Customization customization) {
        public Preset {
            Checks.present(customization);
            name = normalizeName(name).orElseThrow(() -> new IllegalArgumentException("Nome de predefinição inválido."));
        }
    }
    /** Em caso de recusa, book é o mesmo de antes. */
    public record Change(boolean ok, PresetBook book, String message) {}

    private final List<Preset> presets;
    private PresetBook(List<Preset> presets) { this.presets = List.copyOf(presets); }

    /** 1 a 24 letras, números, espaços, hífens ou sublinhados, começando por letra ou número. */
    public static Optional<String> normalizeName(String raw) {
        if (raw == null || raw.length() > MAX_NAME * 8) return Optional.empty();
        String name = Normalizer.normalize(raw, Normalizer.Form.NFC).strip();
        return name.matches("[\\p{L}\\p{N}][\\p{L}\\p{N} _-]{0," + (MAX_NAME - 1) + "}") ? Optional.of(name) : Optional.empty();
    }
    public List<Preset> presets() { return presets; }
    public Optional<Preset> find(String name) {
        int i = indexOf(name);
        return i < 0 ? Optional.empty() : Optional.of(presets.get(i));
    }
    /** replace=false recusa nome já usado, para a tela pedir confirmação. */
    public Change save(String rawName, Customization c, boolean replace) {
        Checks.present(c);
        Optional<String> name = normalizeName(rawName);
        if (name.isEmpty()) return no("Use de 1 a 24 letras, números, espaços, hífens ou sublinhados, começando por letra ou número.");
        int i = indexOf(name.get());
        if (i >= 0 && !replace) return no("Já existe uma predefinição com esse nome.");
        if (i < 0 && presets.size() >= MAX_PRESETS) return no("Limite de 5 predefinições. Apague uma para salvar outra.");
        List<Preset> copy = new ArrayList<>(presets);
        Preset p = new Preset(name.get(), c);
        if (i >= 0) copy.set(i, p); else copy.add(p);
        return new Change(true, new PresetBook(copy), "Predefinição salva.");
    }
    public Change delete(String name) {
        int i = indexOf(name);
        if (i < 0) return no("Predefinição não encontrada.");
        List<Preset> copy = new ArrayList<>(presets);
        copy.remove(i);
        return new Change(true, new PresetBook(copy), "Predefinição apagada.");
    }
    private Change no(String message) { return new Change(false, this, message); }
    private int indexOf(String raw) {
        String key = normalizeName(raw).map(PresetBook::key).orElse(null);
        if (key != null) for (int i = 0; i < presets.size(); i++) if (key(presets.get(i).name()).equals(key)) return i;
        return -1;
    }
    private static String key(String name) { return name.toLowerCase(Locale.ROOT); }
    @Override public boolean equals(Object o) { return o instanceof PresetBook b && presets.equals(b.presets); }
    @Override public int hashCode() { return presets.hashCode(); }
    @Override public String toString() { return "PresetBook" + presets; }
}
