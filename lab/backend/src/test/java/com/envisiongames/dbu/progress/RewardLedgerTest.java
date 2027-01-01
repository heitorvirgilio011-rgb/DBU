package com.envisiongames.dbu.progress;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

public final class RewardLedgerTest {
    private static final UUID PLAYER = UUID.fromString("aaaaaaaa-aaaa-aaaa-aaaa-aaaaaaaaaaaa");
    private static final String CHARACTER = "saiyan-001";

    public static void main(String[] args) throws Exception {
        validClaimCreditsExactlyOnce();
        duplicateClaimDoesNotMutateBalance();
        incompleteMissionIsRejected();
        foreignCharacterIsRejected();
        invalidRewardAndAmountAreRejected();
        invalidIdsAndOverflowAreRejected();
        concurrentDuplicateClaimsCreditOnce();
        System.out.println("TX252 TESTS PASSED: 7 scenarios");
    }

    private static void validClaimCreditsExactlyOnce() {
        RewardLedger ledger = new RewardLedger();
        var result = claim(ledger, PLAYER, true, true, 125);
        check(result.status() == RewardLedger.Status.CLAIMED, "valid claim status");
        check(result.balance() == 125, "valid claim balance");
        check(ledger.claimCount() == 1, "valid claim count");
    }

    private static void duplicateClaimDoesNotMutateBalance() {
        RewardLedger ledger = new RewardLedger();
        claim(ledger, PLAYER, true, true, 125);
        var retry = claim(ledger, PLAYER, true, true, 125);
        check(retry.status() == RewardLedger.Status.ALREADY_CLAIMED, "duplicate status");
        check(retry.balance() == 125, "duplicate balance unchanged");
        check(ledger.claimCount() == 1, "duplicate claim count unchanged");
    }

    private static void incompleteMissionIsRejected() {
        RewardLedger ledger = new RewardLedger();
        var result = claim(ledger, PLAYER, false, true, 125);
        check(result.status() == RewardLedger.Status.NOT_COMPLETED, "incomplete mission");
        check(ledger.balance(PLAYER, CHARACTER) == 0, "no credit for incomplete mission");
    }

    private static void foreignCharacterIsRejected() {
        RewardLedger ledger = new RewardLedger();
        UUID other = UUID.fromString("bbbbbbbb-bbbb-bbbb-bbbb-bbbbbbbbbbbb");
        var result = ledger.claim(PLAYER, other, CHARACTER, "first-steps", "tp-100",
                true, true, 125);
        check(result.status() == RewardLedger.Status.NOT_OWNER, "foreign owner");
        check(ledger.claimCount() == 0, "foreign claim not recorded");
    }

    private static void invalidRewardAndAmountAreRejected() {
        RewardLedger ledger = new RewardLedger();
        var invalidReward = claim(ledger, PLAYER, true, false, 125);
        check(invalidReward.status() == RewardLedger.Status.INVALID_REWARD, "reward membership");
        var invalidAmount = claim(ledger, PLAYER, true, true, 0);
        check(invalidAmount.status() == RewardLedger.Status.INVALID_AMOUNT, "zero amount");
        check(ledger.balance(PLAYER, CHARACTER) == 0, "invalid inputs do not credit");
    }

    private static void invalidIdsAndOverflowAreRejected() {
        RewardLedger ledger = new RewardLedger();
        var blankId = ledger.claim(PLAYER, PLAYER, " ", "first-steps", "tp-100",
                true, true, 1);
        check(blankId.status() == RewardLedger.Status.INVALID_ID, "blank character id");

        var nearLimit = claim(ledger, PLAYER, true, true, Long.MAX_VALUE - 5);
        check(nearLimit.status() == RewardLedger.Status.CLAIMED, "large valid credit");
        var overflow = ledger.claim(PLAYER, PLAYER, CHARACTER, "second-mission", "tp-10",
                true, true, 10);
        check(overflow.status() == RewardLedger.Status.INVALID_AMOUNT, "overflow rejected");
        check(overflow.balance() == Long.MAX_VALUE - 5, "overflow leaves balance unchanged");
    }

    private static void concurrentDuplicateClaimsCreditOnce() throws Exception {
        RewardLedger ledger = new RewardLedger();
        int workers = 32;
        ExecutorService pool = Executors.newFixedThreadPool(workers);
        CountDownLatch ready = new CountDownLatch(workers);
        CountDownLatch start = new CountDownLatch(1);
        List<Future<RewardLedger.ClaimResult>> results = new ArrayList<>();
        for (int i = 0; i < workers; i++) {
            results.add(pool.submit(() -> {
                ready.countDown();
                start.await();
                return claim(ledger, PLAYER, true, true, 125);
            }));
        }
        ready.await();
        start.countDown();
        int credited = 0;
        int duplicates = 0;
        for (Future<RewardLedger.ClaimResult> future : results) {
            var status = future.get().status();
            if (status == RewardLedger.Status.CLAIMED) credited++;
            if (status == RewardLedger.Status.ALREADY_CLAIMED) duplicates++;
        }
        pool.shutdownNow();
        check(credited == 1, "exactly one concurrent claim credited");
        check(duplicates == workers - 1, "all other concurrent claims rejected as duplicates");
        check(ledger.balance(PLAYER, CHARACTER) == 125, "concurrent balance exactly once");
        check(ledger.claimCount() == 1, "concurrent ledger contains one key");
    }

    private static RewardLedger.ClaimResult claim(
            RewardLedger ledger, UUID owner, boolean completed, boolean belongs, long amount) {
        return ledger.claim(owner, owner, CHARACTER, "first-steps", "tp-100",
                completed, belongs, amount);
    }

    private static void check(boolean condition, String label) {
        if (!condition) throw new AssertionError(label);
    }
}
