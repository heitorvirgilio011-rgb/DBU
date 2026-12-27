package br.com.dbu.experimental.core.form;

import br.com.dbu.experimental.core.PlayerProfile;

/** Conquista exigida para liberar. O TP é marco alcançado e não é gasto. */
public record FormRequirements(int mentalMastery, long tp, boolean firstMissionDone) {
    public FormRequirements {
        if (mentalMastery < 0 || tp < 0) throw new IllegalArgumentException("invalid requirements");
    }
    /** O que falta, em texto para o jogador; vazio quando nada falta. */
    public String missing(int mind, long ownedTp, boolean missionDone) {
        StringBuilder s = new StringBuilder();
        if (mind < mentalMastery) s.append(mentalMastery - mind).append(mentalMastery - mind == 1 ? " treino mental" : " treinos mentais");
        if (ownedTp < tp) s.append(s.isEmpty() ? "" : ", ").append(tp - ownedTp).append(" TP");
        if (firstMissionDone && !missionDone) s.append(s.isEmpty() ? "" : ", ").append("O Caminho do Guerreiro");
        return s.toString();
    }
    public boolean metBy(PlayerProfile p) {
        return p != null && p.mentalMastery() >= mentalMastery && p.tp() >= tp && (!firstMissionDone || p.missionRewarded());
    }
}
