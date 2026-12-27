package br.com.dbu.experimental.core.custom;

import java.util.Optional;

/** Opção que também entra no código de visual. O número (0 a 255) é estável e independente da ordem no enum. */
public interface CodedOption extends Option {
    int code();
    String description();

    static <E extends Enum<E> & CodedOption> Optional<E> byCode(Class<E> type, int code) {
        for (E e : type.getEnumConstants()) if (e.code() == code) return Optional.of(e);
        return Optional.empty();
    }
}
