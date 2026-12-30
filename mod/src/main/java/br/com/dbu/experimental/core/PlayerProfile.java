package br.com.dbu.experimental.core;

/** Estado lógico de um jogador. Nenhuma classe deste pacote depende de Minecraft. */
public final class PlayerProfile {
    public static final int SAVE_VERSION = 1;
    private final RaceId race;
    private long tp;
    private int ki = GameRules.MAX_KI;
    private int mentalMastery;
    private long lastMentalRewardTick = -1L;
    private long lastPhysicalRewardTick = -1L;
    private long lastKiChargeTick = -1L;
    private MissionStage stage = MissionStage.NOT_STARTED;
    private boolean didPhysical;
    private boolean didMental;
    private boolean mentalSkipped;
    private boolean missionRewarded;
    private double originX, originY, originZ;
    private String originDimension = "";

    public PlayerProfile(RaceId race) {
        if (race == null) throw new IllegalArgumentException("race null");
        this.race = race;
    }

    public RaceId race() { return race; }
    public long tp() { return tp; }
    public int ki() { return ki; }
    public int mentalMastery() { return mentalMastery; }
    public long lastMentalRewardTick() { return lastMentalRewardTick; }
    public long lastPhysicalRewardTick() { return lastPhysicalRewardTick; }
    public long lastKiChargeTick() { return lastKiChargeTick; }
    public MissionStage stage() { return stage; }
    public boolean didPhysical() { return didPhysical; }
    public boolean didMental() { return didMental; }
    public boolean mentalSkipped() { return mentalSkipped; }
    public boolean missionRewarded() { return missionRewarded; }
    public double originX() { return originX; }
    public double originY() { return originY; }
    public double originZ() { return originZ; }
    public String originDimension() { return originDimension; }

    private void addTp(long amount) {
        if (amount < 0) throw new IllegalArgumentException("negative TP");
        tp = Math.min(GameRules.MAX_TP, tp + Math.min(race.scaleTp(amount), GameRules.MAX_TP));
    }

    /** TP de luta, com o ritmo da raça. Devolve quanto entrou de fato. */
    public long earnCombatTp(long base) { long before = tp; addTp(base); return tp - before; }
    /** Ticks que faltam para treinar de novo; 0 = pronto. */
    public long physicalWait(long now) { return physicalTrainingReady(now) ? 0 : Math.max(1, lastPhysicalRewardTick + GameRules.PHYSICAL_COOLDOWN_TICKS - now); }
    public long mentalWait(long now) { return mentalTrainingReady(now) ? 0 : Math.max(1, lastMentalRewardTick + GameRules.MENTAL_COOLDOWN_TICKS - now); }

    /** Gasto de TP é tudo ou nada. */
    public boolean spendTp(long amount) {
        if (amount < 0 || amount > tp) return false;
        tp -= amount;
        return true;
    }

    public boolean consumeKi(int amount) {
        if (amount < 0 || amount > ki) return false;
        ki -= amount;
        return true;
    }

    /** Ki ganho junto com um máximo maior; nunca passa dele. */
    public void gainKi(int amount, int max) {
        if (amount < 0 || max < 1 || max > GameRules.KI_LIMIT) throw new IllegalArgumentException("invalid Ki gain");
        ki = Math.max(ki, Math.min(max, ki + amount));
    }

    public boolean chargeKi(long tick) { return chargeKi(tick, GameRules.MAX_KI); }
    /** A carga é uma parte do máximo: quem tem mais Ki não demora mais para encher. */
    public boolean chargeKi(long tick, int max) {
        if (max < 1 || max > GameRules.KI_LIMIT) throw new IllegalArgumentException("invalid max Ki");
        if (!isCooldownReady(lastKiChargeTick, tick, GameRules.KI_CHARGE_COOLDOWN_TICKS)) return false;
        if (ki >= max) return false;
        ki = Math.min(max, ki + Math.max(15, max * 15 / 100));
        lastKiChargeTick = tick;
        return true;
    }

    public boolean physicalTraining(long tick) {
        return physicalTraining(tick, GameRules.PHYSICAL_REWARD_TP, GameRules.PHYSICAL_COOLDOWN_TICKS, true);
    }

    /** success=false: treino falhou; paga a espera e não rende nada. */
    public boolean physicalTraining(long tick, long baseTp, long wait, boolean success) {
        if (!physicalTrainingReady(tick)) return false;
        lastPhysicalRewardTick = shifted(tick, wait, GameRules.PHYSICAL_COOLDOWN_TICKS);
        if (!success) return true;
        addTp(baseTp);
        if (stage == MissionStage.TRAIN) {
            didPhysical = true;
            updateTrainingStage();
        }
        return true;
    }

    public boolean mentalTrainingReady(long tick) {
        return isCooldownReady(lastMentalRewardTick, tick, GameRules.MENTAL_COOLDOWN_TICKS);
    }

    public boolean physicalTrainingReady(long tick) {
        return isCooldownReady(lastPhysicalRewardTick, tick, GameRules.PHYSICAL_COOLDOWN_TICKS);
    }

    public void completeMentalTraining(long tick) {
        completeMentalTraining(tick, GameRules.MENTAL_REWARD_TP, GameRules.MENTAL_COOLDOWN_TICKS, true);
    }

    public void completeMentalTraining(long tick, long baseTp, long wait, boolean success) {
        if (!mentalTrainingReady(tick)) throw new IllegalStateException("mental cooldown");
        lastMentalRewardTick = shifted(tick, wait, GameRules.MENTAL_COOLDOWN_TICKS);
        if (!success) return;
        addTp(baseTp);
        mentalMastery = Math.min(10_000, mentalMastery + 1);
        if (stage == MissionStage.TRAIN) {
            didMental = true;
            updateTrainingStage();
        }
    }

    /** Rota basica (decisao do fundador): segue ao combate sem treino mental. Nao concede TP nem maestria. */
    public boolean skipMentalRoute() {
        if (stage != MissionStage.TRAIN || !didPhysical || didMental) return false;
        mentalSkipped = true; stage = MissionStage.FIGHT; return true;
    }

    private void updateTrainingStage() {
        if (stage == MissionStage.TRAIN && didPhysical && didMental) stage = MissionStage.FIGHT;
    }

    public boolean startMission(double x, double y, double z, String dimension) {
        if (stage != MissionStage.NOT_STARTED || dimension == null || dimension.isBlank() ||
                !Double.isFinite(x) || !Double.isFinite(y) || !Double.isFinite(z)) return false;
        originX = x; originY = y; originZ = z;
        originDimension = dimension;
        stage = MissionStage.EXPLORE;
        return true;
    }

    public boolean finishExplore(double x, double y, double z, String dimension) {
        if (stage != MissionStage.EXPLORE || !originDimension.equals(dimension) ||
                !Double.isFinite(x) || !Double.isFinite(y) || !Double.isFinite(z)) return false;
        double dx = x - originX, dz = z - originZ;
        if (dx * dx + dz * dz < GameRules.EXPLORE_DISTANCE_SQUARED) return false;
        stage = MissionStage.TRAIN;
        return true;
    }

    /** Idempotente: nenhuma recompensa duplicada, inclusive após relog. */
    public boolean completeMission() {
        if (stage != MissionStage.FIGHT || missionRewarded) return false;
        missionRewarded = true;
        stage = MissionStage.COMPLETED;
        addTp(GameRules.QUEST_REWARD_TP);
        return true;
    }

    /** A espera variável cabe no formato atual do save: só desloca o instante do último treino. */
    private static long shifted(long tick, long wait, long base) {
        if (wait < 0) throw new IllegalArgumentException("negative wait");
        return Math.max(0, tick + wait - base);
    }

    /** Mesmo personagem com outra raça. As regras de quando pode ficam em RaceChangeRules. */
    public PlayerProfile withRace(RaceId target, long tpCost) {
        if (tpCost < 0 || tpCost > tp) throw new IllegalArgumentException("invalid cost");
        return restore(target.id(), tp - tpCost, ki, mentalMastery, lastMentalRewardTick, lastPhysicalRewardTick, lastKiChargeTick,
            stage.name(), didPhysical, didMental, mentalSkipped, missionRewarded, originX, originY, originZ, originDimension);
    }

    /** Recompensa de história: valor cheio, sem multiplicador de raça. */
    public void grantStoryTp(long amount) {
        if (amount < 0) throw new IllegalArgumentException("negative TP");
        tp = Math.min(GameRules.MAX_TP, tp + Math.min(amount, GameRules.MAX_TP));
    }

    private static boolean isCooldownReady(long previous, long now, long delay) {
        // previous muito à frente = relógio do mundo voltou; sem isto a espera quase não acabaria.
        // A folga cobre a espera alongada por shifted(), então voltar pouco o relógio não a encurta.
        return now >= 0 && (previous < 0 || previous - now > delay * 4 || (now >= previous && now - previous >= delay));
    }

    /** Leitura estrita: invalidez aborta o carregamento e NÃO apaga dados anteriores. */
    public static PlayerProfile restore(String raceId, long tp, int ki, int mastery,
            long lastMental, long lastPhysical, long lastCharge, String stageId,
            boolean physical, boolean mental, boolean rewarded,
            double x, double y, double z, String dim) {
        return restore(raceId,tp,ki,mastery,lastMental,lastPhysical,lastCharge,stageId,physical,mental,false,rewarded,x,y,z,dim);
    }

    public static PlayerProfile restore(String raceId, long tp, int ki, int mastery,
            long lastMental, long lastPhysical, long lastCharge, String stageId,
            boolean physical, boolean mental, boolean skipped, boolean rewarded,
            double x, double y, double z, String dim) {
        RaceId race = RaceId.parse(raceId).orElseThrow(() -> new IllegalArgumentException("invalid race"));
        if (!race.id().equals(raceId) || tp < 0 || tp > GameRules.MAX_TP ||
                ki < 0 || ki > GameRules.KI_LIMIT || mastery < 0 || mastery > 10_000 ||
                lastMental < -1 || lastPhysical < -1 || lastCharge < -1 ||
                !Double.isFinite(x) || !Double.isFinite(y) || !Double.isFinite(z) ||
                dim == null || dim.length() > 200) throw new IllegalArgumentException("invalid profile values");
        MissionStage stage = MissionStage.fromSaved(stageId);
        if ((stage == MissionStage.COMPLETED) != rewarded ||
                (stage == MissionStage.FIGHT && (!physical || (!mental && !skipped))) ||
                (skipped && (mental || (stage != MissionStage.FIGHT && stage != MissionStage.COMPLETED))) ||
                ((stage == MissionStage.EXPLORE || stage == MissionStage.TRAIN || stage == MissionStage.FIGHT || stage == MissionStage.COMPLETED) && dim.isBlank()))
            throw new IllegalArgumentException("inconsistent mission state");
        PlayerProfile p = new PlayerProfile(race);
        p.tp=tp; p.ki=ki; p.mentalMastery=mastery;
        p.lastMentalRewardTick=lastMental; p.lastPhysicalRewardTick=lastPhysical;
        p.lastKiChargeTick=lastCharge; p.stage=stage; p.didPhysical=physical;
        p.didMental=mental; p.mentalSkipped=skipped; p.missionRewarded=rewarded;
        p.originX=x; p.originY=y; p.originZ=z; p.originDimension=dim;
        return p;
    }
}
