package dbu.lab.character;

import java.util.UUID;

public final class CharacterStateTest {
    private static int checks;
    private static void check(boolean ok, String message) {
        checks++;
        if (!ok) throw new AssertionError(message);
    }
    private static void rejects(Runnable action, String message) {
        try { action.run(); throw new AssertionError("expected rejection: " + message); }
        catch (IllegalArgumentException | IllegalStateException expected) { checks++; }
    }
    public static void main(String[] args) {
        UUID id = UUID.fromString("9f8c0e1a-9d4c-4c8d-8f0c-0a7f9f6b0001");
        CharacterState initial = CharacterState.newSaiyan(id);
        check(initial.characterId().equals(id), "stable server identity");
        check(initial.race() == CharacterState.Race.SAIYAN, "v1 race");
        check(initial.revision() == 0, "initial revision");
        CharacterState changed = initial.withResources(0,
                new CharacterState.Resources(90, 10, 5));
        check(changed.revision() == 1, "revision increments once");
        check(changed.characterId().equals(initial.characterId()), "identity preserved");
        check(initial.resources().health() == 100, "immutable original unchanged");
        rejects(() -> changed.withResources(0, initial.resources()), "stale revision");
        rejects(() -> new CharacterState.Attributes(-1, 0, 0, 0), "negative attribute");
        rejects(() -> new CharacterState.Resources(1, -1, 0), "negative resource");
        rejects(() -> new CharacterState.Progression(0, 0, 0), "invalid level");
        rejects(() -> new CharacterState(2, id, 0, CharacterState.Race.SAIYAN,
                initial.attributes(), initial.resources(), initial.progression()), "unknown schema");
        System.out.println("TX265_CHARACTER_STATE_TEST=PASS checks=" + checks);
    }
}