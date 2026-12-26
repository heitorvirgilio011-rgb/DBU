package org.dbu.persistence;

import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.FutureTask;
import java.util.concurrent.TimeUnit;

/** Regression for bounded same-JVM contention and lock release after timeout. */
public final class ProfileFileLockTimeoutTest {
    public static void main(String[] args) throws Exception {
        Path profile = Files.createTempDirectory("dbu-tx128-").resolve("player.json");
        CountDownLatch held = new CountDownLatch(1);
        CountDownLatch release = new CountDownLatch(1);
        FutureTask<Void> holder = new FutureTask<>(() -> {
            try (ProfileFileLock ignored = ProfileFileLock.acquire(profile, Duration.ofSeconds(2))) {
                held.countDown();
                if (!release.await(3, TimeUnit.SECONDS)) throw new AssertionError("release signal missing");
            }
            return null;
        });
        Thread thread = new Thread(holder, "tx128-lock-holder");
        thread.start();
        if (!held.await(2, TimeUnit.SECONDS)) throw new AssertionError("holder did not acquire lock");

        long start = System.nanoTime();
        boolean timedOut = false;
        try (ProfileFileLock ignored = ProfileFileLock.acquire(profile, Duration.ofMillis(150))) {
            throw new AssertionError("contender unexpectedly acquired lock");
        } catch (java.io.IOException expected) {
            timedOut = expected.getMessage().contains("Timed out waiting for in-JVM profile lock");
        }
        long elapsedMs = TimeUnit.NANOSECONDS.toMillis(System.nanoTime() - start);
        if (!timedOut) throw new AssertionError("expected bounded in-JVM timeout");
        if (elapsedMs < 100 || elapsedMs > 1500) throw new AssertionError("timeout outside tolerance: " + elapsedMs + "ms");

        release.countDown();
        holder.get(3, TimeUnit.SECONDS);
        try (ProfileFileLock ignored = ProfileFileLock.acquire(profile, Duration.ofSeconds(1))) { }
        System.out.println("PASS: same-JVM contention times out within bound (" + elapsedMs + "ms)");
        System.out.println("PASS: lock remains acquirable after holder releases");
    }
}
