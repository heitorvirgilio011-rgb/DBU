package com.envisiongames.dbu.progress;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.UUID;

public final class DurableRewardStoreTest {
    private static final UUID PLAYER = UUID.fromString("aaaaaaaa-aaaa-aaaa-aaaa-aaaaaaaaaaaa");
    private static final DurableRewardStore.ClaimKey KEY =
            new DurableRewardStore.ClaimKey(PLAYER, "saiyan-001", "first-steps", "tp-100");

    public static void main(String[] args) throws Exception {
        Path dir = Files.createTempDirectory("dbu-tx253-");
        Path file = dir.resolve("rewards.dat");
        try {
            DurableRewardStore first = new DurableRewardStore(file);
            var credited = first.claim(KEY, 125);
            check(credited.status() == DurableRewardStore.Status.CLAIMED, "first claim");
            check(credited.balance() == 125, "first balance");

            DurableRewardStore afterRestart = new DurableRewardStore(file);
            check(afterRestart.balance(PLAYER, "saiyan-001") == 125, "balance survives restart");
            var duplicate = afterRestart.claim(KEY, 125);
            check(duplicate.status() == DurableRewardStore.Status.ALREADY_CLAIMED,
                    "duplicate rejected after restart");
            check(afterRestart.balance(PLAYER, "saiyan-001") == 125, "restart duplicate no credit");

            Path corrupt = dir.resolve("corrupt.dat");
            Files.writeString(corrupt, "not-a-dbu-store");
            boolean rejected = false;
            try { new DurableRewardStore(corrupt); }
            catch (java.io.IOException expected) { rejected = true; }
            check(rejected, "corrupt store rejected without overwrite");

            check(afterRestart.claimCount() == 1, "one durable claim");
            System.out.println("TX253 TESTS PASSED: restart, duplicate-after-restart, corruption");
        } finally {
            try (var paths = Files.walk(dir)) {
                paths.sorted(java.util.Comparator.reverseOrder()).forEach(path -> {
                    try { Files.deleteIfExists(path); } catch (Exception ignored) { }
                });
            }
        }
    }

    private static void check(boolean condition, String label) {
        if (!condition) throw new AssertionError(label);
    }
}
