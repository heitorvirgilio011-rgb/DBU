package br.com.dbu.experimental.core.combat;

/** Validação do tempo do jogo recebido de fora. */
public final class Ticks {
    private Ticks() {}
    public static boolean valid(long now) { return now >= 0 && now <= ExperimentalNumbers.MAX_TICK; }
    /** Falso para tick inválido ou anterior ao último já processado. */
    public static boolean accepts(long last, long now) { return valid(now) && now >= last; }
    /** Ticks a cobrar: zero na primeira vez e no tick repetido, limitado após pausa longa. */
    public static long elapsed(long last, long now) {
        return last < 0 ? 0 : Math.min(now - last, ExperimentalNumbers.MAX_CATCHUP_TICKS);
    }
    public static long remaining(long until, long now) { return Math.max(0, until - now); }
}
