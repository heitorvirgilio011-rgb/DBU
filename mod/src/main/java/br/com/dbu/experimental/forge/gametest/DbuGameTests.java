package br.com.dbu.experimental.forge.gametest;

import br.com.dbu.experimental.core.*;
import br.com.dbu.experimental.core.custom.*;
import br.com.dbu.experimental.core.form.FormCatalog;
import br.com.dbu.experimental.core.progression.Attribute;
import br.com.dbu.experimental.forge.CustomStore;
import br.com.dbu.experimental.forge.ServerConfig;
import br.com.dbu.experimental.forge.net.DbuNet;
import br.com.dbu.experimental.forge.DbuExperimentalMod;
import br.com.dbu.experimental.forge.ProfileStore;
import br.com.dbu.experimental.core.combat.TechniqueDefinition;
import br.com.dbu.experimental.core.combat.TechniqueCatalog;
import br.com.dbu.experimental.forge.fight.Fighting;
import com.mojang.authlib.GameProfile;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtIo;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.animal.Pig;
import net.minecraft.world.entity.monster.Zombie;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.npc.Villager;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.common.util.FakePlayer;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.living.LivingEvent;
import net.minecraftforge.event.entity.living.LivingFallEvent;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.event.entity.player.AttackEntityEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.gametest.GameTestHolder;
import net.minecraftforge.gametest.PrefixGameTestTemplate;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.IOException;
import java.io.RandomAccessFile;
import java.io.UncheckedIOException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/** Testes dentro do servidor real do Minecraft. Não entram no JAR distribuído. */
@GameTestHolder(DbuExperimentalMod.MODID)
@PrefixGameTestTemplate(false)
public final class DbuGameTests {
    private static FakePlayer player(GameTestHelper h, String name) {
        FakePlayer p = new FakePlayer(h.getLevel(), new GameProfile(UUID.randomUUID(), name));
        Vec3 at = h.absoluteVec(new Vec3(1.5, 2, 1.5));
        p.moveTo(at.x, at.y, at.z, 0f, 0f);
        return p;
    }
    private static void run(ServerPlayer p, String command) {
        p.server.getCommands().performPrefixedCommand(p.createCommandSourceStack(), command);
    }
    private static PlayerProfile read(GameTestHelper h, ServerPlayer p) {
        ProfileStore.ReadResult r = ProfileStore.read(p);
        h.assertTrue(r.state() == ProfileStore.State.VALID, "perfil invalido: " + r.state());
        return r.profile();
    }
    private static List<Zombie> bosses(ServerPlayer p) {
        return p.serverLevel().getEntitiesOfClass(Zombie.class, new AABB(p.blockPosition()).inflate(6),
            z -> z.getPersistentData().getString("dbu_exp_quest_owner").equals(p.getUUID().toString()));
    }

    @GameTest(template = "empty")
    public static void criarSalvarEReler(GameTestHelper h) {
        FakePlayer p = player(h, "criar");
        run(p, "dbu criar hibrido");
        h.assertTrue(read(h, p).race() == RaceId.HIBRIDO, "raca nao gravada");
        run(p, "dbu criar humano");
        h.assertTrue(read(h, p).race() == RaceId.HIBRIDO, "raca sobrescrita");
        h.succeed();
    }

    @GameTest(template = "empty")
    public static void personalizacaoGravaERecusaInvalido(GameTestHelper h) {
        FakePlayer p = player(h, "visual");
        Customization c = Customization.DEFAULT.with(new AuraConfig(new Rgb(0x123456), new Rgb(0xABCDEF), AuraShape.FIOS_DE_TEAR, 80));
        Map<String, String> values = new HashMap<>(CustomizationCodec.encode(c, PresetBook.EMPTY, Map.of()).values());
        h.assertTrue(!DbuNet.trySave(p, values), "gravou sem personagem");
        run(p, "dbu criar hibrido");
        h.assertTrue(CustomStore.read(p, read(h, p)).equals(StarterLooks.forRace(RaceId.HIBRIDO)), "visual inicial da raca");
        h.assertTrue(DbuNet.trySave(p, values), "recusou visual valido");
        h.assertTrue(CustomStore.read(p, read(h, p)).equals(c), "visual relido diferente");
        values.put("aura.intensidade", "9999");
        h.assertTrue(!DbuNet.trySave(p, values), "aceitou intensidade invalida");
        h.assertTrue(CustomStore.read(p, read(h, p)).equals(c), "recusa mudou o save");
        h.assertTrue(read(h, p).race() == RaceId.HIBRIDO, "perfil alterado");
        h.succeed();
    }

    /** Cada raça cria, grava o próprio traço e relê; o traço salvo de uma raça não aparece em outra. */
    @GameTest(template = "empty")
    public static void todasAsRacasGravamOTraco(GameTestHelper h) {
        for (RaceId race : RaceId.values()) {
            FakePlayer p = player(h, "traco_" + race.ordinal());
            run(p, "dbu criar " + race.id());
            if (!race.playable()) {
                // Raça retirada: ninguém cria, mas o personagem salvo continua abrindo.
                h.assertTrue(ProfileStore.read(p).state() == ProfileStore.State.ABSENT, "criou raca retirada " + race);
                ProfileStore.write(p, new PlayerProfile(race));
            }
            h.assertTrue(CustomStore.read(p, read(h, p)).appearance().trait() == RaceTrait.DA_RACA, "traco inicial " + race);
            for (Customization c : StarterLooks.models(race)) {
                h.assertTrue(DbuNet.trySave(p, CustomizationCodec.encode(c, PresetBook.EMPTY, Map.of()).values()), "recusou modelo " + race);
                h.assertTrue(CustomStore.read(p, read(h, p)).equals(c), "modelo relido diferente " + race);
            }
            RaceTrait saved = CustomStore.read(p, read(h, p)).appearance().trait();
            for (RaceId other : RaceId.values())
                h.assertTrue(other == race ? saved.resolve(other) == saved : saved.resolve(other) == RaceTrait.DA_RACA.resolve(other), "traco vazou " + race + " " + other);
            for (EyeStyle e : EyeStyle.values()) {
                Customization c = StarterLooks.models(race).get(2);
                c = c.with(c.appearance().withEyeStyle(e));
                h.assertTrue(DbuNet.trySave(p, CustomizationCodec.encode(c, PresetBook.EMPTY, Map.of()).values()) && CustomStore.read(p, read(h, p)).equals(c), "olhos nao gravaram " + race + " " + e);
            }
            Map<String, String> eyes = new HashMap<>(CustomizationCodec.encode(StarterLooks.forRace(race), PresetBook.EMPTY, Map.of()).values());
            eyes.put("aparencia.olhos_estilo", "laser");
            h.assertTrue(!DbuNet.trySave(p, eyes) && CustomStore.read(p, read(h, p)).appearance().eyeStyle() == EyeStyle.CICATRIZ, "aceitou olho inventado");
            Map<String, String> bad = new HashMap<>(CustomizationCodec.encode(StarterLooks.forRace(race), PresetBook.EMPTY, Map.of()).values());
            bad.put("aparencia.traco", "asa_de_ferro");
            h.assertTrue(!DbuNet.trySave(p, bad) && CustomStore.read(p, read(h, p)).appearance().trait() == saved, "aceitou traco inventado");
        }
        h.succeed();
    }

    @GameTest(template = "empty", timeoutTicks = 200)
    public static void treinoExigeEsforco(GameTestHelper h) {
        FakePlayer p = player(h, "treino");
        run(p, "dbu criar hibrido");
        run(p, "dbu treinar");
        h.assertTrue(read(h, p).tp() == 0, "TP sem esforco");
        for (int i = 1; i <= 12; i++)
            h.runAfterDelay(i * 6L, () -> MinecraftForge.EVENT_BUS.post(new LivingEvent.LivingJumpEvent(p)));
        h.runAfterDelay(80, () -> {
            h.assertTrue(read(h, p).tp() == 22, "TP esperado 22, veio " + read(h, p).tp());
            h.succeed();
        });
    }

    @GameTest(template = "empty")
    public static void batedorMorrePorFogoEConclui(GameTestHelper h) {
        FakePlayer p = player(h, "batedor");
        ProfileStore.write(p, PlayerProfile.restore("saiyajin", 0, 100, 0, -1, -1, -1, "FIGHT", true, false, true, false, 0, 0, 0, "minecraft:overworld"));
        run(p, "dbu missao batedor");
        run(p, "dbu missao batedor");
        List<Zombie> found = bosses(p);
        h.assertTrue(found.size() == 1, "esperado 1 batedor, veio " + found.size());
        Zombie boss = found.get(0);
        h.assertTrue(!boss.getItemBySlot(EquipmentSlot.HEAD).isEmpty() && !boss.getItemBySlot(EquipmentSlot.HEAD).isDamageableItem(), "sem protecao do sol");
        h.assertTrue(boss.isPersistenceRequired(), "batedor pode sumir");
        boss.hurt(p.damageSources().playerAttack(p), 1f);
        boss.invulnerableTime = 0;
        boss.hurt(p.damageSources().onFire(), 1000f);
        PlayerProfile s = read(h, p);
        h.assertTrue(s.stage() == MissionStage.COMPLETED && s.tp() == 180, "missao: " + s.stage() + " tp " + s.tp());
        h.succeed();
    }

    @GameTest(template = "empty", timeoutTicks = 100)
    public static void rajadaRespeitaParedeERecarga(GameTestHelper h) {
        FakePlayer p = player(h, "rajada");
        run(p, "dbu criar humano");
        Pig pig = h.spawnWithNoFreeWill(EntityType.PIG, new BlockPos(1, 2, 5));
        Vec3 eye = pig.getEyePosition();
        p.lookAt(net.minecraft.commands.arguments.EntityAnchorArgument.Anchor.EYES, eye);
        for (int x = 0; x < 4; x++) for (int y = 2; y < 5; y++) h.setBlock(new BlockPos(x, y, 3), Blocks.STONE);
        run(p, "dbu rajada");
        h.assertTrue(read(h, p).ki() == 100 && pig.getHealth() == pig.getMaxHealth(), "atravessou parede");
        for (int x = 0; x < 4; x++) for (int y = 2; y < 5; y++) h.setBlock(new BlockPos(x, y, 3), Blocks.AIR);
        run(p, "dbu rajada");
        h.assertTrue(read(h, p).ki() == 80 && pig.getHealth() < pig.getMaxHealth(), "nao acertou, ki " + read(h, p).ki());
        run(p, "dbu rajada");
        h.assertTrue(read(h, p).ki() == 80, "sem recarga");
        h.runAfterDelay(30, () -> {
            run(p, "dbu rajada");
            h.assertTrue(read(h, p).ki() == 60, "nao voltou da recarga");
            h.succeed();
        });
    }

    private static FakePlayer fighter(GameTestHelper h, String name, long tp) {
        FakePlayer p = player(h, name);
        ProfileStore.write(p, PlayerProfile.restore("humano", tp, 100, 0, -1, -1, -1, "COMPLETED", true, false, true, true, 0, 0, 0, "minecraft:overworld"));
        return p;
    }
    private static void act(ServerPlayer p, DbuNet.Act a, String id) { Fighting.act(p, new DbuNet.Action(a, id, 0, 1)); }
    private static float punched(ServerPlayer p, LivingEntity e) {
        float before = e.getHealth();
        MinecraftForge.EVENT_BUS.post(new AttackEntityEvent(p, e));
        return before - e.getHealth();
    }
    private static LivingHurtEvent wound(FakePlayer p, LivingEntity from, float amount) {
        LivingHurtEvent e = new LivingHurtEvent(p, p.damageSources().mobAttack(from), amount);
        MinecraftForge.EVENT_BUS.post(e);
        return e;
    }

    @GameTest(template = "empty", timeoutTicks = 100)
    public static void comboDeQuatroGolpes(GameTestHelper h) {
        FakePlayer p = fighter(h, "combo", 0);
        LivingEntity golem = h.spawnWithNoFreeWill(EntityType.IRON_GOLEM, new BlockPos(1, 2, 3));
        float[] want = {2, 2, 3, 5};
        for (int i = 0; i < 4; i++) {
            int n = i;
            h.runAfterDelay(1 + i * 10L, () -> {
                float got = punched(p, golem);
                h.assertTrue(got == want[n], "golpe " + (n + 1) + " deu " + got);
                if (n == 3) h.assertTrue(punched(p, golem) == 0, "golpe sem intervalo");
            });
        }
        h.runAfterDelay(50, h::succeed);
    }

    @GameTest(template = "empty", timeoutTicks = 100)
    public static void defesaEEsquiva(GameTestHelper h) {
        FakePlayer p = fighter(h, "defesa", 0);
        LivingEntity foe = h.spawnWithNoFreeWill(EntityType.ZOMBIE, new BlockPos(1, 2, 4));
        act(p, DbuNet.Act.GUARD_ON, "");
        h.assertTrue(wound(p, foe, 4).isCanceled(), "bloqueio perfeito deixou passar");
        h.runAfterDelay(10, () -> {
            h.assertTrue(wound(p, foe, 4).getAmount() == 1, "defesa comum deveria passar 25%");
            p.setYRot(180);
            h.assertTrue(wound(p, foe, 4).getAmount() == 4, "defendeu pelas costas");
            act(p, DbuNet.Act.DODGE, "");
            h.assertTrue(read(h, p).ki() == 92, "Ki da esquiva: " + read(h, p).ki());
            h.assertTrue(wound(p, foe, 4).isCanceled(), "esquiva sem protecao");
        });
        h.runAfterDelay(30, () -> {
            h.assertTrue(wound(p, foe, 4).getAmount() == 4, "protecao da esquiva nao acabou");
            h.succeed();
        });
    }

    @GameTest(template = "empty", timeoutTicks = 100)
    public static void tecnicaAprendeCarregaEAcerta(GameTestHelper h) {
        FakePlayer p = fighter(h, "tecnica", 200);
        String lanca = TechniqueCatalog.LANCA_DA_MARE_ALTA.id();
        act(p, DbuNet.Act.LEARN, TechniqueCatalog.SEMENTE_DO_MEIO_DIA.id());
        h.assertTrue(read(h, p).tp() == 200, "cobrou tecnica cara demais");
        act(p, DbuNet.Act.LEARN, lanca);
        act(p, DbuNet.Act.LEARN, lanca);
        h.assertTrue(read(h, p).tp() == 50, "TP depois de aprender: " + read(h, p).tp());
        LivingEntity golem = h.spawnWithNoFreeWill(EntityType.IRON_GOLEM, new BlockPos(1, 2, 6));
        p.lookAt(net.minecraft.commands.arguments.EntityAnchorArgument.Anchor.EYES, golem.getBoundingBox().getCenter());
        act(p, DbuNet.Act.SELECT, TechniqueCatalog.FAGULHA_ERRANTE.id());
        act(p, DbuNet.Act.CAST_BEGIN, "");
        h.runAfterDelay(5, () -> act(p, DbuNet.Act.CAST_END, ""));
        h.runAfterDelay(15, () -> {
            h.assertTrue(golem.getHealth() == 97 && read(h, p).ki() == 94, "fagulha: vida " + golem.getHealth() + " ki " + read(h, p).ki());
            act(p, DbuNet.Act.SELECT, lanca);
            act(p, DbuNet.Act.CAST_BEGIN, "");
        });
        h.runAfterDelay(60, () -> {
            act(p, DbuNet.Act.CAST_END, "");
            h.assertTrue(golem.getHealth() == 85 && read(h, p).ki() == 64, "lanca: vida " + golem.getHealth() + " ki " + read(h, p).ki());
            MinecraftForge.EVENT_BUS.post(new PlayerEvent.PlayerLoggedOutEvent(p));
            act(p, DbuNet.Act.CAST_BEGIN, "");
            act(p, DbuNet.Act.CAST_END, "");
            h.assertTrue(read(h, p).ki() == 64, "relogar zerou a recarga");
            act(p, DbuNet.Act.LEARN, lanca);
            h.assertTrue(read(h, p).tp() == 50, "relogar esqueceu a tecnica");
            h.succeed();
        });
    }

    @GameTest(template = "empty", timeoutTicks = 100)
    public static void vooGastaKiEPousa(GameTestHelper h) {
        FakePlayer p = fighter(h, "voo", 700);
        act(p, DbuNet.Act.FLIGHT, "");
        h.assertTrue(read(h, p).ki() == 100, "voou sem aprender");
        act(p, DbuNet.Act.LEARN, Fighting.FLIGHT);
        act(p, DbuNet.Act.FLIGHT, "");
        for (int i = 1; i <= 50; i++) h.runAfterDelay(i, () -> Fighting.tick(p));
        h.runAfterDelay(51, () -> {
            h.assertTrue(p.getAbilities().flying, "nao esta voando");
            h.assertTrue(read(h, p).ki() < 97, "voo de graca: " + read(h, p).ki());
            act(p, DbuNet.Act.FLIGHT, "");
            Fighting.tick(p);
            h.assertTrue(!p.getAbilities().mayfly && p.hasEffect(MobEffects.SLOW_FALLING), "pouso inseguro");
            h.succeed();
        });
    }

    @GameTest(template = "empty", timeoutTicks = 200)
    public static void formaAtivaMudaDanoETermina(GameTestHelper h) {
        FakePlayer p = player(h, "forma");
        h.assertTrue(ServerConfig.FORMS.getDefault() && ServerConfig.FORMS.get(), "formas deviam nascer ligadas");
        String raiz = FormCatalog.RAIZ_DE_BASALTO.id();
        ProfileStore.write(p, PlayerProfile.restore("humano", 500, 100, 0, -1, -1, -1, "COMPLETED", true, false, true, true, 0, 0, 0, "minecraft:overworld"));
        act(p, DbuNet.Act.LEARN, raiz);
        act(p, DbuNet.Act.FORM, "");
        h.assertTrue(!Fighting.busy(p), "despertou sem treino mental");
        ProfileStore.write(p, PlayerProfile.restore("humano", 500, 100, 3, -1, -1, -1, "COMPLETED", true, false, true, true, 0, 0, 0, "minecraft:overworld"));
        act(p, DbuNet.Act.LEARN, raiz);
        act(p, DbuNet.Act.FORM, "");
        act(p, DbuNet.Act.GUARD_ON, ""); // recusado: em cena ninguem age
        act(p, DbuNet.Act.SCENE_END, "");
        LivingEntity golem = h.spawnWithNoFreeWill(EntityType.IRON_GOLEM, new BlockPos(1, 2, 3));
        for (int i = 1; i <= 60; i++) h.runAfterDelay(i, () -> Fighting.tick(p));
        h.runAfterDelay(61, () -> {
            h.assertTrue(Fighting.activeForm(p).equals(raiz), "forma nao ativou");
            h.assertTrue(read(h, p).ki() <= 85, "forma de graca: " + read(h, p).ki());
            h.assertTrue(Math.abs(punched(p, golem) - 2.3f) < 0.01f, "dano da forma");
            h.assertTrue(p.getAttributeValue(Attributes.MOVEMENT_SPEED) < 0.09, "forma pesada nao ficou lenta");
            MinecraftForge.EVENT_BUS.post(new PlayerEvent.PlayerLoggedOutEvent(p));
            h.assertTrue(p.getAttributeValue(Attributes.MOVEMENT_SPEED) > 0.09, "bonus ficou depois de sair");
            h.assertTrue(Fighting.activeForm(p).isEmpty(), "relogou transformado");
            h.succeed();
        });
    }

    @GameTest(template = "empty", timeoutTicks = 150)
    public static void trocaDeRacaCobraUmaVez(GameTestHelper h) {
        FakePlayer p = fighter(h, "raca", 7000);
        run(p, "dbu raca confirmar hibrido");
        run(p, "dbu raca trocar hibrido");
        run(p, "dbu raca confirmar hibrido");
        h.assertTrue(read(h, p).race() == RaceId.HUMANO, "trocou sem esperar o aviso");
        h.runAfterDelay(45, () -> {
            run(p, "dbu raca confirmar hibrido");
            h.assertTrue(read(h, p).race() == RaceId.HIBRIDO && read(h, p).tp() == 4000, "troca: " + read(h, p).race() + " " + read(h, p).tp());
            run(p, "dbu raca trocar humano");
        });
        h.runAfterDelay(95, () -> {
            run(p, "dbu raca confirmar humano");
            h.assertTrue(read(h, p).race() == RaceId.HIBRIDO && read(h, p).tp() == 4000, "trocou de novo sem esperar");
            h.succeed();
        });
    }

    // ---- TX83: queda do servidor e reconexão ----

    /** Outro jogador com os dados que estariam no disco se o servidor caísse agora, sem evento de saída. */
    private static FakePlayer afterCrash(GameTestHelper h, FakePlayer p) {
        FakePlayer q = player(h, "volta");
        q.getPersistentData().merge(p.getPersistentData().copy());
        return q;
    }

    @GameTest(template = "empty", timeoutTicks = 100)
    public static void quedaNaoZeraRecarga(GameTestHelper h) {
        FakePlayer p = fighter(h, "queda", 200);
        act(p, DbuNet.Act.LEARN, TechniqueCatalog.LANCA_DA_MARE_ALTA.id());
        act(p, DbuNet.Act.CAST_BEGIN, "");
        h.runAfterDelay(45, () -> {
            act(p, DbuNet.Act.CAST_END, "");
            int ki = read(h, p).ki();
            h.assertTrue(ki == 70, "tecnica nao saiu, ki " + ki);
            FakePlayer q = afterCrash(h, p);
            act(q, DbuNet.Act.CAST_BEGIN, "");
            h.assertTrue(!Fighting.busy(q), "queda do servidor zerou a recarga");
            h.succeed();
        });
    }

    @GameTest(template = "empty", timeoutTicks = 100)
    public static void quedaVoandoVoltaEmPousoSeguro(GameTestHelper h) {
        FakePlayer p = fighter(h, "quedavoo", 700);
        act(p, DbuNet.Act.LEARN, Fighting.FLIGHT);
        act(p, DbuNet.Act.FLIGHT, "");
        for (int i = 1; i <= 30; i++) h.runAfterDelay(i, () -> Fighting.tick(p));
        h.runAfterDelay(31, () -> {
            h.assertTrue(p.getAbilities().flying, "nao esta voando");
            FakePlayer q = afterCrash(h, p);
            Fighting.tick(q);
            LivingFallEvent fall = new LivingFallEvent(q, 40f, 1f);
            MinecraftForge.EVENT_BUS.post(fall);
            h.assertTrue(fall.isCanceled(), "voltou da queda do servidor sem protecao de pouso");
            act(p, DbuNet.Act.FLIGHT, "");
            Fighting.tick(p);
            h.succeed();
        });
    }

    private static void talk(FakePlayer p, Villager master) {
        MinecraftForge.EVENT_BUS.post(new PlayerInteractEvent.EntityInteract(p, InteractionHand.MAIN_HAND, master));
    }
    private static void stage(GameTestHelper h, FakePlayer p, MissionStage want) {
        h.assertTrue(read(h, p).stage() == want, "etapa esperada " + want + ", veio " + read(h, p).stage());
    }

    /** Fluxo mínimo do protocolo: NPC, aceitar, cumprir, validar, recompensa única, salvar, reconectar, preservar. */
    @GameTest(template = "empty", timeoutTicks = 200)
    public static void cicloSaiyajinCompletoEReconexao(GameTestHelper h) {
        FakePlayer p = player(h, "ciclo");
        Vec3 home = p.position();
        run(p, "dbu criar saiyajin");
        p.server.getCommands().performPrefixedCommand(p.createCommandSourceStack().withPermission(2), "dbu mestre");
        Villager master = p.serverLevel().getEntitiesOfClass(Villager.class, new AABB(p.blockPosition()).inflate(4),
            v -> v.getPersistentData().getBoolean("dbu_exp_master") && v.distanceToSqr(home.add(2, 0, 0)) < 0.5).get(0);
        talk(p, master);
        stage(h, p, MissionStage.EXPLORE);
        talk(p, master);
        stage(h, p, MissionStage.EXPLORE);
        p.setPos(master.getX() + 13, master.getY(), master.getZ());
        MinecraftForge.EVENT_BUS.post(new TickEvent.PlayerTickEvent(TickEvent.Phase.END, p));
        stage(h, p, MissionStage.TRAIN);
        p.setPos(home.x, home.y, home.z);
        talk(p, master);
        for (int i = 1; i <= 12; i++)
            h.runAfterDelay(i * 6L, () -> MinecraftForge.EVENT_BUS.post(new LivingEvent.LivingJumpEvent(p)));
        h.runAfterDelay(80, () -> {
            h.assertTrue(read(h, p).tp() == 24, "TP do treino: " + read(h, p).tp());
            talk(p, master);
            stage(h, p, MissionStage.FIGHT);
            talk(p, master);
            List<Zombie> found = bosses(p);
            h.assertTrue(found.size() == 1, "esperado 1 batedor, veio " + found.size());
            found.get(0).hurt(p.damageSources().playerAttack(p), 1000f);
            stage(h, p, MissionStage.COMPLETED);
            h.assertTrue(read(h, p).tp() == 204, "TP da missao: " + read(h, p).tp());

            // Mesmo caminho do arquivo do jogador: NBT compactado em bytes e lido de volta.
            MinecraftForge.EVENT_BUS.post(new PlayerEvent.PlayerLoggedOutEvent(p));
            FakePlayer back = new FakePlayer(h.getLevel(), p.getGameProfile());
            try {
                ByteArrayOutputStream file = new ByteArrayOutputStream();
                NbtIo.writeCompressed(p.saveWithoutId(new CompoundTag()), file);
                back.load(NbtIo.readCompressed(new ByteArrayInputStream(file.toByteArray())));
            } catch (IOException ex) { throw new UncheckedIOException(ex); }
            stage(h, back, MissionStage.COMPLETED);
            h.assertTrue(read(h, back).race() == RaceId.SAIYAJIN && read(h, back).tp() == 204, "progresso perdido ao reconectar");
            talk(back, master);
            run(back, "dbu missao iniciar");
            run(back, "dbu missao batedor");
            h.assertTrue(bosses(back).stream().noneMatch(LivingEntity::isAlive), "batedor voltou depois da missao");
            h.assertTrue(read(h, back).tp() == 204, "recompensa paga duas vezes");
            master.discard();
            h.succeed();
        });
    }

    // ---- TX84: atributos e stamina ----

    private static CompoundTag persisted(ServerPlayer p) { return p.getPersistentData().getCompound(Player.PERSISTED_NBT_TAG); }
    private static void raise(ServerPlayer p, Attribute a, float seen) { Fighting.act(p, new DbuNet.Action(DbuNet.Act.ATTRIBUTE, a.id(), seen, 0)); }

    /** Compra em lote pela rede e TP de inimigo derrotado; animal, gerador de monstros e morte sem jogador não rendem. */
    @GameTest(template = "empty", timeoutTicks = 100)
    public static void loteETpDeLuta(GameTestHelper h) {
        FakePlayer p = player(h, "lote");
        ProfileStore.write(p, PlayerProfile.restore("humano", 200, 100, 0, -1, -1, -1, "NOT_STARTED", false, false, false, 0, 0, 0, ""));
        for (int i = 0; i < 2; i++) Fighting.act(p, new DbuNet.Action(DbuNet.Act.ATTRIBUTE, Attribute.FORCA.id(), 0, 5));
        h.assertTrue(read(h, p).tp() == 0 && Fighting.attributes(p).level(Attribute.FORCA) == 5, "lote cobrou errado: tp " + read(h, p).tp());
        LivingEntity zombie = h.spawnWithNoFreeWill(EntityType.ZOMBIE, new BlockPos(1, 2, 3));
        zombie.hurt(p.damageSources().playerAttack(p), 1000);
        h.assertTrue(read(h, p).tp() == 4, "zumbi rendeu " + read(h, p).tp());
        LivingEntity pig = h.spawnWithNoFreeWill(EntityType.PIG, new BlockPos(1, 2, 3));
        pig.hurt(p.damageSources().playerAttack(p), 1000);
        h.spawnWithNoFreeWill(EntityType.ZOMBIE, new BlockPos(1, 2, 3)).hurt(p.damageSources().magic(), 1000);
        var farmed = EntityType.ZOMBIE.spawn(h.getLevel(), h.absolutePos(new BlockPos(1, 2, 3)), net.minecraft.world.entity.MobSpawnType.SPAWNER);
        farmed.hurt(p.damageSources().playerAttack(p), 1000);
        h.assertTrue(farmed.isDeadOrDying() && read(h, p).tp() == 4, "rendeu o que nao devia: " + read(h, p).tp());
        h.succeed();
    }

    @GameTest(template = "empty", timeoutTicks = 100)
    public static void atributoCobraUmaVezEReconecta(GameTestHelper h) {
        FakePlayer p = player(h, "atributo");
        ProfileStore.write(p, PlayerProfile.restore("saiyajin", 100, 100, 0, -1, -1, -1, "NOT_STARTED", false, false, false, 0, 0, 0, ""));
        raise(p, Attribute.FORCA, 0);
        raise(p, Attribute.FORCA, 0);
        raise(p, Attribute.FORCA, 7);
        raise(p, Attribute.FORCA, Float.NaN);
        act(p, DbuNet.Act.ATTRIBUTE, "sorte");
        h.assertTrue(read(h, p).tp() == 80 && Fighting.attributes(p).level(Attribute.FORCA) == 1, "cobrou errado: tp " + read(h, p).tp());
        raise(p, Attribute.FORCA, 1);
        raise(p, Attribute.VIGOR, 0);
        raise(p, Attribute.FORCA, 2);
        h.assertTrue(read(h, p).tp() == 30 && Fighting.attributes(p).level(Attribute.FORCA) == 2, "comprou sem TP: " + read(h, p).tp());
        LivingEntity golem = h.spawnWithNoFreeWill(EntityType.IRON_GOLEM, new BlockPos(1, 2, 3));
        float got = punched(p, golem);
        h.assertTrue(Math.abs(got - 2.16f) < 0.01f, "forca 2 deu " + got);
        MinecraftForge.EVENT_BUS.post(new PlayerEvent.PlayerLoggedOutEvent(p));
        FakePlayer back = new FakePlayer(h.getLevel(), p.getGameProfile());
        try {
            ByteArrayOutputStream file = new ByteArrayOutputStream();
            NbtIo.writeCompressed(p.saveWithoutId(new CompoundTag()), file);
            back.load(NbtIo.readCompressed(new ByteArrayInputStream(file.toByteArray())));
        } catch (IOException ex) { throw new UncheckedIOException(ex); }
        h.assertTrue(Fighting.attributes(back).level(Attribute.FORCA) == 2 && Fighting.attributes(back).level(Attribute.VIGOR) == 1 && read(h, back).tp() == 30, "atributo perdido ao reconectar");
        h.assertTrue(Fighting.stamina(back) == 96, "stamina ao reconectar: " + Fighting.stamina(back));
        h.succeed();
    }

    @GameTest(template = "empty", timeoutTicks = 100)
    public static void staminaCansaERecupera(GameTestHelper h) {
        FakePlayer p = fighter(h, "folego", 0);
        CompoundTag fight = new CompoundTag();
        fight.putInt("version", 1);
        fight.putDouble("stamina", 2);
        persisted(p).put("dbu2_fight_v1", fight);
        LivingEntity golem = h.spawnWithNoFreeWill(EntityType.IRON_GOLEM, new BlockPos(1, 2, 3));
        h.assertTrue(punched(p, golem) == 1, "soco cansado deveria dar metade");
        act(p, DbuNet.Act.DODGE, "");
        h.assertTrue(read(h, p).ki() == 100, "esquiva sem stamina cobrou Ki");
        h.runAfterDelay(60, () -> {
            act(p, DbuNet.Act.DODGE, "");
            h.assertTrue(read(h, p).ki() == 92, "stamina nao recuperou");
            h.succeed();
        });
    }

    @GameTest(template = "empty")
    public static void resistenciaReduzDanoDeInimigo(GameTestHelper h) {
        FakePlayer p = fighter(h, "resist", 100);
        raise(p, Attribute.RESISTENCIA, 0);
        raise(p, Attribute.RESISTENCIA, 1);
        LivingEntity foe = h.spawnWithNoFreeWill(EntityType.ZOMBIE, new BlockPos(1, 2, 4));
        h.assertTrue(Math.abs(wound(p, foe, 10).getAmount() - 9.6f) < 0.01f, "resistencia 2");
        h.succeed();
    }

    /** Save da 0.0.7 não tem stamina nem atributos; dado de versão futura não pode ser apagado. */
    @GameTest(template = "empty")
    public static void saveAntigoAbreEFuturoFicaProtegido(GameTestHelper h) {
        FakePlayer p = fighter(h, "antigo", 500);
        CompoundTag fight = new CompoundTag();
        fight.putInt("version", 1);
        fight.putString("learned", "fagulha_errante,lanca_da_mare_alta");
        fight.putBoolean("canFly", true);
        persisted(p).put("dbu2_fight_v1", fight);
        h.assertTrue(Fighting.stamina(p) == 100 && Fighting.attributes(p).level(Attribute.FORCA) == 0, "save antigo nao entrou descansado");
        act(p, DbuNet.Act.LEARN, Fighting.FLIGHT);
        act(p, DbuNet.Act.LEARN, TechniqueCatalog.LANCA_DA_MARE_ALTA.id());
        h.assertTrue(read(h, p).tp() == 500, "save antigo perdeu tecnica ou voo");

        FakePlayer q = fighter(h, "futuro", 500);
        CompoundTag future = new CompoundTag();
        future.putInt("version", 99);
        persisted(q).put("dbu2_attributes_v1", future.copy());
        raise(q, Attribute.FORCA, 0);
        h.assertTrue(read(h, q).tp() == 500 && persisted(q).getCompound("dbu2_attributes_v1").equals(future), "mexeu em dado de versao futura");
        h.succeed();
    }

    // ---- TX85: arquivo do jogador sumido ou corrompido ----

    private static File file(FakePlayer p, String suffix) {
        return new File(CrashLab.storage(p.server).getPlayerDataFolder(), p.getStringUUID() + suffix);
    }
    /** Grava duas vezes: 100 TP sem Força fica em .dat_old e 80 TP com Força 1 em .dat. */
    private static FakePlayer savedTwice(GameTestHelper h, String name) {
        FakePlayer p = fighter(h, name, 100);
        CrashLab.storage(p.server).save(p);
        raise(p, Attribute.FORCA, 0);
        CrashLab.storage(p.server).save(p);
        MinecraftForge.EVENT_BUS.post(new PlayerEvent.PlayerLoggedOutEvent(p));
        h.assertTrue(file(p, ".dat").isFile() && file(p, ".dat_old").isFile(), "arquivos nao gravados");
        return p;
    }
    private static FakePlayer load(GameTestHelper h, FakePlayer p) {
        FakePlayer q = new FakePlayer(h.getLevel(), p.getGameProfile());
        CrashLab.storage(p.server).load(q);
        return q;
    }

    @GameTest(template = "empty")
    public static void arquivoSumidoVoltaDaCopia(GameTestHelper h) {
        FakePlayer p = savedTwice(h, "sumido");
        h.assertTrue(file(p, ".dat").delete(), "nao apagou");
        FakePlayer q = load(h, p);
        h.assertTrue(read(h, q).tp() == 100 && Fighting.attributes(q).level(Attribute.FORCA) == 0, "copia misturada: tp " + read(h, q).tp());
        h.succeed();
    }

    /** TX91: a saga já consta como paga, então a lembrança precisa voltar junto. O resto do inventário é do Minecraft. */
    @GameTest(template = "empty")
    public static void lembrancaVoltaDaCopia(GameTestHelper h) {
        FakePlayer p = fighter(h, "lembranca", 100);
        p.getInventory().add(br.com.dbu.experimental.forge.story.Saga.relic("dbuexperimental:vara_de_nivel", 1));
        p.getInventory().add(new net.minecraft.world.item.ItemStack(net.minecraft.world.item.Items.DIAMOND, 5));
        CrashLab.storage(p.server).save(p);
        CrashLab.storage(p.server).save(p);
        h.assertTrue(load(h, p).getInventory().countItem(net.minecraft.world.item.Items.STICK) == 1, "arquivo bom duplicou a lembranca");
        h.assertTrue(file(p, ".dat").delete(), "nao apagou");
        FakePlayer q = load(h, p);
        h.assertTrue(q.getInventory().countItem(net.minecraft.world.item.Items.STICK) == 1 && q.getInventory().countItem(net.minecraft.world.item.Items.DIAMOND) == 0, "lembranca nao voltou, ou voltou item demais");
        h.succeed();
    }

    @GameTest(template = "empty")
    public static void arquivoCorrompidoVoltaDaCopiaEGuardaProva(GameTestHelper h) {
        FakePlayer p = savedTwice(h, "corrompido");
        try (RandomAccessFile f = new RandomAccessFile(file(p, ".dat"), "rw")) { f.setLength(f.length() / 2); } catch (IOException ex) { throw new UncheckedIOException(ex); }
        FakePlayer q = load(h, p);
        h.assertTrue(read(h, q).tp() == 100, "tp " + read(h, q).tp());
        // As gravações seguintes trocam .dat e .dat_old; as provas precisam continuar lá.
        CrashLab.storage(p.server).save(q);
        CrashLab.storage(p.server).save(q);
        h.assertTrue(file(p, ".dbu_corrompido").isFile() && file(p, ".dbu_copia").isFile(), "provas nao guardadas");
        h.succeed();
    }

    /** Arquivo bom nunca volta no tempo, mesmo quando ele não tem personagem. */
    @GameTest(template = "empty")
    public static void arquivoBomNaoVoltaNoTempo(GameTestHelper h) {
        FakePlayer p = savedTwice(h, "bom");
        h.assertTrue(read(h, load(h, p)).tp() == 80, "voltou para a copia sem precisar");
        FakePlayer clean = new FakePlayer(h.getLevel(), p.getGameProfile());
        CrashLab.storage(p.server).save(clean);
        h.assertTrue(ProfileStore.read(load(h, p)).state() == ProfileStore.State.ABSENT, "ressuscitou personagem apagado");
        FakePlayer fresh = player(h, "novato");
        h.assertTrue(ProfileStore.read(load(h, fresh)).state() == ProfileStore.State.ABSENT, "novato ganhou dados");
        h.succeed();
    }

    // ---- TX86: Kamehameha. Um lote por teste: o feixe tem 32 blocos e alcançaria os vizinhos. ----

    private static final String KAME = "kamehameha";
    private static FakePlayer saiyan(GameTestHelper h, String name, long tp) {
        FakePlayer p = player(h, name);
        ProfileStore.write(p, PlayerProfile.restore("saiyajin", tp, 100, 0, -1, -1, -1, "COMPLETED", true, false, true, true, 0, 0, 0, "minecraft:overworld"));
        return p;
    }
    private static LivingEntity golem(GameTestHelper h, FakePlayer p) {
        LivingEntity golem = h.spawnWithNoFreeWill(EntityType.IRON_GOLEM, new BlockPos(1, 2, 6));
        aim(p, golem);
        return golem;
    }
    private static void aim(ServerPlayer p, LivingEntity e) { p.lookAt(net.minecraft.commands.arguments.EntityAnchorArgument.Anchor.EYES, e.getBoundingBox().getCenter()); }
    private static void near(GameTestHelper h, double got, double want, String what) { h.assertTrue(Math.abs(got - want) < 0.05, what + ": " + got + ", esperado " + want); }

    @GameTest(template = "empty", timeoutTicks = 200, batch = "kame1")
    public static void kamehamehaDoSaiyajin(GameTestHelper h) {
        FakePlayer p = saiyan(h, "kame", 180);
        LivingEntity golem = golem(h, p);
        act(p, DbuNet.Act.SELECT, KAME);
        h.assertTrue(!Fighting.busy(p), "usou sem aprender");
        act(p, DbuNet.Act.LEARN, KAME);
        act(p, DbuNet.Act.LEARN, KAME);
        h.assertTrue(read(h, p).tp() == 0, "TP depois de aprender: " + read(h, p).tp());
        act(p, DbuNet.Act.CAST_BEGIN, "");
        h.runAfterDelay(20, () -> {
            act(p, DbuNet.Act.CAST_END, "");
            h.assertTrue(read(h, p).ki() == 100, "soltar cedo cobrou Ki");
            act(p, DbuNet.Act.CAST_BEGIN, "");
        });
        h.runAfterDelay(75, () -> {
            h.assertTrue(golem.getHealth() == 100, "feriu antes de soltar");
            act(p, DbuNet.Act.CAST_END, "");
            act(p, DbuNet.Act.CAST_END, "");
            h.assertTrue(read(h, p).ki() == 60, "Ki do feixe: " + read(h, p).ki());
        });
        h.runAfterDelay(85, () -> h.assertTrue(golem.getHealth() < 100 && golem.getHealth() > 82, "feixe deveria ser aos poucos: " + golem.getHealth()));
        h.runAfterDelay(110, () -> {
            near(h, golem.getHealth(), 82, "vida depois do feixe inteiro");
            h.assertTrue(read(h, p).ki() == 60, "feixe cobrou Ki de novo");
            FakePlayer crashed = afterCrash(h, p);
            act(crashed, DbuNet.Act.CAST_BEGIN, "");
            h.assertTrue(!Fighting.busy(crashed), "queda do servidor zerou a recarga");
            MinecraftForge.EVENT_BUS.post(new PlayerEvent.PlayerLoggedOutEvent(p));
            act(p, DbuNet.Act.LEARN, KAME);
            act(p, DbuNet.Act.CAST_BEGIN, "");
            h.assertTrue(read(h, p).tp() == 0 && !Fighting.busy(p), "reconectar esqueceu a tecnica ou a recarga");
            h.succeed();
        });
    }

    @GameTest(template = "empty", timeoutTicks = 200, batch = "kame2")
    public static void espiritoFortaleceKamehameha(GameTestHelper h) {
        FakePlayer p = saiyan(h, "espirito", 380);
        LivingEntity golem = golem(h, p);
        act(p, DbuNet.Act.LEARN, KAME);
        for (int i = 0; i < 5; i++) raise(p, Attribute.ESPIRITO, i);
        h.assertTrue(read(h, p).tp() == 0 && Fighting.attributes(p).level(Attribute.ESPIRITO) == 5, "nao comprou Espirito");
        act(p, DbuNet.Act.CAST_BEGIN, "");
        h.runAfterDelay(52, () -> act(p, DbuNet.Act.CAST_END, ""));
        h.runAfterDelay(85, () -> { near(h, golem.getHealth(), 100 - 18 * 1.2, "vida com Espirito 5 (Ki " + read(h, p).ki() + ", golem em " + golem.position() + " vivo " + golem.isAlive() + ")"); h.succeed(); });
    }

    /** Aprende, carrega o tempo certo e solta. */
    private static void fire(GameTestHelper h, FakePlayer p, String id) {
        TechniqueDefinition t = TechniqueCatalog.find(id).orElseThrow();
        act(p, DbuNet.Act.LEARN, id);
        act(p, DbuNet.Act.CAST_BEGIN, "");
        h.assertTrue(Fighting.busy(p), id + " nao comecou a carga");
        h.runAfterDelay(t.chargeTicks() + 2, () -> { act(p, DbuNet.Act.CAST_END, ""); h.assertTrue(read(h, p).ki() == 100 - t.kiCost(), "Ki de " + id + ": " + read(h, p).ki()); });
    }

    @GameTest(template = "empty", timeoutTicks = 200, batch = "anime1")
    public static void galickHoFereMenosQueKamehameha(GameTestHelper h) {
        FakePlayer p = saiyan(h, "galick", 175); // 250 com o desconto da raça
        LivingEntity golem = golem(h, p);
        fire(h, p, "galick_ho");
        h.assertTrue(read(h, p).tp() == 0, "desconto da raca: " + read(h, p).tp());
        h.runAfterDelay(80, () -> { near(h, golem.getHealth(), 100 - TechniqueCatalog.GALICK_HO.damage(), "vida depois do galick"); h.succeed(); });
    }

    @GameTest(template = "empty", timeoutTicks = 200, batch = "anime2")
    public static void kienzanCortaDoisUmaVezCada(GameTestHelper h) {
        FakePlayer p = saiyan(h, "kienzan", 350); // sem desconto: é técnica de humano
        LivingEntity near = golem(h, p), far = golem(h, p);
        Vec3 way = p.getLookAngle();
        far.setPos(near.position().add(way.x * 1.5, 0, way.z * 1.5));
        fire(h, p, "kienzan");
        h.assertTrue(read(h, p).tp() == 0, "preco cheio: " + read(h, p).tp());
        h.runAfterDelay(70, () -> {
            near(h, near.getHealth(), 100 - TechniqueCatalog.KIENZAN.damage(), "primeiro da linha");
            near(h, far.getHealth(), 100 - TechniqueCatalog.KIENZAN.damage(), "segundo da linha");
            h.succeed();
        });
    }

    @GameTest(template = "empty", timeoutTicks = 200, batch = "anime3")
    public static void taiyokenSoCegaQuemOlha(GameTestHelper h) {
        FakePlayer p = saiyan(h, "taiyoken", 200);
        LivingEntity golem = golem(h, p), away = golem(h, p);
        golem.setYRot(p.getYRot() + 180); away.setYRot(p.getYRot());
        away.setPos(golem.position().add(1.2, 0, 0));
        fire(h, p, "taiyoken");
        h.runAfterDelay(20, () -> {
            h.assertTrue(golem.hasEffect(MobEffects.BLINDNESS), "quem olhava nao ficou cego");
            h.assertTrue(!away.hasEffect(MobEffects.BLINDNESS) && away.getHealth() == 100, "cegou quem estava de costas");
            h.succeed();
        });
    }

    @GameTest(template = "empty", timeoutTicks = 300, batch = "anime4")
    public static void genkiDamaExplodeEGolpeDesfazACarga(GameTestHelper h) {
        FakePlayer p = saiyan(h, "genki", 630);
        LivingEntity golem = golem(h, p);
        fire(h, p, "genki_dama");
        h.runAfterDelay(125, () -> {
            near(h, golem.getHealth(), 100 - TechniqueCatalog.GENKI_DAMA.damage(), "vida depois da genki");
            FakePlayer q = saiyan(h, "genki2", 630);
            act(q, DbuNet.Act.LEARN, "genki_dama");
            act(q, DbuNet.Act.CAST_BEGIN, "");
            h.assertTrue(Fighting.busy(q), "nao carregou");
            wound(q, golem, 2);
            float before = golem.getHealth();
            h.runAfterDelay(102, () -> act(q, DbuNet.Act.CAST_END, ""));
            h.runAfterDelay(125, () -> { h.assertTrue(read(h, q).ki() == 100 && golem.getHealth() == before, "golpe nao desfez a carga"); h.succeed(); });
        });
    }

    @GameTest(template = "empty", timeoutTicks = 200, batch = "kame3")
    public static void feixeSegueAMiraEEsquivaCorta(GameTestHelper h) {
        FakePlayer p = saiyan(h, "mira", 180);
        LivingEntity golem = golem(h, p);
        float[] seen = new float[1];
        act(p, DbuNet.Act.LEARN, KAME);
        act(p, DbuNet.Act.CAST_BEGIN, "");
        h.runAfterDelay(52, () -> act(p, DbuNet.Act.CAST_END, ""));
        h.runAfterDelay(58, () -> {
            seen[0] = golem.getHealth();
            h.assertTrue(seen[0] < 100, "nao acertou mirando");
            h.assertTrue(punched(p, golem) == 0, "socou com as maos no feixe");
            p.setYRot(180); p.setXRot(0);
        });
        h.runAfterDelay(67, () -> { h.assertTrue(golem.getHealth() == seen[0], "acertou de costas"); aim(p, golem); });
        h.runAfterDelay(72, () -> {
            h.assertTrue(golem.getHealth() < seen[0], "nao voltou a acertar");
            seen[0] = golem.getHealth();
            act(p, DbuNet.Act.DODGE, "");
        });
        h.runAfterDelay(90, () -> { h.assertTrue(golem.getHealth() == seen[0], "esquiva nao cortou o feixe"); h.succeed(); });
    }

    @GameTest(template = "empty", timeoutTicks = 200, batch = "kame4")
    public static void paredeProtegeESairCortaOFeixe(GameTestHelper h) {
        for (int x = -1; x <= 3; x++) for (int y = 2; y <= 6; y++) h.setBlock(new BlockPos(x, y, 3), Blocks.STONE);
        FakePlayer p = saiyan(h, "parede", 180);
        LivingEntity golem = golem(h, p);
        act(p, DbuNet.Act.LEARN, KAME);
        act(p, DbuNet.Act.CAST_BEGIN, "");
        h.runAfterDelay(52, () -> act(p, DbuNet.Act.CAST_END, ""));
        h.runAfterDelay(62, () -> {
            h.assertTrue(golem.getHealth() == 100 && read(h, p).ki() == 60, "atravessou a parede: " + golem.getHealth());
            for (int x = -1; x <= 3; x++) for (int y = 2; y <= 6; y++) h.setBlock(new BlockPos(x, y, 3), Blocks.AIR);
            MinecraftForge.EVENT_BUS.post(new PlayerEvent.PlayerLoggedOutEvent(p));
        });
        h.runAfterDelay(85, () -> { h.assertTrue(golem.getHealth() == 100, "feixe continuou depois de sair"); h.succeed(); });
    }

    @GameTest(template = "empty", timeoutTicks = 200, batch = "kame5")
    public static void danoDesfazACarga(GameTestHelper h) {
        FakePlayer p = saiyan(h, "fragil", 180);
        LivingEntity golem = golem(h, p);
        act(p, DbuNet.Act.LEARN, KAME);
        act(p, DbuNet.Act.CAST_BEGIN, "");
        h.runAfterDelay(30, () -> wound(p, golem, 4));
        h.runAfterDelay(52, () -> act(p, DbuNet.Act.CAST_END, ""));
        h.runAfterDelay(80, () -> { h.assertTrue(golem.getHealth() == 100 && read(h, p).ki() == 100, "carga interrompida disparou ou cobrou"); h.succeed(); });
    }

    // ---- TX90: pose do corpo ----

    private static void pose(GameTestHelper h, ServerPlayer p, br.com.dbu.experimental.core.combat.BodyPose want, String when) {
        h.assertTrue(Fighting.pose(p).body() == want, when + ": pose " + Fighting.pose(p).body());
    }

    @GameTest(template = "empty", timeoutTicks = 250, batch = "pose1")
    public static void poseAcompanhaALuta(GameTestHelper h) {
        var normal = br.com.dbu.experimental.core.combat.BodyPose.NORMAL;
        FakePlayer p = saiyan(h, "pose", 180);
        for (int i = 1; i <= 200; i++) h.runAfterDelay(i, () -> Fighting.tick(p));
        act(p, DbuNet.Act.LEARN, KAME);
        pose(h, p, normal, "parado");
        act(p, DbuNet.Act.GUARD_ON, "");
        pose(h, p, br.com.dbu.experimental.core.combat.BodyPose.DEFESA, "defendendo");
        act(p, DbuNet.Act.CAST_BEGIN, ""); // recusado: esta defendendo
        pose(h, p, br.com.dbu.experimental.core.combat.BodyPose.DEFESA, "carga recusada");
        act(p, DbuNet.Act.GUARD_OFF, "");
        pose(h, p, normal, "baixou a defesa");
        act(p, DbuNet.Act.CAST_BEGIN, "");
        pose(h, p, br.com.dbu.experimental.core.combat.BodyPose.MAOS_NA_CINTURA, "carregando");
        h.runAfterDelay(52, () -> { act(p, DbuNet.Act.CAST_END, ""); pose(h, p, br.com.dbu.experimental.core.combat.BodyPose.DISPARO, "soltou"); });
        h.runAfterDelay(65, () -> pose(h, p, br.com.dbu.experimental.core.combat.BodyPose.DISPARO, "meio do feixe"));
        h.runAfterDelay(90, () -> {
            pose(h, p, normal, "feixe acabou");
            run(p, "dbu ki carregar");
            pose(h, p, br.com.dbu.experimental.core.combat.BodyPose.CONCENTRANDO, "carregando Ki");
        });
        h.runAfterDelay(100, () -> run(p, "dbu ki carregar")); // em espera, mas a tecla continua apertada
        h.runAfterDelay(110, () -> pose(h, p, br.com.dbu.experimental.core.combat.BodyPose.CONCENTRANDO, "segurando a tecla"));
        h.runAfterDelay(125, () -> { pose(h, p, normal, "soltou a tecla"); act(p, DbuNet.Act.GUARD_ON, ""); MinecraftForge.EVENT_BUS.post(new PlayerEvent.PlayerLoggedOutEvent(p)); pose(h, p, normal, "saiu"); h.succeed(); });
    }
    /** Trocar de mundo sem fechar o jogo recomeça o relógio; a espera do mundo anterior não pode valer. */
    @GameTest(template = "empty")
    public static void esperaDeGravarNaoPassaDeMundo(GameTestHelper h) {
        UUID id = UUID.randomUUID();
        DbuNet.saved(id, 100000);
        h.assertTrue(!DbuNet.saveReady(id, 100009) && DbuNet.saveReady(id, 100010), "espera de 10 ticks");
        h.assertTrue(!DbuNet.saveReady(id, 5), "o caso do defeito deixou de existir");
        DbuNet.Events.stopped(null);
        h.assertTrue(DbuNet.saveReady(id, 5), "espera antiga travou o mundo novo");
        h.succeed();
    }
}
