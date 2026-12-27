package br.com.dbu.experimental.forge.gametest;

import br.com.dbu.experimental.core.PlayerProfile;
import br.com.dbu.experimental.core.combat.ExperimentalNumbers;
import br.com.dbu.experimental.forge.DbuExperimentalMod;
import br.com.dbu.experimental.forge.ProfileStore;
import br.com.dbu.experimental.forge.fight.Fighting;
import br.com.dbu.experimental.forge.net.DbuNet;
import com.mojang.authlib.GameProfile;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.animal.IronGolem;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.common.util.FakePlayer;
import net.minecraftforge.event.entity.player.AttackEntityEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.gametest.GameTestHolder;
import net.minecraftforge.gametest.PrefixGameTestTemplate;

import java.util.UUID;

/** TX95: liberação de poder, sentir Ki e domínio de técnica, sempre decididos pelo servidor. */
@GameTestHolder(DbuExperimentalMod.MODID)
@PrefixGameTestTemplate(false)
public final class PowerGameTests {
    private static FakePlayer hero(GameTestHelper h, String name) {
        FakePlayer p = new FakePlayer(h.getLevel(), new GameProfile(UUID.randomUUID(), name));
        Vec3 at = h.absoluteVec(new Vec3(1.5, 2, 0.5));
        p.moveTo(at.x, at.y, at.z, 0, 0);
        ProfileStore.write(p, PlayerProfile.restore("humano", 0, 100, 0, -1, -1, -1, "COMPLETED", true, false, true, true, 0, 0, 0, "minecraft:overworld"));
        return p;
    }
    private static IronGolem golem(GameTestHelper h, FakePlayer p, double away) {
        IronGolem g = EntityType.IRON_GOLEM.create(h.getLevel());
        g.setNoAi(true); g.setNoGravity(true);
        g.moveTo(p.getX(), p.getY(), p.getZ() + away, 0, 0);
        h.getLevel().addFreshEntity(g);
        return g;
    }
    private static float punch(FakePlayer p, LivingEntity e) {
        float before = e.getHealth();
        MinecraftForge.EVENT_BUS.post(new AttackEntityEvent(p, e));
        return before - e.getHealth();
    }
    private static void act(FakePlayer p, DbuNet.Act act, String id, float x) { Fighting.act(p, new DbuNet.Action(act, id, x, 0)); }

    @GameTest(template = "empty", batch = "poder1", timeoutTicks = 200)
    public static void liberacaoAumentaOSoco(GameTestHelper h) {
        FakePlayer p = hero(h, "poder");
        IronGolem g = golem(h, p, 2.2);
        float normal = punch(p, g);
        h.assertTrue(Math.abs(normal - 2) < 0.01, "o soco no normal mudou: " + normal);
        act(p, DbuNet.Act.RELEASE, "", 1);
        h.onEachTick(() -> { if (!p.isRemoved()) Fighting.tick(p); });
        h.runAfterDelay(70, () -> {
            h.assertTrue(Fighting.release(p) == ExperimentalNumbers.RELEASE_MAX, "liberacao " + Fighting.release(p));
            int ki = ProfileStore.read(p).profile().ki();
            h.assertTrue(ki < 100 && ki > 90, "ki " + ki);
            float strong = punch(p, g);
            h.assertTrue(Math.abs(strong - 2.6) < 0.01, "soco no maximo: " + strong);
            g.discard(); p.discard();
            h.succeed();
        });
    }

    @GameTest(template = "empty", batch = "poder2")
    public static void sentirRespeitaParede(GameTestHelper h) {
        FakePlayer p = hero(h, "sentir");
        IronGolem g = golem(h, p, 3);
        BlockPos wall = BlockPos.containing(p.getX(), p.getY(), p.getZ() + 1.2);
        for (int x = -2; x <= 2; x++) for (int y = -1; y <= 4; y++) h.getLevel().setBlockAndUpdate(wall.offset(x, y, 0), Blocks.STONE.defaultBlockState());
        String id = String.valueOf(g.getId());
        act(p, DbuNet.Act.SENSE, id, 0);
        h.assertTrue(Fighting.sensed(p) == 0, "leu poder atras da parede");
        for (int x = -2; x <= 2; x++) for (int y = -1; y <= 4; y++) h.getLevel().setBlockAndUpdate(wall.offset(x, y, 0), Blocks.AIR.defaultBlockState());
        act(p, DbuNet.Act.SENSE, id, 0);
        h.assertTrue(Fighting.sensed(p) == 500, "golem: " + Fighting.sensed(p)); // 100 de vida, 15 de ataque
        for (String bad : new String[] {"", "-1", "abc", "99999999999", "999999999", String.valueOf(p.getId())}) {
            act(p, DbuNet.Act.SENSE, bad, 0);
            h.assertTrue(Fighting.sensed(p) == 0, "pedido invalido leu poder: " + bad);
        }
        g.discard();
        h.succeed();
    }

    @GameTest(template = "empty", batch = "poder3", timeoutTicks = 200)
    public static void dominioContaUmPorDisparoEFicaSalvo(GameTestHelper h) {
        FakePlayer p = hero(h, "dominio");
        IronGolem g = golem(h, p, 3);
        act(p, DbuNet.Act.CAST_BEGIN, "", 0);
        h.runAfterDelay(5, () -> act(p, DbuNet.Act.CAST_END, "", 0));
        h.runAfterDelay(20, () -> {
            h.assertTrue(g.getHealth() < g.getMaxHealth(), "a fagulha nao acertou");
            h.assertTrue(Fighting.mastery(p, "fagulha_errante") == 1, "dominio " + Fighting.mastery(p, "fagulha_errante"));
            MinecraftForge.EVENT_BUS.post(new PlayerEvent.PlayerLoggedOutEvent(p));
            h.assertTrue(Fighting.mastery(p, "fagulha_errante") == 1, "o dominio sumiu ao sair");
            h.assertTrue(Fighting.release(p) == ExperimentalNumbers.RELEASE_NORMAL, "voltou fora do normal");
            g.discard();
        });
        // Para o alto: disparo que não acerta não rende.
        h.runAfterDelay(40, () -> { p.setXRot(-90); act(p, DbuNet.Act.CAST_BEGIN, "", 0); });
        h.runAfterDelay(45, () -> act(p, DbuNet.Act.CAST_END, "", 0));
        h.runAfterDelay(80, () -> {
            h.assertTrue(ProfileStore.read(p).profile().ki() == 88, "o segundo disparo nao saiu: ki " + ProfileStore.read(p).profile().ki());
            h.assertTrue(Fighting.mastery(p, "fagulha_errante") == 1, "errar rendeu dominio");
            h.succeed();
        });
    }
}
