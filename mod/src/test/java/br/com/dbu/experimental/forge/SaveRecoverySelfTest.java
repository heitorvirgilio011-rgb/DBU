package br.com.dbu.experimental.forge;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.player.Player;

/** Regression contract for recovery when ForgeData contains only third-party data. */
public final class SaveRecoverySelfTest {
    public static void main(String[] args) {
        CompoundTag externalOnly = new CompoundTag();
        CompoundTag forgeData = new CompoundTag();
        forgeData.putString("thirdparty:marker", "keep");
        externalOnly.put(Player.PERSISTED_NBT_TAG, forgeData);
        that(SaveRecovery.shouldAttemptRecovery(true, externalOnly),
                "third-party ForgeData must not block DBU recovery");

        CompoundTag dbuPresent = new CompoundTag();
        CompoundTag dbuData = new CompoundTag();
        dbuData.put("dbu2_experimental_v1", new CompoundTag());
        dbuPresent.put(Player.PERSISTED_NBT_TAG, dbuData);
        that(!SaveRecovery.shouldAttemptRecovery(true, dbuPresent),
                "existing DBU profile must not be replaced by an older backup");

        CompoundTag malformedDbu = new CompoundTag();
        CompoundTag malformedData = new CompoundTag();
        malformedData.putString("dbu2_experimental_v1", "future-or-invalid");
        malformedDbu.put(Player.PERSISTED_NBT_TAG, malformedData);
        that(!SaveRecovery.shouldAttemptRecovery(true, malformedDbu),
                "malformed DBU key must be protected from automatic overwrite");

        that(!SaveRecovery.shouldAttemptRecovery(false, externalOnly),
                "client-side/non-server entity must not trigger recovery");
        that(SaveRecovery.shouldAttemptRecovery(true, new CompoundTag()),
                "empty persistent data permits recovery evaluation");
        System.out.println("SaveRecoverySelfTest: PASS (5 assertions)");
    }

    private static void that(boolean condition, String message) {
        if (!condition) throw new AssertionError(message);
    }
}
