package br.com.dbu.experimental.core.combat;

import static br.com.dbu.experimental.core.combat.ExperimentalNumbers.*;

/**
 * Quanto da própria força UM jogador está soltando. No normal o dano é o de sempre;
 * acima dele o golpe cresce e o Ki escorre, abaixo ele enfraquece e a presença some.
 * Nunca salvo: quem volta ao mundo volta no normal.
 */
public final class PowerRelease {
    private int percent = RELEASE_NORMAL, direction;
    private long lastTick = -1;
    private final KiDrain drain = new KiDrain();

    /** Positivo sobe, negativo desce, zero para. O cliente só diz para que lado. */
    public void hold(double wanted) { direction = Double.isFinite(wanted) ? (int) Math.signum(wanted) : 0; }

    /**
     * Chamar todo tick no servidor.
     * @param canRaise mãos livres: defendendo, carregando ou atordoado não sobe
     * @return verdadeiro se o Ki acabou e o corpo voltou sozinho ao normal
     */
    public boolean tick(long now, KiPool ki, boolean canRaise) {
        if (!Ticks.accepts(lastTick, now)) return false;
        long elapsed = Ticks.elapsed(lastTick, now);
        lastTick = now;
        if (direction == 0 && percent <= RELEASE_NORMAL) return false; // caso comum: nem lê o Ki
        int step = (int) elapsed * RELEASE_PER_TICK;
        if (direction > 0 && canRaise) {
            int limit = ki.ki() > 0 ? RELEASE_MAX : RELEASE_NORMAL;
            if (percent < limit) percent = Math.min(limit, percent + step);
        } else if (direction < 0) percent = Math.max(RELEASE_MIN, percent - step);
        if (percent <= RELEASE_NORMAL || drain.advance((percent - RELEASE_NORMAL) * RELEASE_MILLI_KI_PER_POINT, elapsed, ki)) return false;
        percent = RELEASE_NORMAL;
        direction = 0;
        return true;
    }

    public int percent() { return percent; }
    public boolean raising() { return direction > 0 && percent < RELEASE_MAX; }
    /** Presença escondida: quem sente Ki não lê o poder. */
    public boolean concealed() { return percent <= RELEASE_CONCEALED; }
    public double damageMultiplier() {
        return percent >= RELEASE_NORMAL
                ? 1 + (RELEASE_MAX_DAMAGE - 1) * (percent - RELEASE_NORMAL) / (RELEASE_MAX - RELEASE_NORMAL)
                : 1 - (1 - RELEASE_MIN_DAMAGE) * (RELEASE_NORMAL - percent) / (RELEASE_NORMAL - RELEASE_MIN);
    }
}
