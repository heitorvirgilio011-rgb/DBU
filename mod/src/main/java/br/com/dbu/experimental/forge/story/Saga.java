package br.com.dbu.experimental.forge.story;

import br.com.dbu.experimental.core.MissionStage;
import br.com.dbu.experimental.core.PlayerProfile;
import br.com.dbu.experimental.core.custom.StoryDifficulty;
import br.com.dbu.experimental.core.story.*;
import br.com.dbu.experimental.forge.CustomStore;
import br.com.dbu.experimental.forge.DbuExperimentalMod;
import br.com.dbu.experimental.forge.ProfileStore;
import br.com.dbu.experimental.forge.net.DbuNet;
import com.mojang.logging.LogUtils;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.Difficulty;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.EntityJoinLevelEvent;
import net.minecraftforge.event.entity.EntityMobGriefingEvent;
import net.minecraftforge.event.entity.living.LivingAttackEvent;
import net.minecraftforge.event.entity.living.LivingDamageEvent;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.event.entity.living.LivingDropsEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.event.server.ServerStoppedEvent;
import net.minecraftforge.event.server.ServerStoppingEvent;
import net.minecraftforge.eventbus.api.Event;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.registries.ForgeRegistries;

import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.util.*;

/** A saga que começa depois de O Caminho do Guerreiro. O servidor decide progresso, chefe e pagamento; o cliente só pede e mostra. */
@Mod.EventBusSubscriber(modid = DbuExperimentalMod.MODID)
public final class Saga {
    private static final String KEY = "dbu2_story_v1", OWNER = "dbu_saga_owner", RELIC = "dbu_lembranca", ROLE = "dbu_saga_role", GUEST = "dbu_saga_guest";
    /** Pedidos do cliente, no campo x de Act.STORY. */
    public static final int FACE = 1, TALK = 2, CHOOSE = 3, REVIEW = 4;
    private static final StoryDefinition STORY = read();

    private static final class Run {
        StorySession story = new StorySession(STORY);
        /** Dado estragado ou de versão futura: nada é jogado nem gravado por cima. */
        boolean locked;
        int done;
        Vec3 mark; ServerLevel markLevel;
        final List<Mob> bosses = new ArrayList<>();
        /** Quem está nesta luta agora; renovado ao chamar o chefe e a cada passada do laço. */
        ServerPlayer player;
        long summonAt, drainAt;
        /** Bento e Jussa deste jogador, pela chave de SagaTalk. */
        final Map<String, Mob> guests = new HashMap<>();
        int chat;
        /** Peças do cenário do ponto de luz atual; só com chão firme embaixo. */
        final List<Entity> scenery = new ArrayList<>();
        boolean solid;
        DbuNet.Story sent;
    }
    private static final Map<UUID, Run> RUNS = new HashMap<>();
    private Saga() {}

    private static StoryDefinition read() {
        try (InputStream in = Saga.class.getResourceAsStream("/data/dbuexperimental/story/primeira_saga.story")) {
            if (in == null) throw new IllegalStateException("saga ausente no JAR");
            StoryDefinition s = StoryParser.parse(new String(in.readAllBytes(), StandardCharsets.UTF_8));
            List<StoryValidator.Issue> issues = StoryValidator.validate(s);
            if (!issues.isEmpty()) throw new IllegalStateException("saga invalida: " + issues);
            return s;
        } catch (IOException ex) { throw new UncheckedIOException(ex); }
    }
    private static long now(ServerPlayer p) { return p.server.overworld().getGameTime(); }

    // ---- gravação ----

    /** null enquanto a primeira missão não termina. */
    private static Run run(ServerPlayer p) {
        Run r = RUNS.get(p.getUUID());
        if (r != null) return r;
        PlayerProfile s = ProfileStore.read(p).profile();
        if (s == null || s.stage() != MissionStage.COMPLETED) return null;
        r = new Run();
        CompoundTag persisted = p.getPersistentData().getCompound(Player.PERSISTED_NBT_TAG);
        if (persisted.contains(KEY)) try {
            if (!persisted.contains(KEY, Tag.TAG_COMPOUND)) throw new IllegalArgumentException("tipo");
            CompoundTag t = persisted.getCompound(KEY);
            Map<String, String> values = new HashMap<>();
            for (String k : t.getAllKeys()) if (k.startsWith(StorySession.PREFIX)) values.put(k, t.getString(k));
            r.story = StorySession.load(STORY, values);
            StoryNode.Objective o = SagaPlan.current(r.story);
            if (o != null && t.getString("goal").equals(o.id())) r.done = Math.max(0, Math.min(t.getInt("done"), SagaPlan.goal(o.id()).total() - 1));
        } catch (IllegalArgumentException ex) {
            LogUtils.getLogger().warn("DBU: saga de {} protegida: {}", p.getScoreboardName(), ex.getMessage());
            r.story = new StorySession(STORY); r.locked = true;
        }
        RUNS.put(p.getUUID(), r);
        return r;
    }
    private static void save(ServerPlayer p, Run r) {
        if (r.locked) return;
        CompoundTag t = new CompoundTag();
        r.story.save().forEach(t::putString);
        StoryNode.Objective o = SagaPlan.current(r.story);
        t.putString("goal", o == null ? "" : o.id());
        t.putInt("done", r.done);
        CompoundTag persisted = p.getPersistentData().getCompound(Player.PERSISTED_NBT_TAG);
        persisted.put(KEY, t);
        p.getPersistentData().put(Player.PERSISTED_NBT_TAG, persisted);
    }

    // ---- pedidos ----

    /** id é "nó" ou "nó:opção": um pedido atrasado não vale para o passo seguinte. */
    public static void act(ServerPlayer p, int op, String id) {
        Run r = run(p);
        if (r == null || !p.isAlive() || p.isSpectator()) return;
        if (r.locked) { DbuExperimentalMod.say(p, "História protegida: dado inválido ou de versão futura. Nada foi alterado."); return; }
        String[] at = id.split(":", 2);
        if (op != REVIEW && !r.story.node().id().equals(at[0])) return;
        switch (op) {
            case FACE -> face(p, r);
            case TALK -> talk(p, r);
            case CHOOSE -> {
                if (at.length < 2 || r.story.availableOptions().stream().noneMatch(o -> o.id().equals(at[1])) || r.story.node().kind() != StoryNode.Kind.DECISION) return;
                arrive(p, r, r.story.choose(at[0], at[1]));
            }
            case REVIEW -> {
                if (!r.story.finished() || !r.story.reviewPoints().contains(at[0])) return;
                r.story.review(at[0]);
                fresh(r);
                DbuExperimentalMod.say(p, "Você voltou a: " + r.story.node().title() + ". O que já foi pago não é pago de novo.");
            }
            default -> { return; }
        }
        save(p, r);
        sync(p, false);
    }
    /** Clique no Mestre depois da primeira missão. */
    public static void master(ServerPlayer p) {
        Run r = run(p);
        if (r == null || r.locked) return;
        StoryNode.Objective o = SagaPlan.current(r.story);
        if (r.story.finished()) DbuExperimentalMod.say(p, "Mestre: Você completou A Última Medida. Orgulho!");
        else DbuExperimentalMod.say(p, "Mestre: " + (o == null ? "A decisão é sua. Abra Missões (B)." : o.text()));
    }
    private static void talk(ServerPlayer p, Run r) {
        StoryNode.Objective o = SagaPlan.current(r.story);
        if (o == null || SagaPlan.goal(o.id()).kind() != SagaPlan.Kind.CONVERSA) return;
        String who = SagaTalk.speaker(o.id());
        Mob guest = r.guests.get(who);
        if (guest == null || guest.isRemoved()) { DbuExperimentalMod.say(p, SagaTalk.name(who) + " está chegando. Espere um instante."); return; }
        if (guest.level() != p.level() || guest.distanceTo(p) > SagaTalk.REACH) {
            DbuExperimentalMod.say(p, SagaTalk.name(who) + " está a " + Math.round(guest.distanceTo(p)) + " blocos. Siga a seta na tela.");
            return;
        }
        for (String line : SagaTalk.scene(r.story).get(who)) speak(p, who, line);
        progress(p, r);
    }
    private static void speak(ServerPlayer p, String who, String line) { DbuExperimentalMod.say(p, SagaTalk.name(who) + ": " + line); }

    // ---- Bento e Jussa ----

    /** Clique em Bento ou Jussa. Conversa que é objetivo avança a história; as outras são só fala, uma por clique. */
    private static void meet(ServerPlayer p, Entity target) {
        Run r = run(p);
        String who = role(target);
        if (r == null || r.locked || p.isSpectator() || r.guests.get(who) != target) { DbuExperimentalMod.say(p, "Esta conversa é de outra pessoa."); return; }
        StoryNode.Objective o = SagaPlan.current(r.story);
        if (o != null && who.equals(SagaTalk.speaker(o.id()))) { act(p, TALK, r.story.node().id()); return; }
        List<String> lines = SagaTalk.scene(r.story).get(who);
        if (lines != null) speak(p, who, lines.get(r.chat++ % lines.size()));
    }
    /** Põe em cena quem a história pede e tira quem não é mais preciso. Longe ou em outra dimensão, a pessoa muda de lugar. */
    private static void guests(ServerPlayer p, Run r) {
        Set<String> wanted = SagaTalk.scene(r.story).keySet();
        r.guests.entrySet().removeIf(e -> {
            Mob m = e.getValue();
            if (wanted.contains(e.getKey()) && !m.isRemoved() && m.level() == p.level() && flat(p, m.position()) <= 64) return false;
            leave(m);
            return true;
        });
        for (String who : wanted) if (!r.guests.containsKey(who)) {
            ServerLevel level = p.serverLevel();
            Mob m = EntityType.VILLAGER.create(level);
            if (m == null) return;
            Vec3 at = level.dimensionType().hasCeiling() ? null : ground(p);
            if (at == null || !level.noCollision(m, m.getType().getAABB(at.x, at.y, at.z))) at = beside(p, m, r.guests.size());
            m.setCustomName(Component.literal(SagaTalk.name(who)));
            m.setCustomNameVisible(true);
            m.setNoAi(true); m.setInvulnerable(true); m.setSilent(true); m.setPersistenceRequired();
            m.getPersistentData().putString(GUEST, p.getUUID().toString());
            m.getPersistentData().putString(ROLE, who);
            float yaw = (float) Math.toDegrees(Math.atan2(at.x - p.getX(), p.getZ() - at.z));
            m.moveTo(at.x, at.y, at.z, yaw, 0);
            m.setYBodyRot(yaw); m.setYHeadRot(yaw);
            r.guests.put(who, m);
            if (!level.addFreshEntity(m)) r.guests.remove(who);
        }
    }
    private static void leave(Mob m) {
        if (m.isRemoved()) return;
        if (m.level() instanceof ServerLevel l) l.sendParticles(ParticleTypes.CLOUD, m.getX(), m.getY() + 1, m.getZ(), 12, 0.3, 0.6, 0.3, 0.02);
        m.discard();
    }
    /** Quem está em cena para o jogador, para os testes. */
    public static Map<String, Mob> guests(ServerPlayer p) { Run r = RUNS.get(p.getUUID()); return r == null ? Map.of() : Map.copyOf(r.guests); }
    public static boolean isGuest(Entity e) { return e.getPersistentData().contains(GUEST); }

    // ---- progresso e pagamento ----

    private static void fresh(Run r) { r.done = 0; unmark(r); dismiss(r); }

    private static void progress(ServerPlayer p, Run r) {
        StoryNode.Objective o = SagaPlan.current(r.story);
        unmark(r);
        if (++r.done < SagaPlan.goal(o.id()).total()) { chime(p, 1.2f); save(p, r); return; }
        r.done = 0;
        String node = r.story.node().id();
        r.story.completeObjective(node, o.id());
        chime(p, 1.6f);
        if (r.story.readyToAdvance()) {
            String title = r.story.node().title();
            StorySession.Result next = r.story.advance(node);
            DbuExperimentalMod.say(p, "Capítulo concluído: " + title + ".");
            arrive(p, r, next);
        }
        save(p, r);
        sync(p, false);
    }
    private static void arrive(ServerPlayer p, Run r, StorySession.Result next) {
        fresh(r);
        for (StoryReward reward : next.rewards()) pay(p, reward);
        DbuExperimentalMod.say(p, switch (next.node().kind()) {
            case CHAPTER -> "Novo capítulo: " + next.node().title() + ". Veja em Missões (B).";
            case DECISION -> "Uma decisão espera por você em Missões (B).";
            case ENDING -> "FINAL: " + next.node().title() + ". Leia em Missões (B).";
        });
    }
    private static void pay(ServerPlayer p, StoryReward reward) {
        if (reward.type() == StoryReward.Type.TP) {
            PlayerProfile s = ProfileStore.read(p).profile();
            s.grantStoryTp(reward.amount());
            ProfileStore.write(p, s);
            DbuExperimentalMod.say(p, "+" + reward.amount() + " TP");
        } else {
            ItemStack relic = relic(reward.value(), reward.amount());
            DbuExperimentalMod.say(p, "Você recebeu: " + relic.getHoverName().getString());
            // Já consta como paga: com o inventário cheio, espera no chão sem sumir.
            if (!p.getInventory().add(relic)) { var drop = p.drop(relic, false); if (drop != null) drop.setUnlimitedLifetime(); }
        }
    }
    /** Lembranças da saga: item do Minecraft com nome próprio e o id da história guardado, para virar item do mod no futuro. */
    public static ItemStack relic(String id, int amount) {
        record Look(Item item, String name) {}
        Look l = switch (id.substring(id.indexOf(':') + 1)) {
            case "vara_de_nivel" -> new Look(Items.STICK, "Vara de Nível");
            case "botas_de_conves" -> new Look(Items.LEATHER_BOOTS, "Botas de Convés");
            case "cinta_de_lastro" -> new Look(Items.CHAIN, "Cinta de Lastro");
            case "diapasao_de_bento" -> new Look(Items.TRIPWIRE_HOOK, "Diapasão de Bento");
            case "capa_de_batedor" -> new Look(Items.LEATHER_CHESTPLATE, "Capa de Batedor");
            case "lasca_da_comporta" -> new Look(Items.PRISMARINE_SHARD, "Lasca da Comporta");
            case "regua_de_ilvane" -> new Look(Items.BLAZE_ROD, "Régua de Ilvane");
            case "chave_repartida" -> new Look(Items.GOLD_NUGGET, "Chave Repartida");
            case "espelho_de_poco" -> new Look(Items.AMETHYST_SHARD, "Espelho de Poço");
            default -> new Look(Items.PAPER, id);
        };
        ItemStack stack = new ItemStack(l.item, amount);
        stack.getOrCreateTag().putString(RELIC, id);
        return stack.setHoverName(Component.literal(l.name).withStyle(s -> s.withItalic(false).withColor(ChatFormatting.AQUA)));
    }
    public static boolean isRelic(ItemStack s) { return s.hasTag() && s.getTag().contains(RELIC, Tag.TAG_STRING); }
    private static void chime(ServerPlayer p, float pitch) { p.serverLevel().playSound(null, p.getX(), p.getY(), p.getZ(), SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.PLAYERS, 1.2f, pitch); }

    // ---- pontos de luz ----

    /** Chão firme entre 12 e 22 blocos, só em terreno já carregado. Sem lugar bom, vale a direção: conta a distância no plano. */
    private static void place(ServerPlayer p, Run r) {
        ServerLevel level = p.serverLevel();
        unmark(r);
        Vec3 spot = ground(p);
        r.solid = spot != null && !level.dimensionType().hasCeiling();
        if (spot == null) {
            double a = Math.toRadians(p.getYRot() + 90), side = level.getWorldBorder().isWithinBounds(p.getX() + Math.cos(a) * 14, p.getZ() + Math.sin(a) * 14) ? 1 : -1;
            spot = p.position().add(Math.cos(a) * 14 * side, 0, Math.sin(a) * 14 * side);
        }
        r.mark = spot; r.markLevel = level;
    }
    /** null quando nenhum dos pontos sorteados serve. */
    private static Vec3 ground(ServerPlayer p) {
        ServerLevel level = p.serverLevel();
        Vec3 spot = null;
        for (int i = 0; i < 12 && spot == null; i++) {
            double a = p.getRandom().nextDouble() * Math.PI * 2, d = SagaPlan.MARK_MIN + p.getRandom().nextDouble() * (SagaPlan.MARK_MAX - SagaPlan.MARK_MIN);
            BlockPos at = BlockPos.containing(p.getX() + Math.cos(a) * d, p.getY(), p.getZ() + Math.sin(a) * d);
            if (!level.hasChunkAt(at) || !level.getWorldBorder().isWithinBounds(at)) continue;
            int y = level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, at.getX(), at.getZ());
            BlockPos ground = new BlockPos(at.getX(), y - 1, at.getZ());
            if (y <= level.getMinBuildHeight() || !level.getFluidState(ground).isEmpty() || !level.dimensionType().hasCeiling() && Math.abs(y - p.getY()) > 24) continue;
            spot = new Vec3(at.getX() + 0.5, level.dimensionType().hasCeiling() ? p.getY() : y, at.getZ() + 0.5);
        }
        return spot;
    }
    private static void unmark(Run r) {
        r.mark = null;
        List<Entity> gone = List.copyOf(r.scenery);
        r.scenery.clear();
        for (Entity e : gone) if (!e.isRemoved()) e.discard();
    }
    /** Monta o cenário do ponto atual uma vez e de novo se alguma peça sumiu. */
    private static void dress(ServerPlayer p, Run r, String objective) {
        if (!r.solid || !r.scenery.isEmpty() && r.scenery.stream().noneMatch(Entity::isRemoved)) return;
        Vec3 at = r.mark;
        unmark(r);
        r.mark = at;
        if (!r.markLevel.hasChunkAt(BlockPos.containing(at))) return;
        for (Entity e : SagaPlaces.build(r.markLevel, at, objective, r.done, p.getUUID())) {
            // Entra na lista antes de nascer: quem não está nela é barrado na entrada do mundo.
            r.scenery.add(e);
            if (!r.markLevel.addFreshEntity(e)) r.scenery.remove(e);
        }
    }
    /** Peças do cenário em cena, para os testes. */
    public static List<Entity> scenery(ServerPlayer p) { Run r = RUNS.get(p.getUUID()); return r == null ? List.of() : List.copyOf(r.scenery); }
    /** Onde o jogador precisa ir agora, ou null. */
    public static Vec3 mark(ServerPlayer p) { Run r = RUNS.get(p.getUUID()); return r == null ? null : r.mark; }

    // ---- chefes ----

    private static void face(ServerPlayer p, Run r) {
        StoryNode.Objective o = SagaPlan.current(r.story);
        SagaPlan.Kind kind = o == null ? null : SagaPlan.goal(o.id()).kind();
        SagaPlan.Boss boss = SagaPlan.boss(r.story.node());
        if (kind != SagaPlan.Kind.CHEFE && kind != SagaPlan.Kind.RESISTIR || boss == null || !r.bosses.isEmpty()) return;
        if (p.serverLevel().getDifficulty() == Difficulty.PEACEFUL) { DbuExperimentalMod.say(p, "Os chefes não aparecem no modo Pacífico. Mude a dificuldade."); return; }
        if (now(p) < r.summonAt) { DbuExperimentalMod.say(p, "Recupere o fôlego: dá para tentar de novo em " + (r.summonAt - now(p) + 19) / 20 + " s."); return; }
        StoryDifficulty hard = CustomStore.read(p, ProfileStore.read(p).profile()).story().difficulty();
        for (int i = 0; i < boss.names().size(); i++) {
            EntityType<?> type = ForgeRegistries.ENTITY_TYPES.getValue(new ResourceLocation(boss.body()));
            if (type == null || !(type.create(p.serverLevel()) instanceof Mob mob)) { dismiss(r); return; }
            mob.setCustomName(Component.literal(boss.names().get(i)));
            mob.setCustomNameVisible(true);
            mob.getPersistentData().putString(OWNER, p.getUUID().toString());
            String role = SagaCast.key(r.story.node().boss(), i);
            // Gente não geme como zumbi: a voz do monstro cala e onHurt põe o som de golpe.
            mob.setSilent(SagaCast.role(role) != null);
            mob.getPersistentData().putString(ROLE, role);
            mob.setPersistenceRequired();
            set(mob, Attributes.MAX_HEALTH, boss.health() * hard.enemyHealthPercent() / 100);
            set(mob, Attributes.ATTACK_DAMAGE, boss.damage() * hard.enemyDamagePercent() / 100);
            set(mob, Attributes.MOVEMENT_SPEED, boss.speed());
            mob.setHealth(mob.getMaxHealth());
            // Só interessa o dono: moradores e outros jogadores não entram na briga dele.
            mob.targetSelector.removeAllGoals(g -> true);
            if (boss.body().endsWith("vindicator")) { mob.setItemSlot(EquipmentSlot.MAINHAND, new ItemStack(Items.STICK)); mob.setDropChance(EquipmentSlot.MAINHAND, 0); }
            Vec3 at = beside(p, mob, i);
            mob.moveTo(at.x, at.y, at.z, p.getYRot() + 180, 0);
            // Entra na lista antes de nascer: quem não está nela é barrado na entrada do mundo.
            r.bosses.add(mob);
            if (!p.serverLevel().addFreshEntity(mob)) { dismiss(r); DbuExperimentalMod.say(p, "Sem espaço para o chefe aqui."); return; }
            mob.setTarget(p);
        }
        r.player = p;
        p.serverLevel().playSound(null, p.getX(), p.getY(), p.getZ(), SoundEvents.RAID_HORN.value(), SoundSource.HOSTILE, 8f, 0.8f);
        DbuExperimentalMod.say(p, kind == SagaPlan.Kind.RESISTIR ? String.join(" e ", boss.names()) + " bebe o seu Ki. Aguente perto dela até acabar!" : String.join(" e ", boss.names()) + ": lute!");
    }
    private static void set(Mob mob, Attribute a, double value) { if (mob.getAttribute(a) != null) mob.getAttribute(a).setBaseValue(value); }
    /** Perto do jogador, com chão e sem parede dentro do corpo. */
    private static Vec3 beside(ServerPlayer p, Mob mob, int index) {
        for (double d = 5; d >= 2; d--) for (int turn = 0; turn < 8; turn++) {
            double a = Math.toRadians(p.getYRot() + 90 + (turn % 2 == 0 ? 1 : -1) * ((turn + 1) / 2) * 45 + index * 60);
            for (int up = 2; up >= -4; up--) {
                BlockPos feet = BlockPos.containing(p.getX() + Math.cos(a) * d, p.getY() + up, p.getZ() + Math.sin(a) * d);
                if (!p.level().hasChunkAt(feet) || !p.level().getBlockState(feet.below()).isFaceSturdy(p.level(), feet.below(), net.minecraft.core.Direction.UP)) continue;
                Vec3 at = Vec3.atBottomCenterOf(feet);
                if (p.level().noCollision(mob, mob.getType().getAABB(at.x, at.y, at.z))) return at;
            }
        }
        return p.position();
    }
    private static void dismiss(Run r) {
        List<Mob> gone = List.copyOf(r.bosses);
        r.bosses.clear();
        gone.forEach(BossMoves::clear);
        for (Mob m : gone) if (!m.isRemoved() && !m.isDeadOrDying()) m.discard();
    }
    private static void giveUp(ServerPlayer p, Run r, String why) {
        dismiss(r);
        r.summonAt = now(p) + SagaPlan.SUMMON_WAIT_TICKS;
        DbuExperimentalMod.say(p, why);
    }
    private static Run ownerOf(Entity e) {
        return byId(e.getPersistentData().getString(OWNER));
    }
    private static Run byId(String id) {
        try { return id.isEmpty() ? null : RUNS.get(UUID.fromString(id)); } catch (IllegalArgumentException ex) { return null; }
    }
    /** Chefes vivos do jogador, para os testes. */
    public static List<Mob> bosses(ServerPlayer p) { Run r = RUNS.get(p.getUUID()); return r == null ? List.of() : List.copyOf(r.bosses); }
    /** Papel do personagem na história, que diz ao cliente como desenhá-lo; vazio para os outros. */
    public static String role(Entity e) {
        CompoundTag t = e.getPersistentData();
        // Pela marca antiga, o Mestre que já estava no mundo também ganha o rosto novo.
        return t.getBoolean(DbuExperimentalMod.MASTER_TAG) ? SagaCast.MASTER : t.contains(DbuExperimentalMod.BOSS_OWNER) ? SagaCast.SCOUT : t.getString(ROLE);
    }
    /** Chefe da saga: a recompensa é a do capítulo, não a de monstro comum. */
    public static boolean isBoss(Entity e) { return e.getPersistentData().contains(OWNER); }

    // ---- laço ----

    /** Público para o teste de servidor: jogador de teste não recebe o evento. */
    public static void tick(ServerPlayer p) {
        Run r = run(p);
        if (r == null || r.locked || !p.isAlive() || p.isSpectator()) return;
        r.player = p;
        StoryNode.Objective o = SagaPlan.current(r.story);
        if (o != null) {
            SagaPlan.Goal goal = SagaPlan.goal(o.id());
            if (!r.bosses.isEmpty()) {
                boss(p, r, goal);
                if (goal.kind() == SagaPlan.Kind.CHEFE) BossMoves.tick(p, r.bosses, now(p));
            } else if (goal.kind() == SagaPlan.Kind.MARCAS) walk(p, r, o.id());
        }
        guests(p, r);
        sync(p, false);
    }
    private static void walk(ServerPlayer p, Run r, String objective) {
        // Longe demais ou em outra dimensão: a luz nasce de novo perto de onde o jogador está.
        if (r.mark == null || r.markLevel != p.serverLevel() || flat(p, r.mark) > 64) place(p, r);
        if (flat(p, r.mark) <= SagaPlan.MARK_REACH) { progress(p, r); return; }
        dress(p, r, objective);
        if (now(p) % 10 < 5) p.serverLevel().sendParticles(p, ParticleTypes.END_ROD, true, r.mark.x, r.mark.y + 2.5, r.mark.z, 10, 0.1, 1.6, 0.1, 0.005);
    }
    private static double flat(ServerPlayer p, Vec3 to) { return Math.hypot(p.getX() - to.x, p.getZ() - to.z); }

    private static void boss(ServerPlayer p, Run r, SagaPlan.Goal goal) {
        for (Mob m : r.bosses) {
            if (m.isRemoved() || m.level() != p.level() || m.distanceTo(p) > SagaPlan.BOSS_LEASH) { giveUp(p, r, "Você se afastou da luta. Chame de novo em Missões (B)."); return; }
            if (m.getTarget() != p && !p.isCreative()) m.setTarget(p);
        }
        if (goal.kind() != SagaPlan.Kind.RESISTIR || now(p) < r.drainAt || r.bosses.get(0).distanceTo(p) > SagaPlan.DRAIN_REACH) return;
        r.drainAt = now(p) + SagaPlan.DRAIN_TICKS;
        PlayerProfile s = ProfileStore.read(p).profile();
        if (s.ki() > 0) { s.consumeKi(Math.min(SagaPlan.DRAIN_KI, s.ki())); ProfileStore.write(p, s); }
        Vec3 from = p.position().add(0, 1, 0);
        p.serverLevel().sendParticles(ParticleTypes.SOUL_FIRE_FLAME, from.x, from.y, from.z, 8, 0.3, 0.5, 0.3, 0.02);
        if (s.ki() > 0) return;
        DbuExperimentalMod.say(p, "Sem Ki para beber, a Raiz Surda ficou vulnerável. Agora os seus golpes contam!");
        progress(p, r);
    }

    public static void sync(ServerPlayer p, boolean force) {
        Run r = run(p);
        DbuNet.Story view = r == null || r.locked ? DbuNet.Story.NONE : view(r);
        if (r != null) { if (!force && view.equals(r.sent)) return; r.sent = view; } else if (!force) return;
        DbuNet.sendStory(p, view);
    }
    private static DbuNet.Story view(Run r) {
        StoryNode n = r.story.node();
        StoryNode.Objective o = SagaPlan.current(r.story);
        SagaPlan.Goal goal = o == null ? null : SagaPlan.goal(o.id());
        Set<StoryNode.Option> open = Set.copyOf(r.story.availableOptions());
        Mob guest = goal != null && goal.kind() == SagaPlan.Kind.CONVERSA ? r.guests.get(SagaTalk.speaker(o.id())) : null;
        Vec3 to = guest != null ? guest.position() : goal != null && goal.kind() == SagaPlan.Kind.MARCAS ? r.mark : null;
        boolean walking = to != null;
        return new DbuNet.Story(n.id(), n.kind().name(), n.title(), n.text(), n.objectives().stream().map(StoryNode.Objective::text).toList(), r.story.completedObjectives().size(),
            goal == null ? "" : goal.kind().name(), r.done, goal == null ? 0 : goal.total(), walking, walking ? (float) to.x : 0, walking ? (float) to.z : 0, !r.bosses.isEmpty(),
            n.options().stream().map(x -> new DbuNet.Choice(x.id(), x.text(), open.contains(x), x.hint() == null ? "" : x.hint())).toList(),
            r.story.finished() ? r.story.reviewPoints().stream().map(id -> new DbuNet.Choice(id, STORY.node(id).title(), true, "")).toList() : List.of());
    }

    // ---- eventos ----

    @SubscribeEvent public static void onTick(TickEvent.PlayerTickEvent e) { if (e.phase == TickEvent.Phase.END && e.player instanceof ServerPlayer p && p.tickCount % 5 == 0) tick(p); }

    /** Chefe que sobrou no disco depois de uma queda do servidor não volta sem dono. */
    @SubscribeEvent public static void onJoin(EntityJoinLevelEvent e) {
        if (!e.getLevel().isClientSide() && SagaPlaces.isScenery(e.getEntity())) {
            Run host = byId(SagaPlaces.owner(e.getEntity()));
            if (host == null || !host.scenery.contains(e.getEntity())) e.setCanceled(true);
            return;
        }
        if (!e.getLevel().isClientSide() && isGuest(e.getEntity())) {
            Run host = byId(e.getEntity().getPersistentData().getString(GUEST));
            if (host == null || !host.guests.containsValue(e.getEntity())) e.setCanceled(true);
            return;
        }
        if (e.getLevel().isClientSide() || !isBoss(e.getEntity())) return;
        Run r = ownerOf(e.getEntity());
        if (r == null || !(e.getEntity() instanceof Mob m) || !r.bosses.contains(m)) e.setCanceled(true);
    }
    @SubscribeEvent public static void onTalk(PlayerInteractEvent.EntityInteract e) {
        if (e.getHand() != InteractionHand.MAIN_HAND || !isGuest(e.getTarget())) return;
        e.setCanceled(true);
        e.setCancellationResult(InteractionResult.SUCCESS);
        if (e.getEntity() instanceof ServerPlayer p) meet(p, e.getTarget());
    }
    @SubscribeEvent public static void onAttack(LivingAttackEvent e) {
        if (e.getEntity().level().isClientSide || !isBoss(e.getEntity())) return;
        Run r = ownerOf(e.getEntity());
        StoryNode.Objective o = r == null ? null : SagaPlan.current(r.story);
        // Enquanto há Ki para beber, ela não sente nada. O /kill continua valendo.
        if (o != null && SagaPlan.goal(o.id()).kind() == SagaPlan.Kind.RESISTIR && e.getSource().getEntity() != null) e.setCanceled(true);
    }
    @SubscribeEvent public static void onHurt(LivingDamageEvent e) {
        if (e.getEntity().level() instanceof ServerLevel level && e.getEntity().isSilent() && !role(e.getEntity()).isEmpty())
            level.playSound(null, e.getEntity().blockPosition(), SoundEvents.PLAYER_HURT, SoundSource.HOSTILE, 0.8f, 0.8f);
    }
    @SubscribeEvent public static void onDeath(LivingDeathEvent e) {
        if (e.getEntity() instanceof ServerPlayer p) { Run r = RUNS.get(p.getUUID()); if (r != null && !r.bosses.isEmpty()) { giveUp(p, r, "Você caiu. O chefe espera uma nova tentativa."); sync(p, false); } return; }
        if (!(e.getEntity() instanceof Mob m) || m.level().isClientSide || !isBoss(m)) return;
        Run r = ownerOf(m);
        if (r == null || !r.bosses.remove(m)) return;
        BossMoves.clear(m);
        ServerPlayer owner = r.player;
        Entity source = e.getSource().getEntity();
        Entity killer = source instanceof ServerPlayer ? source : m.getKillCredit();
        boolean mine = killer instanceof ServerPlayer k && k.getUUID().toString().equals(m.getPersistentData().getString(OWNER));
        if (!mine) { giveUp(owner, r, "O chefe caiu por outras mãos e não contou. Chame de novo em Missões (B)."); return; }
        if (r.bosses.isEmpty()) progress(owner, r);
    }
    @SubscribeEvent public static void onDrops(LivingDropsEvent e) { if (isBoss(e.getEntity())) e.setCanceled(true); }
    @SubscribeEvent public static void onGrief(EntityMobGriefingEvent e) { if (e.getEntity() != null && isBoss(e.getEntity())) e.setResult(Event.Result.DENY); }
    @SubscribeEvent public static void onLogout(PlayerEvent.PlayerLoggedOutEvent e) { Run r = RUNS.remove(e.getEntity().getUUID()); if (r != null) close(r); }
    private static void close(Run r) { dismiss(r); unmark(r); r.guests.values().forEach(Saga::leave); r.guests.clear(); }
    /** Antes de o mundo ser salvo: nada da saga fica gravado no disco. */
    @SubscribeEvent public static void onStopping(ServerStoppingEvent e) { RUNS.values().forEach(Saga::close); }
    @SubscribeEvent public static void onStopped(ServerStoppedEvent e) { RUNS.clear(); }
}