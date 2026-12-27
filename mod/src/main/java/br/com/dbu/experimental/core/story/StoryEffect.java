package br.com.dbu.experimental.core.story;

import java.util.Map;

/** Consequência: define ou soma um valor. O resultado fica sempre entre MIN e MAX. */
public record StoryEffect(String variable, boolean add, int value) {
    public static final int MIN = -9999;
    public static final int MAX = 9999;

    void apply(Map<String, Integer> variables) {
        Integer current = variables.get(variable);
        if (current == null) throw new IllegalStateException("variável não declarada: " + variable);
        long next = add ? (long) current + value : value;
        variables.put(variable, (int) Math.max(MIN, Math.min(MAX, next)));
    }
}
