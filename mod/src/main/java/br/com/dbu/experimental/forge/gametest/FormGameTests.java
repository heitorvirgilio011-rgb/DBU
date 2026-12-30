package br.com.dbu.experimental.forge.gametest;

import br.com.dbu.experimental.core.PlayerProfile;
import br.com.dbu.experimental.core.form.FormCatalog;
import br.com.dbu.experimental.forge.DbuExperimentalMod;
import br.com.dbu.experimental.forge.ProfileStore;
import br.com.dbu.experimental.forge.fight.Fighting;
import br.com.dbu.experimental.forge.net.DbuNet;
import com.mojang.authlib.GameProfile;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.animal.IronGolem;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.common.util.FakePlayer;
import net.minecraftforge.event.entity.player.AttackEntityEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.gametest.GameTestHolder;
import net.minecraftforge.gametest.PrefixGameTestTemplate;

import java.util.UUID;

/** TX97: transformação sem atalho, sem bônus escondido e sem ficar presa. */
@GameTestHolder(DbuExperimentalMod.MODID)
@PrefixGameTestTemplate(false)
public final class FormGameTests {
    private static final String BASALT = FormCatalog.RAIZ_DE_BASALTO.id(), MONSOON = FormCatalog.VEU_DE_MONCAO.id();

    private static FakePlayer hero(GameTestHelper h, String name, long tp, int mind, int ki) {
        FakePlayer p = new FakePlayer(h.getLevel(), new GameProfile(UUID.randomUUID(), name));
        Vec3 at = h.absoluteVec(new Vec3(1.5, 2, 0.5));
        p.moveTo(at.x, at.y, at.z, 0, 0);
        ProfileStore.write(p, PlayerProfile.restore("humano", tp, ki, mind, -1, -1, -1, "COMPLETED", true, false, true, true, 0, 0, 0, "minecraft:overworld"));
        return p;
    }
    private static void act(FakePlayer p, DbuNet.Act act, String id) { Fighting.act(p, new DbuNet.Action(act, id, 0, 0)); }
    private static void press(FakePlayer p) { act(p, DbuNet.Act.FORM, ""); act(p, DbuNet.Act.SCENE_END, ""); }
    private static float punch(GameTestHelper h, FakePlayer p) {
        IronGolem g = EntityType.IRON_GOLEM.create(h.getLevel());
        g.setNoAi(true); g.setNoGravity(true);
        g.moveTo(p.getX(), p.getY(), p.getZ() + 2.2, 0, 0);
        h.getLevel().addFreshEntity(g);
        MinecraftForge.EVENT_BUS.post(new AttackEntityEvent(p, g));
        float lost = g.getMaxHealth() - g.getHealth();
        g.discard();
        return lost;
    }
    private static boolean slow(FakePlayer p) { return p.getAttributeValue(Attributes.MOVEMENT_SPEED) < 0.09; }

    @GameTest(template = "empty", batch = "formas1", timeoutTicks = 200)
    public static void trocarTransformadoNaoEscondeBonus(GameTestHelper h) {
        FakePlayer p = hero(h, "troca", 500, 10, 100);
        act(p, DbuNet.Act.LEARN, MONSOON);
        act(p, DbuNet.Act.LEARN, BASALT);
        press(p);
        h.onEachTick(() -> { if (!p.isRemoved()) Fighting.tick(p); });
        h.runAfterDelay(50, () -> {
            h.assertTrue(Fighting.activeForm(p).equals(BASALT) && slow(p), "basalto nao ligou: " + Fighting.activeForm(p));
            act(p, DbuNet.Act.SELECT, MONSOON);
        });
        h.runAfterDelay(55, () -> {
            h.assertTrue(Fighting.activeForm(p).equals(BASALT), "a troca apagou a forma da tela e deixou o bonus: " + Fighting.activeForm(p));
            press(p);
        });
        h.runAfterDelay(60, () -> {
            h.assertTrue(Fighting.activeForm(p).isEmpty() && !slow(p), "ficou preso na forma");
            float normal = punch(h, p);
            h.assertTrue(Math.abs(normal - 2) < 0.01, "bonus ficou depois de sair: " + normal);
            act(p, DbuNet.Act.SELECT, MONSOON);
            press(p);
        });
        h.runAfterDelay(105, () -> {
            h.assertTrue(Fighting.activeForm(p).equals(MONSOON), "nao trocou depois de voltar ao normal");
            p.discard();
            h.succeed();
        });
    }

    @GameTest(template = "empty", batch = "formas2", timeoutTicks = 200)
    public static void despertarTransformadoMantemAFormaAtual(GameTestHelper h) {
        FakePlayer p = hero(h, "desperta", 500, 10, 100);
        act(p, DbuNet.Act.LEARN, BASALT);
        press(p);
        h.onEachTick(() -> { if (!p.isRemoved()) Fighting.tick(p); });
        h.runAfterDelay(50, () -> act(p, DbuNet.Act.LEARN, MONSOON));
        h.runAfterDelay(55, () -> {
            h.assertTrue(Fighting.activeForm(p).equals(BASALT), "despertar outra tirou a atual: " + Fighting.activeForm(p));
            press(p);
        });
        h.runAfterDelay(60, () -> {
            h.assertTrue(Fighting.activeForm(p).isEmpty() && !slow(p), "ficou preso na forma");
            p.discard();
            h.succeed();
        });
    }

    @GameTest(template = "empty", batch = "formas3", timeoutTicks = 200)
    public static void semDespertarNaoTransforma(GameTestHelper h) {
        FakePlayer p = hero(h, "atalho", 59, 10, 100); // falta 1 TP para Monção
        h.onEachTick(() -> { if (!p.isRemoved()) Fighting.tick(p); });
        act(p, DbuNet.Act.LEARN, MONSOON);
        act(p, DbuNet.Act.SELECT, MONSOON);
        press(p);
        h.runAfterDelay(45, () -> {
            h.assertTrue(Fighting.activeForm(p).isEmpty(), "pulou o requisito");
            act(p, DbuNet.Act.LEARN, BASALT);
            act(p, DbuNet.Act.SELECT, MONSOON);
            press(p);
        });
        h.runAfterDelay(100, () -> {
            h.assertTrue(Fighting.activeForm(p).equals(BASALT), "ligou outra: " + Fighting.activeForm(p));
            h.assertTrue(ProfileStore.read(p).profile().tp() == 59, "despertar gastou TP");
            p.discard();
            h.succeed();
        });
    }

    @GameTest(template = "empty", batch = "formas4", timeoutTicks = 400)
    public static void semKiAFormaAcabaECansa(GameTestHelper h) {
        FakePlayer p = hero(h, "semki", 500, 3, 17); // 15 para entrar e só 2 para manter
        act(p, DbuNet.Act.LEARN, BASALT);
        press(p);
        h.onEachTick(() -> { if (!p.isRemoved()) Fighting.tick(p); });
        h.runAfterDelay(45, () -> h.assertTrue(Fighting.activeForm(p).equals(BASALT), "nao ligou"));
        h.runAfterDelay(100, () -> {
            h.assertTrue(Fighting.activeForm(p).isEmpty(), "forma de graca");
            h.assertTrue(ProfileStore.read(p).profile().ki() == 0, "ki " + ProfileStore.read(p).profile().ki());
            float tired = punch(h, p);
            h.assertTrue(Math.abs(tired - 1.7) < 0.01, "exausto deveria bater 1,7: " + tired);
            MinecraftForge.EVENT_BUS.post(new PlayerEvent.PlayerLoggedOutEvent(p));
            act(p, DbuNet.Act.FORM, "");
            h.assertTrue(Fighting.activeForm(p).isEmpty() && Math.abs(punch(h, p) - 1.7) < 0.01, "sair e entrar curou a exaustao");
            p.discard();
            h.succeed();
        });
    }

    private static final String KEY = "dbu2_fight_v1";
    private static net.minecraft.nbt.CompoundTag saved(FakePlayer p) {
        MinecraftForge.EVENT_BUS.post(new PlayerEvent.PlayerLoggedOutEvent(p));
        return p.getPersistentData().getCompound(net.minecraft.world.entity.player.Player.PERSISTED_NBT_TAG).getCompound(KEY);
    }
    private static void race(FakePlayer p, String race) {
        ProfileStore.write(p, PlayerProfile.restore(race, 500, 100, 20, -1, -1, -1, "COMPLETED", true, false, true, true, 0, 0, 0, "minecraft:overworld"));
    }

    /** TX183: a linha só abre em ordem, com 25% de domínio na anterior, e só para a raça dona dela. */
    @GameTest(template = "empty", batch = "formas5", timeoutTicks = 100)
    public static void linhaDaRacaAbreEmOrdem(GameTestHelper h) {
        for (var race : br.com.dbu.experimental.core.RaceId.values()) {
            FakePlayer p = hero(h, "linha" + race.ordinal(), 500, 20, 100);
            race(p, race.id());
            var line = FormCatalog.options(race);
            String first = line.get(0).id(), second = line.get(1).id(), third = line.get(2).id();
            for (var f : FormCatalog.all()) if (f.race() != null && f.race() != race) act(p, DbuNet.Act.LEARN, f.id());
            act(p, DbuNet.Act.LEARN, third);
            act(p, DbuNet.Act.LEARN, second);
            h.assertTrue(saved(p).getCompound("forms").isEmpty(), race + " pulou a ordem ou pegou forma alheia");
            act(p, DbuNet.Act.LEARN, first);
            act(p, DbuNet.Act.LEARN, second);
            var t = saved(p);
            h.assertTrue(t.getCompound("forms").getAllKeys().equals(java.util.Set.of(first)), race + " abriu sem dominio: " + t.getCompound("forms"));
            t.getCompound("forms").putInt(first, 2499);
            act(p, DbuNet.Act.LEARN, second);
            t = saved(p);
            h.assertTrue(!t.getCompound("forms").contains(second), race + " abriu com 24,99%");
            t.getCompound("forms").putInt(first, 2500);
            act(p, DbuNet.Act.LEARN, second);
            act(p, DbuNet.Act.LEARN, third);
            t = saved(p);
            h.assertTrue(t.getCompound("forms").contains(second) && !t.getCompound("forms").contains(third), race + " segunda: " + t.getCompound("forms"));
            h.assertTrue(t.getCompound("forms").getInt(first) == 2500 && ProfileStore.read(p).profile().tp() == 500, race + " gastou dominio ou TP");
            p.discard();
        }
        h.succeed();
    }

    /** TX183: quem muda de raça não usa a forma antiga, mas ela e o domínio voltam junto com a raça. */
    @GameTest(template = "empty", batch = "formas6", timeoutTicks = 250)
    public static void trocarDeRacaGuardaAForma(GameTestHelper h) {
        FakePlayer p = hero(h, "guarda", 500, 20, 100);
        race(p, "saiyajin");
        String own = "brasa_dourada";
        act(p, DbuNet.Act.LEARN, own);
        saved(p).getCompound("forms").putInt(own, 1234);
        race(p, "majin");
        h.onEachTick(() -> { if (!p.isRemoved()) Fighting.tick(p); });
        act(p, DbuNet.Act.SELECT, own);
        press(p);
        h.runAfterDelay(50, () -> {
            h.assertTrue(Fighting.activeForm(p).isEmpty() && ProfileStore.read(p).profile().ki() >= 100, "majin usou forma saiyajin ou pagou por ela");
            h.assertTrue(saved(p).getCompound("forms").getInt(own) == 1234, "perdeu o dominio");
            race(p, "saiyajin");
            act(p, DbuNet.Act.SELECT, own);
            press(p);
        });
        h.runAfterDelay(100, () -> {
            h.assertTrue(Fighting.activeForm(p).equals(own), "a forma nao voltou com a raca: " + Fighting.activeForm(p));
            float hit = punch(h, p);
            h.assertTrue(hit > 2.4f && hit < 2.6f, "dano da forma devia ser 2 x 1,25: " + hit);
            p.discard();
            h.succeed();
        });
    }
}
