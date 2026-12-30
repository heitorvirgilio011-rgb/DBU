package br.com.dbu.experimental.forge.gametest;

import br.com.dbu.experimental.core.MissionStage;
import br.com.dbu.experimental.core.PlayerProfile;
import br.com.dbu.experimental.core.RaceId;
import br.com.dbu.experimental.forge.DbuExperimentalMod;
import br.com.dbu.experimental.forge.ProfileStore;
import br.com.dbu.experimental.forge.fight.Fighting;
import br.com.dbu.experimental.forge.net.DbuNet;
import com.mojang.authlib.GameProfile;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.monster.Zombie;
import net.minecraft.world.entity.npc.Villager;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.common.util.FakePlayer;
import net.minecraftforge.event.entity.EntityJoinLevelEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.gametest.GameTestHolder;
import net.minecraftforge.gametest.PrefixGameTestTemplate;

import java.util.List;
import java.util.UUID;

/** TX180: o que impedia uma pessoa de jogar do começo num mundo comum. */
@GameTestHolder(DbuExperimentalMod.MODID)
@PrefixGameTestTemplate(false)
public final class PlayableGameTests {
    private static final String CALLED_BY = "dbu_exp_master_of";
    private static FakePlayer hero(GameTestHelper h, String name, PlayerProfile profile) {
        FakePlayer p = new FakePlayer(h.getLevel(), new GameProfile(UUID.randomUUID(), name));
        Vec3 at = h.absoluteVec(new Vec3(1.5, 2, 1.5));
        p.moveTo(at.x, at.y, at.z, 0, 0);
        ProfileStore.write(p, profile);
        return p;
    }
    private static void act(FakePlayer p, DbuNet.Act a) { Fighting.act(p, new DbuNet.Action(a, "", 0, 0)); }
    private static List<Villager> masters(FakePlayer p) {
        return p.serverLevel().getEntitiesOfClass(Villager.class, p.getBoundingBox().inflate(40), v -> v.getPersistentData().getString(CALLED_BY).equals(p.getUUID().toString()));
    }

    @GameTest(template = "empty", batch = "jogavel1")
    public static void mestreVemSemOperador(GameTestHelper h) {
        FakePlayer p = hero(h, "chama", new PlayerProfile(RaceId.SAIYAJIN));
        act(p, DbuNet.Act.MASTER);
        act(p, DbuNet.Act.MASTER);
        h.assertTrue(masters(p).size() == 1, "mestres: " + masters(p).size());
        Villager master = masters(p).get(0);
        MinecraftForge.EVENT_BUS.post(new PlayerInteractEvent.EntityInteract(p, InteractionHand.MAIN_HAND, master));
        h.assertTrue(ProfileStore.read(p).profile().stage() == MissionStage.EXPLORE, "a missao nao comecou");
        // Longe, o chamado traz o Mestre em vez de criar outro.
        p.setPos(p.getX() + 10, p.getY(), p.getZ());
        act(p, DbuNet.Act.MASTER);
        h.assertTrue(master.isRemoved() && masters(p).size() == 1, "mestres depois de andar: " + masters(p).size());
        Villager last = masters(p).get(0);
        MinecraftForge.EVENT_BUS.post(new PlayerEvent.PlayerLoggedOutEvent(p));
        h.assertTrue(last.isRemoved(), "o Mestre ficou depois da saida");
        EntityJoinLevelEvent join = new EntityJoinLevelEvent(last, h.getLevel(), true);
        MinecraftForge.EVENT_BUS.post(join);
        h.assertTrue(join.isCanceled(), "o Mestre antigo voltou do disco");
        h.succeed();
    }

    @GameTest(template = "empty", batch = "jogavel2", timeoutTicks = 200)
    public static void cargaDeKiPorPacote(GameTestHelper h) {
        FakePlayer p = hero(h, "carga", new PlayerProfile(RaceId.HUMANO));
        PlayerProfile s = ProfileStore.read(p).profile();
        s.consumeKi(100);
        ProfileStore.write(p, s);
        for (int i = 0; i < 30; i++) act(p, DbuNet.Act.CHARGE);
        h.assertTrue(ProfileStore.read(p).profile().ki() == 15, "Ki: " + ProfileStore.read(p).profile().ki());
        p.setHealth(0);
        h.runAfterDelay(105, () -> {
            act(p, DbuNet.Act.CHARGE);
            h.assertTrue(ProfileStore.read(p).profile().ki() == 15, "morto carregou Ki");
            p.setHealth(20);
            act(p, DbuNet.Act.CHARGE);
            h.assertTrue(ProfileStore.read(p).profile().ki() == 30, "segunda carga: " + ProfileStore.read(p).profile().ki());
            h.succeed();
        });
    }

    @GameTest(template = "empty", batch = "jogavel3")
    public static void batedorNaoNasceNaParede(GameTestHelper h) {
        FakePlayer p = hero(h, "parede2", PlayerProfile.restore("humano", 0, 100, 0, -1, -1, -1, "FIGHT", true, false, true, false, 0, 0, 0, "minecraft:overworld"));
        BlockPos feet = p.blockPosition();
        for (int x = -1; x <= 4; x++) for (int z = -1; z <= 4; z++) h.getLevel().setBlockAndUpdate(feet.offset(x, -1, z), Blocks.STONE.defaultBlockState());
        for (int x = 2; x <= 4; x++) for (int z = 2; z <= 4; z++) for (int y = 0; y <= 2; y++) h.getLevel().setBlockAndUpdate(feet.offset(x, y, z), Blocks.STONE.defaultBlockState());
        p.server.getCommands().performPrefixedCommand(p.createCommandSourceStack(), "dbu missao batedor");
        List<Zombie> found = h.getLevel().getEntitiesOfClass(Zombie.class, p.getBoundingBox().inflate(8), z -> z.getPersistentData().getString("dbu_exp_quest_owner").equals(p.getUUID().toString()));
        boolean one = found.size() == 1, free = one && h.getLevel().noCollision(found.get(0));
        found.forEach(Zombie::discard);
        for (int x = 2; x <= 4; x++) for (int z = 2; z <= 4; z++) for (int y = 0; y <= 2; y++) h.getLevel().setBlockAndUpdate(feet.offset(x, y, z), Blocks.AIR.defaultBlockState());
        h.assertTrue(one, "batedores: " + found.size());
        h.assertTrue(free, "o Batedor nasceu dentro da parede");
        h.succeed();
    }

    /** Defeito apontado na TX158. */
    @GameTest(template = "empty", batch = "jogavel4")
    public static void campoAusenteProtegePerfil(GameTestHelper h) {
        FakePlayer p = hero(h, "campo", new PlayerProfile(RaceId.SAIYAJIN));
        CompoundTag tag = p.getPersistentData().getCompound(Player.PERSISTED_NBT_TAG).getCompound("dbu2_experimental_v1");
        tag.remove("mentalSkipped");
        h.assertTrue(ProfileStore.read(p).state() == ProfileStore.State.PROTECTED, "perfil incompleto aceito");
        boolean refused = false;
        try { ProfileStore.write(p, new PlayerProfile(RaceId.SAIYAJIN)); } catch (IllegalStateException expected) { refused = true; }
        h.assertTrue(refused && !tag.contains("mentalSkipped"), "perfil incompleto sobrescrito");
        h.succeed();
    }
}
