package dbu.lab.character;

import java.nio.file.*;
import java.util.UUID;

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
        Path dir = Files.createTempDirectory("dbu-tx266-");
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

        System.out.println("TX266_ATOMIC_STORE_TEST=PASS checks=" + checks);
    }
}