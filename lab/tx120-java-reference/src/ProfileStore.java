package dbu.lab.persistence;

import java.io.*;
import java.nio.ByteBuffer;
import java.nio.channels.FileChannel;
import java.nio.file.*;
import java.util.*;

/** Java 17-compatible reference store. Not a Forge integration. */
public final class ProfileStore {
    private static final int MAGIC = 0x44425550;
    private static final int SCHEMA = 1;
    private static final int MAX_ATTRIBUTES = 64;
    private static final int MAX_NAME_BYTES = 64;
    private static final int MAX_PROFILE_BYTES = 64 * 1024;
    private final Path primary;
    private final Path backup;

    public enum State { ABSENT, VALID, INVALID, FUTURE, RECOVERED_BACKUP }
    public record Profile(UUID playerId, Map<String, Integer> attributes) {
        public Profile {
            Objects.requireNonNull(playerId, "playerId");
            Objects.requireNonNull(attributes, "attributes");
            if (attributes.size() > MAX_ATTRIBUTES) throw new IllegalArgumentException("too many attributes");
            Map<String, Integer> copy = new TreeMap<>();
            attributes.forEach((k, v) -> {
                if (k == null || k.isBlank() || k.getBytes(java.nio.charset.StandardCharsets.UTF_8).length > MAX_NAME_BYTES)
                    throw new IllegalArgumentException("invalid attribute key");
                if (v == null || v < 0 || v > 1_000_000) throw new IllegalArgumentException("attribute out of range");
                if (copy.put(k, v) != null) throw new IllegalArgumentException("duplicate attribute");
            });
            attributes = Collections.unmodifiableMap(copy);
        }
    }
    public record LoadResult(State state, Profile profile, String detail) {}

    public ProfileStore(Path primary) {
        this.primary = primary.toAbsolutePath();
        this.backup = this.primary.resolveSibling(this.primary.getFileName() + ".bak");
    }

    public LoadResult load() {
        if (Files.exists(primary)) {
            LoadResult p = decode(primary);
            if (p.state == State.VALID || p.state == State.FUTURE) return p;
            if (Files.exists(backup)) {
                LoadResult b = decode(backup);
                if (b.state == State.VALID) return new LoadResult(State.RECOVERED_BACKUP, b.profile, "explicit recovery candidate; primary preserved");
            }
            return p;
        }
        if (Files.exists(backup)) {
            LoadResult b = decode(backup);
            if (b.state == State.VALID) return new LoadResult(State.RECOVERED_BACKUP, b.profile, "primary absent; explicit recovery required");
        }
        return new LoadResult(State.ABSENT, null, "profile absent");
    }

    public void save(Profile profile) throws IOException {
        Objects.requireNonNull(profile, "profile");
        if (Files.exists(primary)) {
            LoadResult current = decode(primary);
            if (current.state != State.VALID) throw new IOException("refusing overwrite: primary state=" + current.state);
            if (!current.profile.playerId().equals(profile.playerId()))
                throw new IOException("refusing overwrite: player UUID does not match existing profile");
        } else if (Files.exists(backup)) {
            throw new IOException("backup exists without primary; explicit recovery required");
        }
        Path parent = primary.getParent();
        Files.createDirectories(parent);
        Path temp = Files.createTempFile(parent, primary.getFileName().toString(), ".tmp");
        Path backupTemp = null;
        try {
            writeAndSync(temp, encode(profile, SCHEMA));
            if (Files.exists(primary)) {
                backupTemp = Files.createTempFile(parent, backup.getFileName().toString(), ".tmp");
                Files.copy(primary, backupTemp, StandardCopyOption.REPLACE_EXISTING);
                forceFile(backupTemp);
                atomicReplace(backupTemp, backup);
                backupTemp = null;
            }
            atomicReplace(temp, primary);
            forceDirectory(parent);
        } finally {
            Files.deleteIfExists(temp);
            if (backupTemp != null) Files.deleteIfExists(backupTemp);
        }
    }

    private static byte[] encode(Profile p, int schema) throws IOException {
        ByteArrayOutputStream bytes = new ByteArrayOutputStream();
        try (DataOutputStream out = new DataOutputStream(bytes)) {
            out.writeInt(MAGIC); out.writeInt(schema);
            out.writeLong(p.playerId.getMostSignificantBits()); out.writeLong(p.playerId.getLeastSignificantBits());
            out.writeInt(p.attributes.size());
            for (var e : p.attributes.entrySet()) {
                byte[] key = e.getKey().getBytes(java.nio.charset.StandardCharsets.UTF_8);
                out.writeInt(key.length); out.write(key); out.writeInt(e.getValue());
            }
        }
        if (bytes.size() > MAX_PROFILE_BYTES) throw new IOException("profile too large");
        return bytes.toByteArray();
    }

    private static LoadResult decode(Path path) {
        try {
            long size = Files.size(path);
            if (size < 28 || size > MAX_PROFILE_BYTES) return invalid("invalid file size");
            try (DataInputStream in = new DataInputStream(Files.newInputStream(path))) {
                if (in.readInt() != MAGIC) return invalid("bad magic");
                int schema = in.readInt();
                if (schema > SCHEMA) return new LoadResult(State.FUTURE, null, "newer schema " + schema);
                if (schema != SCHEMA) return invalid("unsupported schema " + schema);
                UUID id = new UUID(in.readLong(), in.readLong());
                int count = in.readInt();
                if (count < 0 || count > MAX_ATTRIBUTES) return invalid("invalid attribute count");
                Map<String, Integer> attrs = new TreeMap<>();
                for (int i = 0; i < count; i++) {
                    int n = in.readInt();
                    if (n < 1 || n > MAX_NAME_BYTES) return invalid("invalid key length");
                    byte[] raw = in.readNBytes(n);
                    if (raw.length != n) return invalid("truncated key");
                    String key = new String(raw, java.nio.charset.StandardCharsets.UTF_8);
                    int value = in.readInt();
                    if (key.isBlank() || value < 0 || value > 1_000_000 || attrs.put(key, value) != null)
                        return invalid("invalid/duplicate attribute");
                }
                if (in.read() != -1) return invalid("trailing bytes");
                return new LoadResult(State.VALID, new Profile(id, attrs), "ok");
            }
        } catch (Exception e) { return invalid(e.getClass().getSimpleName()); }
    }
    private static LoadResult invalid(String why) { return new LoadResult(State.INVALID, null, why); }
    private static void writeAndSync(Path path, byte[] data) throws IOException {
        try (FileChannel ch = FileChannel.open(path, StandardOpenOption.WRITE, StandardOpenOption.TRUNCATE_EXISTING)) {
            ByteBuffer b = ByteBuffer.wrap(data); while (b.hasRemaining()) ch.write(b); ch.force(true);
        }
    }
    private static void forceFile(Path path) throws IOException {
        try (FileChannel ch = FileChannel.open(path, StandardOpenOption.WRITE)) { ch.force(true); }
    }
    private static void atomicReplace(Path from, Path to) throws IOException {
        try { Files.move(from, to, StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING); }
        catch (AtomicMoveNotSupportedException e) { throw new IOException("filesystem lacks atomic move; refusing unsafe fallback", e); }
    }
    private static void forceDirectory(Path dir) throws IOException {
        try (FileChannel ch = FileChannel.open(dir, StandardOpenOption.READ)) { ch.force(true); }
        catch (UnsupportedOperationException e) { throw new IOException("directory fsync unsupported", e); }
    }
}