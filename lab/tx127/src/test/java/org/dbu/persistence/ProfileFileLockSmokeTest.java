package org.dbu.persistence;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

/** Dependency-free smoke tests; run with assertions enabled. */
public final class ProfileFileLockSmokeTest {
    private static final Duration WAIT = Duration.ofSeconds(5);

    public static void main(String[] args) throws Exception {
        if (args.length == 3 && args[0].equals("worker")) {
            worker(Path.of(args[1]), args[2]);
            return;
        }
        Path root = Files.createTempDirectory("dbu-tx127-");
        sameJvmSerializes(root.resolve("same-player.json"));
        separateProcessesSerialize(root.resolve("cross-process-player.json"));
        System.out.println("PASS: same-JVM serialization");
        System.out.println("PASS: cross-process serialization");
        System.out.println("PASS: stable sidecar retained");
    }

    private static void sameJvmSerializes(Path profile) throws Exception {
        Path events = profile.resolveSibling("same-jvm-events.txt");
        var pool = Executors.newFixedThreadPool(2);
        CountDownLatch ready = new CountDownLatch(2);
        CountDownLatch start = new CountDownLatch(1);
        List<java.util.concurrent.Future<?>> futures = new ArrayList<>();
        for (String id : List.of("A", "B")) {
            futures.add(pool.submit(() -> {
                ready.countDown(); start.await();
                try (ProfileFileLock ignored = ProfileFileLock.acquire(profile, WAIT)) {
                    Files.writeString(events, "start-" + id + "\n", StandardCharsets.UTF_8,
                            java.nio.file.StandardOpenOption.CREATE, java.nio.file.StandardOpenOption.APPEND);
                    Thread.sleep(100);
                    Files.writeString(events, "end-" + id + "\n", StandardCharsets.UTF_8,
                            java.nio.file.StandardOpenOption.APPEND);
                }
                return null;
            }));
        }
        if (!ready.await(2, TimeUnit.SECONDS)) throw new AssertionError("workers not ready");
        start.countDown();
        for (var future : futures) future.get(5, TimeUnit.SECONDS);
        pool.shutdownNow();
        assertPaired(Files.readAllLines(events));
        if (!Files.exists(profile.resolveSibling(profile.getFileName() + ".lock"))) throw new AssertionError("sidecar missing");
    }

    private static void separateProcessesSerialize(Path profile) throws Exception {
        String java = Path.of(System.getProperty("java.home"), "bin", "java").toString();
        String cp = System.getProperty("java.class.path");
        Process a = new ProcessBuilder(java, "-cp", cp, ProfileFileLockSmokeTest.class.getName(), "worker", profile.toString(), "A").start();
        Process b = new ProcessBuilder(java, "-cp", cp, ProfileFileLockSmokeTest.class.getName(), "worker", profile.toString(), "B").start();
        if (!a.waitFor(8, TimeUnit.SECONDS) || !b.waitFor(8, TimeUnit.SECONDS)) throw new AssertionError("child process timeout");
        if (a.exitValue() != 0 || b.exitValue() != 0) throw new AssertionError("child process failed: " + a.exitValue() + ", " + b.exitValue());
        Path events = profile.resolveSibling("cross-process-events.txt");
        assertPaired(Files.readAllLines(events));
    }

    private static void worker(Path profile, String id) throws Exception {
        Path events = profile.resolveSibling("cross-process-events.txt");
        try (ProfileFileLock ignored = ProfileFileLock.acquire(profile, WAIT)) {
            Files.writeString(events, "start-" + id + "\n", StandardCharsets.UTF_8,
                    java.nio.file.StandardOpenOption.CREATE, java.nio.file.StandardOpenOption.APPEND);
            Thread.sleep(250);
            Files.writeString(events, "end-" + id + "\n", StandardCharsets.UTF_8,
                    java.nio.file.StandardOpenOption.APPEND);
        }
    }

    private static void assertPaired(List<String> lines) {
        if (lines.size() != 4 || !lines.get(0).startsWith("start-") || !lines.get(1).equals("end-" + lines.get(0).substring(6))
                || !lines.get(2).startsWith("start-") || !lines.get(3).equals("end-" + lines.get(2).substring(6))) {
            throw new AssertionError("critical sections interleaved: " + lines);
        }
    }
}
