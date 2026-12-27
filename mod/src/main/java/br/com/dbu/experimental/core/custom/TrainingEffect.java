package br.com.dbu.experimental.core.custom;

/** Porcentagens sobre a regra base. O ganho arredonda para baixo e os custos, para cima: a sobra nunca favorece o jogador. */
public record TrainingEffect(int gainPercent, int kiCostPercent, int waitPercent, int failurePercent) {
    /** TP inteiro a entregar e a sobra em centésimos, que o servidor guarda para o próximo treino da mesma atividade. */
    public record Award(long tp, int carry) {}

    public Award award(int baseTp, int carry) {
        if (baseTp < 0) throw new IllegalArgumentException("TP negativo.");
        Checks.range("Sobra de TP", carry, 0, 99);
        long hundredths = (long) baseTp * gainPercent + carry;
        return new Award(hundredths / 100, (int) (hundredths % 100));
    }
    public int kiCost(int base) { return Math.toIntExact(up(base, kiCostPercent)); }
    public long waitTicks(long base) { return up(base, waitPercent); }
    /** roll: sorteio de 0 a 99 feito no servidor. Em falha, Ki e espera são cobrados e não há TP. */
    public boolean fails(int roll) {
        Checks.range("Sorteio", roll, 0, 99);
        return roll < failurePercent;
    }
    private static long up(long base, int percent) {
        if (base < 0) throw new IllegalArgumentException("Valor negativo.");
        return Math.addExact(Math.multiplyExact(base, (long) percent), 99L) / 100L;
    }
}
