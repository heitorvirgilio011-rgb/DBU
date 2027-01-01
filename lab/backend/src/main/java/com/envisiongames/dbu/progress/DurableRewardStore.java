package com.envisiongames.dbu.progress;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.channels.FileChannel;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.nio.file.StandardOpenOption;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * Standalone durable prototype. Server-side callers must authenticate identity and
 * resolve mission completion before calling claim(). One file is owned by one process.
 */
public final class DurableRewardStore {
    private static final int MAGIC = 0x44425552; // DBUR
    private static final int VERSION = 1;
    private static final int MAX_CLAIMS = 1_000_000;

    public enum Status { CLAIMED, ALREADY_CLAIMED, INVALID_AMOUNT }
    public record ClaimKey(UUID playerId, String characterId, String missionId, String rewardId) {}
    public record ClaimResult(Status status, long balance) {}

    private final Path file;
    private final Map<ClaimKey, Long> claims = new HashMap<>();
    private final Map<String, Long> balances = new HashMap<>();

    public DurableRewardStore(Path file) throws IOException {
        this.file = file.toAbsolutePath();
        Path parent = this.file.getParent();
        if (parent != null) Files.createDirectories(parent);
        if (Files.exists(this.file)) load(Files.readAllBytes(this.file));
    }

    /** Persist candidate state before publishing it in memory. */
    public synchronized ClaimResult claim(ClaimKey key, long amount) throws IOException {
        if (key == null || key.playerId() == null || blank(key.characterId())
                || blank(key.missionId()) || blank(key.rewardId()) || amount <= 0) {
            return new ClaimResult(Status.INVALID_AMOUNT, 0);
        }
        String balanceKey = key.playerId() + "/" + key.characterId();
        long current = balances.getOrDefault(balanceKey, 0L);
        if (claims.containsKey(key)) return new ClaimResult(Status.ALREADY_CLAIMED, current);
        if (Long.MAX_VALUE - current < amount) {
            return new ClaimResult(Status.INVALID_AMOUNT, current);
        }

        Map<ClaimKey, Long> nextClaims = new HashMap<>(claims);
        nextClaims.put(key, amount);
        byte[] snapshot = encode(nextClaims);
        replaceAtomically(snapshot);

        claims.put(key, amount);
        balances.put(balanceKey, current + amount);
        return new ClaimResult(Status.CLAIMED, current + amount);
    }

    public synchronized long balance(UUID playerId, String characterId) {
        if (playerId == null || blank(characterId)) return 0;
        return balances.getOrDefault(playerId + "/" + characterId, 0L);
    }

    public synchronized int claimCount() { return claims.size(); }

    private void replaceAtomically(byte[] bytes) throws IOException {
        Path temp = file.resolveSibling(file.getFileName() + ".tmp");
        try {
            try (FileChannel channel = FileChannel.open(temp, StandardOpenOption.CREATE,
                    StandardOpenOption.TRUNCATE_EXISTING, StandardOpenOption.WRITE)) {
                ByteBuffer buffer = ByteBuffer.wrap(bytes);
                while (buffer.hasRemaining()) channel.write(buffer);
                channel.force(true);
            }
            try {
                Files.move(temp, file, StandardCopyOption.ATOMIC_MOVE,
                        StandardCopyOption.REPLACE_EXISTING);
            } catch (AtomicMoveNotSupportedException unsupported) {
                Files.move(temp, file, StandardCopyOption.REPLACE_EXISTING);
            }
        } finally {
            Files.deleteIfExists(temp);
        }
    }

    private byte[] encode(Map<ClaimKey, Long> state) throws IOException {
        ByteArrayOutputStream bytes = new ByteArrayOutputStream();
        try (DataOutputStream out = new DataOutputStream(bytes)) {
            out.writeInt(MAGIC);
            out.writeInt(VERSION);
            out.writeInt(state.size());
            for (var entry : state.entrySet()) {
                ClaimKey key = entry.getKey();
                out.writeUTF(key.playerId().toString());
                out.writeUTF(key.characterId());
                out.writeUTF(key.missionId());
                out.writeUTF(key.rewardId());
                out.writeLong(entry.getValue());
            }
        }
        return bytes.toByteArray();
    }

    private void load(byte[] bytes) throws IOException {
        Map<ClaimKey, Long> loaded = new HashMap<>();
        Map<String, Long> totals = new HashMap<>();
        try (DataInputStream in = new DataInputStream(new ByteArrayInputStream(bytes))) {
            if (in.readInt() != MAGIC) throw new IOException("Invalid reward-store magic");
            if (in.readInt() != VERSION) throw new IOException("Unsupported reward-store version");
            int count = in.readInt();
            if (count < 0 || count > MAX_CLAIMS) throw new IOException("Invalid claim count");
            for (int i = 0; i < count; i++) {
                UUID player = UUID.fromString(in.readUTF());
                String character = in.readUTF();
                String mission = in.readUTF();
                String reward = in.readUTF();
                long amount = in.readLong();
                if (blank(character) || blank(mission) || blank(reward) || amount <= 0) {
                    throw new IOException("Invalid persisted claim");
                }
                ClaimKey key = new ClaimKey(player, character, mission, reward);
                if (loaded.putIfAbsent(key, amount) != null) {
                    throw new IOException("Duplicate persisted claim");
                }
                String balanceKey = player + "/" + character;
                long current = totals.getOrDefault(balanceKey, 0L);
                if (Long.MAX_VALUE - current < amount) throw new IOException("Persisted balance overflow");
                totals.put(balanceKey, current + amount);
            }
            if (in.read() != -1) throw new IOException("Trailing data in reward store");
        } catch (RuntimeException malformed) {
            throw new IOException("Malformed reward store", malformed);
        }
        claims.putAll(loaded);
        balances.putAll(totals);
    }

    private static boolean blank(String value) { return value == null || value.isBlank(); }
}
