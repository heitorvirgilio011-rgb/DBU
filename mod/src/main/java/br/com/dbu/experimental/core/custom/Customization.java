package br.com.dbu.experimental.core.custom;

import java.util.Set;

/** Todas as escolhas do jogador. Imutável: cada alteração cria outro objeto já validado. */
public record Customization(Appearance appearance, AuraConfig aura, TrainingConfig training,
                            StoryConfig story, MenuConfig menu) {
    public static final Customization DEFAULT = new Customization(Appearance.DEFAULT, AuraConfig.DEFAULT,
        TrainingConfig.DEFAULT, StoryConfig.DEFAULT, MenuConfig.DEFAULT);
    public Customization { Checks.present(appearance, aura, training, story, menu); }

    public Customization with(Appearance v) { return new Customization(v, aura, training, story, menu); }
    public Customization with(AuraConfig v) { return new Customization(appearance, v, training, story, menu); }
    public Customization with(TrainingConfig v) { return new Customization(appearance, aura, v, story, menu); }
    public Customization with(StoryConfig v) { return new Customization(appearance, aura, training, v, menu); }
    public Customization with(MenuConfig v) { return new Customization(appearance, aura, training, story, v); }

    /** Copia de outra personalização somente as abas pedidas. */
    public Customization withSections(Customization other, Set<Section> sections) {
        Checks.present(other, sections);
        return new Customization(
            sections.contains(Section.APPEARANCE) ? other.appearance : appearance,
            sections.contains(Section.AURA) ? other.aura : aura,
            sections.contains(Section.TRAINING) ? other.training : training,
            sections.contains(Section.STORY) ? other.story : story,
            sections.contains(Section.MENU) ? other.menu : menu);
    }
}
