package br.com.dbu.experimental.forge;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;

/** Regression suite for strict DBU player-profile NBT schema validation. */
public final class ProfileStoreSelfTest {
    public static void main(String[] args) {
        CompoundTag valid = validTag();
        check(ProfileStore.hasExpectedTypes(valid), "complete profile accepted");

        CompoundTag missing = validTag();
        missing.remove("mentalSkipped");
        check(!ProfileStore.hasExpectedTypes(missing), "missing mentalSkipped protected");

        CompoundTag wrongType = validTag();
        wrongType.putInt("mentalSkipped", 1);
        check(!ProfileStore.hasExpectedTypes(wrongType), "non-byte mentalSkipped protected");

        CompoundTag wrongOtherField = validTag();
        wrongOtherField.putString("rewarded", "true");
        check(!ProfileStore.hasExpectedTypes(wrongOtherField), "other mistyped field protected");
        System.out.println("PASS ProfileStoreSelfTest: 4 checks");
    }

    private static CompoundTag validTag() {
        CompoundTag tag = new CompoundTag();
        tag.putString("race", "saiyajin");
        tag.putString("stage", "NOT_STARTED");
        tag.putString("dimension", "minecraft:overworld");
        tag.putInt("version", 1);
        tag.putInt("ki", 0);
        tag.putInt("mastery", 0);
        tag.putLong("tp", 0L);
        tag.putLong("lastMental", 0L);
        tag.putLong("lastPhysical", 0L);
        tag.putLong("lastCharge", 0L);
        tag.putByte("physical", (byte) 0);
        tag.putByte("mental", (byte) 0);
        tag.putByte("mentalSkipped", (byte) 0);
        tag.putByte("rewarded", (byte) 0);
        tag.putDouble("originX", 0.0);
        tag.putDouble("originY", 64.0);
        tag.putDouble("originZ", 0.0);
        return tag;
    }

    private static void check(boolean condition, String label) {
        if (!condition) throw new AssertionError(label);
    }
}
