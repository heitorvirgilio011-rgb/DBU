package com.envisiongames.dbu.progress;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

/**
 * Small, server-authoritative domain prototype.
 * This implementation is intentionally in-memory; durable storage is a separate adapter.
 */
public final class RewardLedger {
    public enum Status {
        CLAIMED, ALREADY_CLAIMED, NOT_COMPLETED, INVALID_REWARD,
        NOT_OWNER, INVALID_AMOUNT, INVALID_ID
    }

    public record ClaimKey(UUID playerId, String characterId, String missionId, String rewardId) {}
    public record ClaimResult(Status status, long balance) {}

    private final Set<ClaimKey> claimed = new HashSet<>();
    private final Map<String, Long> balances = new HashMap<>();

    /**
     * The caller must supply identity and mission facts resolved by trusted server code,
     * never values asserted by the client.
     */
    public synchronized ClaimResult claim(
            UUID authenticatedPlayer,
            UUID characterOwner,
            String characterId,
            String missionId,
            String rewardId,
            boolean missionCompleted,
            boolean rewardBelongsToMission,
            long amount) {
        if (authenticatedPlayer == null || characterOwner == null
                || blank(characterId) || blank(missionId) || blank(rewardId)) {
            return new ClaimResult(Status.INVALID_ID, 0);
        }
        String balanceKey = authenticatedPlayer + "/" + characterId;
        long current = balances.getOrDefault(balanceKey, 0L);
        if (!authenticatedPlayer.equals(characterOwner)) {
            return new ClaimResult(Status.NOT_OWNER, current);
        }
        if (!missionCompleted) {
            return new ClaimResult(Status.NOT_COMPLETED, current);
        }
        if (!rewardBelongsToMission) {
            return new ClaimResult(Status.INVALID_REWARD, current);
        }
        if (amount <= 0 || Long.MAX_VALUE - current < amount) {
            return new ClaimResult(Status.INVALID_AMOUNT, current);
        }

        ClaimKey key = new ClaimKey(authenticatedPlayer, characterId, missionId, rewardId);
        if (claimed.contains(key)) {
            return new ClaimResult(Status.ALREADY_CLAIMED, current);
        }

        // One synchronized critical section: mark and credit are observed atomically.
        claimed.add(key);
        long updated = current + amount;
        balances.put(balanceKey, updated);
        return new ClaimResult(Status.CLAIMED, updated);
    }

    public synchronized long balance(UUID playerId, String characterId) {
        if (playerId == null || blank(characterId)) return 0;
        return balances.getOrDefault(playerId + "/" + characterId, 0L);
    }

    public synchronized int claimCount() {
        return claimed.size();
    }

    private static boolean blank(String value) {
        return value == null || value.isBlank();
    }
}
