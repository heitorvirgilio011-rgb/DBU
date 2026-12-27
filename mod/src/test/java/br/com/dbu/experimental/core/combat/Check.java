package br.com.dbu.experimental.core.combat;

/** Apoio mínimo aos autotestes: registra todas as falhas e encerra com código 1 se houver alguma. */
public final class Check {
    private static int total, failed;
    private Check() {}
    public static void that(boolean value, String message) {
        total++;
        if (!value) { failed++; System.err.println("FAIL [" + total + "] " + message); }
    }
    public static void near(double got, double want, String message) {
        that(Math.abs(got - want) < 1e-6, message + " (obtido " + got + ", esperado " + want + ")");
    }
    public static void rejects(Runnable action, String message) {
        boolean rejected = false;
        try { action.run(); } catch (IllegalArgumentException ex) { rejected = true; }
        that(rejected, message);
    }
    public static void finish(String name) {
        System.out.println(name + ": " + (total - failed) + "/" + total + (failed == 0 ? " PASS" : " FAIL"));
        if (failed > 0) System.exit(1);
    }
    /** Ki controlado pelo teste. */
    public static final class TestKi implements KiPool {
        public int value;
        public TestKi(int value) { this.value = value; }
        @Override public int ki() { return value; }
        @Override public boolean consume(int amount) {
            if (amount < 0 || amount > value) return false;
            value -= amount;
            return true;
        }
    }
}
