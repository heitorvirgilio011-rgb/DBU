package br.com.dbu.experimental.core.custom;

import java.util.Objects;

final class Checks {
    private Checks() {}
    static void range(String name, int value, int min, int max) {
        if (value < min || value > max)
            throw new IllegalArgumentException(name + ": use um valor de " + min + " a " + max + ".");
    }
    static void present(Object... values) {
        for (Object v : values) if (Objects.isNull(v)) throw new IllegalArgumentException("Opção não informada.");
    }
}
