package br.com.dbu.experimental.core.custom;

public record StoryConfig(StoryDifficulty difficulty, StoryPace pace, boolean tips) {
    public static final StoryConfig DEFAULT = new StoryConfig(StoryDifficulty.NORMAL, StoryPace.FULL, true);
    public StoryConfig { Checks.present(difficulty, pace); }
}
