package dbu.lab.character;

import java.nio.file.*;
import java.util.UUID;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;

public final class CharacterStateFileStoreTest {
    private static int checks;
    private static void check(boolean ok, String message) {
        checks++;
        if (!ok) throw new AssertionError(message);
    }
    private static void rejectsIo(IoAction action, String message) throws Exception {
        try { action.run(); throw new AssertionError("expected IOException: " + message); }
        catch (java.io.IOException expected) { checks++; }
    }
    @FunctionalInterface interface IoAction { void run() throws Exception; }

    public static void main(String[] args) throws Exception {
        Path dir = Files.createTempDirectory("dbu-tx267-");
        Path file = dir.resolve("character.dbus");
        CharacterStateFileStore store = new CharacterStateFileStore(file);
        UUID id = UUID.fromString("9f8c0e1a-9d4c-4c8d-8f0c-0a7f9f6b0001");
        CharacterState first = CharacterState.newSaiyan(id);
        store.save(-1, first);
        CharacterState loaded = store.load();
        check(loaded.equals(first), "round-trip preserves complete state");

        CharacterState second = first.withResources(0, new CharacterState.Resources(85, 15, 5));
        store.save(0, second);
        check(store.load().equals(second), "new revision replaces previous snapshot");
        try {
            store.save(0, first);
            throw new AssertionError("stale write accepted");
        } catch (CharacterState.RevisionConflictException expected) { checks++; }

        byte[] valid = Files.readAllBytes(file);
        byte[] damaged = valid.clone();
        damaged[damaged.length - 1] ^= 0x01;
        Files.write(file, damaged);
        rejectsIo(store::load, "checksum corruption rejected");
        Files.write(file, valid);
        check(store.load().equals(second), "valid snapshot remains recoverable after test corruption");

        Path fresh = dir.resolve("new.dbus");
        CharacterStateFileStore freshStore = new CharacterStateFileStore(fresh);
        try {
            freshStore.save(4, first);
            throw new AssertionError("wrong initial expected revision accepted");
        } catch (CharacterState.RevisionConflictException expected) { checks++; }

        concurrentInstancesRejectDuplicateRevision(dir.resolve("concurrent.dbus"), id);
        System.out.println("TX267_LOCKED_STORE_TEST=PASS checks=" + checks);
    }

    private static void concurrentInstancesRejectDuplicateRevision(Path file, UUID id) throws Exception {
        CharacterStateFileStore initializer = new CharacterStateFileStore(file);
        CharacterState initial = CharacterState.newSaiyan(id);
        initializer.save(-1, initial);
        CharacterState nextA = initial.withResources(0, new CharacterState.Resources(90, 10, 0));
        CharacterState nextB = initial.withResources(0, new CharacterState.Resources(80, 20, 0));
        CharacterStateFileStore writerA = new CharacterStateFileStore(file);
        CharacterStateFileStore writerB = new CharacterStateFileStore(file);
        CountDownLatch ready = new CountDownLatch(2);
        CountDownLatch start = new CountDownLatch(1);
        AtomicInteger successes = new AtomicInteger();
        AtomicInteger conflicts = new AtomicInteger();
        ExecutorService pool = Executors.newFixedThreadPool(2);
        try {
            Future<?> a = pool.submit(() -> attempt(writerA, nextA, ready, start, successes, conflicts));
            Future<?> b = pool.submit(() -> attempt(writerB, nextB, ready, start, successes, conflicts));
            check(ready.await(5, TimeUnit.SECONDS), "both independent store instances reached barrier");
            start.countDown();
            a.get(5, TimeUnit.SECONDS);
            b.get(5, TimeUnit.SECONDS);
        } finally {
            pool.shutdownNow();
        }
        check(successes.get() == 1, "exactly one concurrent writer commits");
        check(conflicts.get() == 1, "losing writer receives revision conflict");
        CharacterState finalState = new CharacterStateFileStore(file).load();
        check(finalState.revision() == 1, "concurrent writers cannot create duplicate revision");
    }

    private static void attempt(CharacterStateFileStore store, CharacterState next,
                                CountDownLatch ready, CountDownLatch start,
                                AtomicInteger successes, AtomicInteger conflicts) {
        try {
            ready.countDown();
            start.await();
            store.save(0, next);
            successes.incrementAndGet();
        } catch (CharacterState.RevisionConflictException expected) {
            conflicts.incrementAndGet();
        } catch (Exception failure) {
            throw new RuntimeException(failure);
        }
    }
}
