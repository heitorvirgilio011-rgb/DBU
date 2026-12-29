package br.com.dbu.experimental.forge;

import br.com.dbu.experimental.core.PlayerProfile;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;

/** Persistência separada do legado. Perfil ausente, válido ou PROTEGIDO por erro/versão futura. */
public final class ProfileStore {
    private static final String KEY = "dbu2_experimental_v1";
    public enum State { ABSENT, VALID, PROTECTED }
    public record ReadResult(State state, PlayerProfile profile) {}
    private ProfileStore() {}

    public static ReadResult read(ServerPlayer player) {
        CompoundTag root = player.getPersistentData();
        if (!root.contains(Player.PERSISTED_NBT_TAG)) return new ReadResult(State.ABSENT,null);
        if (!root.contains(Player.PERSISTED_NBT_TAG,Tag.TAG_COMPOUND)) return new ReadResult(State.PROTECTED,null);
        CompoundTag persistent = root.getCompound(Player.PERSISTED_NBT_TAG);
        if (!persistent.contains(KEY)) return new ReadResult(State.ABSENT,null);
        if (!persistent.contains(KEY,Tag.TAG_COMPOUND)) return new ReadResult(State.PROTECTED,null);
        CompoundTag tag = persistent.getCompound(KEY);
        String[] strings = {"race","stage","dimension"};
        String[] ints = {"version","ki","mastery"};
        String[] longs = {"tp","lastMental","lastPhysical","lastCharge"};
        if (!hasExpectedTypes(tag)) return new ReadResult(State.PROTECTED,null);
        if (tag.getInt("version") != PlayerProfile.SAVE_VERSION) return new ReadResult(State.PROTECTED,null);
        try {
            PlayerProfile p = PlayerProfile.restore(tag.getString("race"),tag.getLong("tp"),
                tag.getInt("ki"),tag.getInt("mastery"),tag.getLong("lastMental"),
                tag.getLong("lastPhysical"),tag.getLong("lastCharge"),tag.getString("stage"),
                tag.getBoolean("physical"),tag.getBoolean("mental"),tag.getBoolean("mentalSkipped"),tag.getBoolean("rewarded"),
                tag.getDouble("originX"),tag.getDouble("originY"),tag.getDouble("originZ"),
                tag.getString("dimension"));
            return new ReadResult(State.VALID,p);
        } catch (RuntimeException ex) {
            return new ReadResult(State.PROTECTED,null);
        }
    }

    /** Strict schema validation: missing or mistyped fields must never become silent defaults. */
    static boolean hasExpectedTypes(CompoundTag tag) {
        String[] strings = {"race","stage","dimension"};
        String[] ints = {"version","ki","mastery"};
        String[] longs = {"tp","lastMental","lastPhysical","lastCharge"};
        String[] bytes = {"physical","mental","mentalSkipped","rewarded"};
        String[] doubles = {"originX","originY","originZ"};
        for (String s:strings) if (!tag.contains(s,Tag.TAG_STRING)) return false;
        for (String s:ints) if (!tag.contains(s,Tag.TAG_INT)) return false;
        for (String s:longs) if (!tag.contains(s,Tag.TAG_LONG)) return false;
        for (String s:bytes) if (!tag.contains(s,Tag.TAG_BYTE)) return false;
        for (String s:doubles) if (!tag.contains(s,Tag.TAG_DOUBLE)) return false;
        return true;
    }

    public static void write(ServerPlayer player, PlayerProfile p) {
        CompoundTag root = player.getPersistentData();
        if (root.contains(Player.PERSISTED_NBT_TAG) && !root.contains(Player.PERSISTED_NBT_TAG, Tag.TAG_COMPOUND))
            throw new IllegalStateException("Dados de jogador incompatíveis: escrita bloqueada");
        CompoundTag persistent = root.contains(Player.PERSISTED_NBT_TAG)
            ? root.getCompound(Player.PERSISTED_NBT_TAG) : new CompoundTag();
        if (persistent.contains(KEY) && read(player).state() != State.VALID)
            throw new IllegalStateException("Perfil inválido/futuro protegido contra sobrescrita");
        CompoundTag tag = new CompoundTag();
        tag.putInt("version",PlayerProfile.SAVE_VERSION);
        tag.putString("race",p.race().id());
        tag.putLong("tp",p.tp());
        tag.putInt("ki",p.ki());
        tag.putInt("mastery",p.mentalMastery());
        tag.putLong("lastMental",p.lastMentalRewardTick());
        tag.putLong("lastPhysical",p.lastPhysicalRewardTick());
        tag.putLong("lastCharge",p.lastKiChargeTick());
        tag.putString("stage",p.stage().name());
        tag.putBoolean("physical",p.didPhysical());
        tag.putBoolean("mental",p.didMental());
        tag.putBoolean("mentalSkipped",p.mentalSkipped());
        tag.putBoolean("rewarded",p.missionRewarded());
        tag.putDouble("originX",p.originX());
        tag.putDouble("originY",p.originY());
        tag.putDouble("originZ",p.originZ());
        tag.putString("dimension",p.originDimension());
        persistent.put(KEY,tag);
        root.put(Player.PERSISTED_NBT_TAG,persistent);
        br.com.dbu.experimental.forge.net.DbuNet.sendState(player);
    }
}
