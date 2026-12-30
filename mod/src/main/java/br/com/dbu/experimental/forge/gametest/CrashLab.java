package br.com.dbu.experimental.forge.gametest;

import br.com.dbu.experimental.core.MissionStage;
import br.com.dbu.experimental.core.PlayerProfile;
import br.com.dbu.experimental.core.combat.TechniqueCatalog;
import br.com.dbu.experimental.core.progression.Attribute;
import br.com.dbu.experimental.core.progression.AttributeLevels;
import br.com.dbu.experimental.core.story.*;
import br.com.dbu.experimental.forge.AttributeStore;
import br.com.dbu.experimental.forge.DbuExperimentalMod;
import br.com.dbu.experimental.forge.ProfileStore;
import br.com.dbu.experimental.forge.fight.Fighting;
import br.com.dbu.experimental.forge.net.DbuNet;
import br.com.dbu.experimental.forge.story.Saga;
import com.mojang.authlib.GameProfile;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.monster.Zombie;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.storage.PlayerDataStorage;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.common.util.FakePlayer;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.event.server.ServerStartedEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.io.IOException;
import java.lang.reflect.Field;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * Bancada de queda: grava jogadores sem parar com o código real do Minecraft até alguém matar o processo.
 * Ao abrir de novo, confere cada jogador contra o diário. Só roda com -Ddbu.queda=pasta; não vai no JAR.
 *
 * <p>Cada jogador segue 85 passos fixos, então o TP certo de cada passo é conhecido: qualquer cobrança
 * ou recompensa a mais ou a menos aparece. Depois vem a saga inteira, com TP e lembranças conferidos.
 */
@Mod.EventBusSubscriber(modid = DbuExperimentalMod.MODID)
public final class CrashLab {
    private static final long START_TP = 20_000L, MISSION_TP = 180L; // 150 do Saiyajin a 120%
    private static final String[] LEARN = {Fighting.FLIGHT, TechniqueCatalog.LANCA_DA_MARE_ALTA.id(), TechniqueCatalog.KAMEHAMEHA.id(), TechniqueCatalog.DOBRE_DO_SINO_FUNDO.id()};
    private static final int STEPS = 1 + LEARN.length + Attribute.values().length * AttributeLevels.MAX_LEVEL;
    private static final Map<String, String> PICK = Map.of("comporta_pequena", "seguir", "chave_de_bento", "caminhar_junto", "ultima_medida", "repartir");
    /** Saga prevista só com as regras puras: onde o save deve estar depois de cada passo, e o que já foi pago. */
    private record Stop(String at, long tp, int relics) {}
    private static final List<Stop> SAGA = saga();
    private CrashLab() {}

    private static List<Stop> saga() {
        StoryDefinition def;
        try (var in = CrashLab.class.getResourceAsStream("/data/dbuexperimental/story/primeira_saga.story")) {
            def = StoryParser.parse(new String(in.readAllBytes(), StandardCharsets.UTF_8));
        } catch (IOException ex) { throw new IllegalStateException(ex); }
        StorySession s = new StorySession(def);
        List<Stop> out = new ArrayList<>();
        long tp = 0; int relics = 0;
        out.add(new Stop(at(s, 0), 0, 0));
        while (!s.finished()) {
            StoryNode.Objective o = SagaPlan.current(s);
            StorySession.Result r = null;
            if (o == null) r = s.choose(s.node().id(), PICK.get(s.node().id()));
            else {
                for (int i = 1; i < SagaPlan.goal(o.id()).total(); i++) out.add(new Stop(at(s, i), tp, relics));
                s.completeObjective(s.node().id(), o.id());
                if (s.readyToAdvance()) r = s.advance(s.node().id());
            }
            if (r != null) for (StoryReward w : r.rewards()) if (w.type() == StoryReward.Type.TP) tp += w.amount(); else relics += w.amount();
            out.add(new Stop(at(s, 0), tp, relics));
        }
        return out;
    }
    private static String at(StorySession s, int done) { StoryNode.Objective o = SagaPlan.current(s); return s.node().id() + "/" + (o == null ? "" : o.id()) + "/" + done; }
    /** Passos da saga já gravados, ou -1 se o save parou num lugar que não existe. */
    private static int sagaDone(FakePlayer p) {
        CompoundTag t = p.getPersistentData().getCompound(Player.PERSISTED_NBT_TAG).getCompound("dbu2_story_v1");
        if (t.isEmpty()) return 0;
        String at = t.getString("story.node") + "/" + t.getString("goal") + "/" + t.getInt("done");
        for (int i = 0; i < SAGA.size(); i++) if (SAGA.get(i).at().equals(at)) return i;
        return -1;
    }
    private static int relics(FakePlayer p) {
        int n = 0;
        for (int i = 0; i < p.getInventory().getContainerSize(); i++) { var x = p.getInventory().getItem(i); if (x.hasTag() && x.getTag().contains("dbu_lembranca")) n += x.getCount(); }
        return n;
    }
    /** Um passo da saga pelo mesmo caminho do jogador. */
    private static void sagaStep(FakePlayer p) {
        String[] at = SAGA.get(sagaDone(p)).at().split("/", -1);
        if (at[1].isEmpty()) { act(p, DbuNet.Act.STORY, at[0] + ":" + PICK.get(at[0]), Saga.CHOOSE); return; }
        switch (SagaPlan.goal(at[1]).kind()) {
            case MARCAS -> { p.setPos(0.5, 100, 0.5); Saga.tick(p); var m = Saga.mark(p); p.setPos(m.x, 100, m.z); Saga.tick(p); }
            case CONVERSA -> {
                Saga.tick(p); // chama a pessoa para perto; a conversa só vale ao lado dela
                var guest = Saga.guests(p).get(SagaTalk.speaker(at[1]));
                if (guest != null) p.setPos(guest.getX() + 1, guest.getY(), guest.getZ());
                act(p, DbuNet.Act.STORY, at[0], Saga.TALK);
            }
            case RESISTIR -> {
                act(p, DbuNet.Act.STORY, at[0], Saga.FACE);
                PlayerProfile s = ProfileStore.read(p).profile();
                s.consumeKi(Math.max(0, s.ki() - 3));
                ProfileStore.write(p, s);
                Saga.tick(p);
            }
            case CHEFE -> { act(p, DbuNet.Act.STORY, at[0], Saga.FACE); for (var m : Saga.bosses(p)) { m.invulnerableTime = 0; m.hurt(p.damageSources().playerAttack(p), 100_000); m.discard(); } }
        }
    }
    /** Pedidos atrasados ou repetidos de tudo que já passou: nenhum pode andar nem pagar. */
    private static void sagaRepeat(FakePlayer p, int n) {
        String here = SAGA.get(n).at().split("/", -1)[0];
        for (int i = 0; i < n; i++) {
            String node = SAGA.get(i).at().split("/", -1)[0];
            if (node.equals(here)) break;
            act(p, DbuNet.Act.STORY, node, Saga.TALK);
            act(p, DbuNet.Act.STORY, node, Saga.FACE);
            act(p, DbuNet.Act.STORY, node + ":" + PICK.getOrDefault(node, "x"), Saga.CHOOSE);
        }
    }

    static PlayerDataStorage storage(MinecraftServer server) {
        for (Class<?> c = server.getClass(); c != null; c = c.getSuperclass())
            for (Field f : c.getDeclaredFields()) if (f.getType() == PlayerDataStorage.class) {
                try { f.setAccessible(true); return (PlayerDataStorage) f.get(server); } catch (IllegalAccessException ex) { throw new IllegalStateException(ex); }
            }
        throw new IllegalStateException("sem PlayerDataStorage");
    }

    private static FakePlayer player(MinecraftServer s, int k) {
        return new FakePlayer(s.overworld(), new GameProfile(UUID.nameUUIDFromBytes(("queda" + k).getBytes(StandardCharsets.UTF_8)), "queda" + k));
    }
    private static void act(FakePlayer p, DbuNet.Act a, String id, float x) { Fighting.act(p, new DbuNet.Action(a, id, x, 0)); }

    /** Faz (ou repete) o passo n, contado de 1. */
    private static void step(FakePlayer p, int n) {
        if (n == 1) {
            Zombie boss = EntityType.ZOMBIE.create(p.serverLevel());
            boss.getPersistentData().putString("dbu_exp_quest_owner", p.getUUID().toString());
            MinecraftForge.EVENT_BUS.post(new LivingDeathEvent(boss, p.damageSources().playerAttack(p)));
        } else if (n <= 1 + LEARN.length) act(p, DbuNet.Act.LEARN, LEARN[n - 2], 0);
        else {
            int i = n - 2 - LEARN.length, kinds = Attribute.values().length;
            act(p, DbuNet.Act.ATTRIBUTE, Attribute.values()[i % kinds].id(), i / kinds);
        }
    }
    private static long expectedTp(int done) {
        long tp = START_TP;
        if (done > STEPS) tp += SAGA.get(done - STEPS).tp();
        for (int n = 1; n <= Math.min(done, STEPS); n++) {
            if (n == 1) tp += MISSION_TP;
            else if (n <= 1 + LEARN.length) tp -= Fighting.price(LEARN[n - 2], br.com.dbu.experimental.core.RaceId.SAIYAJIN);
            else tp -= AttributeLevels.cost((n - 2 - LEARN.length) / Attribute.values().length);
        }
        return tp;
    }
    /** Passos já feitos segundo os dados do jogador, ou -1 se não há personagem válido. */
    private static int done(FakePlayer p) {
        ProfileStore.ReadResult r = ProfileStore.read(p);
        AttributeLevels a = AttributeStore.read(p);
        if (r.state() != ProfileStore.State.VALID || a == null) return -1;
        CompoundTag fight = p.getPersistentData().getCompound(Player.PERSISTED_NBT_TAG).getCompound("dbu2_fight_v1");
        List<String> learned = List.of(fight.getString("learned").split(","));
        int n = r.profile().stage() == MissionStage.COMPLETED && r.profile().missionRewarded() ? 1 : 0;
        for (String id : LEARN) if (id.equals(Fighting.FLIGHT) ? fight.getBoolean("canFly") : learned.contains(id)) n++;
        for (Attribute k : Attribute.values()) n += a.level(k);
        int saga = sagaDone(p);
        if (saga < 0 || saga > 0 && n != STEPS) return -1;
        return n + saga;
    }

    @SubscribeEvent public static void started(ServerStartedEvent e) throws IOException {
        String where = System.getProperty("dbu.queda");
        if (where == null) return;
        Path dir = Path.of(where), journal = dir.resolve("diario.txt");
        PlayerDataStorage storage = storage(e.getServer());
        Map<Integer, Integer> acked = new HashMap<>();
        int last = -1;
        if (Files.exists(journal)) for (String line : Files.readAllLines(journal)) {
            String[] v = line.split(" ");
            if (v.length != 3 || !v[2].equals("ok")) continue; // última linha cortada pela queda
            acked.merge(Integer.parseInt(v[0]), Integer.parseInt(v[1]), Math::max);
            last = Math.max(last, Integer.parseInt(v[0]));
        }
        int lost = 0, wrongTp = 0, behind = 0, repeated = 0, wrongRelics = 0, inSaga = 0;
        FakePlayer current = null;
        int currentDone = 0;
        for (int k = 0; k <= last; k++) {
            FakePlayer p = player(e.getServer(), k);
            storage.load(p);
            int n = done(p), want = acked.getOrDefault(k, 0);
            if (n < 0) { lost++; note(dir, "PERDIDO jogador " + k + " passo " + want); continue; }
            long tp = ProfileStore.read(p).profile().tp();
            if (tp != expectedTp(n)) { wrongTp++; note(dir, "TP ERRADO jogador " + k + " passo " + n + " tp " + tp + " certo " + expectedTp(n)); }
            if (n < want) { behind++; note(dir, "ATRASADO jogador " + k + " passo " + n + " confirmado " + want); }
            int gifts = n > STEPS ? SAGA.get(n - STEPS).relics() : 0;
            if (n > STEPS) inSaga++;
            if (relics(p) != gifts) { wrongRelics++; note(dir, "LEMBRANCAS jogador " + k + " passo " + n + " tem " + relics(p) + " certo " + gifts); }
            for (int i = 1; i <= Math.min(n, STEPS); i++) step(p, i); // pede tudo de novo: nada pode ser pago nem cobrado
            if (n > STEPS) sagaRepeat(p, n - STEPS);
            if (done(p) != n || ProfileStore.read(p).profile().tp() != tp || relics(p) != gifts) { repeated++; note(dir, "REPETIU jogador " + k); }
            if (k == last) { current = p; currentDone = n; } else MinecraftForge.EVENT_BUS.post(new PlayerEvent.PlayerLoggedOutEvent(p));
        }
        note(dir, "CONFERIDO jogadores=" + (last + 1) + " perdidos=" + lost + " tpErrado=" + wrongTp + " atrasados=" + behind + " repetidos=" + repeated + " lembrancasErradas=" + wrongRelics + " naSaga=" + inSaga + " ultimoPasso=" + currentDone + "/" + (STEPS + SAGA.size() - 1));
        if (Boolean.getBoolean("dbu.queda.fim")) Runtime.getRuntime().halt(lost + wrongTp + behind + repeated + wrongRelics == 0 ? 0 : 3);

        int k = Math.max(last, 0);
        Files.writeString(dir.resolve("pronto"), "1");
        while (true) { // só termina quando o processo é morto
            if (current == null) {
                current = player(e.getServer(), k);
                ProfileStore.write(current, PlayerProfile.restore("saiyajin", START_TP, 100, 0, -1, -1, -1, "FIGHT", true, false, true, false, 0, 0, 0, "minecraft:overworld"));
                currentDone = 0;
                storage.save(current);
                ack(journal, k, 0);
            }
            while (currentDone < STEPS + SAGA.size() - 1) {
                if (++currentDone <= STEPS) step(current, currentDone); else sagaStep(current);
                if (done(current) != currentDone) { note(dir, "NAO ANDOU jogador " + k + " passo " + currentDone); Runtime.getRuntime().halt(4); }
                storage.save(current);
                ack(journal, k, currentDone);
            }
            MinecraftForge.EVENT_BUS.post(new PlayerEvent.PlayerLoggedOutEvent(current));
            current = null;
            k++;
        }
    }
    private static void ack(Path journal, int k, int n) throws IOException {
        Files.writeString(journal, k + " " + n + " ok\n", StandardOpenOption.CREATE, StandardOpenOption.APPEND);
    }
    private static void note(Path dir, String text) throws IOException {
        Files.writeString(dir.resolve("resultado.txt"), text + "\n", StandardOpenOption.CREATE, StandardOpenOption.APPEND);
    }
}