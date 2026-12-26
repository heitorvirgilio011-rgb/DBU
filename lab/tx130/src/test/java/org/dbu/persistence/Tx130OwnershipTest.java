package org.dbu.persistence;

import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;
import java.util.concurrent.atomic.AtomicReference;

public final class Tx130OwnershipTest {
    public static void main(String[] args) throws Exception {
        Path dir = Files.createTempDirectory("dbu-tx130-");
        Path profile = dir.resolve("player.dat");
        ProfileFileLock held = ProfileFileLock.acquire(profile, Duration.ofSeconds(2));
        AtomicReference<Throwable> crossThread = new AtomicReference<>();
        Thread intruder = new Thread(() -> {
            try { held.close(); } catch (Throwable t) { crossThread.set(t); }
        }, "non-owner");
        intruder.start();
        intruder.join();
        if (!(crossThread.get() instanceof IllegalStateException))
            throw new AssertionError("cross-thread close must be rejected before releasing resources", crossThread.get());
        held.close();
        try (ProfileFileLock reacquired = ProfileFileLock.acquire(profile, Duration.ofSeconds(2))) {
            if (!Files.exists(profile.resolveSibling("player.dat.lock")))
                throw new AssertionError("stable sidecar missing");
        }
        System.out.println("PASS cross-thread close rejected: " + crossThread.get().getClass().getSimpleName());
        System.out.println("PASS owner close releases lock and permits reacquisition");
    }
}