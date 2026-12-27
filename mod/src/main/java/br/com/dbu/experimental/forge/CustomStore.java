package br.com.dbu.experimental.forge;

import br.com.dbu.experimental.core.PlayerProfile;
import br.com.dbu.experimental.core.custom.*;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;

import java.util.LinkedHashMap;
import java.util.Map;

/** Personalização em chave própria; o formato do perfil não muda. */
public final class CustomStore {
    private static final String KEY = "dbu2_custom_v1";
    private CustomStore() {}

    /** null = dado estragado ou de versão futura: não escrever por cima. */
    private static Map<String, String> raw(ServerPlayer p) {
        CompoundTag root = p.getPersistentData();
        if (!root.contains(Player.PERSISTED_NBT_TAG)) return Map.of();
        if (!root.contains(Player.PERSISTED_NBT_TAG, Tag.TAG_COMPOUND)) return null;
        CompoundTag persisted = root.getCompound(Player.PERSISTED_NBT_TAG);
        if (!persisted.contains(KEY)) return Map.of();
        if (!persisted.contains(KEY, Tag.TAG_COMPOUND)) return null;
        CompoundTag tag = persisted.getCompound(KEY);
        Map<String, String> out = new LinkedHashMap<>();
        for (String k : tag.getAllKeys()) {
            if (!tag.contains(k, Tag.TAG_STRING)) return null;
            out.put(k, tag.getString(k));
        }
        return out;
    }

    public static Customization read(ServerPlayer p, PlayerProfile profile) {
        Map<String, String> raw = raw(p);
        if (raw == null || raw.isEmpty()) return StarterLooks.forRace(profile.race());
        return CustomizationCodec.decode(raw).customization();
    }

    public static boolean write(ServerPlayer p, Customization c) {
        Map<String, String> raw = raw(p);
        if (raw == null) return false;
        CustomizationCodec.Loaded old = CustomizationCodec.decode(raw);
        CustomizationCodec.Saved saved = CustomizationCodec.encode(c, old.presets(), raw);
        if (!saved.written()) return false;
        CompoundTag tag = new CompoundTag();
        saved.values().forEach(tag::putString);
        CompoundTag root = p.getPersistentData();
        CompoundTag persisted = root.getCompound(Player.PERSISTED_NBT_TAG);
        persisted.put(KEY, tag);
        root.put(Player.PERSISTED_NBT_TAG, persisted);
        return true;
    }
}
