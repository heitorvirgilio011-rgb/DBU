package br.com.dbu.experimental.forge.gametest;

import br.com.dbu.experimental.core.PlayerProfile;
import br.com.dbu.experimental.core.progression.Attribute;
import br.com.dbu.experimental.core.progression.FighterClass;
import br.com.dbu.experimental.forge.DbuExperimentalMod;
import br.com.dbu.experimental.forge.ProfileStore;
import br.com.dbu.experimental.forge.fight.Fighting;
import br.com.dbu.experimental.forge.net.DbuNet;
import com.mojang.authlib.GameProfile;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.common.util.FakePlayer;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.event.entity.player.AttackEntityEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.gametest.GameTestHolder;
import net.minecraftforge.gametest.PrefixGameTestTemplate;

import java.util.UUID;

/** TX182: vida, Ki e classes no servidor real. */
@GameTestHolder(DbuExperimentalMod.MODID)
@PrefixGameTestTemplate(false)
public final class ClassGameTests {
    private static FakePlayer hero(GameTestHelper h, String name, long tp, int ki) {
        FakePlayer p = new FakePlayer(h.getLevel(), new GameProfile(UUID.randomUUID(), name));
        Vec3 at = h.absoluteVec(new Vec3(1.5, 2, 1.5));
        p.moveTo(at.x, at.y, at.z, 0, 0);
        ProfileStore.write(p, PlayerProfile.restore("humano", tp, ki, 0, -1, -1, -1, "COMPLETED", true, false, true, true, 0, 0, 0, "minecraft:overworld"));
        return p;
    }
    private static PlayerProfile read(FakePlayer p) { return ProfileStore.read(p).profile(); }
    private static CompoundTag data(FakePlayer p) { return p.getPersistentData().getCompound(Player.PERSISTED_NBT_TAG); }
    private static void raise(FakePlayer p, Attribute a, int seen, int count) { Fighting.act(p, new DbuNet.Action(DbuNet.Act.ATTRIBUTE, a.id(), seen, count)); }
    private static void choose(FakePlayer p, String id, float price) { Fighting.act(p, new DbuNet.Action(DbuNet.Act.CLASS, id, price, 0)); }
    private static FighterClass of(FakePlayer p) { return Fighting.attributes(p).fighterClass(); }
    private static void same(GameTestHelper h, double got, double want, String what) { h.assertTrue(Math.abs(got - want) < 0.01, what + ": " + got + ", esperado " + want); }

    @GameTest(template = "empty")
    public static void vidaEKiCrescem(GameTestHelper h) {
        FakePlayer p = hero(h, "cresce", 1000, 40);
        raise(p, Attribute.VIDA, 0, 3);
        raise(p, Attribute.VIDA, 0, 3); // repetido: não cobra nem soma
        raise(p, Attribute.KI, 0, 2);
        same(h, p.getMaxHealth(), 26, "vida maxima");
        same(h, p.getHealth(), 26, "vida cheia continua cheia");
        same(h, Fighting.attributes(p).maxKi(), 120, "Ki maximo");
        same(h, read(p).ki(), 60, "Ki sobe junto com o maximo");
        same(h, read(p).tp(), 1000 - 90 - 50, "TP cobrado");
        for (int i = 0; i < 40; i++) Fighting.tick(p);
        same(h, p.getMaxHealth(), 26, "vida somada de novo");
        DbuExperimentalMod.charge(p);
        same(h, read(p).ki(), 78, "carga de 15% do maximo");
        h.succeed();
    }

    @GameTest(template = "empty")
    public static void classeGratisDepoisPaga(GameTestHelper h) {
        FakePlayer p = hero(h, "classe", 250, 100);
        choose(p, "ninja", 0);
        choose(p, "", 0);
        h.assertTrue(of(p) == FighterClass.NENHUMA, "classe inventada entrou");
        choose(p, "espiritualista", 0);
        h.assertTrue(of(p) == FighterClass.ESPIRITUALISTA && read(p).tp() == 250, "primeira escolha: " + of(p) + " tp " + read(p).tp());
        same(h, read(p).ki(), 140, "Ki da classe");
        choose(p, "espiritualista", 200);
        choose(p, "guerreiro", 0); // tela atrasada, ainda mostrando de graça
        h.assertTrue(of(p) == FighterClass.ESPIRITUALISTA && read(p).tp() == 250, "pedido antigo mudou algo");
        p.setHealth(5);
        choose(p, "guerreiro", 200);
        h.assertTrue(of(p) == FighterClass.GUERREIRO && read(p).tp() == 50, "troca paga: " + of(p) + " tp " + read(p).tp());
        same(h, read(p).ki(), 90, "Ki cortado no maximo novo");
        same(h, p.getMaxHealth(), 28, "vida do Guerreiro");
        same(h, p.getHealth(), 5, "trocar de classe curou");
        choose(p, "artista_marcial", 200);
        h.assertTrue(of(p) == FighterClass.GUERREIRO && read(p).tp() == 50, "trocou sem TP");
        h.succeed();
    }

    @GameTest(template = "empty")
    public static void classeMudaODanoENaoTrocaNaLuta(GameTestHelper h) {
        FakePlayer p = hero(h, "luta", 500, 100);
        choose(p, "guerreiro", 0);
        LivingEntity golem = h.spawnWithNoFreeWill(EntityType.IRON_GOLEM, new BlockPos(1, 2, 3));
        float before = golem.getHealth();
        MinecraftForge.EVENT_BUS.post(new AttackEntityEvent(p, golem));
        same(h, before - golem.getHealth(), 2.3, "soco do Guerreiro");
        FakePlayer m = hero(h, "artista", 500, 100);
        choose(m, "artista_marcial", 0);
        LivingHurtEvent e = new LivingHurtEvent(m, m.damageSources().mobAttack(golem), 10);
        MinecraftForge.EVENT_BUS.post(e);
        same(h, e.getAmount(), 9.5, "dano no Artista Marcial");
        choose(m, "guerreiro", 200);
        h.assertTrue(of(m) == FighterClass.ARTISTA_MARCIAL && read(m).tp() == 500, "trocou no meio da luta");
        h.succeed();
    }

    /** Sair e voltar com vida acima de 20 não pode cortar a vida; o modificador também não pode dobrar. */
    @GameTest(template = "empty")
    public static void saveGuardaVidaKiEClasse(GameTestHelper h) {
        FakePlayer p = hero(h, "volta", 5000, 100);
        choose(p, "guerreiro", 0);
        raise(p, Attribute.VIDA, 0, 10);
        raise(p, Attribute.KI, 0, 20);
        p.setHealth(37);
        MinecraftForge.EVENT_BUS.post(new PlayerEvent.PlayerLoggedOutEvent(p));
        FakePlayer q = new FakePlayer(h.getLevel(), p.getGameProfile());
        q.load(p.saveWithoutId(new CompoundTag()));
        same(h, q.getHealth(), 37, "vida ao voltar, antes do primeiro tick");
        Fighting.tick(q);
        same(h, q.getMaxHealth(), 48, "vida maxima ao voltar");
        same(h, q.getHealth(), 37, "vida ao voltar");
        h.assertTrue(of(q) == FighterClass.GUERREIRO && Fighting.attributes(q).maxKi() == 290 && read(q).ki() == 290, "classe ou Ki ao voltar: " + of(q) + " " + read(q).ki());
        h.succeed();
    }

    @GameTest(template = "empty")
    public static void morrerVoltaComVidaCheia(GameTestHelper h) {
        FakePlayer p = hero(h, "morre", 5000, 100);
        raise(p, Attribute.VIDA, 0, 5);
        p.setHealth(25);
        for (boolean died : new boolean[] {false, true}) {
            FakePlayer q = new FakePlayer(h.getLevel(), p.getGameProfile());
            q.restoreFrom(p, !died);
            same(h, q.getMaxHealth(), 30, "vida maxima, morreu=" + died);
            same(h, q.getHealth(), died ? 30 : 25, "vida, morreu=" + died);
        }
        h.succeed();
    }

    @GameTest(template = "empty")
    public static void classeDeVersaoFuturaFicaProtegida(GameTestHelper h) {
        FakePlayer p = hero(h, "futura", 500, 100);
        data(p).putString("dbu2_class_v1", "samurai_do_futuro");
        choose(p, "guerreiro", 0);
        raise(p, Attribute.VIDA, 0, 1);
        h.assertTrue(read(p).tp() == 500 && data(p).getString("dbu2_class_v1").equals("samurai_do_futuro") && !data(p).contains("dbu2_attributes_v1"), "mexeu em dado de versao futura");
        same(h, p.getMaxHealth(), 20, "vida sem dado valido");
        h.succeed();
    }
}
