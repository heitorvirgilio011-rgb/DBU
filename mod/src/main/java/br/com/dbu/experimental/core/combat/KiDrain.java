package br.com.dbu.experimental.core.combat;

/** Custo por segundo em Ki inteiro. A fração fica guardada, então ligar e desligar não sai de graça. */
public final class KiDrain {
    private static final long UNITS_PER_KI = 1000L * ExperimentalNumbers.TICKS_PER_SECOND;
    private long pending;

    /**
     * @param milliKiPerSecond milésimos de Ki por segundo
     * @return verdadeiro se ainda resta Ki depois da cobrança
     */
    public boolean advance(int milliKiPerSecond, long ticks, KiPool ki) {
        if (milliKiPerSecond < 0 || ticks < 0 || ticks > ExperimentalNumbers.MAX_CATCHUP_TICKS)
            throw new IllegalArgumentException("invalid drain");
        pending += milliKiPerSecond * ticks;
        long due = pending / UNITS_PER_KI;
        if (due > 0) {
            int paid = (int) Math.min(due, ki.ki());
            if (paid > 0 && !ki.consume(paid)) throw new IllegalStateException("Ki changed during drain");
            pending %= UNITS_PER_KI;
        }
        return ki.ki() > 0;
    }
}
