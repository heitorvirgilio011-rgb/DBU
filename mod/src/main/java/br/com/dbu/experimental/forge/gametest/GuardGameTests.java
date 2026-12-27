package br.com.dbu.experimental.forge.gametest;

import br.com.dbu.experimental.core.PlayerProfile;
import br.com.dbu.experimental.forge.DbuExperimentalMod;
import br.com.dbu.experimental.forge.ProfileStore;
import com.mojang.authlib.GameProfile;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.animal.Pig;
import net.minecraft.world.entity.monster.Zombie;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.common.util.FakePlayer;
import net.minecraftforge.event.entity.EntityJoinLevelEvent;
import net.minecraftforge.event.entity.player.AttackEntityEvent;
import net.minecraftforge.gametest.GameTestHolder;
import net.minecraftforge.gametest.PrefixGameTestTemplate;

import java.util.UUID;

/** TX94: o que um cliente modificado poderia pedir e o servidor precisa recusar. */
@GameTestHolder(DbuExperimentalMod.MODID)
@PrefixGameTestTemplate(false)
public final class GuardGameTests {
    private static FakePlayer hero(GameTestHelper h, String name, String stage) {
        FakePlayer p = new FakePlayer(h.getLevel(), new GameProfile(UUID.randomUUID(), name));
        Vec3 at = h.absoluteVec(new Vec3(1.5, 2, 0.5));
        p.moveTo(at.x, at.y, at.z, 0, 0);
        ProfileStore.write(p, PlayerProfile.restore("humano", 0, 100, 0, -1, -1, -1, stage, true, false, true, stage.equals("COMPLETED"), 0, 0, 0, "minecraft:overworld"));
        return p;
    }
    private static Pig pig(GameTestHelper h, FakePlayer p) {
        Pig pig = EntityType.PIG.create(h.getLevel());
        pig.setNoAi(true); pig.setNoGravity(true);
        pig.moveTo(p.getX(), p.getY(), p.getZ() + 2.2, 0, 0);
        h.getLevel().addFreshEntity(pig);
        return pig;
    }

    @GameTest(template = "empty", batch = "guarda1")
    public static void socoNaoAtravessaParede(GameTestHelper h) {
        FakePlayer p = hero(h, "parede", "COMPLETED");
        Pig pig = pig(h, p);
        BlockPos wall = BlockPos.containing(p.getX(), p.getY(), p.getZ() + 1.1);
        for (int x = -1; x <= 1; x++) for (int y = 0; y <= 3; y++) h.getLevel().setBlockAndUpdate(wall.offset(x, y, 0), Blocks.STONE.defaultBlockState());
        float full = pig.getHealth();
        MinecraftForge.EVENT_BUS.post(new AttackEntityEvent(p, pig));
        h.assertTrue(pig.getHealth() == full, "o soco atravessou a parede");
        for (int x = -1; x <= 1; x++) for (int y = 0; y <= 3; y++) h.getLevel().setBlockAndUpdate(wall.offset(x, y, 0), Blocks.AIR.defaultBlockState());
        h.runAfterDelay(40, () -> {
            MinecraftForge.EVENT_BUS.post(new AttackEntityEvent(p, pig));
            h.assertTrue(pig.getHealth() < full, "sem parede o soco nao acertou");
            pig.discard();
            h.succeed();
        });
    }

    @GameTest(template = "empty", batch = "guarda2")
    public static void mortoNaoAge(GameTestHelper h) {
        FakePlayer p = hero(h, "morto", "COMPLETED");
        Pig pig = pig(h, p);
        float full = pig.getHealth();
        p.setHealth(0);
        MinecraftForge.EVENT_BUS.post(new AttackEntityEvent(p, pig));
        p.server.getCommands().performPrefixedCommand(p.createCommandSourceStack(), "dbu rajada");
        h.assertTrue(pig.getHealth() == full && ProfileStore.read(p).profile().ki() == 100, "morto atacou");
        p.setHealth(20);
        p.server.getCommands().performPrefixedCommand(p.createCommandSourceStack(), "dbu rajada");
        h.assertTrue(pig.getHealth() < full, "vivo nao atacou: o teste nao prova nada");
        pig.discard();
        h.succeed();
    }

    @GameTest(template = "empty", batch = "guarda3")
    public static void batedorAntigoNaoVolta(GameTestHelper h) {
        FakePlayer p = hero(h, "batedor", "FIGHT");
        p.server.getCommands().performPrefixedCommand(p.createCommandSourceStack(), "dbu missao batedor");
        var mine = h.getLevel().getEntitiesOfClass(Zombie.class, p.getBoundingBox().inflate(6), z -> z.getPersistentData().getString("dbu_exp_quest_owner").equals(p.getUUID().toString()));
        h.assertTrue(mine.size() == 1, "batedores: " + mine.size());
        Zombie old = EntityType.ZOMBIE.create(h.getLevel());
        old.getPersistentData().putString("dbu_exp_quest_owner", p.getUUID().toString());
        EntityJoinLevelEvent join = new EntityJoinLevelEvent(old, h.getLevel(), true);
        MinecraftForge.EVENT_BUS.post(join);
        h.assertTrue(join.isCanceled(), "batedor antigo voltou ao mundo");
        EntityJoinLevelEvent again = new EntityJoinLevelEvent(mine.get(0), h.getLevel(), true);
        MinecraftForge.EVENT_BUS.post(again);
        h.assertTrue(!again.isCanceled(), "o batedor atual foi barrado");
        mine.get(0).discard();
        h.succeed();
    }
}