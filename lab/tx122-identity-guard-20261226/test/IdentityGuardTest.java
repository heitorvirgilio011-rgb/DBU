package dbu.lab.persistence;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Map;
import java.util.UUID;

public final class IdentityGuardTest {
    public static void main(String[] args) throws Exception {
        Path dir = Files.createTempDirectory("dbu-identity-");
        Path file = dir.resolve("player.dbup");
        ProfileStore store = new ProfileStore(file);
        UUID original = UUID.fromString("aaaaaaaa-aaaa-aaaa-aaaa-aaaaaaaaaaaa");
        UUID other = UUID.fromString("bbbbbbbb-bbbb-bbbb-bbbb-bbbbbbbbbbbb");
        store.save(new ProfileStore.Profile(original, Map.of("power", 100)));
        boolean rejected = false;
        try {
            store.save(new ProfileStore.Profile(other, Map.of("power", 200)));
        } catch (java.io.IOException expected) {
            rejected = true;
        }
        if (!rejected) throw new AssertionError("different player UUID was accepted");
        ProfileStore.LoadResult loaded = store.load();
        if (loaded.profile() == null || !loaded.profile().playerId().equals(original))
            throw new AssertionError("original profile identity was not preserved");
        System.out.println("PASS identity-mismatch-rejected");
        System.out.println("PASS original-profile-preserved");
        System.out.println("RESULT 2/2 PASS");
    }
}