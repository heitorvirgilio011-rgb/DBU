package dbu.lab.character;

import java.io.*;
import java.nio.channels.FileChannel;
import java.nio.file.*;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.Arrays;

/**
 * Experimental single-process file store. Writes a checksummed snapshot to a
 * sibling temp file and requires an atomic rename; it never silently falls
 * back to a non-atomic replacement.
 */
public final class CharacterStateFileStore {
    private static final int MAGIC = 0x44425531; // DBU1
    private static final int MAX_PAYLOAD = 4096;
    private final Path file;

    public CharacterStateFileStore(Path file) {
        this.file = file.toAbsolutePath().normalize();
    }

    /** expectedStoredRevision is -1 only when creating a new character file. */
    public synchronized void save(long expectedStoredRevision, CharacterState next) throws IOException {
        if (expectedStoredRevision < -1) throw new IllegalArgumentException("invalid expected revision");
        long actual = Files.exists(file) ? load().revision() : -1;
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
        Files.createDirectories(parent);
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
    }

    public synchronized CharacterState load() throws IOException {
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