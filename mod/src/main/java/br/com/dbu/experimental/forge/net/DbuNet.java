package br.com.dbu.experimental.forge.net;

import br.com.dbu.experimental.core.PlayerProfile;
import br.com.dbu.experimental.core.combat.BodyPose;
import br.com.dbu.experimental.core.custom.*;
import br.com.dbu.experimental.forge.CustomStore;
import br.com.dbu.experimental.forge.DbuExperimentalMod;
import br.com.dbu.experimental.forge.ProfileStore;
import br.com.dbu.experimental.forge.client.BeamRenderer;
import br.com.dbu.experimental.forge.client.KiModels;
import br.com.dbu.experimental.forge.client.BodyMotion;
import br.com.dbu.experimental.forge.client.BossActors;
import br.com.dbu.experimental.forge.client.ClientState;
import br.com.dbu.experimental.forge.client.LockOn;
import br.com.dbu.experimental.forge.client.ScenePlayer;
import br.com.dbu.experimental.forge.fight.Fighting;
import br.com.dbu.experimental.forge.story.Saga;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.phys.Vec3;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.common.util.FakePlayer;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.event.server.ServerStoppedEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.network.NetworkDirection;
import net.minecraftforge.network.NetworkEvent;
import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.network.PacketDistributor;
import net.minecraftforge.network.simple.SimpleChannel;

import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.function.Supplier;

/** O cliente só pede; o servidor valida, grava e devolve o que vale. */
public final class DbuNet {
    private static final String VERSION = "22";
    private static final int MAX_PAIRS = 64, MAX_KEY = 64, MAX_VALUE = 32;
    private static final Map<UUID, Long> NEXT_SAVE = new HashMap<>();
    /** Pedidos por jogador: rajada de BURST e reposição de um por tick. Vale {tick do último pedido, fichas}. */
    private static final int BURST = 40;
    private static final Map<UUID, long[]> BUDGET = new HashMap<>();
    private static final SimpleChannel CHANNEL = NetworkRegistry.newSimpleChannel(
        new ResourceLocation(DbuExperimentalMod.MODID, "main"), () -> VERSION, VERSION::equals, VERSION::equals);

    public record SaveRequest(Map<String, String> values) {}
    public record OwnState(boolean created, String race, long tp, int ki, String stage, Training training) {
        public static final OwnState NONE = new OwnState(false, "", 0, 0, "", Training.NONE);
    }
    /** Treino visto pela tela. effort e step valem -1 sem sessão; as esperas são em ticks a partir do envio. */
    public record Training(int effort, int step, int physicalWait, int mentalWait) {
        public static final Training NONE = new Training(-1, -1, 0, 0);
    }
    /** Resposta privada, com todas as abas. accepted=false mantém o rascunho na tela. */
    public record OwnCustom(boolean accepted, Map<String, String> values) {}
    public record Look(UUID player, String race, String code) {}
    public record AuraPulse(UUID player) {}
    public enum Act { GUARD_ON, GUARD_OFF, DODGE, CAST_BEGIN, CAST_END, NEXT_TECHNIQUE, SELECT, LEARN, FLIGHT, FORM, SCENE_END, ATTRIBUTE, STORY, RELEASE, SENSE, CHARGE, MASTER, CLASS }
    /** Pedido de luta. x e z são a direção da esquiva; em ATTRIBUTE, x é o nível que o jogador via na tela e z é quantos níveis comprar; em STORY, x é o pedido de Saga; em RELEASE, x é o lado (1 sobe, -1 desce, 0 para); em CLASS, id é a classe e x é o preço que o jogador via; em SENSE, id é o número da entidade, vazio para. */
    public record Action(Act act, String id, float x, float z) {}
    /** Estado de luta para a tela do próprio jogador. */
    public record Fight(String selected, int cooldown, int fatigue, boolean guarding, boolean flying, List<String> learned,
                        String form, String formState, int strain, int stamina, int maxStamina, List<Integer> attributes,
                        int release, int power, List<Integer> mastery, List<Integer> formMastery, int exhaustion, int mind, int maxKi, String fighterClass) {}
    /** Poder do alvo travado, só para quem travou. Negativo = o alvo esconde a presença. */
    public record Sense(int entity, int power) {}
    /** Forma visível a todos por perto; id vazio = nenhuma. */
    public record FormLook(UUID player, String id) {}
    /** Cena só para quem a vive. */
    public record Scene(String id) {}

    /** Feixe contínuo visível a todos por perto; comprimento 0 apaga. */
    public record Beam(UUID player, float length, boolean violet) {}
    /** Modelo de ki para desenhar. CARGA: ticks é a carga inteira. BOLA: to é o passo por tick. LANCA: to é a ponta. SEMENTE: to é a face. ONDA e ESTOURO: to.x é o raio. */
    public enum KiShape { CARGA, BOLA, LANCA, ONDA, SEMENTE, ESTOURO, DISCO, CLARAO, ESFERA }
    public record Ki(UUID player, int id, KiShape shape, Vec3 at, Vec3 to, int ticks) {}
    private static void writeVec(FriendlyByteBuf b, Vec3 v) { b.writeDouble(v.x); b.writeDouble(v.y); b.writeDouble(v.z); }
    private static Vec3 readVec(FriendlyByteBuf b) { return new Vec3(b.readDouble(), b.readDouble(), b.readDouble()); }

    /** Pose visível a todos por perto. Vai só quando muda. */
    public record Pose(UUID player, BodyPose body, boolean flying) {}
    /** Soco que acertou: qual golpe do combo, para cada um ter o próprio movimento. */
    public record Blow(UUID player, int step) {}
    /** Este monstro é um chefe da saga com rosto próprio; role é a chave de SagaCast. */
    public record Boss(int entity, String role) {}

    public record Choice(String id, String text, boolean open, String hint) {}
    /** Onde o jogador está na saga. Sem nó = saga fechada. As listas vêm na ordem da história; goalsDone conta do começo. */
    public record Story(String node, String kind, String title, List<String> text, List<String> goals, int goalsDone, String goalKind, int done, int total,
                        boolean marked, float x, float z, boolean fighting, List<Choice> options, List<Choice> review) {
        public static final Story NONE = new Story("", "", "", List.of(), List.of(), 0, "", 0, 0, false, 0, 0, false, List.of(), List.of());
        public boolean open() { return !node.isEmpty(); }
        /** Texto do objetivo atual, ou vazio. */
        public String goal() { return goalsDone < goals.size() ? goals.get(goalsDone) : ""; }
    }
    private static void writeChoice(FriendlyByteBuf b, Choice c) { b.writeUtf(c.id, 64); b.writeUtf(c.text, 300); b.writeBoolean(c.open); b.writeUtf(c.hint, 300); }
    private static Choice readChoice(FriendlyByteBuf b) { return new Choice(b.readUtf(64), b.readUtf(300), b.readBoolean(), b.readUtf(300)); }

    private DbuNet() {}

    public static void register() {
        int id = 0;
        CHANNEL.registerMessage(id++, SaveRequest.class, (m, b) -> writeMap(b, m.values), b -> new SaveRequest(readMap(b)),
            DbuNet::onSave, Optional.of(NetworkDirection.PLAY_TO_SERVER));
        CHANNEL.registerMessage(id++, OwnState.class,
            (m, b) -> { b.writeBoolean(m.created); b.writeUtf(m.race, 32); b.writeLong(m.tp); b.writeVarInt(m.ki); b.writeUtf(m.stage, 32);
                b.writeVarInt(m.training.effort + 1); b.writeVarInt(m.training.step + 1); b.writeVarInt(m.training.physicalWait); b.writeVarInt(m.training.mentalWait); },
            b -> new OwnState(b.readBoolean(), b.readUtf(32), b.readLong(), b.readVarInt(), b.readUtf(32),
                new Training(b.readVarInt() - 1, b.readVarInt() - 1, b.readVarInt(), b.readVarInt())),
            (m, c) -> client(c, () -> ClientState.onState(m)), Optional.of(NetworkDirection.PLAY_TO_CLIENT));
        CHANNEL.registerMessage(id++, OwnCustom.class, (m, b) -> { b.writeBoolean(m.accepted); writeMap(b, m.values); },
            b -> new OwnCustom(b.readBoolean(), readMap(b)),
            (m, c) -> client(c, () -> ClientState.onCustom(m)), Optional.of(NetworkDirection.PLAY_TO_CLIENT));
        CHANNEL.registerMessage(id++, Look.class, (m, b) -> { b.writeUUID(m.player); b.writeUtf(m.race, 32); b.writeUtf(m.code, LookCode.MAX_LENGTH); },
            b -> new Look(b.readUUID(), b.readUtf(32), b.readUtf(LookCode.MAX_LENGTH)),
            (m, c) -> client(c, () -> ClientState.onLook(m)), Optional.of(NetworkDirection.PLAY_TO_CLIENT));
        CHANNEL.registerMessage(id++, AuraPulse.class, (m, b) -> b.writeUUID(m.player), b -> new AuraPulse(b.readUUID()),
            (m, c) -> client(c, () -> ClientState.onAura(m)), Optional.of(NetworkDirection.PLAY_TO_CLIENT));
        CHANNEL.registerMessage(id++, Action.class,
            (m, b) -> { b.writeEnum(m.act); b.writeUtf(m.id, 40); b.writeFloat(m.x); b.writeFloat(m.z); },
            b -> new Action(b.readEnum(Act.class), b.readUtf(40), b.readFloat(), b.readFloat()),
            (m, c) -> {
                c.get().enqueueWork(() -> {
                    ServerPlayer p = c.get().getSender();
                    // NaN e infinito não entram em regra nenhuma.
                    if (p != null && !p.hasDisconnected() && spend(p) && Float.isFinite(m.x) && Float.isFinite(m.z)) Fighting.act(p, m);
                });
                c.get().setPacketHandled(true);
            }, Optional.of(NetworkDirection.PLAY_TO_SERVER));
        CHANNEL.registerMessage(id++, FormLook.class, (m, b) -> { b.writeUUID(m.player); b.writeUtf(m.id, 40); }, b -> new FormLook(b.readUUID(), b.readUtf(40)),
            (m, c) -> client(c, () -> ClientState.onForm(m)), Optional.of(NetworkDirection.PLAY_TO_CLIENT));
        CHANNEL.registerMessage(id++, Scene.class, (m, b) -> b.writeUtf(m.id, 40), b -> new Scene(b.readUtf(40)),
            (m, c) -> client(c, () -> ScenePlayer.start(m.id)), Optional.of(NetworkDirection.PLAY_TO_CLIENT));
        CHANNEL.registerMessage(id++, Beam.class, (m, b) -> { b.writeUUID(m.player); b.writeFloat(m.length); b.writeBoolean(m.violet); }, b -> new Beam(b.readUUID(), b.readFloat(), b.readBoolean()),
            (m, c) -> client(c, () -> BeamRenderer.show(m)), Optional.of(NetworkDirection.PLAY_TO_CLIENT));
        CHANNEL.registerMessage(id++, Fight.class,
            (m, b) -> { b.writeUtf(m.selected, 40); b.writeVarInt(m.cooldown); b.writeVarInt(m.fatigue); b.writeBoolean(m.guarding); b.writeBoolean(m.flying);
                b.writeCollection(m.learned, (x, s) -> x.writeUtf(s, 40)); b.writeUtf(m.form, 40); b.writeUtf(m.formState, 16); b.writeVarInt(m.strain);
                b.writeVarInt(m.stamina); b.writeVarInt(m.maxStamina); b.writeCollection(m.attributes, FriendlyByteBuf::writeVarInt);
                b.writeVarInt(m.release); b.writeVarInt(m.power); b.writeCollection(m.mastery, FriendlyByteBuf::writeVarInt);
                b.writeCollection(m.formMastery, FriendlyByteBuf::writeVarInt); b.writeVarInt(m.exhaustion); b.writeVarInt(m.mind); b.writeVarInt(m.maxKi); b.writeUtf(m.fighterClass, 32); },
            b -> new Fight(b.readUtf(40), b.readVarInt(), b.readVarInt(), b.readBoolean(), b.readBoolean(), b.readList(x -> x.readUtf(40)),
                b.readUtf(40), b.readUtf(16), b.readVarInt(), b.readVarInt(), b.readVarInt(), b.readList(FriendlyByteBuf::readVarInt),
                b.readVarInt(), b.readVarInt(), b.readList(FriendlyByteBuf::readVarInt), b.readList(FriendlyByteBuf::readVarInt), b.readVarInt(), b.readVarInt(), b.readVarInt(), b.readUtf(32)),
            (m, c) -> client(c, () -> ClientState.fight = m), Optional.of(NetworkDirection.PLAY_TO_CLIENT));
        CHANNEL.registerMessage(id++, Pose.class, (m, b) -> { b.writeUUID(m.player); b.writeEnum(m.body); b.writeBoolean(m.flying); },
            b -> new Pose(b.readUUID(), b.readEnum(BodyPose.class), b.readBoolean()),
            (m, c) -> client(c, () -> BodyMotion.onPose(m)), Optional.of(NetworkDirection.PLAY_TO_CLIENT));
        CHANNEL.registerMessage(id++, Blow.class, (m, b) -> { b.writeUUID(m.player); b.writeVarInt(m.step); }, b -> new Blow(b.readUUID(), b.readVarInt()),
            (m, c) -> client(c, () -> BodyMotion.onBlow(m)), Optional.of(NetworkDirection.PLAY_TO_CLIENT));
        int boss = id + 1;
        CHANNEL.registerMessage(boss, Boss.class, (m, b) -> { b.writeVarInt(m.entity); b.writeUtf(m.role, 64); }, b -> new Boss(b.readVarInt(), b.readUtf(64)),
            (m, c) -> client(c, () -> BossActors.onBoss(m)), Optional.of(NetworkDirection.PLAY_TO_CLIENT));
        CHANNEL.registerMessage(boss + 1, Sense.class, (m, b) -> { b.writeVarInt(m.entity); b.writeInt(m.power); }, b -> new Sense(b.readVarInt(), b.readInt()),
            (m, c) -> client(c, () -> LockOn.onSense(m)), Optional.of(NetworkDirection.PLAY_TO_CLIENT));
        CHANNEL.registerMessage(boss + 2, Ki.class, (m, b) -> { b.writeUUID(m.player); b.writeVarInt(m.id); b.writeEnum(m.shape); writeVec(b, m.at); writeVec(b, m.to); b.writeVarInt(m.ticks); },
            b -> new Ki(b.readUUID(), b.readVarInt(), b.readEnum(KiShape.class), readVec(b), readVec(b), b.readVarInt()),
            (m, c) -> client(c, () -> KiModels.show(m)), Optional.of(NetworkDirection.PLAY_TO_CLIENT));
        CHANNEL.registerMessage(id, Story.class,
            (m, b) -> { b.writeUtf(m.node, 64); b.writeUtf(m.kind, 16); b.writeUtf(m.title, 100); b.writeCollection(m.text, (x, s) -> x.writeUtf(s, 400)); b.writeCollection(m.goals, (x, s) -> x.writeUtf(s, 300));
                b.writeVarInt(m.goalsDone); b.writeUtf(m.goalKind, 16); b.writeVarInt(m.done); b.writeVarInt(m.total); b.writeBoolean(m.marked); b.writeFloat(m.x); b.writeFloat(m.z); b.writeBoolean(m.fighting);
                b.writeCollection(m.options, DbuNet::writeChoice); b.writeCollection(m.review, DbuNet::writeChoice); },
            b -> new Story(b.readUtf(64), b.readUtf(16), b.readUtf(100), b.readList(x -> x.readUtf(400)), b.readList(x -> x.readUtf(300)), b.readVarInt(), b.readUtf(16), b.readVarInt(), b.readVarInt(),
                b.readBoolean(), b.readFloat(), b.readFloat(), b.readBoolean(), b.readList(DbuNet::readChoice), b.readList(DbuNet::readChoice)),
            (m, c) -> client(c, () -> ClientState.onStory(m)), Optional.of(NetworkDirection.PLAY_TO_CLIENT));
    }

    private static void writeMap(FriendlyByteBuf b, Map<String, String> m) {
        b.writeVarInt(m.size());
        m.forEach((k, v) -> { b.writeUtf(k, MAX_KEY); b.writeUtf(v, MAX_VALUE); });
    }
    private static Map<String, String> readMap(FriendlyByteBuf b) {
        int n = b.readVarInt();
        if (n < 0 || n > MAX_PAIRS) throw new IllegalArgumentException("pares demais: " + n);
        Map<String, String> m = new LinkedHashMap<>();
        for (int i = 0; i < n; i++) m.put(b.readUtf(MAX_KEY), b.readUtf(MAX_VALUE));
        return m;
    }
    private static void client(Supplier<NetworkEvent.Context> ctx, Runnable task) {
        ctx.get().enqueueWork(() -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> task));
        ctx.get().setPacketHandled(true);
    }

    public static void sendAct(Act act, String id, float x, float z) { CHANNEL.sendToServer(new Action(act, id, x, z)); }
    public static void sendAct(Act act) { sendAct(act, "", 0, 0); }
    public static void sendStory(ServerPlayer p, Story s) { if (real(p)) to(p, s); }
    public static void sendFight(ServerPlayer p, Fight f) { if (real(p)) to(p, f); }
    public static void sendSense(ServerPlayer p, Sense s) { if (real(p)) to(p, s); }

    public static void sendSave(Customization c) {
        CHANNEL.sendToServer(new SaveRequest(CustomizationCodec.encode(c, PresetBook.EMPTY, Map.of()).values()));
    }

    private static void onSave(SaveRequest m, Supplier<NetworkEvent.Context> ctx) {
        ctx.get().enqueueWork(() -> {
            ServerPlayer p = ctx.get().getSender();
            if (p == null || p.hasDisconnected() || !spend(p)) return;
            long now = p.server.getTickCount();
            boolean ok = saveReady(p.getUUID(), now) && trySave(p, m.values);
            if (ok) {
                saved(p.getUUID(), now);
                broadcastLook(p);
            }
            sendCustom(p, ok);
        });
        ctx.get().setPacketHandled(true);
    }
    /** Públicos para o teste de servidor: espera entre duas gravações de aparência. */
    public static boolean saveReady(UUID id, long now) { return now >= NEXT_SAVE.getOrDefault(id, 0L); }
    public static void saved(UUID id, long now) { NEXT_SAVE.put(id, now + 10); }
    /** Gasta uma ficha; sem ficha o pedido é ignorado, sem resposta. */
    private static boolean spend(ServerPlayer p) {
        long now = p.server.getTickCount();
        long[] b = BUDGET.computeIfAbsent(p.getUUID(), id -> new long[] { now, BURST });
        b[1] = Math.min(BURST, b[1] + Math.max(0, now - b[0]));
        b[0] = now;
        if (b[1] == 0) return false;
        b[1]--;
        return true;
    }
    /** Público para o teste de servidor. Qualquer aviso do codec recusa o pedido inteiro. */
    public static boolean trySave(ServerPlayer p, Map<String, String> values) {
        if (ProfileStore.read(p).state() != ProfileStore.State.VALID) return false;
        CustomizationCodec.Loaded in = CustomizationCodec.decode(values);
        return !in.readOnly() && in.warnings().isEmpty() && CustomStore.write(p, in.customization());
    }

    private static boolean real(ServerPlayer p) { return !(p instanceof FakePlayer) && p.connection != null; }
    private static <T> void to(ServerPlayer p, T message) { CHANNEL.send(PacketDistributor.PLAYER.with(() -> p), message); }

    /** Chamado a cada gravação do perfil: a tela nunca mostra número inventado pelo cliente. */
    public static void sendState(ServerPlayer p) {
        if (!real(p)) return;
        ProfileStore.ReadResult r = ProfileStore.read(p);
        PlayerProfile s = r.profile();
        to(p, s == null ? OwnState.NONE : new OwnState(true, s.race().id(), s.tp(), s.ki(), s.stage().name(), DbuExperimentalMod.training(p, s)));
    }
    private static void sendCustom(ServerPlayer p, boolean accepted) {
        ProfileStore.ReadResult r = ProfileStore.read(p);
        if (!real(p) || r.state() != ProfileStore.State.VALID) return;
        to(p, new OwnCustom(accepted, CustomizationCodec.encode(CustomStore.read(p, r.profile()), PresetBook.EMPTY, Map.of()).values()));
    }
    private static Look look(ServerPlayer p) {
        ProfileStore.ReadResult r = ProfileStore.read(p);
        return r.state() == ProfileStore.State.VALID ? new Look(p.getUUID(), r.profile().race().id(), LookCode.encode(CustomStore.read(p, r.profile()))) : null;
    }
    public static void broadcastLook(ServerPlayer p) {
        Look look = real(p) ? look(p) : null;
        if (look != null) CHANNEL.send(PacketDistributor.TRACKING_ENTITY_AND_SELF.with(() -> p), look);
    }
    public static void broadcastAura(ServerPlayer p) {
        if (real(p)) CHANNEL.send(PacketDistributor.TRACKING_ENTITY_AND_SELF.with(() -> p), new AuraPulse(p.getUUID()));
    }
    public static void broadcastForm(ServerPlayer p, String id) {
        if (real(p)) CHANNEL.send(PacketDistributor.TRACKING_ENTITY_AND_SELF.with(() -> p), new FormLook(p.getUUID(), id));
    }
    public static void broadcastBeam(ServerPlayer p, double length, boolean violet) {
        if (real(p)) CHANNEL.send(PacketDistributor.TRACKING_ENTITY_AND_SELF.with(() -> p), new Beam(p.getUUID(), (float) length, violet));
    }
    public static void broadcastKi(ServerPlayer p, int id, KiShape shape, Vec3 at, Vec3 to, int ticks) {
        if (real(p)) CHANNEL.send(PacketDistributor.TRACKING_ENTITY_AND_SELF.with(() -> p), new Ki(p.getUUID(), id, shape, at, to, ticks));
    }
    public static void broadcastPose(ServerPlayer p, Pose pose) {
        if (real(p)) CHANNEL.send(PacketDistributor.TRACKING_ENTITY_AND_SELF.with(() -> p), pose);
    }
    public static void broadcastBlow(ServerPlayer p, int step) {
        if (real(p)) CHANNEL.send(PacketDistributor.TRACKING_ENTITY_AND_SELF.with(() -> p), new Blow(p.getUUID(), step));
    }
    public static void sendScene(ServerPlayer p, String id) { if (real(p)) to(p, new Scene(id)); }
    public static void sendAll(ServerPlayer p) { sendState(p); sendCustom(p, true); broadcastLook(p); Saga.sync(p, true); }

    @Mod.EventBusSubscriber(modid = DbuExperimentalMod.MODID)
    public static final class Events {
        @SubscribeEvent public static void login(PlayerEvent.PlayerLoggedInEvent e) { if (e.getEntity() instanceof ServerPlayer p) sendAll(p); }
        @SubscribeEvent public static void respawn(PlayerEvent.PlayerRespawnEvent e) { if (e.getEntity() instanceof ServerPlayer p) sendAll(p); }
        @SubscribeEvent public static void dimension(PlayerEvent.PlayerChangedDimensionEvent e) { if (e.getEntity() instanceof ServerPlayer p) sendAll(p); }
        @SubscribeEvent public static void logout(PlayerEvent.PlayerLoggedOutEvent e) { NEXT_SAVE.remove(e.getEntity().getUUID()); BUDGET.remove(e.getEntity().getUUID()); }
        /** No mundo local o relógio recomeça do zero: uma espera antiga travaria a gravação no mundo seguinte. */
        @SubscribeEvent public static void stopped(ServerStoppedEvent e) { NEXT_SAVE.clear(); BUDGET.clear(); }
        @SubscribeEvent public static void track(PlayerEvent.StartTracking e) {
            if (!(e.getEntity() instanceof ServerPlayer viewer) || !real(viewer)) return;
            String role = Saga.role(e.getTarget());
            if (!role.isEmpty()) to(viewer, new Boss(e.getTarget().getId(), role));
            if (!(e.getTarget() instanceof ServerPlayer target)) return;
            Look look = look(target);
            if (look != null) { to(viewer, look); to(viewer, new FormLook(target.getUUID(), Fighting.activeForm(target))); to(viewer, Fighting.pose(target)); }
        }
    }
}
