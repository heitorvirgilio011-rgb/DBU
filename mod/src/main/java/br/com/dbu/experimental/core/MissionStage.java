package br.com.dbu.experimental.core;

public enum MissionStage {
    NOT_STARTED, EXPLORE, TRAIN, FIGHT, COMPLETED;

    public static MissionStage fromSaved(String input) {
        if (input == null) throw new IllegalArgumentException("mission stage null");
        for (MissionStage stage : values()) if (stage.name().equals(input)) return stage;
        throw new IllegalArgumentException("unknown mission stage: " + input);
    }
}
