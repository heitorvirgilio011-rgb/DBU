package dbu.lab.character;

import java.util.Objects;
import java.util.UUID;

/** Immutable, Forge-independent v1 character state. All mutations are server-side. */
public record CharacterState(
        int schemaVersion,
        UUID characterId,
        long revision,
        Race race,
        Attributes attributes,
        Resources resources,
        Progression progression) {

    public enum Race { SAIYAN }

    public record Attributes(int strength, int defense, int kiPower, int stamina) {
        public Attributes {
            nonNegative(strength, "strength");
            nonNegative(defense, "defense");
            nonNegative(kiPower, "kiPower");
            nonNegative(stamina, "stamina");
        }
    }

    public record Resources(int health, int ki, int stamina) {
        public Resources {
            nonNegative(health, "health");
            nonNegative(ki, "ki");
            nonNegative(stamina, "stamina");
        }
    }

    public record Progression(int level, long experience, int trainingPoints) {
        public Progression {
            if (level < 1) throw new IllegalArgumentException("level must be >= 1");
            nonNegative(experience, "experience");
            nonNegative(trainingPoints, "trainingPoints");
        }
    }

    public CharacterState {
        if (schemaVersion != 1) throw new IllegalArgumentException("unsupported schemaVersion");
        Objects.requireNonNull(characterId, "characterId");
        if (revision < 0) throw new IllegalArgumentException("revision must be >= 0");
        Objects.requireNonNull(race, "race");
        Objects.requireNonNull(attributes, "attributes");
        Objects.requireNonNull(resources, "resources");
        Objects.requireNonNull(progression, "progression");
    }

    public static CharacterState newSaiyan(UUID serverGeneratedId) {
        return new CharacterState(1, serverGeneratedId, 0, Race.SAIYAN,
                new Attributes(0, 0, 0, 0),
                new Resources(100, 0, 0),
                new Progression(1, 0, 0));
    }

    /** Accepts only the exact current revision; stale or overflowed writes fail closed. */
    public CharacterState withResources(long expectedRevision, Resources next) {
        if (expectedRevision != revision) throw new RevisionConflictException(revision, expectedRevision);
        if (revision == Long.MAX_VALUE) throw new IllegalStateException("revision exhausted");
        return new CharacterState(schemaVersion, characterId, revision + 1, race,
                attributes, Objects.requireNonNull(next, "next"), progression);
    }

    private static void nonNegative(long value, String field) {
        if (value < 0) throw new IllegalArgumentException(field + " must be non-negative");
    }

    public static final class RevisionConflictException extends IllegalStateException {
        public RevisionConflictException(long actual, long expected) {
            super("stale revision: expected " + expected + ", actual " + actual);
        }
    }
}