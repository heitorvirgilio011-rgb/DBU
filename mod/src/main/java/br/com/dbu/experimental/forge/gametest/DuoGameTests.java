package br.com.dbu.experimental.forge.gametest;

import br.com.dbu.experimental.core.MissionStage;
import br.com.dbu.experimental.core.PlayerProfile;
import br.com.dbu.experimental.core.progression.Attribute;
import br.com.dbu.experimental.core.story.SagaTalk;
import br.com.dbu.experimental.forge.DbuExperimentalMod;
import br.com.dbu.experimental.forge.ProfileStore;
import br.com.dbu.experimental.forge.fight.Fighting;
import br.com.dbu.experimental.forge.net.DbuNet;
import br.com.dbu.experimental.forge.story.Saga;
import com.mojang.authlib.GameProfile;
import io.netty.channel.embedded.EmbeddedChannel;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.Connection;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.protocol.PacketFlow;
import net.minecraft.network.protocol.game.ClientboundCustomPayloadPacket;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Zombie;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.GameType;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.entity.player.AttackEntityEvent;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.gametest.GameTestHolder;
import net.minecraftforge.gametest.PrefixGameTestTemplate;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/**
 * TX87: dois jogadores completos no mesmo servidor. Entram e saem pelo login do Minecraft, sofrem dano e recebem
 * pacotes; só o cabo de rede é trocado por memória. Um lote por teste: PvP e feixe afetam o mundo todo.
 */
@GameTestHolder(DbuExperimentalMod.MODID)
@PrefixGameTestTemplate(false)
public final class DuoGameTests {
    /** Tempo de proteção que o Minecraft dá a quem acabou de entrar, com folga. */
    private static final int READY = 65;
    private static final String KAME = "kamehameha";

    private static final class Online {
        ServerPlayer p; EmbeddedChannel wire;
        final List<FriendlyByteBuf> got = new ArrayList<>();
        /** Pacotes do mod que este jogador recebeu, com o número do tipo na frente. */
        List<FriendlyByteBuf> inbox() {
            for (Object o; (o = wire.readOutbound()) != null; )
                if (o instanceof ClientboundCustomPayloadPacket c && c.getIdentifier().getNamespace().equals(DbuExperimentalMod.MODID)) got.add(new FriendlyByteBuf(c.getData().copy()));
            return got;
        }
        List<FriendlyByteBuf> inbox(int type) {
            List<FriendlyByteBuf> out = new ArrayList<>();
            for (FriendlyByteBuf b : inbox()) { FriendlyByteBuf c = new FriendlyByteBuf(b.copy()); if (c.readByte() == type) out.add(c); }
            return out;
        }
    }
    private static final int OWN_STATE = 1, BEAM = 8;

    private static Online join(GameTestHelper h, GameProfile who, double z, float yaw) {
        Online o = new Online();
        var server = h.getLevel().getServer();
        server.setPvpAllowed(true);
        h.getLevel().getGameRules().getRule(GameRules.RULE_NATURAL_REGENERATION).set(false, server);
        h.getLevel().getGameRules().getRule(GameRules.RULE_DOMOBSPAWNING).set(false, server);
        o.p = new ServerPlayer(server, h.getLevel(), who);
        Connection connection = new Connection(PacketFlow.SERVERBOUND);
        o.wire = new EmbeddedChannel(connection);
        server.getPlayerList().placeNewPlayer(connection, o.p);
        put(h, o, z, yaw);
        return o;
    }
    private static void put(GameTestHelper h, Online o, double z, float yaw) {
        o.p.setGameMode(GameType.SURVIVAL);
        Vec3 at = h.absoluteVec(new Vec3(1.5, 2, z));
        o.p.moveTo(at.x, at.y, at.z, yaw, 0);
        o.p.setYHeadRot(yaw);
        h.getLevel().getChunkSource().move(o.p);
    }
    private static Online fighter(GameTestHelper h, String name, String race, long tp, String stage, double z, float yaw) {
        Online o = join(h, new GameProfile(UUID.randomUUID(), name), z, yaw);
        boolean done = stage.equals("COMPLETED");
        ProfileStore.write(o.p, PlayerProfile.restore(race, tp, 100, 0, -1, -1, -1, stage, true, false, true, done, 0, 0, 0, "minecraft:overworld"));
        // A plataforma é curta; sem isto o alvo cai dela. O empurrão tem teste próprio.
        o.p.getAttribute(Attributes.KNOCKBACK_RESISTANCE).setBaseValue(1);
        return o;
    }
    /** O servidor de teste não tem laço de rede; este é o tique que ele daria a cada jogador. */
    private static void live(GameTestHelper h, int ticks, Online... all) {
        for (int i = 1; i <= ticks; i++) h.runAfterDelay(i, () -> { for (Online o : all) if (!o.p.hasDisconnected() && !o.p.isRemoved()) o.p.doTick(); });
    }
    private static void leave(Online... all) { for (Online o : all) if (!o.p.hasDisconnected()) o.p.server.getPlayerList().remove(o.p); }
    private static PlayerProfile profile(Online o) { return ProfileStore.read(o.p).profile(); }
    private static void act(Online o, DbuNet.Act a, String id) { Fighting.act(o.p, new DbuNet.Action(a, id, 0, 1)); }
    private static void act(Online o, DbuNet.Act a) { act(o, a, ""); }
    private static double punch(Online a, Online b) {
        float before = b.p.getHealth();
        MinecraftForge.EVENT_BUS.post(new AttackEntityEvent(a.p, b.p));
        return before - b.p.getHealth();
    }
    private static void is(GameTestHelper h, double got, double want, String what) { h.assertTrue(Math.abs(got - want) < 0.05, what + ": veio " + got + ", esperado " + want); }

    @GameTest(template = "empty", timeoutTicks = 300, batch = "duo1")
    public static void socoEDefesaEntreJogadores(GameTestHelper h) {
        Online a = fighter(h, "duoA", "saiyajin", 0, "COMPLETED", 1.5, 0), b = fighter(h, "duoB", "humano", 0, "COMPLETED", 3.5, 180);
        live(h, 200, a, b);
        h.runAfterDelay(READY, () -> { is(h, punch(a, b), 2, "soco"); is(h, a.p.getHealth(), 20, "quem bateu"); act(b, DbuNet.Act.GUARD_ON); });
        h.runAfterDelay(READY + 30, () -> {
            is(h, punch(a, b), 0.5, "soco na defesa");
            b.p.setYRot(0);
        });
        h.runAfterDelay(READY + 60, () -> { is(h, punch(a, b), 2, "soco pelas costas"); b.p.setYRot(180); act(b, DbuNet.Act.GUARD_OFF); });
        h.runAfterDelay(READY + 90, () -> {
            act(b, DbuNet.Act.GUARD_ON);
            is(h, punch(a, b), 0, "defesa perfeita");
            is(h, profile(a).ki(), 100, "Ki de quem bateu");
        });
        h.runAfterDelay(READY + 100, () -> { act(b, DbuNet.Act.GUARD_OFF); is(h, punch(a, b), 0, "atordoado bateu"); is(h, punch(b, a), 2, "contra-ataque"); });
        h.runAfterDelay(READY + 125, () -> { h.assertTrue(punch(a, b) > 0, "atordoamento nao acabou"); leave(a, b); h.succeed(); });
    }

    @GameTest(template = "empty", timeoutTicks = 300, batch = "duo2")
    public static void feixeEntreJogadores(GameTestHelper h) {
        Online a = fighter(h, "duoA", "saiyajin", 180, "COMPLETED", 1.5, 0), b = fighter(h, "duoB", "humano", 0, "COMPLETED", 5.5, 180);
        live(h, 200, a, b);
        act(a, DbuNet.Act.LEARN, KAME);
        h.runAfterDelay(READY, () -> act(a, DbuNet.Act.CAST_BEGIN));
        h.runAfterDelay(READY + 52, () -> act(a, DbuNet.Act.CAST_END));
        h.runAfterDelay(READY + 90, () -> {
            is(h, b.p.getHealth(), 2, "vida depois do feixe inteiro");
            h.assertTrue(profile(a).ki() == 60 && profile(b).ki() == 100, "Ki trocado: " + profile(a).ki() + " e " + profile(b).ki());
            int seen = 0;
            for (FriendlyByteBuf m : b.inbox(BEAM)) if (m.readUUID().equals(a.p.getUUID()) && m.readFloat() > 0) seen++;
            h.assertTrue(seen == 6, "o outro jogador viu " + seen + " pulsos");
            for (FriendlyByteBuf m : b.inbox(OWN_STATE)) { m.readBoolean(); m.readUtf(32); m.readLong(); int ki = m.readVarInt(); h.assertTrue(ki == 100 || ki == 0, "recebeu o Ki do outro: " + ki); }
            leave(a, b);
            h.succeed();
        });
    }

    @GameTest(template = "empty", timeoutTicks = 300, batch = "duo3")
    public static void defesaSeguraParteDoFeixe(GameTestHelper h) {
        Online a = fighter(h, "duoA", "saiyajin", 180, "COMPLETED", 1.5, 0), b = fighter(h, "duoB", "humano", 0, "COMPLETED", 5.5, 180);
        live(h, 200, a, b);
        act(a, DbuNet.Act.LEARN, KAME);
        h.runAfterDelay(READY, () -> act(a, DbuNet.Act.CAST_BEGIN));
        h.runAfterDelay(READY + 40, () -> act(b, DbuNet.Act.GUARD_ON));
        h.runAfterDelay(READY + 52, () -> act(a, DbuNet.Act.CAST_END));
        h.runAfterDelay(READY + 90, () -> {
            // Quatro pulsos a 25% e a defesa quebra no quinto: 4 x 0,75 + 2 x 3.
            is(h, b.p.getHealth(), 11, "vida de quem defendeu");
            leave(a, b);
            h.succeed();
        });
    }

    @GameTest(template = "empty", timeoutTicks = 300, batch = "duo4")
    public static void pvpDesligadoNaoFere(GameTestHelper h) {
        Online a = fighter(h, "duoA", "saiyajin", 180, "COMPLETED", 1.5, 0), b = fighter(h, "duoB", "humano", 0, "COMPLETED", 3.5, 180);
        live(h, 200, a, b);
        act(a, DbuNet.Act.LEARN, KAME);
        a.p.server.setPvpAllowed(false);
        h.runAfterDelay(READY, () -> { is(h, punch(a, b), 0, "soco"); act(a, DbuNet.Act.CAST_BEGIN); });
        h.runAfterDelay(READY + 52, () -> act(a, DbuNet.Act.CAST_END));
        h.runAfterDelay(READY + 90, () -> { is(h, b.p.getHealth(), 20, "vida com PvP desligado (" + b.p.getCombatTracker().getDeathMessage().getString() + ")"); leave(a, b); h.succeed(); });
    }

    /** Os dois soltam no mesmo tique. Quem morre perde o feixe na hora e volta com o próprio progresso. */
    @GameTest(template = "empty", timeoutTicks = 300, batch = "duo5")
    public static void feixesSeCruzamEMortoVoltaComProgresso(GameTestHelper h) {
        Online a = fighter(h, "duoA", "saiyajin", 180, "COMPLETED", 1.5, 0), b = fighter(h, "duoB", "humano", 300, "COMPLETED", 5.5, 180);
        live(h, 200, a, b);
        act(a, DbuNet.Act.LEARN, KAME);
        act(b, DbuNet.Act.LEARN, KAME);
        Fighting.act(b.p, new DbuNet.Action(DbuNet.Act.ATTRIBUTE, Attribute.VIGOR.id(), 0, 0));
        h.runAfterDelay(READY, () -> { b.p.setHealth(4); act(a, DbuNet.Act.CAST_BEGIN); act(b, DbuNet.Act.CAST_BEGIN); });
        h.runAfterDelay(READY + 52, () -> { act(a, DbuNet.Act.CAST_END); act(b, DbuNet.Act.CAST_END); });
        h.runAfterDelay(READY + 90, () -> {
            h.assertTrue(b.p.isDeadOrDying(), "sobreviveu: " + b.p.getHealth());
            is(h, a.p.getHealth(), 17, "feixe do morto deveria parar no primeiro pulso");
            h.assertTrue(profile(a).tp() == 0, "matar jogador deu TP");
            b.p = b.p.server.getPlayerList().respawn(b.p, false);
            h.assertTrue(profile(b).tp() == 100 && profile(b).ki() == 60, "voltou com tp " + profile(b).tp() + " ki " + profile(b).ki());
            h.assertTrue(Fighting.attributes(b.p).level(Attribute.VIGOR) == 1 && Fighting.attributes(a.p).level(Attribute.VIGOR) == 0, "atributo perdido ou trocado");
            act(b, DbuNet.Act.LEARN, KAME);
            h.assertTrue(profile(b).tp() == 100, "morrer esqueceu a tecnica");
            act(b, DbuNet.Act.CAST_BEGIN);
            h.assertTrue(!Fighting.busy(b.p), "morrer zerou a recarga");
            leave(a, b);
            h.succeed();
        });
    }

    @GameTest(template = "empty", timeoutTicks = 300, batch = "duo6")
    public static void doisFeixesSomamNoMesmoAlvo(GameTestHelper h) {
        Online a = fighter(h, "duoA", "saiyajin", 180, "COMPLETED", 1.5, 0), b = fighter(h, "duoB", "humano", 180, "COMPLETED", 8.5, 180);
        live(h, 200, a, b);
        a.p.server.setPvpAllowed(false); // só o golem interessa
        LivingEntity golem = h.spawnWithNoFreeWill(EntityType.IRON_GOLEM, new BlockPos(1, 2, 5));
        act(a, DbuNet.Act.LEARN, KAME);
        act(b, DbuNet.Act.LEARN, KAME);
        h.runAfterDelay(READY, () -> { act(a, DbuNet.Act.CAST_BEGIN); act(b, DbuNet.Act.CAST_BEGIN); });
        h.runAfterDelay(READY + 52, () -> { act(a, DbuNet.Act.CAST_END); act(b, DbuNet.Act.CAST_END); });
        h.runAfterDelay(READY + 90, () -> { is(h, golem.getHealth(), 64, "golem com dois feixes"); leave(a, b); h.succeed(); });
    }

    private static Zombie bossOf(GameTestHelper h, Online o) {
        List<Zombie> found = h.getLevel().getEntitiesOfClass(Zombie.class, new AABB(o.p.blockPosition()).inflate(12),
            z -> z.isAlive() && z.getPersistentData().getString("dbu_exp_quest_owner").equals(o.p.getUUID().toString()));
        h.assertTrue(found.size() == 1, "batedores de " + o.p.getScoreboardName() + ": " + found.size());
        return found.get(0);
    }

    @GameTest(template = "empty", timeoutTicks = 300, batch = "duo7")
    public static void recompensaSoDoDono(GameTestHelper h) {
        Online a = fighter(h, "duoA", "saiyajin", 0, "FIGHT", 1.5, 0), b = fighter(h, "duoB", "cla_freeza", 0, "FIGHT", 3.5, 180);
        for (Online o : List.of(a, b)) o.p.server.getCommands().performPrefixedCommand(o.p.createCommandSourceStack(), "dbu missao batedor");
        Zombie ofA = bossOf(h, a), ofB = bossOf(h, b);
        ofA.setNoAi(true); ofB.setNoAi(true);
        ofA.hurt(a.p.damageSources().playerAttack(a.p), 1f);
        ofB.hurt(b.p.damageSources().playerAttack(b.p), 1000f);
        h.assertTrue(profile(b).tp() == 225 && profile(b).stage() == MissionStage.COMPLETED, "dono nao recebeu: " + profile(b).tp());
        h.assertTrue(profile(a).tp() == 0 && profile(a).stage() == MissionStage.FIGHT, "A recebeu pelo batedor de B");
        h.runAfterDelay(25, () -> {
            ofA.hurt(a.p.damageSources().playerAttack(a.p), 1000f);
            h.assertTrue(profile(a).tp() == 180 && profile(b).tp() == 225, "recompensas: " + profile(a).tp() + " e " + profile(b).tp());
            Online c = fighter(h, "duoC", "saiyajin", 0, "FIGHT", 1.5, 0);
            c.p.server.getCommands().performPrefixedCommand(c.p.createCommandSourceStack(), "dbu missao batedor");
            bossOf(h, c).hurt(a.p.damageSources().playerAttack(a.p), 1000f);
            h.assertTrue(profile(c).tp() == 0 && profile(c).stage() == MissionStage.FIGHT && profile(a).tp() == 180, "estranho levou ou deu a recompensa");
            leave(a, b, c);
            h.succeed();
        });
    }

    /** B sai no meio da carga e volta pelo arquivo do Minecraft; A não pode sentir nada. */
    @GameTest(template = "empty", timeoutTicks = 300, batch = "duo8")
    public static void sairEVoltarNaoMisturaDados(GameTestHelper h) {
        Online a = fighter(h, "duoA", "saiyajin", 200, "COMPLETED", 1.5, 0), b = fighter(h, "duoB", "majin", 220, "COMPLETED", 5.5, 180);
        live(h, 200, a, b);
        act(a, DbuNet.Act.LEARN, KAME);
        Fighting.act(a.p, new DbuNet.Action(DbuNet.Act.ATTRIBUTE, Attribute.FORCA.id(), 0, 0));
        Fighting.act(b.p, new DbuNet.Action(DbuNet.Act.ATTRIBUTE, Attribute.ESPIRITO.id(), 0, 0));
        act(b, DbuNet.Act.LEARN, "lanca_da_mare_alta");
        act(a, DbuNet.Act.CAST_BEGIN);
        act(b, DbuNet.Act.CAST_BEGIN);
        Online[] back = new Online[1];
        h.runAfterDelay(10, () -> {
            leave(b);
            h.assertTrue(Fighting.busy(a.p), "a saida de B cancelou a carga de A");
            back[0] = join(h, b.p.getGameProfile(), 5.5, 180);
            PlayerProfile s = profile(back[0]);
            h.assertTrue(s != null && s.race().id().equals("majin") && s.tp() == 50 && s.ki() == 100, "B voltou errado: " + (s == null ? "sem perfil" : s.race() + " " + s.tp() + " " + s.ki()));
            h.assertTrue(Fighting.attributes(back[0].p).level(Attribute.ESPIRITO) == 1 && Fighting.attributes(back[0].p).level(Attribute.FORCA) == 0, "atributos de B");
            FriendlyByteBuf last = null;
            for (FriendlyByteBuf m : back[0].inbox(OWN_STATE)) last = m;
            h.assertTrue(last != null && last.readBoolean() && last.readUtf(32).equals("majin") && last.readLong() == 50, "a tela de B recebeu outro estado");
        });
        h.runAfterDelay(20, () -> {
            h.assertTrue(profile(a).race().id().equals("saiyajin") && profile(a).tp() == 0 && Fighting.attributes(a.p).level(Attribute.FORCA) == 1, "dados de A mudaram: " + profile(a).tp());
            act(back[0], DbuNet.Act.LEARN, "lanca_da_mare_alta");
            h.assertTrue(profile(back[0]).tp() == 50, "B esqueceu a tecnica");
            leave(a, back[0]);
            h.succeed();
        });
    }

    /** O feixe empurra quem não defende; a defesa perfeita segura o lugar para o contra-ataque. */
    @GameTest(template = "empty", timeoutTicks = 300, batch = "duo9")
    public static void empurraoEDefesaPerfeita(GameTestHelper h) {
        Online a = fighter(h, "duoA", "saiyajin", 180, "COMPLETED", 1.5, 0), b = fighter(h, "duoB", "humano", 0, "COMPLETED", 3.5, 180);
        b.p.getAttribute(Attributes.KNOCKBACK_RESISTANCE).setBaseValue(0);
        live(h, 200, a, b);
        act(a, DbuNet.Act.LEARN, KAME);
        double z = b.p.getZ();
        h.runAfterDelay(READY, () -> { act(b, DbuNet.Act.GUARD_ON); is(h, punch(a, b), 0, "defesa perfeita"); });
        h.runAfterDelay(READY + 20, () -> {
            is(h, b.p.getZ(), z, "defesa perfeita foi empurrada");
            act(b, DbuNet.Act.GUARD_OFF);
            act(a, DbuNet.Act.CAST_BEGIN);
        });
        h.runAfterDelay(READY + 72, () -> act(a, DbuNet.Act.CAST_END));
        h.runAfterDelay(READY + 80, () -> { h.assertTrue(b.p.getZ() > z + 0.8, "feixe nao empurrou: " + (b.p.getZ() - z)); leave(a, b); h.succeed(); });
    }

    private static final int POSE = 10, BLOW = 11;
    /** Poses de quem, na ordem em que o outro recebeu. */
    private static List<String> posesOf(Online viewer, Online who) {
        List<String> out = new ArrayList<>();
        for (FriendlyByteBuf m : viewer.inbox(POSE)) { UUID id = m.readUUID(); String s = m.readEnum(br.com.dbu.experimental.core.combat.BodyPose.class).name(); if (id.equals(who.p.getUUID())) out.add(s); }
        return out;
    }

    /** O outro jogador recebe cada mudança uma vez só, os golpes na ordem, e quem chega depois já vê a pose atual. */
    @GameTest(template = "empty", timeoutTicks = 300, batch = "duo10")
    public static void outroJogadorVeAPose(GameTestHelper h) {
        Online a = fighter(h, "duoA", "saiyajin", 180, "COMPLETED", 1.5, 0), b = fighter(h, "duoB", "humano", 0, "COMPLETED", 3.5, 180);
        live(h, 200, a, b);
        int[] before = new int[1];
        h.runAfterDelay(READY, () -> { before[0] = posesOf(b, a).size(); act(a, DbuNet.Act.GUARD_ON); });
        h.runAfterDelay(READY + 30, () -> {
            List<String> seen = posesOf(b, a);
            h.assertTrue(seen.subList(before[0], seen.size()).equals(List.of("DEFESA")), "poses vistas: " + seen);
            h.assertTrue(!posesOf(b, b).contains("DEFESA"), "a pose foi para o jogador errado");
            Online c = join(h, new GameProfile(UUID.randomUUID(), "duoC"), 5.5, 180);
            h.runAfterDelay(10, () -> {
                List<String> late = posesOf(c, a);
                h.assertTrue(!late.isEmpty() && late.get(late.size() - 1).equals("DEFESA"), "quem chegou depois viu " + late);
                leave(c);
                act(a, DbuNet.Act.GUARD_OFF);
                punch(a, b);
            });
        });
        for (int i = 1; i <= 3; i++) h.runAfterDelay(READY + 41 + i * 12L, () -> punch(a, b));
        h.runAfterDelay(READY + 90, () -> {
            List<Integer> steps = new ArrayList<>();
            for (FriendlyByteBuf m : b.inbox(BLOW)) if (m.readUUID().equals(a.p.getUUID())) steps.add(m.readVarInt());
            h.assertTrue(steps.equals(List.of(1, 2, 3, 4)), "golpes vistos: " + steps);
            leave(a, b);
            h.succeed();
        });
    }

    // ---- a saga com dois jogadores ao mesmo tempo ----

    private static CompoundTag saga(Online o) { return o.p.getPersistentData().getCompound(Player.PERSISTED_NBT_TAG).getCompound("dbu2_story_v1"); }
    private static String node(Online o) { String n = saga(o).getString("story.node"); return n.isEmpty() ? "poco_baixo" : n; }
    private static String goal(Online o) { return saga(o).isEmpty() ? "medir_poco" : saga(o).getString("goal"); }
    private static void story(Online o, int op, String id) { Fighting.act(o.p, new DbuNet.Action(DbuNet.Act.STORY, id, op, 0)); }
    private static void click(Online o, Mob target) { MinecraftForge.EVENT_BUS.post(new PlayerInteractEvent.EntityInteract(o.p, InteractionHand.MAIN_HAND, target)); }
    private static void near(Online o, Mob m) { o.p.setPos(m.getX() + 0.5, m.getY(), m.getZ()); }
    private static void strike(Online o, Mob m) { m.invulnerableTime = 0; m.hurt(o.p.damageSources().playerAttack(o.p), 10000); }
    /** Anda pelas marcas e conversas, sem lutar, até o objetivo pedido; termina onde começou e com as pessoas em cena. */
    private static void advance(GameTestHelper h, Online o, String wanted) {
        Vec3 home = o.p.position();
        for (int i = 0; i < 30 && !goal(o).equals(wanted); i++) {
            Saga.tick(o.p);
            Vec3 mark = Saga.mark(o.p);
            if (mark != null) { o.p.setPos(mark.x, home.y, mark.z); Saga.tick(o.p); }
            else {
                String who = SagaTalk.speaker(goal(o));
                Mob guest = who == null ? null : Saga.guests(o.p).get(who);
                if (guest != null) { near(o, guest); story(o, Saga.TALK, node(o)); }
            }
            o.p.setPos(home.x, home.y, home.z);
        }
        Saga.tick(o.p);
        h.assertTrue(goal(o).equals(wanted), o.p.getScoreboardName() + " parou em " + node(o) + " / " + goal(o));
    }

    @GameTest(template = "empty", timeoutTicks = 100, batch = "duo11")
    public static void cadaUmTemOSeuBento(GameTestHelper h) {
        Online a = fighter(h, "duoA", "saiyajin", 0, "COMPLETED", 1.5, 0), b = fighter(h, "duoB", "humano", 0, "COMPLETED", 3.5, 180);
        advance(h, a, "falar_com_bento");
        advance(h, b, "falar_com_bento");
        Mob ofA = Saga.guests(a.p).get(SagaTalk.BENTO), ofB = Saga.guests(b.p).get(SagaTalk.BENTO);
        h.assertTrue(ofA != null && ofB != null && ofA != ofB && !ofA.isRemoved() && !ofB.isRemoved(), "cada um precisa do seu Bento: " + ofA + " e " + ofB);
        // Os dois Bentos lado a lado: quem clica está ao alcance do próprio, então só o dono decide.
        ofB.moveTo(ofA.getX() + 1, ofA.getY(), ofA.getZ(), 0, 0);
        near(a, ofA); near(b, ofA);
        click(b, ofA);
        click(a, ofB);
        h.assertTrue(goal(a).equals("falar_com_bento") && goal(b).equals("falar_com_bento") && profile(a).tp() == 0 && profile(b).tp() == 0, "o Bento do outro avancou: " + goal(a) + " e " + goal(b));
        // Pedido direto ao lado do Bento de A, com o de B longe: a distância vale para o Bento de quem pede.
        ofB.moveTo(ofA.getX() + 20, ofA.getY(), ofA.getZ(), 0, 0);
        story(b, Saga.TALK, node(b));
        h.assertTrue(goal(b).equals("falar_com_bento"), "B conversou usando o Bento de A");
        click(a, ofA);
        h.assertTrue(node(a).equals("estaleiro_seco") && profile(a).tp() == 150, "A com o proprio Bento: " + node(a) + " " + profile(a).tp());
        h.assertTrue(node(b).equals("poco_baixo") && goal(b).equals("falar_com_bento") && profile(b).tp() == 0, "B andou junto: " + node(b) + " / " + goal(b));
        Saga.tick(a.p);
        h.assertTrue(Saga.guests(b.p).get(SagaTalk.BENTO) == ofB && !ofB.isRemoved(), "a cena de A mexeu no Bento de B");
        near(b, ofB);
        click(b, ofB);
        h.assertTrue(node(b).equals("estaleiro_seco") && profile(b).tp() == 150 && profile(a).tp() == 150, "B com o proprio Bento: " + node(b) + " " + profile(b).tp());
        leave(a, b);
        h.succeed();
    }

    @GameTest(template = "empty", timeoutTicks = 100, batch = "duo12")
    public static void sairDaSagaTiraSoOsProprios(GameTestHelper h) {
        Online a = fighter(h, "duoA", "saiyajin", 0, "COMPLETED", 1.5, 0), b = fighter(h, "duoB", "humano", 0, "COMPLETED", 3.5, 180);
        for (Online o : List.of(a, b)) {
            advance(h, o, "derrotar_orcal");
            story(o, Saga.FACE, node(o));
        }
        Mob jussaA = Saga.guests(a.p).get(SagaTalk.JUSSA), jussaB = Saga.guests(b.p).get(SagaTalk.JUSSA);
        h.assertTrue(jussaA != null && jussaB != null && jussaA != jussaB, "cada um precisa da sua Jussa");
        h.assertTrue(Saga.bosses(a.p).size() == 1 && Saga.bosses(b.p).size() == 1, "chefes: " + Saga.bosses(a.p).size() + " e " + Saga.bosses(b.p).size());
        Mob bossA = Saga.bosses(a.p).get(0), bossB = Saga.bosses(b.p).get(0);

        leave(a);
        h.assertTrue(jussaA.isRemoved() && bossA.isRemoved() && Saga.guests(a.p).isEmpty() && Saga.bosses(a.p).isEmpty(), "sobraram personagens de quem saiu");
        h.assertTrue(!jussaB.isRemoved() && !bossB.isRemoved(), "a saida de A tirou personagens de B");
        Saga.tick(b.p);
        h.assertTrue(Saga.guests(b.p).get(SagaTalk.JUSSA) == jussaB && Saga.bosses(b.p).equals(List.of(bossB)), "a cena de B mudou");

        Online back = join(h, a.p.getGameProfile(), 1.5, 0);
        Saga.tick(back.p);
        Mob again = Saga.guests(back.p).get(SagaTalk.JUSSA);
        h.assertTrue(goal(back).equals("derrotar_orcal") && Saga.bosses(back.p).isEmpty(), "A voltou errado: " + goal(back));
        h.assertTrue(again != null && again != jussaB && !jussaB.isRemoved() && !bossB.isRemoved(), "a volta de A mexeu nos personagens de B");
        strike(b, bossB);
        h.assertTrue(node(b).equals("comporta_pequena") && goal(back).equals("derrotar_orcal"), "B nao venceu o proprio chefe: " + node(b) + " / " + goal(back));
        leave(back, b);
        h.succeed();
    }

    @GameTest(template = "empty", timeoutTicks = 100, batch = "duo13")
    public static void chefesDeUmNaoAtrapalhamOOutro(GameTestHelper h) {
        Online a = fighter(h, "duoA", "saiyajin", 0, "COMPLETED", 1.5, 0), b = fighter(h, "duoB", "humano", 0, "COMPLETED", 3.5, 180);
        advance(h, a, "derrotar_orcal");
        advance(h, b, "derrotar_orcal");
        story(a, Saga.FACE, node(a));
        // O chefe de A já em cena não impede B de chamar o dele.
        story(b, Saga.FACE, node(b));
        h.assertTrue(Saga.bosses(a.p).size() == 1 && Saga.bosses(b.p).size() == 1, "chefes: " + Saga.bosses(a.p).size() + " e " + Saga.bosses(b.p).size());
        Mob bossA = Saga.bosses(a.p).get(0), bossB = Saga.bosses(b.p).get(0);
        h.assertTrue(bossA != bossB && bossA.getTarget() == a.p && bossB.getTarget() == b.p, "cada chefe deve mirar o seu dono");

        // B foge: só a luta dele se desfaz.
        Vec3 home = b.p.position();
        b.p.setPos(home.x + 60, home.y, home.z);
        Saga.tick(b.p);
        Saga.tick(a.p);
        h.assertTrue(bossB.isRemoved() && Saga.bosses(b.p).isEmpty(), "fugir nao desfez a luta de B");
        h.assertTrue(!bossA.isRemoved() && Saga.bosses(a.p).equals(List.of(bossA)) && bossA.getTarget() == a.p, "a fuga de B desfez a luta de A");
        b.p.setPos(home.x, home.y, home.z);

        long tpB = profile(b).tp();
        strike(a, bossA);
        h.assertTrue(node(a).equals("comporta_pequena") && goal(b).equals("derrotar_orcal") && profile(b).tp() == tpB, "a vitoria de A contou para B: " + node(a) + " / " + goal(b));

        // A terminou; um terceiro começa a luta dele enquanto B ainda espera para tentar de novo.
        Online c = fighter(h, "duoC", "majin", 0, "COMPLETED", 1.5, 0);
        advance(h, c, "derrotar_orcal");
        story(c, Saga.FACE, node(c));
        h.assertTrue(Saga.bosses(c.p).size() == 1, "a espera de B valeu para C");
        Mob bossC = Saga.bosses(c.p).get(0);
        // Chefe derrubado por outra pessoa não conta para ninguém.
        long tpA = profile(a).tp(), tpC = profile(c).tp();
        strike(a, bossC);
        h.assertTrue(goal(c).equals("derrotar_orcal") && profile(c).tp() == tpC && profile(a).tp() == tpA && goal(b).equals("derrotar_orcal"), "o golpe de A no chefe de C contou");
        leave(a, b, c);
        h.succeed();
    }
}
