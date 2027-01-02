package dbu.lab.character;

import java.io.*;
import java.nio.channels.FileChannel;
import java.nio.channels.FileLock;
import java.nio.file.*;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.concurrent.locks.ReentrantLock;

/**
 * Experimental checksummed snapshot store. Serializes writers across store
 * instances in this JVM and across processes using a sidecar OS file lock.
 * Requires atomic rename and never falls back to a non-atomic replacement.
 */
public final class CharacterStateFileStore {
    private static final int MAGIC = 0x44425531; // DBU1
    private static final int MAX_PAYLOAD = 4096;
    private static final int LOCK_STRIPES = 64;
    private static final ReentrantLock[] JVM_LOCKS = createLocks();
    private final Path file;
    private final Path lockFile;

    public CharacterStateFileStore(Path file) {
        this.file = file.toAbsolutePath().normalize();
        this.lockFile = this.file.resolveSibling(this.file.getFileName() + ".lock");
    }

    /** expectedStoredRevision is -1 only when creating a new character file. */
    public void save(long expectedStoredRevision, CharacterState next) throws IOException {
        withExclusiveLock(() -> {
            if (expectedStoredRevision < -1) throw new IllegalArgumentException("invalid expected revision");
            long actual = Files.exists(file) ? loadUnlocked().revision() : -1;
            if (actual != expectedStoredRevision) {
                throw new CharacterState.RevisionConflictException(actual, expectedStoredRevision);
            }
            long requiredNext = expectedStoredRevision + 1;
            if (next.revision() != requiredNext) {
                throw new IllegalArgumentException("next revision must be " + requiredNext);
            }
            byte[] payload = encode(next);
            byte[] digest = sha256(payload);
            Path parent = file.getParent();
            Path temp = Files.createTempFile(parent, file.getFileName().toString(), ".tmp");
            boolean moved = false;
            try {
                try (FileChannel channel = FileChannel.open(temp, StandardOpenOption.WRITE,
                        StandardOpenOption.TRUNCATE_EXISTING);
                     DataOutputStream out = new DataOutputStream(java.nio.channels.Channels.newOutputStream(channel))) {
                    out.writeInt(MAGIC);
                    out.writeInt(payload.length);
                    out.write(payload);
                    out.write(digest);
                    out.flush();
                    channel.force(true);
                }
                Files.move(temp, file, StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING);
                moved = true;
            } catch (AtomicMoveNotSupportedException unsupported) {
                throw new IOException("atomic rename unsupported; original file left untouched", unsupported);
            } finally {
                if (!moved) Files.deleteIfExists(temp);
            }
            return null;
        });
    }

    public CharacterState load() throws IOException {
        return withExclusiveLock(this::loadUnlocked);
    }

    private CharacterState loadUnlocked() throws IOException {
        byte[] all = Files.readAllBytes(file);
        try (DataInputStream in = new DataInputStream(new ByteArrayInputStream(all))) {
            if (in.readInt() != MAGIC) throw new IOException("invalid DBU store magic");
            int length = in.readInt();
            if (length < 0 || length > MAX_PAYLOAD || all.length != 8 + length + 32) {
                throw new IOException("invalid DBU store length");
            }
            byte[] payload = in.readNBytes(length);
            byte[] digest = in.readNBytes(32);
            if (!MessageDigest.isEqual(digest, sha256(payload))) throw new IOException("checksum mismatch");
            return decode(payload);
        } catch (EOFException truncated) {
            throw new IOException("truncated DBU character store", truncated);
        }
    }

    private <T> T withExclusiveLock(IoSupplier<T> action) throws IOException {
        ReentrantLock jvmLock = JVM_LOCKS[(file.hashCode() & 0x7fffffff) % LOCK_STRIPES];
        jvmLock.lock();
        try {
            Files.createDirectories(file.getParent());
            try (FileChannel channel = FileChannel.open(lockFile,
                    StandardOpenOption.CREATE, StandardOpenOption.WRITE);
                 FileLock ignored = channel.lock()) {
                return action.get();
            }
        } finally {
            jvmLock.unlock();
        }
    }

    @FunctionalInterface
    private interface IoSupplier<T> { T get() throws IOException; }

    private static ReentrantLock[] createLocks() {
        ReentrantLock[] locks = new ReentrantLock[LOCK_STRIPES];
        for (int i = 0; i < locks.length; i++) locks[i] = new ReentrantLock();
        return locks;
    }

    private static byte[] encode(CharacterState s) throws IOException {
        ByteArrayOutputStream bytes = new ByteArrayOutputStream();
        try (DataOutputStream out = new DataOutputStream(bytes)) {
            out.writeInt(s.schemaVersion());
            out.writeLong(s.characterId().getMostSignificantBits());
            out.writeLong(s.characterId().getLeastSignificantBits());
            out.writeLong(s.revision());
            out.writeUTF(s.race().name());
            out.writeInt(s.attributes().strength());
            out.writeInt(s.attributes().defense());
            out.writeInt(s.attributes().kiPower());
            out.writeInt(s.attributes().stamina());
            out.writeInt(s.resources().health());
            out.writeInt(s.resources().ki());
            out.writeInt(s.resources().stamina());
            out.writeInt(s.progression().level());
            out.writeLong(s.progression().experience());
            out.writeInt(s.progression().trainingPoints());
        }
        return bytes.toByteArray();
    }

    private static CharacterState decode(byte[] payload) throws IOException {
        try (DataInputStream in = new DataInputStream(new ByteArrayInputStream(payload))) {
            int schema = in.readInt();
            java.util.UUID id = new java.util.UUID(in.readLong(), in.readLong());
            long revision = in.readLong();
            CharacterState.Race race = CharacterState.Race.valueOf(in.readUTF());
            CharacterState.Attributes attributes = new CharacterState.Attributes(
                    in.readInt(), in.readInt(), in.readInt(), in.readInt());
            CharacterState.Resources resources = new CharacterState.Resources(
                    in.readInt(), in.readInt(), in.readInt());
            CharacterState.Progression progression = new CharacterState.Progression(
                    in.readInt(), in.readLong(), in.readInt());
            if (in.available() != 0) throw new IOException("trailing character payload data");
            return new CharacterState(schema, id, revision, race, attributes, resources, progression);
        } catch (IllegalArgumentException invalid) {
            throw new IOException("invalid character payload", invalid);
        }
    }

    private static byte[] sha256(byte[] bytes) throws IOException {
        try { return MessageDigest.getInstance("SHA-256").digest(bytes); }
        catch (NoSuchAlgorithmException impossible) { throw new IOException("SHA-256 unavailable", impossible); }
    }
}
