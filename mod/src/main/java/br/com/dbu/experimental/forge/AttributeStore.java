package br.com.dbu.experimental.forge;

import br.com.dbu.experimental.core.progression.AttributeLevels;
import br.com.dbu.experimental.core.progression.FighterClass;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;

import java.util.HashMap;
import java.util.Map;

/** Atributos e classe, cada um em chave própria; o formato do perfil não muda e saves antigos começam no nível zero. */
public final class AttributeStore {
    private static final String KEY = "dbu2_attributes_v1", CLASS = "dbu2_class_v1";
    private static final int VERSION = 1;
    private AttributeStore() {}

    /** null = dado estragado ou de versão futura: não comprar nem escrever por cima. */
    public static AttributeLevels read(ServerPlayer p) {
        CompoundTag root = p.getPersistentData();
        if (!root.contains(Player.PERSISTED_NBT_TAG)) return new AttributeLevels();
        if (!root.contains(Player.PERSISTED_NBT_TAG, Tag.TAG_COMPOUND)) return null;
        CompoundTag persisted = root.getCompound(Player.PERSISTED_NBT_TAG);
        FighterClass chosen = FighterClass.NENHUMA;
        if (persisted.contains(CLASS)) {
            chosen = FighterClass.find(persisted.getString(CLASS)).orElse(null); // outro tipo de dado vira texto vazio, que não é classe
            if (chosen == null) return null;
        }
        if (!persisted.contains(KEY)) return new AttributeLevels().withClass(chosen);
        if (!persisted.contains(KEY, Tag.TAG_COMPOUND)) return null;
        CompoundTag tag = persisted.getCompound(KEY);
        if (!tag.contains("version", Tag.TAG_INT) || tag.getInt("version") != VERSION) return null;
        Map<String, Integer> levels = new HashMap<>();
        for (String id : tag.getAllKeys()) {
            if (id.equals("version")) continue;
            if (!tag.contains(id, Tag.TAG_INT)) return null;
            levels.put(id, tag.getInt(id));
        }
        try { return AttributeLevels.restore(levels).withClass(chosen); } catch (IllegalArgumentException ex) { return null; }
    }

    /** Chamar só depois de read() devolver dado válido. */
    public static void write(ServerPlayer p, AttributeLevels a) {
        if (read(p) == null) throw new IllegalStateException("Atributos protegidos contra sobrescrita");
        CompoundTag tag = new CompoundTag();
        tag.putInt("version", VERSION);
        a.save().forEach(tag::putInt);
        CompoundTag root = p.getPersistentData();
        CompoundTag persisted = root.getCompound(Player.PERSISTED_NBT_TAG);
        persisted.put(KEY, tag);
        if (a.fighterClass() != FighterClass.NENHUMA) persisted.putString(CLASS, a.fighterClass().id());
        root.put(Player.PERSISTED_NBT_TAG, persisted);
    }
}
