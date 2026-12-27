package br.com.dbu.experimental.core.custom;

import java.util.Optional;

/** Opção de lista. O id vai para o save: NÃO altere sem migração aprovada. */
public interface Option {
    String id();
    String label();

    /** Comparação exata: o id gravado é a única forma aceita. */
    static <E extends Enum<E> & Option> Optional<E> parse(Class<E> type, String id) {
        for (E e : type.getEnumConstants()) if (e.id().equals(id)) return Optional.of(e);
        return Optional.empty();
    }
}
