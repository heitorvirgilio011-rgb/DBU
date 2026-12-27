import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

/** Original, dependency-free domain contract. Persistence and server authority are adapters. */
public final class MissionRewardContract {
    private MissionRewardContract() {}

    public record ClaimKey(String playerId, String missionId) {
        public ClaimKey {
            if (playerId == null || playerId.isBlank()) throw new IllegalArgumentException("playerId required");
            if (missionId == null || missionId.isBlank()) throw new IllegalArgumentException("missionId required");
        }
    }

    public record State(Map<ClaimKey, Integer> receipts, Map<String, Integer> balances) {
        public State {
            receipts = Map.copyOf(Objects.requireNonNull(receipts));
            balances = Map.copyOf(Objects.requireNonNull(balances));
        }
        public static State empty() { return new State(Map.of(), Map.of()); }
    }

    public enum Status { GRANTED, ALREADY_CLAIMED }
    public record Outcome(State state, Status status, int creditedTp) {}

    public static Outcome claim(State before, String playerId, String missionId, int rewardTp) {
        Objects.requireNonNull(before, "state");
        if (rewardTp < 0) throw new IllegalArgumentException("rewardTp must be non-negative");
        ClaimKey key = new ClaimKey(playerId, missionId);
        if (before.receipts().containsKey(key))
            return new Outcome(before, Status.ALREADY_CLAIMED, 0);

        int current = before.balances().getOrDefault(playerId, 0);
        int next = Math.addExact(current, rewardTp);
        Map<ClaimKey, Integer> receipts = new HashMap<>(before.receipts());
        Map<String, Integer> balances = new HashMap<>(before.balances());
        receipts.put(key, rewardTp);
        balances.put(playerId, next);
        return new Outcome(new State(receipts, balances), Status.GRANTED, rewardTp);
    }
}
