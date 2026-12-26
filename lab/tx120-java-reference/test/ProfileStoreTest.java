package dbu.lab.persistence;

import java.nio.file.*;
import java.util.*;

public final class ProfileStoreTest {
    private static int passed;
    private static void check(boolean ok, String name) { if (!ok) throw new AssertionError(name); passed++; System.out.println("PASS " + name); }
    private static ProfileStore.Profile profile(int power) { return new ProfileStore.Profile(UUID.fromString("aaaaaaaa-aaaa-aaaa-aaaa-aaaaaaaaaaaa"), Map.of("power", power, "speed", 10)); }
    public static void main(String[] args) throws Exception {
        Path dir = Files.createTempDirectory("dbu-tx120-");
        try {
            Path file = dir.resolve("player.dbup"); ProfileStore s = new ProfileStore(file);
            check(s.load().state() == ProfileStore.State.ABSENT, "absent");
            s.save(profile(100));
            check(s.load().state() == ProfileStore.State.VALID && s.load().profile().attributes().get("power") == 100, "round-trip");
            s.save(profile(150));
            check(Files.exists(dir.resolve("player.dbup.bak")), "backup-created");
            Files.write(file, new byte[]{1,2,3});
            check(s.load().state() == ProfileStore.State.RECOVERED_BACKUP, "corrupt-primary-backup-candidate");
            boolean blocked=false; try { s.save(profile(200)); } catch (java.io.IOException e) { blocked=true; }
            check(blocked && Files.size(file)==3, "corrupt-primary-not-overwritten");
            Path future = dir.resolve("future.dbup");
            byte[] f = java.nio.ByteBuffer.allocate(28).putInt(0x44425550).putInt(2).putLong(1).putLong(2).putInt(0).array();
            Files.write(future, f);
            check(new ProfileStore(future).load().state() == ProfileStore.State.FUTURE, "future-schema-preserved");
            boolean invalid=false; try { new ProfileStore(dir.resolve("bad.dbup")).save(new ProfileStore.Profile(UUID.randomUUID(), Map.of("power", -1))); } catch (IllegalArgumentException e) { invalid=true; }
            check(invalid, "invalid-attribute-rejected");
            Path backupOnly=dir.resolve("backup-only.dbup"); Files.write(Path.of(backupOnly+".bak"), new byte[]{1});
            boolean backupBlocked=false; try { new ProfileStore(backupOnly).save(profile(1)); } catch (java.io.IOException e) { backupBlocked=true; }
            check(backupBlocked, "backup-without-primary-blocks-save");
            System.out.println("RESULT " + passed + "/8 PASS");
        } finally {
            try (var walk=Files.walk(dir)) { walk.sorted(Comparator.reverseOrder()).forEach(p->{try{Files.deleteIfExists(p);}catch(Exception ignored){}}); }
        }
    }
}