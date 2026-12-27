import java.util.Map;

public final class MissionRewardContractTest {
    private static int passed;
    private static void check(boolean condition, String name) {
        if (!condition) throw new AssertionError(name);
        passed++;
        System.out.println("PASS " + name);
    }
    private static void rejects(Runnable action, Class<? extends RuntimeException> expectedType, String name) {
        try { action.run(); throw new AssertionError("expected rejection: " + name); }
        catch (RuntimeException expected) {
            if (!expectedType.isInstance(expected)) throw new AssertionError("wrong exception: " + name, expected);
            passed++; System.out.println("PASS " + name);
        }
    }
    public static void main(String[] args) {
        var empty = MissionRewardContract.State.empty();
        var first = MissionRewardContract.claim(empty, "player-1", "intro-quest", 50);
        check(first.status() == MissionRewardContract.Status.GRANTED, "first claim grants");
        check(first.state().balances().get("player-1") == 50, "first claim credits balance");
        check(first.state().receipts().size() == 1, "first claim creates one receipt");
        var duplicate = MissionRewardContract.claim(first.state(), "player-1", "intro-quest", 50);
        check(duplicate.status() == MissionRewardContract.Status.ALREADY_CLAIMED, "duplicate is idempotent");
        check(duplicate.state() == first.state(), "duplicate leaves state unchanged");
        check(duplicate.creditedTp() == 0, "duplicate credits zero TP");
        var anotherMission = MissionRewardContract.claim(first.state(), "player-1", "training-quest", 20);
        check(anotherMission.state().balances().get("player-1") == 70, "different mission credits independently");
        var anotherPlayer = MissionRewardContract.claim(first.state(), "player-2", "intro-quest", 50);
        check(anotherPlayer.state().balances().get("player-2") == 50, "same mission is independent per player");
        check(empty.balances().isEmpty() && empty.receipts().isEmpty(), "input state remains immutable");
        rejects(() -> MissionRewardContract.claim(empty, "player-1", "intro-quest", -1), IllegalArgumentException.class, "negative reward rejected");
        rejects(() -> MissionRewardContract.claim(empty, " ", "intro-quest", 1), IllegalArgumentException.class, "blank player rejected");
        rejects(() -> MissionRewardContract.claim(empty, "player-1", "", 1), IllegalArgumentException.class, "blank mission rejected");
        rejects(() -> MissionRewardContract.claim(new MissionRewardContract.State(Map.of(), Map.of("player-1", Integer.MAX_VALUE)), "player-1", "overflow", 1), ArithmeticException.class, "balance overflow rejected");
        System.out.println("RESULT " + passed + "/13 PASS");
    }
}
