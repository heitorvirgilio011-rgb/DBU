package br.com.dbu.experimental.forge;

import br.com.dbu.experimental.forge.story.Saga;
import com.mojang.logging.LogUtils;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtIo;
import net.minecraft.nbt.Tag;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.slf4j.Logger;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;
import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

/**
 * O Minecraft guarda a gravação anterior em .dat_old, mas não a lê quando o .dat some ou estraga.
 * Aqui os dados do DBU voltam dessa cópia, com as lembranças da saga, que já constam como pagas e não seriam dadas de novo.
 * O resto do inventário e a posição são do Minecraft e não são tocados.
 */
@Mod.EventBusSubscriber(modid = DbuExperimentalMod.MODID)
public final class SaveRecovery {
    private static final Logger LOG = LogUtils.getLogger();
    private static final String OURS = "dbu2_";
    private static final Set<UUID> RECOVERED = new HashSet<>();
    private SaveRecovery() {}

    /**
     * ForgeData é compartilhado com outros mods. Só um perfil DBU já presente
     * (ou um compound PlayerPersisted incompatível) deve bloquear a restauração.
     */
    static boolean shouldAttemptRecovery(boolean serverPlayer, CompoundTag root) {
        if (!serverPlayer || root == null) return false;
        String persistedKey = Player.PERSISTED_NBT_TAG;
        if (!root.contains(persistedKey)) return true;
        if (!root.contains(persistedKey, Tag.TAG_COMPOUND)) return false;
        CompoundTag persisted = root.getCompound(persistedKey);
        for (String key : persisted.getAllKeys()) {
            if (key.startsWith(OURS)) return false;
        }
        return true;
    }

    @SubscribeEvent public static void onLoad(PlayerEvent.LoadFromFile e) {
        if (!(e.getEntity() instanceof ServerPlayer p)
                || !shouldAttemptRecovery(true, p.getPersistentData())) return;
        File main = new File(e.getPlayerDirectory(), e.getPlayerUUID() + ".dat"), old = new File(e.getPlayerDirectory(), e.getPlayerUUID() + ".dat_old");
        if (!main.isFile() && !old.isFile() || main.isFile() && read(main) != null) return; // jogador novo ou arquivo bom: nada a recuperar
        // As próximas gravações apagariam os originais, mesmo o estragado que não tem cópia anterior.
        if (main.isFile()) keep(main, new File(e.getPlayerDirectory(), e.getPlayerUUID() + ".dbu_corrompido"));
        if (!old.isFile()) { LOG.error("DBU: arquivo do jogador {} ilegivel e sem copia anterior; o original foi guardado.", e.getPlayerUUID()); return; }
        keep(old, new File(e.getPlayerDirectory(), e.getPlayerUUID() + ".dbu_copia"));
        CompoundTag saved = read(old);
        if (saved == null) { LOG.error("DBU: arquivo e copia do jogador {} ilegiveis; os originais foram guardados.", e.getPlayerUUID()); return; }
        CompoundTag from = saved.getCompound("ForgeData").getCompound(Player.PERSISTED_NBT_TAG), to = new CompoundTag();
        for (String key : from.getAllKeys()) if (key.startsWith(OURS)) to.put(key, from.get(key).copy());
        if (to.isEmpty()) return;
        p.getPersistentData().put(Player.PERSISTED_NBT_TAG, to);
        // O baú do fim fica no mesmo arquivo: a lembrança guardada lá também se perderia.
        for (String list : new String[] {"Inventory", "EnderItems"})
            for (Tag t : saved.getList(list, Tag.TAG_COMPOUND)) {
                ItemStack stack = ItemStack.of((CompoundTag) t);
                if (Saga.isRelic(stack)) p.getInventory().add(stack);
            }
        RECOVERED.add(p.getUUID());
        LOG.warn("DBU: progresso do jogador {} recuperado da gravacao anterior.", e.getPlayerUUID());
    }

    @SubscribeEvent public static void onLogin(PlayerEvent.PlayerLoggedInEvent e) {
        if (e.getEntity() instanceof ServerPlayer p && RECOVERED.remove(p.getUUID()))
            DbuExperimentalMod.say(p, "Seu arquivo estava danificado. O progresso do DBU voltou da gravação anterior.");
    }

    private static CompoundTag read(File f) {
        try { return NbtIo.readCompressed(f); } catch (IOException | RuntimeException ex) { return null; }
    }
    private static void keep(File from, File to) {
        try { Files.copy(from.toPath(), to.toPath(), StandardCopyOption.REPLACE_EXISTING); }
        catch (IOException ex) { LOG.error("DBU: nao foi possivel guardar {}", from, ex); }
    }
}
