package br.com.dbu.experimental.forge.gametest;

import br.com.dbu.experimental.core.PlayerProfile;
import br.com.dbu.experimental.core.story.SagaTalk;
import br.com.dbu.experimental.forge.DbuExperimentalMod;
import br.com.dbu.experimental.forge.ProfileStore;
import br.com.dbu.experimental.forge.fight.Fighting;
import br.com.dbu.experimental.forge.net.DbuNet;
import br.com.dbu.experimental.forge.story.BossMoves;
import br.com.dbu.experimental.forge.story.Saga;
import br.com.dbu.experimental.forge.story.SagaPlaces;
import com.mojang.authlib.GameProfile;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.common.util.FakePlayer;
import net.minecraftforge.event.entity.EntityJoinLevelEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.gametest.GameTestHolder;
import net.minecraftforge.gametest.PrefixGameTestTemplate;

import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

/** TX91: a saga jogada pelo mesmo caminho dos pedidos do cliente. Um lote por teste, porque os chefes andam pelo mundo. */
@GameTestHolder(DbuExperimentalMod.MODID)
@PrefixGameTestTemplate(false)
public final class SagaGameTests {
    private static final String KEY = "dbu2_story_v1";

    private static FakePlayer hero(GameTestHelper h, String name, String stage) {
        FakePlayer p = new FakePlayer(h.getLevel(), new GameProfile(UUID.randomUUID(), name));
        home(h, p);
        boolean done = stage.equals("COMPLETED");
        ProfileStore.write(p, PlayerProfile.restore("arcosiano".equals(name) ? "cla_freeza" : "humano", 0, 100, 0, -1, -1, -1, stage, true, false, true, done, 0, 0, 0, "minecraft:overworld"));
        return p;
    }
    private static void home(GameTestHelper h, FakePlayer p) { Vec3 at = h.absoluteVec(new Vec3(1.5, 2, 1.5)); p.moveTo(at.x, at.y, at.z, 0, 0); }
    private static void ask(ServerPlayer p, int op, String id) { Fighting.act(p, new DbuNet.Action(DbuNet.Act.STORY, id, op, 0)); }
    private static PlayerProfile profile(ServerPlayer p) { return ProfileStore.read(p).profile(); }
    private static CompoundTag saved(ServerPlayer p) { return p.getPersistentData().getCompound(Player.PERSISTED_NBT_TAG).getCompound(KEY); }
    private static String node(ServerPlayer p) { String n = saved(p).getString("story.node"); return n.isEmpty() ? "poco_baixo" : n; }
    private static String goal(ServerPlayer p) { String n = saved(p).getString("goal"); return n.isEmpty() && saved(p).isEmpty() ? "medir_poco" : n; }
    private static Set<String> relics(ServerPlayer p) {
        Set<String> out = new HashSet<>();
        for (int i = 0; i < p.getInventory().getContainerSize(); i++) { var s = p.getInventory().getItem(i); if (s.hasTag() && s.getTag().contains("dbu_lembranca")) out.add(s.getTag().getString("dbu_lembranca").substring(16)); }
        return out;
    }
    /** Um passo do objetivo atual, do jeito que um jogador faria. */
    private static void step(GameTestHelper h, FakePlayer p) {
        Saga.tick(p);
        Vec3 mark = Saga.mark(p);
        if (mark != null) { p.setPos(mark.x, p.getY(), mark.z); Saga.tick(p); home(h, p); return; }
        Mob guest = Saga.guests(p).get(SagaTalk.speaker(goal(p)) == null ? "" : SagaTalk.speaker(goal(p)));
        if (guest != null) {
            // De longe a conversa não vale; é preciso chegar perto.
            String before = node(p) + goal(p);
            p.setPos(guest.getX() + SagaTalk.REACH + 3, guest.getY(), guest.getZ());
            ask(p, Saga.TALK, node(p));
            h.assertTrue(before.equals(node(p) + goal(p)), "conversou de longe em " + before);
            p.setPos(guest.getX() + 1, guest.getY(), guest.getZ());
            ask(p, Saga.TALK, node(p));
            h.assertTrue(!before.equals(node(p) + goal(p)), "a conversa nao valeu em " + before);
            home(h, p);
            return;
        }
        ask(p, Saga.FACE, node(p));
        if (goal(p).equals("resistir_raiz")) {
            Mob root = Saga.bosses(p).get(0);
            h.assertTrue(!root.hurt(p.damageSources().playerAttack(p), 1000) && root.isAlive(), "a raiz sentiu o golpe antes da hora");
            profile(p); PlayerProfile s = profile(p); s.consumeKi(s.ki() - 3); ProfileStore.write(p, s);
            Saga.tick(p);
            h.assertTrue(profile(p).ki() == 0 && goal(p).equals("derrotar_raiz") && root.isAlive(), "resistir: ki " + profile(p).ki() + " objetivo " + goal(p));
        }
        for (Mob m : Saga.bosses(p)) { m.invulnerableTime = 0; m.hurt(p.damageSources().playerAttack(p), 10000); }
    }
    private static void play(GameTestHelper h, FakePlayer p, Map<String, String> choices, String ending) {
        for (int i = 0; i < 80 && !node(p).equals(ending); i++) {
            String at = node(p), pick = choices.get(at);
            if (pick != null) { ask(p, Saga.CHOOSE, at + ":" + pick); h.assertTrue(!node(p).equals(at), "a escolha nao valeu em " + at); }
            else step(h, p);
        }
        h.assertTrue(node(p).equals(ending), "parou em " + node(p) + " / " + goal(p));
    }

    @GameTest(template = "empty", timeoutTicks = 200, batch = "saga1")
    public static void sagaInteiraPeloLivroEBento(GameTestHelper h) {
        FakePlayer p = hero(h, "sagaA", "COMPLETED");
        play(h, p, Map.of("comporta_pequena", "seguir", "chave_de_bento", "caminhar_junto", "ultima_medida", "repartir"), "mil_comportas");
        h.assertTrue(profile(p).tp() == 1950, "TP da saga: " + profile(p).tp());
        h.assertTrue(relics(p).equals(Set.of("vara_de_nivel", "cinta_de_lastro", "diapasao_de_bento", "chave_repartida")), "lembrancas: " + relics(p));
        // Rever um ramo não paga de novo o que já foi pago; o final novo paga.
        ask(p, Saga.REVIEW, "ultima_medida");
        h.assertTrue(node(p).equals("ultima_medida"), "nao voltou: " + node(p));
        ask(p, Saga.CHOOSE, "ultima_medida:adormecer");
        h.assertTrue(node(p).equals("ultima_medida"), "abriu final proibido com Bento");
        ask(p, Saga.CHOOSE, "ultima_medida:repartir");
        h.assertTrue(node(p).equals("mil_comportas") && profile(p).tp() == 1950, "pagou o final duas vezes: " + profile(p).tp());
        ask(p, Saga.REVIEW, "ultima_medida");
        ask(p, Saga.CHOOSE, "ultima_medida:abrir");
        h.assertTrue(profile(p).tp() == 2350, "final novo: " + profile(p).tp());
        h.succeed();
    }

    /** Raça com bônus de TP recebe o valor cheio da história, sem multiplicar. */
    @GameTest(template = "empty", timeoutTicks = 200, batch = "saga2")
    public static void sagaInteiraSemBento(GameTestHelper h) {
        FakePlayer p = hero(h, "arcosiano", "COMPLETED");
        play(h, p, Map.of("comporta_pequena", "quebrar", "chave_de_bento", "ir_sem_ele", "ultima_medida", "adormecer"), "longo_silencio");
        h.assertTrue(profile(p).tp() == 1950, "TP da saga: " + profile(p).tp());
        h.assertTrue(relics(p).equals(Set.of("vara_de_nivel", "botas_de_conves", "capa_de_batedor", "espelho_de_poco")), "lembrancas: " + relics(p));
        h.succeed();
    }

    @GameTest(template = "empty", timeoutTicks = 200, batch = "saga3")
    public static void sagaGuardaOMeioDoCaminho(GameTestHelper h) {
        FakePlayer early = hero(h, "cedo", "FIGHT");
        Saga.tick(early);
        ask(early, Saga.TALK, "poco_baixo");
        h.assertTrue(Saga.mark(early) == null && saved(early).isEmpty(), "saga abriu antes da primeira missao");

        FakePlayer p = hero(h, "meio", "COMPLETED");
        for (int i = 0; i < 3; i++) step(h, p); // poço e duas das três marcas
        h.assertTrue(goal(p).equals("comparar_marcas") && saved(p).getInt("done") == 2, "andou errado: " + goal(p) + " " + saved(p).getInt("done"));
        ask(p, Saga.CHOOSE, "comporta_pequena:quebrar");
        ask(p, Saga.FACE, "estaleiro_seco");
        ask(p, Saga.REVIEW, "comporta_pequena");
        h.assertTrue(node(p).equals("poco_baixo") && Saga.bosses(p).isEmpty(), "pedido adiantado valeu");

        // Queda do servidor: só o que está nos dados do jogador volta.
        FakePlayer back = new FakePlayer(h.getLevel(), new GameProfile(UUID.randomUUID(), "volta"));
        home(h, back);
        back.getPersistentData().merge(p.getPersistentData().copy());
        step(h, back);
        h.assertTrue(goal(back).equals("falar_com_bento") && profile(back).tp() == 0, "a volta perdeu ou ganhou passo: " + goal(back));
        step(h, back);
        ask(back, Saga.TALK, "poco_baixo");
        h.assertTrue(node(back).equals("estaleiro_seco") && profile(back).tp() == 150, "capitulo pago errado: " + profile(back).tp());

        FakePlayer q = hero(h, "futuro", "COMPLETED");
        CompoundTag future = new CompoundTag();
        future.putString("story.version", "99");
        q.getPersistentData().getCompound(Player.PERSISTED_NBT_TAG).put(KEY, future.copy());
        Saga.tick(q);
        ask(q, Saga.TALK, "poco_baixo");
        MinecraftForge.EVENT_BUS.post(new PlayerEvent.PlayerLoggedOutEvent(q));
        h.assertTrue(saved(q).equals(future), "mexeu em historia de versao futura");
        h.succeed();
    }

    /** Matar o chefe dos outros não conta; fugir, cair ou sair desfaz a luta; chefe sem dono não entra no mundo. */
    @GameTest(template = "empty", timeoutTicks = 200, batch = "saga4")
    public static void chefeTemDono(GameTestHelper h) {
        FakePlayer p = hero(h, "dono", "COMPLETED"), other = hero(h, "intruso", "COMPLETED");
        for (int i = 0; i < 40 && !goal(p).equals("derrotar_orcal"); i++) step(h, p);
        long tp = profile(p).tp();
        ask(p, Saga.FACE, "estaleiro_seco");
        ask(p, Saga.FACE, "estaleiro_seco");
        h.assertTrue(Saga.bosses(p).size() == 1, "chefes: " + Saga.bosses(p).size());
        Mob boss = Saga.bosses(p).get(0);
        h.assertTrue(Saga.role(boss).equals("orcal_guarda_nivel/0") && boss.isSilent(), "chefe sem rosto: " + Saga.role(boss));
        h.assertTrue(boss.getMaxHealth() == 40 && boss.getTarget() == p, "ficha do chefe: " + boss.getMaxHealth());
        boss.hurt(other.damageSources().playerAttack(other), 10000);
        h.assertTrue(goal(p).equals("derrotar_orcal") && profile(p).tp() == tp && profile(other).tp() == 0, "o intruso concluiu ou lucrou");
        ask(p, Saga.FACE, "estaleiro_seco");
        h.assertTrue(Saga.bosses(p).isEmpty(), "chamou de novo sem esperar");

        CompoundTag old = new CompoundTag();
        boss.save(old);
        var ghost = net.minecraft.world.entity.EntityType.HUSK.create(h.getLevel());
        ghost.getPersistentData().putString("dbu_saga_owner", p.getUUID().toString());
        EntityJoinLevelEvent join = new EntityJoinLevelEvent(ghost, h.getLevel(), true);
        MinecraftForge.EVENT_BUS.post(join);
        h.assertTrue(join.isCanceled(), "chefe sem dono entrou no mundo");

        MinecraftForge.EVENT_BUS.post(new PlayerEvent.PlayerLoggedOutEvent(p)); // zera só a espera, que não é salva
        ask(p, Saga.FACE, "estaleiro_seco");
        Mob again = Saga.bosses(p).get(0);
        p.setPos(p.getX() + 60, p.getY(), p.getZ());
        Saga.tick(p);
        h.assertTrue(again.isRemoved() && Saga.bosses(p).isEmpty() && goal(p).equals("derrotar_orcal"), "fugir nao desfez a luta");
        h.succeed();
    }

    /** O cenário nasce com o ponto de luz, some com ele e não volta do disco sem dono. */
    @GameTest(template = "empty", timeoutTicks = 200, batch = "saga5")
    public static void cenarioNaoSobra(GameTestHelper h) {
        FakePlayer p = hero(h, "cenario", "COMPLETED");
        Runnable out = () -> MinecraftForge.EVENT_BUS.post(new PlayerEvent.PlayerLoggedOutEvent(p));
        // A área de teste pode ficar bem abaixo do terreno, onde não há cenário: chão provisório no alto, só onde há ar.
        java.util.List<net.minecraft.core.BlockPos> floor = new java.util.ArrayList<>();
        p.setPos(p.getX(), 300, p.getZ());
        var feet = p.blockPosition();
        for (int x = -24; x <= 24; x++) for (int z = -24; z <= 24; z++) {
            var at = feet.offset(x, -1, z);
            h.getLevel().getChunk(at); // carrega o pedaço do mapa
            if (h.getLevel().isEmptyBlock(at)) { h.getLevel().setBlock(at, net.minecraft.world.level.block.Blocks.STONE.defaultBlockState(), 2); floor.add(at); }
        }
        for (int i = 0; i < 40 && Saga.scenery(p).isEmpty(); i++) { out.run(); Saga.tick(p); }
        for (var at : floor) h.getLevel().setBlock(at, net.minecraft.world.level.block.Blocks.AIR.defaultBlockState(), 2);
        var pieces = Saga.scenery(p);
        h.assertTrue(!pieces.isEmpty() && pieces.size() <= 24, "pecas: " + pieces.size() + " pes=" + feet + " luz=" + Saga.mark(p));
        Saga.tick(p);
        h.assertTrue(Saga.scenery(p).equals(pieces), "montou de novo sem precisar");
        Vec3 mark = Saga.mark(p);
        p.setPos(mark.x, p.getY(), mark.z);
        Saga.tick(p);
        h.assertTrue(pieces.stream().allMatch(net.minecraft.world.entity.Entity::isRemoved), "sobrou peca do ponto anterior");
        for (var ghost : SagaPlaces.build(h.getLevel(), h.absoluteVec(new Vec3(1.5, 2, 1.5)), "medir_poco", 0, p.getUUID())) {
            EntityJoinLevelEvent join = new EntityJoinLevelEvent(ghost, h.getLevel(), true);
            MinecraftForge.EVENT_BUS.post(join);
            h.assertTrue(join.isCanceled(), "peca sem dono entrou no mundo");
        }
        out.run();
        h.assertTrue(Saga.scenery(p).isEmpty() && Saga.guests(p).isEmpty(), "a saida deixou cenario");
        h.succeed();
    }

    /** Em cada forma há um lugar atingido e um lugar seguro, e a dica dada ao jogador é verdadeira. */
    @GameTest(template = "empty", timeoutTicks = 20, batch = "saga6")
    public static void golpeDeChefeTemLugarSeguro(GameTestHelper h) {
        h.assertTrue(BossMoves.inside(BossMoves.Shape.LINHA, 8, 1.2, 0, 5, 0, 1) && !BossMoves.inside(BossMoves.Shape.LINHA, 8, 1.2, 2, 5, 0, 1), "linha");
        h.assertTrue(BossMoves.inside(BossMoves.Shape.CONE, 6, 55, 0, 4, 0, 1) && !BossMoves.inside(BossMoves.Shape.CONE, 6, 55, 0, -4, 0, 1), "cone");
        h.assertTrue(BossMoves.inside(BossMoves.Shape.CIRCULO, 5, 0, 3, 3, 0, 1) && !BossMoves.inside(BossMoves.Shape.CIRCULO, 5, 0, 4, 4, 0, 1), "circulo");
        h.assertTrue(BossMoves.inside(BossMoves.Shape.ANEL, 8, 2.5, 0, 5, 0, 1) && !BossMoves.inside(BossMoves.Shape.ANEL, 8, 2.5, 0, 1, 0, 1), "anel");
        h.assertTrue(BossMoves.inside(BossMoves.Shape.CRUZ, 6, 1.1, 0, 5, 0, 1) && !BossMoves.inside(BossMoves.Shape.CRUZ, 6, 1.1, 2, 2, 0, 1), "cruz");
        h.succeed();
    }
}
