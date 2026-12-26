package org.dbu.persistence;

import java.io.IOException;
import java.nio.channels.FileChannel;
import java.nio.channels.FileLock;
import java.nio.channels.OverlappingFileLockException;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.time.Duration;
import java.util.Objects;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.locks.ReentrantLock;

/** Stable per-profile JVM + OS file lock. The sidecar is intentionally never deleted. */
public final class ProfileFileLock implements AutoCloseable {
    private static final ConcurrentHashMap<Path, ReentrantLock> JVM_LOCKS = new ConcurrentHashMap<>();
    private final ReentrantLock jvmLock;
    private final FileChannel channel;
    private final FileLock fileLock;
    private final Thread owner;
    private boolean closed;

    private ProfileFileLock(ReentrantLock jvmLock, FileChannel channel, FileLock fileLock) {
        this.jvmLock = jvmLock;
        this.channel = channel;
        this.fileLock = fileLock;
        this.owner = Thread.currentThread();
    }

    public static ProfileFileLock acquire(Path profile, Duration timeout) throws IOException, InterruptedException {
        Objects.requireNonNull(profile, "profile");
        Objects.requireNonNull(timeout, "timeout");
        if (timeout.isNegative() || timeout.isZero()) throw new IllegalArgumentException("timeout must be positive");
        Path key = profile.toAbsolutePath().normalize();
        ReentrantLock local = JVM_LOCKS.computeIfAbsent(key, ignored -> new ReentrantLock());
        long timeoutNanos = timeout.toNanos();
        long started = System.nanoTime();
        if (!local.tryLock(timeoutNanos, TimeUnit.NANOSECONDS))
            throw new IOException("Timed out waiting for in-JVM profile lock: " + key);
        FileChannel channel = null;
        try {
            Path sidecar = key.resolveSibling(key.getFileName().toString() + ".lock");
            channel = FileChannel.open(sidecar, StandardOpenOption.CREATE, StandardOpenOption.WRITE);
            while (true) {
                try {
                    FileLock lock = channel.tryLock();
                    if (lock != null) return new ProfileFileLock(local, channel, lock);
                } catch (OverlappingFileLockException contention) { }
                long remaining = timeoutNanos - (System.nanoTime() - started);
                if (remaining <= 0) throw new IOException("Timed out waiting for OS profile lock: " + key);
                TimeUnit.NANOSECONDS.sleep(Math.min(remaining, TimeUnit.MILLISECONDS.toNanos(10)));
            }
        } catch (IOException | InterruptedException | RuntimeException failure) {
            if (channel != null) try { channel.close(); } catch (IOException closeFailure) { failure.addSuppressed(closeFailure); }
            local.unlock();
            throw failure;
        }
    }

    @Override public void close() throws IOException {
        if (Thread.currentThread() != owner)
            throw new IllegalStateException("ProfileFileLock must be closed by its acquiring thread");
        if (closed) return;
        closed = true;
        IOException failure = null;
        try { fileLock.release(); } catch (IOException e) { failure = e; }
        try { channel.close(); } catch (IOException e) { if (failure == null) failure = e; else failure.addSuppressed(e); }
        finally { jvmLock.unlock(); }
        if (failure != null) throw failure;
    }
}