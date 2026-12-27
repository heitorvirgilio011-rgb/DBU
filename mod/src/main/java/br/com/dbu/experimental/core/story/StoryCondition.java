package br.com.dbu.experimental.core.story;

import java.util.Map;

/** Comparação de uma variável da história com um inteiro. */
public record StoryCondition(String variable, Op op, int value) {
    public enum Op {
        EQ("=="), NE("!="), GE(">="), LE("<="), GT(">"), LT("<");

        private final String symbol;
        Op(String symbol) { this.symbol = symbol; }

        static Op of(String symbol) {
            for (Op op : values()) if (op.symbol.equals(symbol)) return op;
            throw new IllegalArgumentException("operador desconhecido: " + symbol);
        }
    }

    public boolean test(Map<String, Integer> variables) {
        Integer current = variables.get(variable);
        if (current == null) throw new IllegalStateException("variável não declarada: " + variable);
        return switch (op) {
            case EQ -> current == value;
            case NE -> current != value;
            case GE -> current >= value;
            case LE -> current <= value;
            case GT -> current > value;
            case LT -> current < value;
        };
    }
}
