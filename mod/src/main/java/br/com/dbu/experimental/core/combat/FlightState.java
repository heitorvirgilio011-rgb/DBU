package br.com.dbu.experimental.core.combat;

import static br.com.dbu.experimental.core.combat.ExperimentalNumbers.*;

/** Regra de voo de UM jogador. O movimento em si fica no adaptador Forge. */
public final class FlightState {
    public enum Phase { NO_CHAO, VOANDO, POUSO_SEGURO }
    public enum Pace {
        PAIRAR(HOVER_KI_PER_SECOND, HOVER_SPEED), CRUZEIRO(CRUISE_KI_PER_SECOND, CRUISE_SPEED), RAPIDO(FAST_KI_PER_SECOND, FAST_SPEED);
        private final int kiPerSecond;
        private final double maxSpeed;
        Pace(int kiPerSecond, double maxSpeed) { this.kiPerSecond = kiPerSecond; this.maxSpeed = maxSpeed; }
        public double maxSpeed() { return maxSpeed; }
        /** Ritmo cobrado a partir da velocidade medida no servidor, não do que o cliente diz. */
        public static Pace forSpeed(double horizontalSpeed) {
            if (!Double.isFinite(horizontalSpeed) || horizontalSpeed > CRUISE_SPEED) return RAPIDO;
            return horizontalSpeed > HOVER_SPEED ? CRUZEIRO : PAIRAR;
        }
    }

    private Phase phase = Phase.NO_CHAO;
    private long lastTick = -1;
    private final KiDrain drain = new KiDrain();

    /** @param permitted regras do servidor, dimensão e forma atual permitem voar */
    public ActionResult takeOff(long now, KiPool ki, boolean permitted) {
        if (!Ticks.accepts(lastTick, now)) return ActionResult.TICK_INVALIDO;
        if (phase == Phase.VOANDO) return ActionResult.JA_ATIVO;
        if (!permitted) return ActionResult.NAO_PERMITIDO;
        if (ki.ki() < FLIGHT_MIN_KI || !ki.consume(FLIGHT_TAKEOFF_KI)) return ActionResult.KI_INSUFICIENTE;
        phase = Phase.VOANDO;
        lastTick = now;
        return ActionResult.OK;
    }

    /**
     * Chamar todo tick no servidor. Tocar o chão encerra o pouso seguro, mas não o voo.
     * @param externalFlight criativo, espectador ou elytra assumiram: o mod solta o controle
     */
    public Phase tick(long now, KiPool ki, Pace pace, boolean onGround, boolean permitted, boolean externalFlight) {
        if (!Ticks.accepts(lastTick, now)) return phase;
        long elapsed = Ticks.elapsed(lastTick, now);
        lastTick = now;
        if (externalFlight) phase = Phase.NO_CHAO;
        else if (phase == Phase.VOANDO) {
            Pace charged = pace == null ? Pace.RAPIDO : pace;
            if (!permitted || !drain.advance(charged.kiPerSecond * 1000, elapsed, ki)) phase = Phase.POUSO_SEGURO;
        }
        if (phase == Phase.POUSO_SEGURO && onGround) phase = Phase.NO_CHAO;
        return phase;
    }

    /** Desistir no ar também pousa com segurança. */
    public ActionResult stop() {
        if (phase != Phase.VOANDO) return ActionResult.NAO_ATIVO;
        phase = Phase.POUSO_SEGURO;
        return ActionResult.OK;
    }
    /** Morte: sem pouso pendente ao renascer. */
    public void reset() { phase = Phase.NO_CHAO; }

    public Phase phase() { return phase; }
    public boolean preventsFallDamage() { return phase != Phase.NO_CHAO; }
    /** Limita a descida; subida e queda mais lenta passam iguais. */
    public double limitVerticalSpeed(double velocityY) {
        if (phase != Phase.POUSO_SEGURO) return velocityY;
        return Double.isFinite(velocityY) ? Math.max(velocityY, -SAFE_DESCENT_SPEED) : -SAFE_DESCENT_SPEED;
    }

    /** Único dado de voo a salvar. Quem sai voando volta em pouso seguro, nunca voando. */
    public boolean saveLanding() { return phase != Phase.NO_CHAO; }
    public static FlightState restore(boolean landing) {
        FlightState f = new FlightState();
        if (landing) f.phase = Phase.POUSO_SEGURO;
        return f;
    }
}
