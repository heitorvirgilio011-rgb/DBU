package br.com.dbu.experimental.core.story;

/**
 * Recompensa paga uma única vez por save.
 * O {@code id} é gravado no save: não reutilize nem renomeie sem migração.
 */
public record StoryReward(String id, Type type, String value, int amount) {
    public enum Type { TP, ITEM }
}
